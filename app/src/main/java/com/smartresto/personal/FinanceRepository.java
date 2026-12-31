package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.CashbookEntryEntity;
import com.smartresto.personal.database.entity.CustomerEntity;
import com.smartresto.personal.database.entity.ExpenseEntity;
import com.smartresto.personal.database.entity.LedgerTransactionEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class FinanceRepository {

    private static final String TAG = "FinanceRepository";

    public interface OnFinanceChangeListener {
        void onFinanceChanged();
    }

    public static class LedgerParty {
        public String id;
        public String name;
        public String phone;
        public String partyType; // CUSTOMER or SUPPLIER
        public double openingBalance;
        public double currentBalance;
        public String address;
        public String email;
        public String notes;

        public LedgerParty(String id, String name, String phone, String partyType, double openingBalance) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.name = name;
            this.phone = phone != null ? phone : "";
            this.partyType = partyType != null ? partyType : "CUSTOMER";
            this.openingBalance = openingBalance;
            this.currentBalance = openingBalance;
            this.address = "";
            this.email = "";
            this.notes = "";
        }
    }

    public static class LedgerTransaction {
        public String id;
        public String partyId;
        public String dateStr;
        public String type; // GAVE (credit) or GOT (payment received)
        public double amount;
        public String note;

        public LedgerTransaction(String id, String partyId, String dateStr, String type, double amount, String note) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.partyId = partyId;
            this.dateStr = dateStr != null ? dateStr : getTodayDate();
            this.type = type;
            this.amount = amount;
            this.note = note != null ? note : "";
        }
    }

    public static class CashbookEntry {
        public String id;
        public String dateStr;
        public String type; // CASH_IN or CASH_OUT
        public double amount;
        public String paymentMode; // CASH, UPI, BANK
        public String category; // POS Bill, Customer Payment, Expense, etc.
        public String note;

        public CashbookEntry(String id, String dateStr, String type, double amount, String paymentMode, String category, String note) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.dateStr = dateStr != null ? dateStr : getTodayDate();
            this.type = type;
            this.amount = amount;
            this.paymentMode = paymentMode != null ? paymentMode : "CASH";
            this.category = category != null ? category : "General";
            this.note = note != null ? note : "";
        }
    }

    public static class ExpenseEntry {
        public String id;
        public String dateStr;
        public String category; // Vegetables, Gas, Rent, Staff Tea, Repairs, etc.
        public double amount;
        public String paymentMode;
        public String note;

        public ExpenseEntry(String id, String dateStr, String category, double amount, String paymentMode, String note) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.dateStr = dateStr != null ? dateStr : getTodayDate();
            this.category = category != null ? category : "Other";
            this.amount = amount;
            this.paymentMode = paymentMode != null ? paymentMode : "CASH";
            this.note = note != null ? note : "";
        }
    }

    private static FinanceRepository instance;
    private final List<OnFinanceChangeListener> listeners = new ArrayList<>();
    private final List<LedgerParty> parties = new ArrayList<>();
    private final List<LedgerTransaction> transactions = new ArrayList<>();
    private final List<CashbookEntry> cashbookEntries = new ArrayList<>();
    private final List<ExpenseEntry> expenses = new ArrayList<>();
    private boolean isLoaded = false;

    private FinanceRepository() {}

    public static synchronized FinanceRepository getInstance() {
        if (instance == null) {
            instance = new FinanceRepository();
        }
        return instance;
    }

    public synchronized void registerListener(OnFinanceChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnFinanceChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnFinanceChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onFinanceChanged();
            } catch (Exception e) {
                Log.e(TAG, "Listener error", e);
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

        parties.clear();
        List<CustomerEntity> partyEntities = db.financeDao().getAllParties();
        for (CustomerEntity ce : partyEntities) {
            LedgerParty party = new LedgerParty(ce.id, ce.name, ce.phone, ce.partyType, ce.openingBalance);
            party.currentBalance = ce.currentBalance;
            party.address = ce.address;
            party.email = ce.email;
            party.notes = ce.notes;
            parties.add(party);
        }

        transactions.clear();
        for (LedgerParty p : parties) {
            List<LedgerTransactionEntity> transEntities = db.financeDao().getTransactionsForParty(p.id);
            for (LedgerTransactionEntity te : transEntities) {
                transactions.add(new LedgerTransaction(te.id, te.partyId, te.dateStr, te.type, te.amount, te.note));
            }
        }

        cashbookEntries.clear();
        List<CashbookEntryEntity> cbEntities = db.financeDao().getAllCashbookEntries();
        for (CashbookEntryEntity cbe : cbEntities) {
            cashbookEntries.add(new CashbookEntry(cbe.id, cbe.dateStr, cbe.type, cbe.amount, cbe.paymentMode, cbe.category, cbe.note));
        }

        expenses.clear();
        List<ExpenseEntity> expEntities = db.financeDao().getAllExpenses();
        for (ExpenseEntity ee : expEntities) {
            expenses.add(new ExpenseEntry(ee.id, ee.dateStr, ee.category, ee.amount, ee.paymentMode, ee.note));
        }

        if (parties.isEmpty()) {
            loadDefaults(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        parties.clear();
        LedgerParty p1 = new LedgerParty("party_1", "Amit Kumar", "9876543210", "CUSTOMER", 0.0);
        p1.currentBalance = 1200.0;
        parties.add(p1);
        savePartyToDb(db, p1);

        LedgerParty p2 = new LedgerParty("party_2", "Suresh Dairy Supplier", "9988776655", "SUPPLIER", 0.0);
        p2.currentBalance = 3500.0;
        parties.add(p2);
        savePartyToDb(db, p2);

        transactions.clear();
        LedgerTransaction t1 = new LedgerTransaction("trans_1", "party_1", getTodayDate(), "GAVE", 1200.0, "Dine-In Bill #INV-1021");
        transactions.add(t1);
        db.financeDao().insertLedgerTransaction(new LedgerTransactionEntity(t1.id, t1.partyId, t1.dateStr, t1.type, t1.amount, t1.note));

        LedgerTransaction t2 = new LedgerTransaction("trans_2", "party_2", getTodayDate(), "GAVE", 3500.0, "Milk & Paneer Supply");
        transactions.add(t2);
        db.financeDao().insertLedgerTransaction(new LedgerTransactionEntity(t2.id, t2.partyId, t2.dateStr, t2.type, t2.amount, t2.note));
    }

    private void savePartyToDb(SmartRestoDatabase db, LedgerParty party) {
        CustomerEntity ce = new CustomerEntity(party.id, party.name, party.phone, party.partyType, party.openingBalance, party.currentBalance);
        ce.address = party.address;
        ce.email = party.email;
        ce.notes = party.notes;
        db.financeDao().insertParty(ce);
    }

    public synchronized List<LedgerParty> getParties(Context context, String partyType) {
        ensureLoaded(context);
        List<LedgerParty> list = new ArrayList<>();
        for (LedgerParty p : parties) {
            if (partyType == null || partyType.equalsIgnoreCase(p.partyType)) {
                list.add(p);
            }
        }
        return list;
    }

    public synchronized LedgerParty getPartyById(Context context, String partyId) {
        ensureLoaded(context);
        for (LedgerParty p : parties) {
            if (p.id.equals(partyId)) return p;
        }
        return null;
    }

    public synchronized void addOrUpdateParty(Context context, LedgerParty party) {
        ensureLoaded(context);
        if (party.id == null || party.id.isEmpty()) {
            party.id = UUID.randomUUID().toString();
            parties.add(0, party);
        } else {
            for (int i = 0; i < parties.size(); i++) {
                if (parties.get(i).id.equals(party.id)) {
                    parties.set(i, party);
                    break;
                }
            }
        }
        savePartyToDb(SmartRestoDatabase.getInstance(context), party);
        notifyListeners();
    }

    public synchronized List<LedgerTransaction> getTransactionsForParty(Context context, String partyId) {
        ensureLoaded(context);
        List<LedgerTransaction> list = new ArrayList<>();
        for (LedgerTransaction t : transactions) {
            if (t.partyId.equals(partyId)) {
                list.add(t);
            }
        }
        return list;
    }

    public synchronized void addLedgerTransaction(Context context, String partyId, String type, double amount, String note) {
        ensureLoaded(context);
        LedgerParty party = getPartyById(context, partyId);
        if (party == null) return;

        LedgerTransaction t = new LedgerTransaction(null, partyId, getTodayDate(), type, amount, note);
        transactions.add(0, t);

        if ("GAVE".equalsIgnoreCase(type)) {
            party.currentBalance += amount;
        } else if ("GOT".equalsIgnoreCase(type)) {
            party.currentBalance -= amount;
        }

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        db.financeDao().insertLedgerTransaction(new LedgerTransactionEntity(t.id, t.partyId, t.dateStr, t.type, t.amount, t.note));
        savePartyToDb(db, party);
        notifyListeners();
    }

    public synchronized List<CashbookEntry> getCashbookEntries(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(cashbookEntries);
    }

    public synchronized void addCashbookEntry(Context context, String type, double amount, String paymentMode, String category, String note) {
        ensureLoaded(context);
        CashbookEntry cb = new CashbookEntry(null, getTodayDate(), type, amount, paymentMode, category, note);
        cashbookEntries.add(0, cb);

        SmartRestoDatabase.getInstance(context).financeDao().insertCashbookEntry(new CashbookEntryEntity(cb.id, cb.dateStr, cb.type, cb.amount, cb.paymentMode, cb.category, cb.note));
        notifyListeners();
    }

    public synchronized List<ExpenseEntry> getExpenses(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(expenses);
    }

    public synchronized void addExpense(Context context, ExpenseEntry expense) {
        ensureLoaded(context);
        if (expense.id == null || expense.id.isEmpty()) {
            expense.id = UUID.randomUUID().toString();
        }
        expenses.add(0, expense);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        db.financeDao().insertExpense(new ExpenseEntity(expense.id, expense.dateStr, expense.category, expense.amount, expense.paymentMode, expense.note));

        try {
            org.json.JSONObject payload = new org.json.JSONObject();
            payload.put("id", expense.id);
            payload.put("dateStr", expense.dateStr);
            payload.put("category", expense.category);
            payload.put("amount", expense.amount);
            payload.put("paymentMode", expense.paymentMode);
            payload.put("note", expense.note);

            db.syncDao().insertSyncEntry(new com.smartresto.personal.database.entity.SyncQueueEntity(
                    UUID.randomUUID().toString(), "EXPENSE", expense.id, "CREATE", payload.toString()
            ));
        } catch (Exception e) {
            Log.e(TAG, "Error enqueuing expense sync entry", e);
        }

        addCashbookEntry(context, "CASH_OUT", expense.amount, expense.paymentMode, "Expense", expense.category + ": " + expense.note);
        notifyListeners();
    }

    public synchronized void deleteExpense(Context context, String expenseId) {
        ensureLoaded(context);
        boolean removed = expenses.removeIf(e -> e.id.equals(expenseId));
        if (removed) {
            SmartRestoDatabase.getInstance(context).financeDao().deleteExpenseById(expenseId);
            notifyListeners();
        }
    }

    public synchronized void recordPosBillCheckout(Context context, String customerName, String customerPhone, double amount, String paymentMode, String invoiceNo) {
        ensureLoaded(context);
        if ("CASH".equalsIgnoreCase(paymentMode)) {
            addCashbookEntry(context, "CASH_IN", amount, "CASH", "POS Bill", "POS Bill " + invoiceNo);
        } else if ("UPI".equalsIgnoreCase(paymentMode)) {
            addCashbookEntry(context, "CASH_IN", amount, "UPI", "POS Bill", "POS Bill " + invoiceNo);
        } else if ("UDHAR".equalsIgnoreCase(paymentMode) || "DUE".equalsIgnoreCase(paymentMode)) {
            LedgerParty target = null;
            for (LedgerParty p : parties) {
                if ("CUSTOMER".equalsIgnoreCase(p.partyType) && p.name.equalsIgnoreCase(customerName)) {
                    target = p;
                    break;
                }
            }
            if (target == null) {
                target = new LedgerParty(null, customerName != null && !customerName.isEmpty() ? customerName : "Walk-in Customer", customerPhone, "CUSTOMER", 0.0);
                addOrUpdateParty(context, target);
            }
            addLedgerTransaction(context, target.id, "GAVE", amount, "Due Bill " + invoiceNo);
        }
    }
}