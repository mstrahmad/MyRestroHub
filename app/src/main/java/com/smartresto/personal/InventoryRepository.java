package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.PurchaseItemEntity;
import com.smartresto.personal.database.entity.PurchaseRecordEntity;
import com.smartresto.personal.database.entity.RawMaterialEntity;
import com.smartresto.personal.database.entity.StockLogEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class InventoryRepository {

    private static final String TAG = "InventoryRepository";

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
        JsonToRoomMigrator.migrateIfNecessary(context);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        materials.clear();
        List<RawMaterialEntity> matEntities = db.inventoryDao().getAllRawMaterials();
        for (RawMaterialEntity me : matEntities) {
            materials.add(new RawMaterialItem(me.id, me.name, me.category, me.unit, me.quantity, me.lowLimit, me.costPerUnit));
        }

        stockLogs.clear();
        List<StockLogEntity> logEntities = db.inventoryDao().getAllStockLogs();
        for (StockLogEntity le : logEntities) {
            stockLogs.add(new StockLog(le.id, le.materialId, le.materialName, le.dateStr, le.operationType, le.quantityChange, le.currentQtyAfter, le.remark));
        }

        purchaseRecords.clear();
        List<PurchaseRecordEntity> purEntities = db.inventoryDao().getAllPurchaseRecords();
        for (PurchaseRecordEntity pe : purEntities) {
            List<PurchaseItemEntity> itemEntities = db.inventoryDao().getItemsForPurchase(pe.purchaseId);
            List<PurchaseItem> pItems = new ArrayList<>();
            for (PurchaseItemEntity pie : itemEntities) {
                pItems.add(new PurchaseItem(pie.materialId, pie.name, pie.quantity, pie.unit, pie.buyRate, pie.gstPercent));
            }
            PurchaseRecord pr = new PurchaseRecord(pe.purchaseId, pe.supplierName, pe.billNo, pe.dateStr, pItems, pe.freight, pe.discount, pe.paidAmount, pe.paymentMode);
            purchaseRecords.add(pr);
        }

        if (materials.isEmpty()) {
            loadDefaults(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        materials.clear();
        RawMaterialItem m1 = new RawMaterialItem("mat_1", "Paneer (Fresh)", "Dairy", "kg", 15.0, 5.0, 280.0);
        materials.add(m1);
        saveMaterialToDb(db, m1);

        RawMaterialItem m2 = new RawMaterialItem("mat_2", "Basmati Rice", "General", "kg", 50.0, 10.0, 90.0);
        materials.add(m2);
        saveMaterialToDb(db, m2);

        stockLogs.clear();
        StockLog l1 = new StockLog("log_1", "mat_1", "Paneer (Fresh)", getTodayDate(), "STOCK_IN", 15.0, 15.0, "Initial Stock");
        stockLogs.add(l1);
        db.inventoryDao().insertStockLog(new StockLogEntity(l1.id, l1.materialId, l1.materialName, l1.dateStr, l1.operationType, l1.quantityChange, l1.currentQtyAfter, l1.remark));
    }

    private void saveMaterialToDb(SmartRestoDatabase db, RawMaterialItem mat) {
        db.inventoryDao().insertRawMaterial(new RawMaterialEntity(mat.id, mat.name, mat.category, mat.unit, mat.quantity, mat.lowLimit, mat.costPerUnit));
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
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        saveMaterialToDb(db, item);

        try {
            org.json.JSONObject payload = new org.json.JSONObject();
            payload.put("id", item.id);
            payload.put("name", item.name);
            payload.put("category", item.category);
            payload.put("quantity", item.quantity);
            payload.put("unit", item.unit);

            db.syncDao().insertSyncEntry(new com.smartresto.personal.database.entity.SyncQueueEntity(
                    UUID.randomUUID().toString(), "RAW_MATERIAL", item.id, "CREATE", payload.toString()
            ));
        } catch (Exception e) {
            Log.e(TAG, "Error enqueuing raw material sync entry", e);
        }

        notifyListeners();
    }

    public synchronized void adjustStock(Context context, String materialId, double changeQty, String remark) {
        ensureLoaded(context);
        RawMaterialItem mat = getMaterialById(context, materialId);
        if (mat == null) return;

        mat.quantity += changeQty;
        if (mat.quantity < 0) mat.quantity = 0;

        String opType = changeQty >= 0 ? "STOCK_IN" : "STOCK_OUT";
        StockLog log = new StockLog(null, materialId, mat.name, getTodayDate(), opType, changeQty, mat.quantity, remark);
        stockLogs.add(0, log);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        saveMaterialToDb(db, mat);
        db.inventoryDao().insertStockLog(new StockLogEntity(log.id, log.materialId, log.materialName, log.dateStr, log.operationType, log.quantityChange, log.currentQtyAfter, log.remark));
        notifyListeners();
    }

    public synchronized void recordPurchase(Context context, PurchaseRecord record) {
        ensureLoaded(context);
        purchaseRecords.add(0, record);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        db.inventoryDao().insertPurchaseRecord(new PurchaseRecordEntity(record.purchaseId, record.supplierName, record.billNo, record.dateStr, record.subtotal, record.freight, record.discount, record.grandTotal, record.paidAmount, record.dueAmount, record.paymentMode));

        List<PurchaseItemEntity> pItemEntities = new ArrayList<>();
        for (PurchaseItem pi : record.items) {
            pItemEntities.add(new PurchaseItemEntity(UUID.randomUUID().toString(), record.purchaseId, pi.materialId, pi.name, pi.quantity, pi.unit, pi.buyRate, pi.gstPercent, pi.lineTotal));

            RawMaterialItem mat = getMaterialById(context, pi.materialId);
            if (mat != null) {
                mat.quantity += pi.quantity;
                mat.costPerUnit = pi.buyRate;
                saveMaterialToDb(db, mat);

                StockLog log = new StockLog(null, mat.id, mat.name, record.dateStr, "PURCHASE", pi.quantity, mat.quantity, "Purchase Bill #" + record.billNo);
                stockLogs.add(0, log);
                db.inventoryDao().insertStockLog(new StockLogEntity(log.id, log.materialId, log.materialName, log.dateStr, log.operationType, log.quantityChange, log.currentQtyAfter, log.remark));
            }
        }
        db.inventoryDao().insertPurchaseItems(pItemEntities);

        try {
            org.json.JSONObject payload = new org.json.JSONObject();
            payload.put("purchaseId", record.purchaseId);
            payload.put("supplierName", record.supplierName);
            payload.put("billNo", record.billNo);
            payload.put("grandTotal", record.grandTotal);
            payload.put("paidAmount", record.paidAmount);
            payload.put("dueAmount", record.dueAmount);

            db.syncDao().insertSyncEntry(new com.smartresto.personal.database.entity.SyncQueueEntity(
                    UUID.randomUUID().toString(), "PURCHASE", record.purchaseId, "CREATE", payload.toString()
            ));
        } catch (Exception e) {
            Log.e(TAG, "Error enqueuing purchase sync entry", e);
        }

        if (record.dueAmount > 0) {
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

        notifyListeners();
    }

    public synchronized void deductStockForPosBill(Context context, List<OrderRepository.OrderItem> orderItems) {
        ensureLoaded(context);
        if (orderItems == null) return;

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        for (OrderRepository.OrderItem oi : orderItems) {
            for (RawMaterialItem mat : materials) {
                if (mat.name.toLowerCase(Locale.ROOT).contains(oi.name.toLowerCase(Locale.ROOT))
                        || oi.name.toLowerCase(Locale.ROOT).contains(mat.name.toLowerCase(Locale.ROOT))) {
                    double changeQty = -oi.quantity;
                    mat.quantity += changeQty;
                    if (mat.quantity < 0) mat.quantity = 0;

                    saveMaterialToDb(db, mat);

                    StockLog log = new StockLog(null, mat.id, mat.name, getTodayDate(), "POS_DEDUCTION", changeQty, mat.quantity, "Deducted for POS order: " + oi.name);
                    stockLogs.add(0, log);
                    db.inventoryDao().insertStockLog(new StockLogEntity(log.id, log.materialId, log.materialName, log.dateStr, log.operationType, log.quantityChange, log.currentQtyAfter, log.remark));
                    break;
                }
            }
        }
        notifyListeners();
    }
}