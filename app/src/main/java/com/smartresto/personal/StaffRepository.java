package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.DeliveryRiderEntity;
import com.smartresto.personal.database.entity.StaffAttendanceEntity;
import com.smartresto.personal.database.entity.StaffMemberEntity;
import com.smartresto.personal.database.entity.StaffTransactionEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class StaffRepository {

    private static final String TAG = "StaffRepository";

    public interface OnStaffChangeListener {
        void onStaffChanged();
    }

    public static class StaffMember {
        public String id;
        public String name;
        public String phone;
        public String role; // Waiter, Chef, Manager, Cashier, Delivery Boy
        public String designation; // Alias for role
        public double monthlySalary;
        public double dailyRate; // Alias for salary calculation
        public String altPhone;
        public String address;
        public String salaryType = "Monthly";
        public String pinCode;
        public boolean isActive;

        // Granular permissions
        public boolean canAccessDashboard;
        public boolean canTakeOrder;
        public boolean canUseKds;
        public boolean canGenerateBill;
        public boolean canManageMenu;
        public boolean canManageRooms;
        public boolean canViewAnalytics;

        public StaffMember(String id, String name, String phone, String role, double monthlySalary) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.name = name;
            this.phone = phone != null ? phone : "";
            this.role = role != null ? role : "Waiter";
            this.designation = this.role;
            this.monthlySalary = monthlySalary;
            this.dailyRate = monthlySalary > 0 ? monthlySalary / 30.0 : 500.0;
            this.altPhone = "";
            this.address = "";
            this.pinCode = "1234";
            this.isActive = true;

            this.canAccessDashboard = true;
            this.canTakeOrder = true;
            this.canUseKds = true;
            this.canGenerateBill = false;
            this.canManageMenu = false;
            this.canManageRooms = false;
            this.canViewAnalytics = false;
        }
    }

    public static class AttendanceRecord {
        public String id;
        public String staffId;
        public String dateStr;
        public String status; // PRESENT, HALF_DAY, ABSENT
        public String checkInTime = "09:00 AM";
        public String checkOutTime = "06:00 PM";

        public AttendanceRecord(String id, String staffId, String dateStr, String status) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.staffId = staffId;
            this.dateStr = dateStr != null ? dateStr : getTodayDate();
            this.status = status != null ? status : "PRESENT";
            this.checkInTime = "09:00 AM";
            this.checkOutTime = "06:00 PM";
        }
    }

    public static class StaffTransaction {
        public String id;
        public String staffId;
        public String dateStr;
        public String type; // ADVANCE, SALARY_PAYMENT, BONUS, PENALTY
        public double amount;
        public String note;

        public StaffTransaction(String id, String staffId, String dateStr, String type, double amount, String note) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.staffId = staffId;
            this.dateStr = dateStr != null ? dateStr : getTodayDate();
            this.type = type != null ? type : "ADVANCE";
            this.amount = amount;
            this.note = note != null ? note : "";
        }
    }

    public static class DeliveryRider {
        public String id;
        public String name;
        public String phone;
        public double payPerOrder;
        public double cashInHand;
        public boolean isOnline;

        public DeliveryRider(String id, String name, String phone, double payPerOrder) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.name = name;
            this.phone = phone != null ? phone : "";
            this.payPerOrder = payPerOrder;
            this.cashInHand = 0.0;
            this.isOnline = true;
        }
    }

    private static StaffRepository instance;
    private final List<OnStaffChangeListener> listeners = new ArrayList<>();
    private final List<StaffMember> staffList = new ArrayList<>();
    private final List<AttendanceRecord> attendanceRecords = new ArrayList<>();
    private final List<StaffTransaction> transactions = new ArrayList<>();
    private final List<DeliveryRider> riders = new ArrayList<>();
    private boolean isLoaded = false;

    private StaffRepository() {}

    public static synchronized StaffRepository getInstance() {
        if (instance == null) {
            instance = new StaffRepository();
        }
        return instance;
    }

    public synchronized void registerListener(OnStaffChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnStaffChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnStaffChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onStaffChanged();
            } catch (Exception e) {
                Log.e(TAG, "Listener notification failed", e);
            }
        }
    }

    private static String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private synchronized void ensureLoaded(Context context) {
        if (isLoaded) return;
        JsonToRoomMigrator.migrateIfNecessary(context);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        staffList.clear();
        List<StaffMemberEntity> staffEntities = db.staffDao().getAllStaffMembers();
        for (StaffMemberEntity se : staffEntities) {
            StaffMember sm = new StaffMember(se.id, se.name, se.phone, se.role, se.monthlySalary);
            sm.pinCode = se.pinCode;
            sm.isActive = se.isActive;
            sm.canAccessDashboard = se.canAccessDashboard;
            sm.canTakeOrder = se.canTakeOrder;
            sm.canUseKds = se.canUseKds;
            sm.canGenerateBill = se.canGenerateBill;
            sm.canManageMenu = se.canManageMenu;
            sm.canManageRooms = se.canManageRooms;
            sm.canViewAnalytics = se.canViewAnalytics;
            staffList.add(sm);
        }

        attendanceRecords.clear();
        for (StaffMember sm : staffList) {
            List<StaffAttendanceEntity> attEntities = db.staffDao().getAttendanceForStaff(sm.id);
            for (StaffAttendanceEntity ae : attEntities) {
                attendanceRecords.add(new AttendanceRecord(ae.id, ae.staffId, ae.dateStr, ae.status));
            }
            List<StaffTransactionEntity> transEntities = db.staffDao().getTransactionsForStaff(sm.id);
            for (StaffTransactionEntity te : transEntities) {
                transactions.add(new StaffTransaction(te.id, te.staffId, te.dateStr, te.type, te.amount, te.note));
            }
        }

        riders.clear();
        List<DeliveryRiderEntity> riderEntities = db.staffDao().getAllRiders();
        for (DeliveryRiderEntity re : riderEntities) {
            DeliveryRider dr = new DeliveryRider(re.id, re.name, re.phone, re.payPerOrder);
            dr.cashInHand = re.cashInHand;
            dr.isOnline = re.isOnline;
            riders.add(dr);
        }

        if (staffList.isEmpty()) {
            loadDefaults(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        staffList.clear();
        StaffMember s1 = new StaffMember("staff_1", "Ramesh Kumar", "9876511111", "Head Chef", 22000.0);
        s1.canManageMenu = true;
        s1.canGenerateBill = true;
        staffList.add(s1);
        saveStaffToDb(db, s1);

        StaffMember s2 = new StaffMember("staff_2", "Sanjay Singh", "9876522222", "Captain / Waiter", 15000.0);
        staffList.add(s2);
        saveStaffToDb(db, s2);

        riders.clear();
        DeliveryRider r1 = new DeliveryRider("rider_1", "Vikram Rider", "9876533333", 30.0);
        riders.add(r1);
        db.staffDao().insertRider(new DeliveryRiderEntity(r1.id, r1.name, r1.phone, r1.payPerOrder, r1.cashInHand, r1.isOnline));
    }

    private void saveStaffToDb(SmartRestoDatabase db, StaffMember sm) {
        StaffMemberEntity se = new StaffMemberEntity(sm.id, sm.name, sm.phone, sm.role != null ? sm.role : sm.designation, sm.monthlySalary);
        se.pinCode = sm.pinCode;
        se.isActive = sm.isActive;
        se.canAccessDashboard = sm.canAccessDashboard;
        se.canTakeOrder = sm.canTakeOrder;
        se.canUseKds = sm.canUseKds;
        se.canGenerateBill = sm.canGenerateBill;
        se.canManageMenu = sm.canManageMenu;
        se.canManageRooms = sm.canManageRooms;
        se.canViewAnalytics = sm.canViewAnalytics;
        db.staffDao().insertStaffMember(se);
    }

    public synchronized List<StaffMember> getStaffMembers(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(staffList);
    }

    public synchronized StaffMember getStaffById(Context context, String staffId) {
        ensureLoaded(context);
        for (StaffMember s : staffList) {
            if (s.id.equals(staffId)) return s;
        }
        return null;
    }

    public synchronized void addStaffMember(Context context, StaffMember member) {
        addOrUpdateStaffMember(context, member);
    }

    public synchronized void updateStaffMember(Context context, StaffMember member) {
        addOrUpdateStaffMember(context, member);
    }

    public synchronized void deleteStaffMember(Context context, String staffId) {
        ensureLoaded(context);
        boolean removed = staffList.removeIf(s -> s.id.equals(staffId));
        if (removed) {
            notifyListeners();
        }
    }

    public synchronized void addOrUpdateStaffMember(Context context, StaffMember member) {
        ensureLoaded(context);
        if (member.designation != null && !member.designation.isEmpty()) {
            member.role = member.designation;
        }
        if (member.dailyRate > 0) {
            member.monthlySalary = member.dailyRate * 30.0;
        }
        if (member.id == null || member.id.isEmpty()) {
            member.id = UUID.randomUUID().toString();
            staffList.add(0, member);
        } else {
            for (int i = 0; i < staffList.size(); i++) {
                if (staffList.get(i).id.equals(member.id)) {
                    staffList.set(i, member);
                    break;
                }
            }
        }
        saveStaffToDb(SmartRestoDatabase.getInstance(context), member);
        notifyListeners();
    }

    public synchronized void recordAttendance(Context context, String staffId, String dateStr, String status) {
        logAttendance(context, staffId, dateStr, status);
    }

    public synchronized void logAttendance(Context context, String staffId, String dateStr, String status) {
        ensureLoaded(context);
        AttendanceRecord rec = new AttendanceRecord(null, staffId, dateStr, status);
        attendanceRecords.add(0, rec);

        SmartRestoDatabase.getInstance(context).staffDao().insertAttendance(new StaffAttendanceEntity(rec.id, rec.staffId, rec.dateStr, rec.status));
        notifyListeners();
    }

    public synchronized void recordTransaction(Context context, String staffId, String type, double amount, String note) {
        addStaffTransaction(context, staffId, type, amount, note);
    }

    public synchronized void addStaffTransaction(Context context, String staffId, String type, double amount, String note) {
        ensureLoaded(context);
        StaffTransaction trans = new StaffTransaction(null, staffId, getTodayDate(), type, amount, note);
        transactions.add(0, trans);

        SmartRestoDatabase.getInstance(context).staffDao().insertStaffTransaction(new StaffTransactionEntity(trans.id, trans.staffId, trans.dateStr, trans.type, trans.amount, trans.note));
        notifyListeners();
    }

    public synchronized List<AttendanceRecord> getAttendanceForStaff(Context context, String staffId) {
        ensureLoaded(context);
        List<AttendanceRecord> list = new ArrayList<>();
        for (AttendanceRecord r : attendanceRecords) {
            if (r.staffId.equals(staffId)) list.add(r);
        }
        return list;
    }

    public synchronized List<StaffTransaction> getTransactionsForStaff(Context context, String staffId) {
        ensureLoaded(context);
        List<StaffTransaction> list = new ArrayList<>();
        for (StaffTransaction t : transactions) {
            if (t.staffId.equals(staffId)) list.add(t);
        }
        return list;
    }

    public synchronized List<DeliveryRider> getRiders(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(riders);
    }

    public synchronized void collectRiderCash(Context context, String riderId) {
        ensureLoaded(context);
        for (DeliveryRider r : riders) {
            if (r.id.equals(riderId)) {
                r.cashInHand = 0.0;
                addOrUpdateRider(context, r);
                break;
            }
        }
    }

    public synchronized void addOrUpdateRider(Context context, DeliveryRider rider) {
        ensureLoaded(context);
        if (rider.id == null || rider.id.isEmpty()) {
            rider.id = UUID.randomUUID().toString();
            riders.add(0, rider);
        } else {
            for (int i = 0; i < riders.size(); i++) {
                if (riders.get(i).id.equals(rider.id)) {
                    riders.set(i, rider);
                    break;
                }
            }
        }
        SmartRestoDatabase.getInstance(context).staffDao().insertRider(new DeliveryRiderEntity(rider.id, rider.name, rider.phone, rider.payPerOrder, rider.cashInHand, rider.isOnline));
        notifyListeners();
    }
}