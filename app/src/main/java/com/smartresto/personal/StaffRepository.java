package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StaffRepository {

    private static final String TAG = "StaffRepository";
    private static final String FILE_NAME = "staff_store.json";

    public interface OnStaffChangeListener {
        void onStaffChanged();
    }

    public static class StaffMember {
        public String id;
        public String name;
        public String phone;
        public String fatherName;
        public String altPhone;
        public String address;
        public String designation; // Waiter, Head Chef, Manager, Cashier
        public String department;
        public String joiningDate;
        public String salaryType; // Monthly, Daily, Hourly
        public double dailyRate;
        public double monthlySalary;
        public boolean isActive;

        // Permissions
        public boolean canAccessDashboard = true;
        public boolean canTakeOrder = true;
        public boolean canUseKds = true;
        public boolean canGenerateBill = true;
        public boolean canManageMenu = true;
        public boolean canManageRooms = true;
        public boolean canViewAnalytics = true;

        public StaffMember(String id, String name, String phone, String designation, double dailyRate) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.name = name;
            this.phone = phone;
            this.fatherName = "";
            this.altPhone = "";
            this.address = "";
            this.designation = designation != null ? designation : "Waiter";
            this.department = "Restaurant";
            this.joiningDate = "2026-01-01";
            this.salaryType = "Daily";
            this.dailyRate = dailyRate;
            this.monthlySalary = dailyRate * 30;
            this.isActive = true;
        }
    }

    public static class AttendanceRecord {
        public String id;
        public String staffId;
        public String dateStr; // yyyy-MM-dd
        public String status; // PRESENT, HALF_DAY, ABSENT
        public String checkInTime;
        public String checkOutTime;

        public AttendanceRecord(String id, String staffId, String dateStr, String status, String checkInTime, String checkOutTime) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.staffId = staffId;
            this.dateStr = dateStr;
            this.status = status;
            this.checkInTime = checkInTime;
            this.checkOutTime = checkOutTime;
        }
    }

    public static class StaffTransaction {
        public String id;
        public String staffId;
        public String dateStr;
        public String type; // SALARY, ADVANCE, BONUS, DEDUCTION
        public double amount;
        public String note;

        public StaffTransaction(String id, String staffId, String dateStr, String type, double amount, String note) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.staffId = staffId;
            this.dateStr = dateStr;
            this.type = type;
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

        public DeliveryRider(String id, String name, String phone, double payPerOrder, double cashInHand) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.name = name;
            this.phone = phone;
            this.payPerOrder = payPerOrder;
            this.cashInHand = cashInHand;
            this.isOnline = true;
        }
    }

    private static StaffRepository instance;
    private final List<OnStaffChangeListener> listeners = new ArrayList<>();
    private final List<StaffMember> staffMembers = new ArrayList<>();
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

    private synchronized void ensureLoaded(Context context) {
        if (isLoaded) return;

        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            loadDefaults(context);
            saveToFile(context);
            isLoaded = true;
            return;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[(int) file.length()];
            int read = fis.read(buffer);
            if (read > 0) {
                String jsonStr = new String(buffer, StandardCharsets.UTF_8);
                JSONObject root = new JSONObject(jsonStr);

                staffMembers.clear();
                JSONArray staffArray = root.optJSONArray("staffMembers");
                if (staffArray != null) {
                    for (int i = 0; i < staffArray.length(); i++) {
                        JSONObject obj = staffArray.getJSONObject(i);
                        StaffMember sm = new StaffMember(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("name", "Staff"),
                                obj.optString("phone", "9876543210"),
                                obj.optString("designation", "Waiter"),
                                obj.optDouble("dailyRate", 500.0)
                        );
                        sm.fatherName = obj.optString("fatherName", "");
                        sm.altPhone = obj.optString("altPhone", "");
                        sm.address = obj.optString("address", "");
                        sm.department = obj.optString("department", "Restaurant");
                        sm.joiningDate = obj.optString("joiningDate", "2026-01-01");
                        sm.salaryType = obj.optString("salaryType", "Daily");
                        sm.monthlySalary = obj.optDouble("monthlySalary", 15000.0);
                        sm.isActive = obj.optBoolean("isActive", true);
                        sm.canAccessDashboard = obj.optBoolean("canAccessDashboard", true);
                        sm.canTakeOrder = obj.optBoolean("canTakeOrder", true);
                        sm.canUseKds = obj.optBoolean("canUseKds", true);
                        sm.canGenerateBill = obj.optBoolean("canGenerateBill", true);
                        sm.canManageMenu = obj.optBoolean("canManageMenu", true);
                        sm.canManageRooms = obj.optBoolean("canManageRooms", true);
                        sm.canViewAnalytics = obj.optBoolean("canViewAnalytics", true);
                        staffMembers.add(sm);
                    }
                }

                attendanceRecords.clear();
                JSONArray attArray = root.optJSONArray("attendanceRecords");
                if (attArray != null) {
                    for (int i = 0; i < attArray.length(); i++) {
                        JSONObject obj = attArray.getJSONObject(i);
                        attendanceRecords.add(new AttendanceRecord(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("staffId", ""),
                                obj.optString("dateStr", "2026-09-01"),
                                obj.optString("status", "PRESENT"),
                                obj.optString("checkInTime", "10:00 AM"),
                                obj.optString("checkOutTime", "08:00 PM")
                        ));
                    }
                }

                transactions.clear();
                JSONArray transArray = root.optJSONArray("transactions");
                if (transArray != null) {
                    for (int i = 0; i < transArray.length(); i++) {
                        JSONObject obj = transArray.getJSONObject(i);
                        transactions.add(new StaffTransaction(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("staffId", ""),
                                obj.optString("dateStr", "2026-09-01"),
                                obj.optString("type", "ADVANCE"),
                                obj.optDouble("amount", 0.0),
                                obj.optString("note", "")
                        ));
                    }
                }

                riders.clear();
                JSONArray riderArray = root.optJSONArray("riders");
                if (riderArray != null) {
                    for (int i = 0; i < riderArray.length(); i++) {
                        JSONObject obj = riderArray.getJSONObject(i);
                        riders.add(new DeliveryRider(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("name", "Delivery Rider"),
                                obj.optString("phone", "9988776655"),
                                obj.optDouble("payPerOrder", 35.0),
                                obj.optDouble("cashInHand", 450.0)
                        ));
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading staff_store.json, resetting defaults", e);
            loadDefaults(context);
            saveToFile(context);
        }

        if (staffMembers.isEmpty()) {
            loadDefaults(context);
            saveToFile(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        staffMembers.clear();
        StaffMember s1 = new StaffMember("staff_1", "Rahul Sharma", "9876543210", "Waiter", 500.0);
        staffMembers.add(s1);

        StaffMember s2 = new StaffMember("staff_2", "Sunil Kumar", "9876543211", "Head Chef", 800.0);
        s2.salaryType = "Monthly";
        s2.monthlySalary = 24000.0;
        staffMembers.add(s2);

        StaffMember s3 = new StaffMember("staff_3", "Vikram Singh", "9876543212", "Manager", 1000.0);
        s3.salaryType = "Monthly";
        s3.monthlySalary = 30000.0;
        staffMembers.add(s3);

        attendanceRecords.clear();
        attendanceRecords.add(new AttendanceRecord("att_1", "staff_1", "2026-09-01", "PRESENT", "10:00 AM", "08:00 PM"));
        attendanceRecords.add(new AttendanceRecord("att_2", "staff_1", "2026-09-02", "PRESENT", "10:15 AM", "08:05 PM"));

        transactions.clear();
        transactions.add(new StaffTransaction("trans_1", "staff_1", "2026-09-02", "ADVANCE", 500.0, "Festival Advance"));

        riders.clear();
        riders.add(new DeliveryRider("rider_1", "Ramesh Delivery", "9988776655", 35.0, 450.0));
    }

    private synchronized void saveToFile(Context context) {
        try {
            JSONObject root = new JSONObject();

            JSONArray staffArray = new JSONArray();
            for (StaffMember sm : staffMembers) {
                JSONObject obj = new JSONObject();
                obj.put("id", sm.id);
                obj.put("name", sm.name);
                obj.put("phone", sm.phone);
                obj.put("fatherName", sm.fatherName);
                obj.put("altPhone", sm.altPhone);
                obj.put("address", sm.address);
                obj.put("designation", sm.designation);
                obj.put("department", sm.department);
                obj.put("joiningDate", sm.joiningDate);
                obj.put("salaryType", sm.salaryType);
                obj.put("dailyRate", sm.dailyRate);
                obj.put("monthlySalary", sm.monthlySalary);
                obj.put("isActive", sm.isActive);
                obj.put("canAccessDashboard", sm.canAccessDashboard);
                obj.put("canTakeOrder", sm.canTakeOrder);
                obj.put("canUseKds", sm.canUseKds);
                obj.put("canGenerateBill", sm.canGenerateBill);
                obj.put("canManageMenu", sm.canManageMenu);
                obj.put("canManageRooms", sm.canManageRooms);
                obj.put("canViewAnalytics", sm.canViewAnalytics);
                staffArray.put(obj);
            }
            root.put("staffMembers", staffArray);

            JSONArray attArray = new JSONArray();
            for (AttendanceRecord ar : attendanceRecords) {
                JSONObject obj = new JSONObject();
                obj.put("id", ar.id);
                obj.put("staffId", ar.staffId);
                obj.put("dateStr", ar.dateStr);
                obj.put("status", ar.status);
                obj.put("checkInTime", ar.checkInTime);
                obj.put("checkOutTime", ar.checkOutTime);
                attArray.put(obj);
            }
            root.put("attendanceRecords", attArray);

            JSONArray transArray = new JSONArray();
            for (StaffTransaction st : transactions) {
                JSONObject obj = new JSONObject();
                obj.put("id", st.id);
                obj.put("staffId", st.staffId);
                obj.put("dateStr", st.dateStr);
                obj.put("type", st.type);
                obj.put("amount", st.amount);
                obj.put("note", st.note);
                transArray.put(obj);
            }
            root.put("transactions", transArray);

            JSONArray riderArray = new JSONArray();
            for (DeliveryRider r : riders) {
                JSONObject obj = new JSONObject();
                obj.put("id", r.id);
                obj.put("name", r.name);
                obj.put("phone", r.phone);
                obj.put("payPerOrder", r.payPerOrder);
                obj.put("cashInHand", r.cashInHand);
                obj.put("isOnline", r.isOnline);
                riderArray.put(obj);
            }
            root.put("riders", riderArray);

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving staff_store.json", e);
        }
    }

    public synchronized List<StaffMember> getStaffMembers(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(staffMembers);
    }

    public synchronized StaffMember getStaffById(Context context, String staffId) {
        ensureLoaded(context);
        for (StaffMember sm : staffMembers) {
            if (sm.id.equals(staffId)) {
                return sm;
            }
        }
        return null;
    }

    public synchronized void addStaffMember(Context context, StaffMember sm) {
        ensureLoaded(context);
        if (sm.id == null || sm.id.isEmpty()) {
            sm.id = UUID.randomUUID().toString();
        }
        staffMembers.add(0, sm);
        saveToFile(context);
        notifyListeners();
    }

    public synchronized void updateStaffMember(Context context, StaffMember updated) {
        ensureLoaded(context);
        for (int i = 0; i < staffMembers.size(); i++) {
            if (staffMembers.get(i).id.equals(updated.id)) {
                staffMembers.set(i, updated);
                break;
            }
        }
        saveToFile(context);
        notifyListeners();
    }

    public synchronized void deleteStaffMember(Context context, String staffId) {
        ensureLoaded(context);
        boolean removed = staffMembers.removeIf(sm -> sm.id.equals(staffId));
        if (removed) {
            saveToFile(context);
            notifyListeners();
        }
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
                saveToFile(context);
                notifyListeners();
                break;
            }
        }
    }

    public synchronized List<AttendanceRecord> getAttendanceForStaff(Context context, String staffId) {
        ensureLoaded(context);
        List<AttendanceRecord> list = new ArrayList<>();
        for (AttendanceRecord ar : attendanceRecords) {
            if (ar.staffId.equals(staffId)) {
                list.add(ar);
            }
        }
        return list;
    }

    public synchronized void recordAttendance(Context context, String staffId, String dateStr, String status) {
        ensureLoaded(context);
        attendanceRecords.add(new AttendanceRecord(null, staffId, dateStr, status, "10:00 AM", "08:00 PM"));
        saveToFile(context);
        notifyListeners();
    }

    public synchronized List<StaffTransaction> getTransactionsForStaff(Context context, String staffId) {
        ensureLoaded(context);
        List<StaffTransaction> list = new ArrayList<>();
        for (StaffTransaction st : transactions) {
            if (st.staffId.equals(staffId)) {
                list.add(st);
            }
        }
        return list;
    }

    public synchronized void recordTransaction(Context context, String staffId, String type, double amount, String note) {
        ensureLoaded(context);
        transactions.add(new StaffTransaction(null, staffId, "2026-09-02", type, amount, note));
        saveToFile(context);
        notifyListeners();
    }
}