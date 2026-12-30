package com.smartresto.personal.database;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.smartresto.personal.AtomicFileUtil;
import com.smartresto.personal.database.entity.AppSettingsEntity;
import com.smartresto.personal.database.entity.CashbookEntryEntity;
import com.smartresto.personal.database.entity.CustomerEntity;
import com.smartresto.personal.database.entity.DeliveryRiderEntity;
import com.smartresto.personal.database.entity.EventEntity;
import com.smartresto.personal.database.entity.ExpenseEntity;
import com.smartresto.personal.database.entity.InvoiceEntity;
import com.smartresto.personal.database.entity.InvoiceItemEntity;
import com.smartresto.personal.database.entity.LedgerTransactionEntity;
import com.smartresto.personal.database.entity.MenuCategoryEntity;
import com.smartresto.personal.database.entity.MenuItemEntity;
import com.smartresto.personal.database.entity.OrderEntity;
import com.smartresto.personal.database.entity.OrderItemEntity;
import com.smartresto.personal.database.entity.PurchaseItemEntity;
import com.smartresto.personal.database.entity.PurchaseRecordEntity;
import com.smartresto.personal.database.entity.RawMaterialEntity;
import com.smartresto.personal.database.entity.RoomEntity;
import com.smartresto.personal.database.entity.StaffAttendanceEntity;
import com.smartresto.personal.database.entity.StaffMemberEntity;
import com.smartresto.personal.database.entity.StaffTransactionEntity;
import com.smartresto.personal.database.entity.StockLogEntity;
import com.smartresto.personal.database.entity.TableEntity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JsonToRoomMigrator {

    private static final String TAG = "JsonToRoomMigrator";
    private static final String PREF_NAME = "smartresto_migration_prefs";
    private static final String KEY_MIGRATION_DONE = "room_migration_v1_done";

    public static synchronized void migrateIfNecessary(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        boolean isDone = prefs.getBoolean(KEY_MIGRATION_DONE, false);
        if (isDone) {
            return;
        }

        Log.i(TAG, "Starting one-time transactional JSON to Room SQLite database migration...");
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        try {
            db.runInTransaction(new Runnable() {
                @Override
                public void run() {
                    try {
                        // 1. Menu Store
                        File menuFile = new File(context.getFilesDir(), "menu_store.json");
                        if (menuFile.exists()) {
                            String str = AtomicFileUtil.readString(menuFile);
                            if (str != null && !str.trim().isEmpty()) {
                                JSONObject root = new JSONObject(str);
                                JSONArray catArray = root.optJSONArray("categories");
                                if (catArray != null) {
                                    for (int i = 0; i < catArray.length(); i++) {
                                        JSONObject obj = catArray.getJSONObject(i);
                                        db.menuDao().insertCategory(new MenuCategoryEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("name", "Category"),
                                                i
                                        ));
                                    }
                                }
                                JSONArray itemArray = root.optJSONArray("items");
                                if (itemArray != null) {
                                    for (int i = 0; i < itemArray.length(); i++) {
                                        JSONObject obj = itemArray.getJSONObject(i);
                                        MenuItemEntity entity = new MenuItemEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("name", "Item"),
                                                obj.optString("category", "Main Course"),
                                                obj.optDouble("price", 0.0)
                                        );
                                        entity.costPrice = obj.optDouble("costPrice", 0.0);
                                        entity.stockQty = obj.optDouble("stockQty", 50.0);
                                        entity.lowStockLimit = obj.optDouble("lowStockLimit", 5.0);
                                        entity.description = obj.optString("description", "");
                                        entity.isVeg = obj.optBoolean("isVeg", true);
                                        entity.inStock = obj.optBoolean("inStock", true);
                                        entity.showOnline = obj.optBoolean("showOnline", true);
                                        entity.specialTag = obj.optString("specialTag", "None");
                                        db.menuDao().insertItem(entity);
                                    }
                                }
                            }
                        }

                        // 2. Order Store
                        File orderFile = new File(context.getFilesDir(), "order_store.json");
                        if (orderFile.exists()) {
                            String str = AtomicFileUtil.readString(orderFile);
                            if (str != null && !str.trim().isEmpty()) {
                                JSONObject root = new JSONObject(str);
                                JSONArray orderArray = root.optJSONArray("orders");
                                if (orderArray != null) {
                                    for (int i = 0; i < orderArray.length(); i++) {
                                        JSONObject obj = orderArray.getJSONObject(i);
                                        String orderId = obj.optString("orderId", UUID.randomUUID().toString());
                                        OrderEntity oe = new OrderEntity(
                                                orderId,
                                                obj.optString("kotNo", "KOT-101"),
                                                obj.optString("tableKey", "Table 1"),
                                                obj.optString("orderType", "DINE_IN")
                                        );
                                        oe.serverName = obj.optString("serverName", "Server: Staff");
                                        oe.status = obj.optString("status", "NEW");
                                        oe.createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis());
                                        oe.updatedAtMs = obj.optLong("updatedAtMs", System.currentTimeMillis());
                                        oe.completedAtMs = obj.optLong("completedAtMs", 0);
                                        oe.totalAmount = obj.optDouble("totalAmount", 0.0);
                                        db.orderDao().insertOrder(oe);

                                        JSONArray itemsArray = obj.optJSONArray("items");
                                        if (itemsArray != null) {
                                            List<OrderItemEntity> orderItems = new ArrayList<>();
                                            for (int j = 0; j < itemsArray.length(); j++) {
                                                JSONObject itemObj = itemsArray.getJSONObject(j);
                                                orderItems.add(new OrderItemEntity(
                                                        UUID.randomUUID().toString(),
                                                        orderId,
                                                        itemObj.optString("itemId", ""),
                                                        itemObj.optString("name", ""),
                                                        itemObj.optInt("quantity", 1),
                                                        itemObj.optDouble("price", 0.0),
                                                        itemObj.optString("note", "")
                                                ));
                                            }
                                            db.orderDao().insertOrderItems(orderItems);
                                        }
                                    }
                                }

                                JSONArray invArray = root.optJSONArray("invoices");
                                if (invArray != null) {
                                    for (int i = 0; i < invArray.length(); i++) {
                                        JSONObject obj = invArray.getJSONObject(i);
                                        String invNo = obj.optString("invoiceNo", "INV-1001");
                                        db.invoiceDao().insertInvoice(new InvoiceEntity(
                                                invNo,
                                                obj.optString("tableKey", "Table 1"),
                                                obj.optString("orderType", "DINE_IN"),
                                                obj.optString("customerName", "Walk-in"),
                                                obj.optString("customerPhone", ""),
                                                obj.optDouble("subtotal", 0.0),
                                                obj.optDouble("discount", 0.0),
                                                obj.optDouble("taxGst", 0.0),
                                                obj.optDouble("grandTotal", 0.0),
                                                obj.optString("paymentMode", "CASH"),
                                                obj.optString("paymentStatus", "PAID"),
                                                obj.optLong("timestampMs", System.currentTimeMillis()),
                                                obj.optString("dateStr", "")
                                        ));

                                        JSONArray itemsArray = obj.optJSONArray("items");
                                        if (itemsArray != null) {
                                            List<InvoiceItemEntity> invItems = new ArrayList<>();
                                            for (int j = 0; j < itemsArray.length(); j++) {
                                                JSONObject itemObj = itemsArray.getJSONObject(j);
                                                invItems.add(new InvoiceItemEntity(
                                                        UUID.randomUUID().toString(),
                                                        invNo,
                                                        itemObj.optString("itemId", ""),
                                                        itemObj.optString("name", ""),
                                                        itemObj.optInt("quantity", 1),
                                                        itemObj.optDouble("price", 0.0)
                                                ));
                                            }
                                            db.invoiceDao().insertInvoiceItems(invItems);
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Finance Store
                        File finFile = new File(context.getFilesDir(), "finance_store.json");
                        if (finFile.exists()) {
                            String str = AtomicFileUtil.readString(finFile);
                            if (str != null && !str.trim().isEmpty()) {
                                JSONObject root = new JSONObject(str);
                                JSONArray partyArray = root.optJSONArray("parties");
                                if (partyArray != null) {
                                    for (int i = 0; i < partyArray.length(); i++) {
                                        JSONObject obj = partyArray.getJSONObject(i);
                                        CustomerEntity party = new CustomerEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("name", "Customer"),
                                                obj.optString("phone", ""),
                                                obj.optString("partyType", "CUSTOMER"),
                                                obj.optDouble("openingBalance", 0.0),
                                                obj.optDouble("currentBalance", 0.0)
                                        );
                                        party.address = obj.optString("address", "");
                                        party.email = obj.optString("email", "");
                                        party.notes = obj.optString("notes", "");
                                        db.financeDao().insertParty(party);
                                    }
                                }
                                JSONArray transArray = root.optJSONArray("transactions");
                                if (transArray != null) {
                                    for (int i = 0; i < transArray.length(); i++) {
                                        JSONObject obj = transArray.getJSONObject(i);
                                        db.financeDao().insertLedgerTransaction(new LedgerTransactionEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("partyId", ""),
                                                obj.optString("dateStr", ""),
                                                obj.optString("type", "GAVE"),
                                                obj.optDouble("amount", 0.0),
                                                obj.optString("note", "")
                                        ));
                                    }
                                }
                                JSONArray cbArray = root.optJSONArray("cashbookEntries");
                                if (cbArray != null) {
                                    for (int i = 0; i < cbArray.length(); i++) {
                                        JSONObject obj = cbArray.getJSONObject(i);
                                        db.financeDao().insertCashbookEntry(new CashbookEntryEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("dateStr", ""),
                                                obj.optString("type", "CASH_IN"),
                                                obj.optDouble("amount", 0.0),
                                                obj.optString("paymentMode", "CASH"),
                                                obj.optString("category", "General"),
                                                obj.optString("note", "")
                                        ));
                                    }
                                }
                                JSONArray expArray = root.optJSONArray("expenses");
                                if (expArray != null) {
                                    for (int i = 0; i < expArray.length(); i++) {
                                        JSONObject obj = expArray.getJSONObject(i);
                                        db.financeDao().insertExpense(new ExpenseEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("dateStr", ""),
                                                obj.optString("category", "Other"),
                                                obj.optDouble("amount", 0.0),
                                                obj.optString("paymentMode", "CASH"),
                                                obj.optString("note", "")
                                        ));
                                    }
                                }
                            }
                        }

                        // 4. Inventory Store
                        File invStoreFile = new File(context.getFilesDir(), "inventory_store.json");
                        if (invStoreFile.exists()) {
                            String str = AtomicFileUtil.readString(invStoreFile);
                            if (str != null && !str.trim().isEmpty()) {
                                JSONObject root = new JSONObject(str);
                                JSONArray matArray = root.optJSONArray("materials");
                                if (matArray != null) {
                                    for (int i = 0; i < matArray.length(); i++) {
                                        JSONObject obj = matArray.getJSONObject(i);
                                        db.inventoryDao().insertRawMaterial(new RawMaterialEntity(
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
                                JSONArray logArray = root.optJSONArray("stockLogs");
                                if (logArray != null) {
                                    for (int i = 0; i < logArray.length(); i++) {
                                        JSONObject obj = logArray.getJSONObject(i);
                                        db.inventoryDao().insertStockLog(new StockLogEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("materialId", ""),
                                                obj.optString("materialName", ""),
                                                obj.optString("dateStr", ""),
                                                obj.optString("operationType", "STOCK_IN"),
                                                obj.optDouble("quantityChange", 0.0),
                                                obj.optDouble("currentQtyAfter", 0.0),
                                                obj.optString("remark", "")
                                        ));
                                    }
                                }
                                JSONArray purArray = root.optJSONArray("purchaseRecords");
                                if (purArray != null) {
                                    for (int i = 0; i < purArray.length(); i++) {
                                        JSONObject purObj = purArray.getJSONObject(i);
                                        String purId = purObj.optString("purchaseId", UUID.randomUUID().toString());
                                        db.inventoryDao().insertPurchaseRecord(new PurchaseRecordEntity(
                                                purId,
                                                purObj.optString("supplierName", ""),
                                                purObj.optString("billNo", ""),
                                                purObj.optString("dateStr", ""),
                                                purObj.optDouble("subtotal", 0.0),
                                                purObj.optDouble("freight", 0.0),
                                                purObj.optDouble("discount", 0.0),
                                                purObj.optDouble("grandTotal", 0.0),
                                                purObj.optDouble("paidAmount", 0.0),
                                                purObj.optDouble("dueAmount", 0.0),
                                                purObj.optString("paymentMode", "CASH")
                                        ));
                                        JSONArray itemArray = purObj.optJSONArray("items");
                                        if (itemArray != null) {
                                            List<PurchaseItemEntity> purItems = new ArrayList<>();
                                            for (int j = 0; j < itemArray.length(); j++) {
                                                JSONObject itemObj = itemArray.getJSONObject(j);
                                                purItems.add(new PurchaseItemEntity(
                                                        UUID.randomUUID().toString(),
                                                        purId,
                                                        itemObj.optString("materialId", ""),
                                                        itemObj.optString("name", ""),
                                                        itemObj.optDouble("quantity", 0.0),
                                                        itemObj.optString("unit", "pcs"),
                                                        itemObj.optDouble("buyRate", 0.0),
                                                        itemObj.optDouble("gstPercent", 0.0),
                                                        itemObj.optDouble("lineTotal", 0.0)
                                                ));
                                            }
                                            db.inventoryDao().insertPurchaseItems(purItems);
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Staff Store
                        File staffFile = new File(context.getFilesDir(), "staff_store.json");
                        if (staffFile.exists()) {
                            String str = AtomicFileUtil.readString(staffFile);
                            if (str != null && !str.trim().isEmpty()) {
                                JSONObject root = new JSONObject(str);
                                JSONArray staffArray = root.optJSONArray("staff");
                                if (staffArray != null) {
                                    for (int i = 0; i < staffArray.length(); i++) {
                                        JSONObject obj = staffArray.getJSONObject(i);
                                        StaffMemberEntity staff = new StaffMemberEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("name", "Staff"),
                                                obj.optString("phone", ""),
                                                obj.optString("role", "Waiter"),
                                                obj.optDouble("monthlySalary", 0.0)
                                        );
                                        staff.pinCode = obj.optString("pinCode", "1234");
                                        staff.isActive = obj.optBoolean("isActive", true);
                                        staff.canAccessDashboard = obj.optBoolean("canAccessDashboard", true);
                                        staff.canTakeOrder = obj.optBoolean("canTakeOrder", true);
                                        staff.canUseKds = obj.optBoolean("canUseKds", true);
                                        staff.canGenerateBill = obj.optBoolean("canGenerateBill", false);
                                        staff.canManageMenu = obj.optBoolean("canManageMenu", false);
                                        staff.canManageRooms = obj.optBoolean("canManageRooms", false);
                                        staff.canViewAnalytics = obj.optBoolean("canViewAnalytics", false);
                                        db.staffDao().insertStaffMember(staff);
                                    }
                                }
                                JSONArray attArray = root.optJSONArray("attendance");
                                if (attArray != null) {
                                    for (int i = 0; i < attArray.length(); i++) {
                                        JSONObject obj = attArray.getJSONObject(i);
                                        db.staffDao().insertAttendance(new StaffAttendanceEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("staffId", ""),
                                                obj.optString("dateStr", ""),
                                                obj.optString("status", "PRESENT")
                                        ));
                                    }
                                }
                                JSONArray transArray = root.optJSONArray("transactions");
                                if (transArray != null) {
                                    for (int i = 0; i < transArray.length(); i++) {
                                        JSONObject obj = transArray.getJSONObject(i);
                                        db.staffDao().insertStaffTransaction(new StaffTransactionEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("staffId", ""),
                                                obj.optString("dateStr", ""),
                                                obj.optString("type", "ADVANCE"),
                                                obj.optDouble("amount", 0.0),
                                                obj.optString("note", "")
                                        ));
                                    }
                                }
                                JSONArray riderArray = root.optJSONArray("riders");
                                if (riderArray != null) {
                                    for (int i = 0; i < riderArray.length(); i++) {
                                        JSONObject obj = riderArray.getJSONObject(i);
                                        db.staffDao().insertRider(new DeliveryRiderEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("name", "Rider"),
                                                obj.optString("phone", ""),
                                                obj.optDouble("payPerOrder", 30.0),
                                                obj.optDouble("cashInHand", 0.0),
                                                obj.optBoolean("isOnline", true)
                                        ));
                                    }
                                }
                            }
                        }

                        // 6. Rooms & Tables Store
                        File roomFile = new File(context.getFilesDir(), "room_store.json");
                        if (roomFile.exists()) {
                            String str = AtomicFileUtil.readString(roomFile);
                            if (str != null && !str.trim().isEmpty()) {
                                JSONObject root = new JSONObject(str);
                                JSONArray roomsArray = root.optJSONArray("rooms");
                                if (roomsArray != null) {
                                    for (int i = 0; i < roomsArray.length(); i++) {
                                        JSONObject obj = roomsArray.getJSONObject(i);
                                        RoomEntity room = new RoomEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("roomNumber", "Room 101"),
                                                obj.optString("floor", "Ground Floor"),
                                                obj.optString("roomType", "Deluxe AC"),
                                                obj.optDouble("pricePerNight", 1200.0)
                                        );
                                        room.gstPercentage = obj.optDouble("gstPercentage", 5.0);
                                        room.status = obj.optString("status", "AVAILABLE");
                                        room.guestName = obj.optString("guestName", "");
                                        room.guestPhone = obj.optString("guestPhone", "");
                                        room.checkInDateMs = obj.optLong("checkInDateMs", 0);
                                        room.stayDays = obj.optInt("stayDays", 1);
                                        room.advanceAmount = obj.optDouble("advanceAmount", 0.0);
                                        db.roomTableDao().insertRoom(room);
                                    }
                                }
                                JSONArray evArray = root.optJSONArray("events");
                                if (evArray != null) {
                                    for (int i = 0; i < evArray.length(); i++) {
                                        JSONObject obj = evArray.getJSONObject(i);
                                        db.roomTableDao().insertEvent(new EventEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("eventName", "Event"),
                                                obj.optString("customerName", "Guest"),
                                                obj.optString("customerPhone", ""),
                                                obj.optString("eventDate", "2026-10-15"),
                                                obj.optInt("guestCount", 100),
                                                obj.optDouble("totalAmount", 25000.0),
                                                obj.optDouble("advancePaid", 5000.0)
                                        ));
                                    }
                                }
                            }
                        }

                        File tableFile = new File(context.getFilesDir(), "table_store.json");
                        if (tableFile.exists()) {
                            String str = AtomicFileUtil.readString(tableFile);
                            if (str != null && !str.trim().isEmpty()) {
                                JSONObject root = new JSONObject(str);
                                JSONArray tablesArray = root.optJSONArray("tables");
                                if (tablesArray != null) {
                                    for (int i = 0; i < tablesArray.length(); i++) {
                                        JSONObject obj = tablesArray.getJSONObject(i);
                                        db.roomTableDao().insertTable(new TableEntity(
                                                obj.optString("id", UUID.randomUUID().toString()),
                                                obj.optString("tableName", "Table 1"),
                                                obj.optInt("capacity", 4),
                                                obj.optString("status", "AVAILABLE")
                                        ));
                                    }
                                }
                            }
                        }

                        // 7. Settings Store
                        File settingsFile = new File(context.getFilesDir(), "settings_store.json");
                        if (settingsFile.exists()) {
                            String str = AtomicFileUtil.readString(settingsFile);
                            if (str != null && !str.trim().isEmpty()) {
                                JSONObject root = new JSONObject(str);
                                AppSettingsEntity s = new AppSettingsEntity();
                                s.shopName = root.optString("shopName", "Smart Resto");
                                s.address = root.optString("address", "123 Main Street, Patna, Bihar");
                                s.phone = root.optString("phone", "9876543210");
                                s.upiId = root.optString("upiId", "smartresto@upi");
                                s.tagline = root.optString("tagline", "Taste of Happiness");
                                s.fssaiNo = root.optString("fssaiNo", "10020033004455");
                                s.gstNo = root.optString("gstNo", "10AAAAA0000A1Z5");
                                s.footerMessage = root.optString("footerMessage", "Thank you! Visit again!");
                                s.email = root.optString("email", "info@smartresto.com");
                                s.isStoreOpen = root.optBoolean("isStoreOpen", true);
                                s.minOrderValue = root.optDouble("minOrderValue", 100.0);
                                s.deliveryFee = root.optDouble("deliveryFee", 30.0);
                                s.freeDeliveryAbove = root.optDouble("freeDeliveryAbove", 500.0);
                                s.printerName = root.optString("printerName", "Thermal Printer (Default)");
                                s.printerMac = root.optString("printerMac", "00:11:22:33:44:55");
                                s.showGstinOnBill = root.optBoolean("showGstinOnBill", true);
                                s.showFssaiOnBill = root.optBoolean("showFssaiOnBill", true);
                                s.showQrOnBill = root.optBoolean("showQrOnBill", true);
                                s.showFooterOnBill = root.optBoolean("showFooterOnBill", true);
                                s.activePlanName = root.optString("activePlanName", "Resto Pro Plan");
                                db.settingsDao().insertSettings(s);
                            }
                        }
                    } catch (Exception innerEx) {
                        throw new RuntimeException("Migration error", innerEx);
                    }
                }
            });

            prefs.edit().putBoolean(KEY_MIGRATION_DONE, true).apply();
            Log.i(TAG, "Transactional JSON to Room database migration completed successfully!");

        } catch (Exception e) {
            Log.e(TAG, "Error executing transactional JSON to Room migration. All changes rolled back.", e);
            throw new RuntimeException("JsonToRoomMigrator failed", e);
        }
    }
}