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

public class InventoryRepository {

    private static final String TAG = "InventoryRepository";
    private static final String FILE_NAME = "inventory_store.json";

    public interface OnInventoryChangeListener {
        void onInventoryChanged();
    }

    public static class RawMaterialItem {
        public String id;
        public String name;
        public String category; // Dairy, Vegetables, Spices, Meat, Beverage, General
        public String unit; // kg, g, L, ml, pcs, pkt, box
        public double quantity;
        public double lowLimit;
        public double costPerUnit;

        public RawMaterialItem(String id, String name, String category, String unit, double quantity, double lowLimit, double costPerUnit) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.name = name;
            this.category = category != null ? category : "General";
            this.unit = unit != null ? unit : "pcs";
            this.quantity = quantity;
            this.lowLimit = lowLimit;
            this.costPerUnit = costPerUnit;
        }

        public boolean isLowStock() {
            return quantity <= lowLimit;
        }
    }

    public static class StockLog {
        public String id;
        public String materialId;
        public String materialName;
        public String dateStr;
        public String operationType; // STOCK_IN, STOCK_OUT, PURCHASE, POS_DEDUCTION
        public double quantityChange;
        public double currentQtyAfter;
        public String remark;

        public StockLog(String id, String materialId, String materialName, String dateStr, String operationType, double quantityChange, double currentQtyAfter, String remark) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.materialId = materialId;
            this.materialName = materialName;
            this.dateStr = dateStr != null ? dateStr : getTodayDate();
            this.operationType = operationType;
            this.quantityChange = quantityChange;
            this.currentQtyAfter = currentQtyAfter;
            this.remark = remark != null ? remark : "";
        }
    }

    public static class PurchaseItem {
        public String materialId;
        public String name;
        public double quantity;
        public String unit;
        public double buyRate;
        public double gstPercent;
        public double lineTotal;

        public PurchaseItem(String materialId, String name, double quantity, String unit, double buyRate, double gstPercent) {
            this.materialId = materialId;
            this.name = name;
            this.quantity = quantity;
            this.unit = unit;
            this.buyRate = buyRate;
            this.gstPercent = gstPercent;
            double base = quantity * buyRate;
            this.lineTotal = base + (base * (gstPercent / 100.0));
        }
    }

    public static class PurchaseRecord {
        public String purchaseId;
        public String supplierName;
        public String billNo;
        public String dateStr;
        public List<PurchaseItem> items;
        public double subtotal;
        public double freight;
        public double discount;
        public double grandTotal;
        public double paidAmount;
        public double dueAmount;
        public String paymentMode;

        public PurchaseRecord(String purchaseId, String supplierName, String billNo, String dateStr, List<PurchaseItem> items, double freight, double discount, double paidAmount, String paymentMode) {
            this.purchaseId = purchaseId != null ? purchaseId : UUID.randomUUID().toString();
            this.supplierName = supplierName != null ? supplierName : "General Supplier";
            this.billNo = billNo != null ? billNo : "PUR-" + (int)(1000 + Math.random() * 9000);
            this.dateStr = dateStr != null ? dateStr : getTodayDate();
            this.items = items != null ? items : new ArrayList<>();
            this.freight = freight;
            this.discount = discount;
            this.paidAmount = paidAmount;
            this.paymentMode = paymentMode != null ? paymentMode : "CASH";

            double sub = 0.0;
            for (PurchaseItem pi : this.items) {
                sub += pi.lineTotal;
            }
            this.subtotal = sub;
            this.grandTotal = (sub + freight) - discount;
            this.dueAmount = Math.max(0, this.grandTotal - paidAmount);
        }
    }

    private static InventoryRepository instance;
    private final List<OnInventoryChangeListener> listeners = new ArrayList<>();
    private final List<RawMaterialItem> materials = new ArrayList<>();
    private final List<StockLog> stockLogs = new ArrayList<>();
    private final List<PurchaseRecord> purchaseRecords = new ArrayList<>();
    private boolean isLoaded = false;

    private InventoryRepository() {}

    public static synchronized InventoryRepository getInstance() {
        if (instance == null) {
            instance = new InventoryRepository();
        }
        return instance;
    }

    public synchronized void registerListener(OnInventoryChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnInventoryChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnInventoryChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onInventoryChanged();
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

                materials.clear();
                JSONArray matArray = root.optJSONArray("materials");
                if (matArray != null) {
                    for (int i = 0; i < matArray.length(); i++) {
                        JSONObject obj = matArray.getJSONObject(i);
                        materials.add(new RawMaterialItem(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("name", "Material"),
                                obj.optString("category", "General"),
                                obj.optString("unit", "pcs"),
                                obj.optDouble("quantity", 0.0),
                                obj.optDouble("lowLimit", 5.0),
                                obj.optDouble("costPerUnit", 0.0)
                        ));
                    }
                }

                stockLogs.clear();
                JSONArray logArray = root.optJSONArray("stockLogs");
                if (logArray != null) {
                    for (int i = 0; i < logArray.length(); i++) {
                        JSONObject obj = logArray.getJSONObject(i);
                        stockLogs.add(new StockLog(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("materialId", ""),
                                obj.optString("materialName", ""),
                                obj.optString("dateStr", getTodayDate()),
                                obj.optString("operationType", "STOCK_IN"),
                                obj.optDouble("quantityChange", 0.0),
                                obj.optDouble("currentQtyAfter", 0.0),
                                obj.optString("remark", "")
                        ));
                    }
                }

                purchaseRecords.clear();
                JSONArray purArray = root.optJSONArray("purchaseRecords");
                if (purArray != null) {
                    for (int i = 0; i < purArray.length(); i++) {
                        JSONObject purObj = purArray.getJSONObject(i);
                        List<PurchaseItem> items = new ArrayList<>();
                        JSONArray itemArray = purObj.optJSONArray("items");
                        if (itemArray != null) {
                            for (int j = 0; j < itemArray.length(); j++) {
                                JSONObject itemObj = itemArray.getJSONObject(j);
                                items.add(new PurchaseItem(
                                        itemObj.optString("materialId", ""),
                                        itemObj.optString("name", ""),
                                        itemObj.optDouble("quantity", 0.0),
                                        itemObj.optString("unit", "pcs"),
                                        itemObj.optDouble("buyRate", 0.0),
                                        itemObj.optDouble("gstPercent", 0.0)
                                ));
                            }
                        }
                        purchaseRecords.add(new PurchaseRecord(
                                purObj.optString("purchaseId", UUID.randomUUID().toString()),
                                purObj.optString("supplierName", ""),
                                purObj.optString("billNo", ""),
                                purObj.optString("dateStr", getTodayDate()),
                                items,
                                purObj.optDouble("freight", 0.0),
                                purObj.optDouble("discount", 0.0),
                                purObj.optDouble("paidAmount", 0.0),
                                purObj.optString("paymentMode", "CASH")
                        ));
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading inventory_store.json, loading defaults", e);
            loadDefaults(context);
            saveToFile(context);
        }

        if (materials.isEmpty()) {
            loadDefaults(context);
            saveToFile(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        materials.clear();
        materials.add(new RawMaterialItem("mat_1", "Paneer (Fresh)", "Dairy", "kg", 15.0, 5.0, 280.0));
        materials.add(new RawMaterialItem("mat_2", "Basmati Rice", "General", "kg", 50.0, 10.0, 90.0));
        materials.add(new RawMaterialItem("mat_3", "Amul Butter", "Dairy", "kg", 8.0, 3.0, 480.0));
        materials.add(new RawMaterialItem("mat_4", "Fresh Milk", "Dairy", "L", 2.0, 5.0, 60.0)); // Low stock!

        stockLogs.clear();
        stockLogs.add(new StockLog("log_1", "mat_1", "Paneer (Fresh)", getTodayDate(), "STOCK_IN", 15.0, 15.0, "Initial Stock"));

        purchaseRecords.clear();
    }

    private synchronized void saveToFile(Context context) {
        try {
            JSONObject root = new JSONObject();

            JSONArray matArray = new JSONArray();
            for (RawMaterialItem mat : materials) {
                JSONObject obj = new JSONObject();
                obj.put("id", mat.id);
                obj.put("name", mat.name);
                obj.put("category", mat.category);
                obj.put("unit", mat.unit);
                obj.put("quantity", mat.quantity);
                obj.put("lowLimit", mat.lowLimit);
                obj.put("costPerUnit", mat.costPerUnit);
                matArray.put(obj);
            }
            root.put("materials", matArray);

            JSONArray logArray = new JSONArray();
            for (StockLog log : stockLogs) {
                JSONObject obj = new JSONObject();
                obj.put("id", log.id);
                obj.put("materialId", log.materialId);
                obj.put("materialName", log.materialName);
                obj.put("dateStr", log.dateStr);
                obj.put("operationType", log.operationType);
                obj.put("quantityChange", log.quantityChange);
                obj.put("currentQtyAfter", log.currentQtyAfter);
                obj.put("remark", log.remark);
                logArray.put(obj);
            }
            root.put("stockLogs", logArray);

            JSONArray purArray = new JSONArray();
            for (PurchaseRecord pur : purchaseRecords) {
                JSONObject obj = new JSONObject();
                obj.put("purchaseId", pur.purchaseId);
                obj.put("supplierName", pur.supplierName);
                obj.put("billNo", pur.billNo);
                obj.put("dateStr", pur.dateStr);
                obj.put("subtotal", pur.subtotal);
                obj.put("freight", pur.freight);
                obj.put("discount", pur.discount);
                obj.put("grandTotal", pur.grandTotal);
                obj.put("paidAmount", pur.paidAmount);
                obj.put("dueAmount", pur.dueAmount);
                obj.put("paymentMode", pur.paymentMode);

                JSONArray itemArray = new JSONArray();
                for (PurchaseItem item : pur.items) {
                    JSONObject itemObj = new JSONObject();
                    itemObj.put("materialId", item.materialId);
                    itemObj.put("name", item.name);
                    itemObj.put("quantity", item.quantity);
                    itemObj.put("unit", item.unit);
                    itemObj.put("buyRate", item.buyRate);
                    itemObj.put("gstPercent", item.gstPercent);
                    itemArray.put(itemObj);
                }
                obj.put("items", itemArray);

                purArray.put(obj);
            }
            root.put("purchaseRecords", purArray);

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving inventory_store.json", e);
        }
    }

    public synchronized List<RawMaterialItem> getAllMaterials(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(materials);
    }

    public synchronized RawMaterialItem getMaterialById(Context context, String id) {
        ensureLoaded(context);
        for (RawMaterialItem mat : materials) {
            if (mat.id.equals(id)) return mat;
        }
        return null;
    }

    public synchronized void addOrUpdateMaterial(Context context, RawMaterialItem item) {
        ensureLoaded(context);
        if (item.id == null || item.id.isEmpty()) {
            item.id = UUID.randomUUID().toString();
            materials.add(0, item);
        } else {
            for (int i = 0; i < materials.size(); i++) {
                if (materials.get(i).id.equals(item.id)) {
                    materials.set(i, item);
                    break;
                }
            }
        }
        saveToFile(context);
        notifyListeners();
    }

    public synchronized void adjustStock(Context context, String materialId, double changeQty, String remark) {
        ensureLoaded(context);
        RawMaterialItem mat = getMaterialById(context, materialId);
        if (mat == null) return;

        mat.quantity += changeQty;
        if (mat.quantity < 0) mat.quantity = 0;

        String opType = changeQty >= 0 ? "STOCK_IN" : "STOCK_OUT";
        stockLogs.add(0, new StockLog(null, materialId, mat.name, getTodayDate(), opType, changeQty, mat.quantity, remark));

        saveToFile(context);
        notifyListeners();
    }

    public synchronized void recordPurchase(Context context, PurchaseRecord record) {
        ensureLoaded(context);
        purchaseRecords.add(0, record);

        for (PurchaseItem pi : record.items) {
            RawMaterialItem mat = getMaterialById(context, pi.materialId);
            if (mat != null) {
                mat.quantity += pi.quantity;
                mat.costPerUnit = pi.buyRate;
                stockLogs.add(0, new StockLog(null, mat.id, mat.name, record.dateStr, "PURCHASE", pi.quantity, mat.quantity, "Purchase Bill #" + record.billNo));
            }
        }

        // Integrate with FinanceRepository
        if (record.dueAmount > 0) {
            // Find/create supplier in FinanceRepository and record GAVE credit entry
            List<FinanceRepository.LedgerParty> suppliers = FinanceRepository.getInstance().getParties(context, "SUPPLIER");
            FinanceRepository.LedgerParty target = null;
            for (FinanceRepository.LedgerParty s : suppliers) {
                if (s.name.equalsIgnoreCase(record.supplierName)) {
                    target = s;
                    break;
                }
            }
            if (target == null) {
                target = new FinanceRepository.LedgerParty(null, record.supplierName, "", "SUPPLIER", 0.0);
                FinanceRepository.getInstance().addOrUpdateParty(context, target);
            }
            FinanceRepository.getInstance().addLedgerTransaction(context, target.id, "GAVE", record.dueAmount, "Purchase Bill #" + record.billNo);
        }

        if (record.paidAmount > 0) {
            FinanceRepository.getInstance().addCashbookEntry(context, "CASH_OUT", record.paidAmount, record.paymentMode, "Purchase", "Purchase Bill #" + record.billNo + " (" + record.supplierName + ")");
        }

        saveToFile(context);
        notifyListeners();
    }

    public synchronized void deductStockForPosBill(Context context, List<OrderRepository.OrderItem> orderItems) {
        ensureLoaded(context);
        if (orderItems == null) return;

        for (OrderRepository.OrderItem oi : orderItems) {
            for (RawMaterialItem mat : materials) {
                if (mat.name.toLowerCase(Locale.ROOT).contains(oi.name.toLowerCase(Locale.ROOT))
                        || oi.name.toLowerCase(Locale.ROOT).contains(mat.name.toLowerCase(Locale.ROOT))) {
                    double changeQty = -oi.quantity;
                    mat.quantity += changeQty;
                    if (mat.quantity < 0) mat.quantity = 0;
                    stockLogs.add(0, new StockLog(null, mat.id, mat.name, getTodayDate(), "POS_DEDUCTION", changeQty, mat.quantity, "Deducted for POS order: " + oi.name));
                    break;
                }
            }
        }
        saveToFile(context);
        notifyListeners();
    }
}