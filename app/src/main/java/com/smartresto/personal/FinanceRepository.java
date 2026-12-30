package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class FinanceRepository {

    private static final String TAG = "FinanceRepository";
    private static final String FILE_NAME = "finance_store.json";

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

                parties.clear();
                JSONArray partiesArray = root.optJSONArray("parties");
                if (partiesArray != null) {
                    for (int i = 0; i < partiesArray.length(); i++) {
                        JSONObject obj = partiesArray.getJSONObject(i);
                        LedgerParty party = new LedgerParty(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("name", "Customer"),
                                obj.optString("phone", ""),
                                obj.optString("partyType", "CUSTOMER"),
                                obj.optDouble("openingBalance", 0.0)
                        );
                        party.currentBalance = obj.optDouble("currentBalance", 0.0);
                        party.address = obj.optString("address", "");
                        party.email = obj.optString("email", "");
                        party.notes = obj.optString("notes", "");
                        parties.add(party);
                    }
                }

                transactions.clear();
                JSONArray transArray = root.optJSONArray("transactions");
                if (transArray != null) {
                    for (int i = 0; i < transArray.length(); i++) {
                        JSONObject obj = transArray.getJSONObject(i);
                        transactions.add(new LedgerTransaction(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("partyId", ""),
                                obj.optString("dateStr", getTodayDate()),
                                obj.optString("type", "GAVE"),
                                obj.optDouble("amount", 0.0),
                                obj.optString("note", "")
                        ));
                    }
                }

                cashbookEntries.clear();
                JSONArray cbArray = root.optJSONArray("cashbookEntries");
                if (cbArray != null) {
                    for (int i = 0; i < cbArray.length(); i++) {
                        JSONObject obj = cbArray.getJSONObject(i);
                        cashbookEntries.add(new CashbookEntry(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("dateStr", getTodayDate()),
                                obj.optString("type", "CASH_IN"),
                                obj.optDouble("amount", 0.0),
                                obj.optString("paymentMode", "CASH"),
                                obj.optString("category", "General"),
                                obj.optString("note", "")
                        ));
                    }
                }

                expenses.clear();
                JSONArray expArray = root.optJSONArray("expenses");
                if (expArray != null) {
                    for (int i = 0; i < expArray.length(); i++) {
                        JSONObject obj = expArray.getJSONObject(i);
                        expenses.add(new ExpenseEntry(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("dateStr", getTodayDate()),
                                obj.optString("category", "Other"),
                                obj.optDouble("amount", 0.0),
                                obj.optString("paymentMode", "CASH"),
                                obj.optString("note", "")
                        ));
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error reading finance_store.json, resetting defaults", e);
            loadDefaults(context);
            saveToFile(context);
        }

        if (parties.isEmpty()) {
            loadDefaults(context);
            saveToFile(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        parties.clear();
        LedgerParty p1 = new LedgerParty("party_1", "Amit Kumar", "9876543210", "CUSTOMER", 0.0);
        p1.currentBalance = 1200.0; // Customer owes ₹1200
        parties.add(p1);

        LedgerParty p2 = new LedgerParty("party_2", "Suresh Dairy Supplier", "9988776655", "SUPPLIER", 0.0);
        p2.currentBalance = 3500.0; // We owe supplier ₹3500
        parties.add(p2);

        transactions.clear();
        transactions.add(new LedgerTransaction("trans_1", "party_1", getTodayDate(), "GAVE", 1200.0, "Dine-In Bill #INV-1021"));
        transactions.add(new LedgerTransaction("trans_2", "party_2", getTodayDate(), "GAVE", 3500.0, "Milk & Paneer Supply"));

        cashbookEntries.clear();
        cashbookEntries.add(new CashbookEntry("cb_1", getTodayDate(), "CASH_IN", 1500.0, "CASH", "POS Bill", "Order #1001 Cash"));
        cashbookEntries.add(new CashbookEntry("cb_2", getTodayDate(), "CASH_IN", 850.0, "UPI", "POS Bill", "Order #1002 UPI"));
        cashbookEntries.add(new CashbookEntry("cb_3", getTodayDate(), "CASH_OUT", 400.0, "CASH", "Expense", "Staff Tea & Snacks"));

        expenses.clear();
        expenses.add(new ExpenseEntry("exp_1", getTodayDate(), "Staff Tea & Snacks", 400.0, "CASH", "Daily evening tea"));
    }

    private synchronized void saveToFile(Context context) {
        try {
            JSONObject root = new JSONObject();

            JSONArray partiesArray = new JSONArray();
            for (LedgerParty p : parties) {
                JSONObject obj = new JSONObject();
                obj.put("id", p.id);
                obj.put("name", p.name);
                obj.put("phone", p.phone);
                obj.put("partyType", p.partyType);
                obj.put("openingBalance", p.openingBalance);
                obj.put("currentBalance", p.currentBalance);
                obj.put("address", p.address);
                obj.put("email", p.email);
                obj.put("notes", p.notes);
                partiesArray.put(obj);
            }
            root.put("parties", partiesArray);

            JSONArray transArray = new JSONArray();
            for (LedgerTransaction t : transactions) {
                JSONObject obj = new JSONObject();
                obj.put("id", t.id);
                obj.put("partyId", t.partyId);
                obj.put("dateStr", t.dateStr);
                obj.put("type", t.type);
                obj.put("amount", t.amount);
                obj.put("note", t.note);
                transArray.put(obj);
            }
            root.put("transactions", transArray);

            JSONArray cbArray = new JSONArray();
            for (CashbookEntry cb : cashbookEntries) {
                JSONObject obj = new JSONObject();
                obj.put("id", cb.id);
                obj.put("dateStr", cb.dateStr);
                obj.put("type", cb.type);
                obj.put("amount", cb.amount);
                obj.put("paymentMode", cb.paymentMode);
                obj.put("category", cb.category);
                obj.put("note", cb.note);
                cbArray.put(obj);
            }
            root.put("cashbookEntries", cbArray);

            JSONArray expArray = new JSONArray();
            for (ExpenseEntry e : expenses) {
                JSONObject obj = new JSONObject();
                obj.put("id", e.id);
                obj.put("dateStr", e.dateStr);
                obj.put("category", e.category);
                obj.put("amount", e.amount);
                obj.put("paymentMode", e.paymentMode);
                obj.put("note", e.note);
                expArray.put(obj);
            }
            root.put("expenses", expArray);

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving finance_store.json", e);
        }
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
        saveToFile(context);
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

        transactions.add(0, new LedgerTransaction(null, partyId, getTodayDate(), type, amount, note));

        if ("GAVE".equalsIgnoreCase(type)) {
            party.currentBalance += amount;
        } else if ("GOT".equalsIgnoreCase(type)) {
            party.currentBalance -= amount;
        }

        saveToFile(context);
        notifyListeners();
    }

    public synchronized List<CashbookEntry> getCashbookEntries(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(cashbookEntries);
    }

    public synchronized void addCashbookEntry(Context context, String type, double amount, String paymentMode, String category, String note) {
        ensureLoaded(context);
        cashbookEntries.add(0, new CashbookEntry(null, getTodayDate(), type, amount, paymentMode, category, note));
        saveToFile(context);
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

        // Also add corresponding CASH_OUT entry in cashbook
        cashbookEntries.add(0, new CashbookEntry(null, expense.dateStr, "CASH_OUT", expense.amount, expense.paymentMode, "Expense", expense.category + ": " + expense.note));

        saveToFile(context);
        notifyListeners();
    }

    public synchronized void deleteExpense(Context context, String expenseId) {
        ensureLoaded(context);
        expenses.removeIf(e -> e.id.equals(expenseId));
        saveToFile(context);
        notifyListeners();
    }

    public synchronized void recordPosBillCheckout(Context context, String customerName, String customerPhone, double amount, String paymentMode, String invoiceNo) {
        ensureLoaded(context);
        if ("CASH".equalsIgnoreCase(paymentMode)) {
            addCashbookEntry(context, "CASH_IN", amount, "CASH", "POS Bill", "POS Bill " + invoiceNo);
        } else if ("UPI".equalsIgnoreCase(paymentMode)) {
            addCashbookEntry(context, "CASH_IN", amount, "UPI", "POS Bill", "POS Bill " + invoiceNo);
        } else if ("UDHAR".equalsIgnoreCase(paymentMode) || "DUE".equalsIgnoreCase(paymentMode)) {
            // Find or create customer
            LedgerParty target = null;
            for (LedgerParty p : parties) {
                if ("CUSTOMER".equalsIgnoreCase(p.partyType) && p.name.equalsIgnoreCase(customerName)) {
                    target = p;
                    break;
                }
            }
            if (target == null) {
                target = new LedgerParty(null, customerName != null && !customerName.isEmpty() ? customerName : "Walk-in Customer", customerPhone, "CUSTOMER", 0.0);
                parties.add(0, target);
            }
            addLedgerTransaction(context, target.id, "GAVE", amount, "Due Bill " + invoiceNo);
        }
    }
}