package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.InvoiceEntity;
import com.smartresto.personal.database.entity.InvoiceItemEntity;
import com.smartresto.personal.database.entity.OrderEntity;
import com.smartresto.personal.database.entity.OrderItemEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class OrderRepository {

    private static final String TAG = "OrderRepository";

    public interface OnOrderChangeListener {
        void onOrdersChanged();
    }

    public static class OrderItem {
        public String itemId;
        public String name;
        public int quantity;
        public double price;
        public String note;

        public OrderItem(String itemId, String name, int quantity, double price, String note) {
            this.itemId = itemId;
            this.name = name;
            this.quantity = quantity;
            this.price = price;
            this.note = note != null ? note : "";
        }
    }

    public static class PosOrder {
        public String orderId;
        public String kotNo;
        public String tableKey;
        public String orderType; // DINE_IN, PARCEL, DELIVERY
        public String serverName;
        public List<OrderItem> items;
        public String status; // NEW, COOKING, READY, COMPLETED
        public long createdAtMs;
        public long updatedAtMs;
        public long completedAtMs;
        public double totalAmount;

        public PosOrder(String orderId, String kotNo, String tableKey, String orderType, List<OrderItem> items) {
            this.orderId = orderId;
            this.kotNo = kotNo;
            this.tableKey = tableKey;
            this.orderType = orderType;
            this.serverName = "Server: Staff";
            this.items = items != null ? items : new ArrayList<>();
            this.status = "NEW";
            this.createdAtMs = System.currentTimeMillis();
            this.updatedAtMs = this.createdAtMs;
            this.completedAtMs = 0;
            this.totalAmount = calculateTotal(this.items);
        }

        private static double calculateTotal(List<OrderItem> items) {
            double total = 0.0;
            if (items != null) {
                for (OrderItem item : items) {
                    total += (item.price * item.quantity);
                }
            }
            return total;
        }
    }

    public static class BillInvoice {
        public String invoiceNo;
        public String tableKey;
        public String orderType;
        public String customerName;
        public String customerPhone;
        public String serverName;
        public List<OrderItem> items;
        public double subtotal;
        public double discount;
        public double taxGst;
        public double grandTotal;
        public String paymentMode; // CASH, UPI, UDHAR, SPLIT
        public String paymentStatus; // PAID, DUE
        public long timestampMs;
        public String dateStr;

        public BillInvoice(String invoiceNo, String tableKey, String orderType, String customerName, String customerPhone, List<OrderItem> items, double subtotal, double discount, double taxGst, double grandTotal, String paymentMode, String paymentStatus) {
            this.invoiceNo = invoiceNo;
            this.tableKey = tableKey;
            this.orderType = orderType;
            this.customerName = customerName != null && !customerName.isEmpty() ? customerName : "Walk-in";
            this.customerPhone = customerPhone != null ? customerPhone : "";
            this.serverName = "Staff";
            this.items = items != null ? items : new ArrayList<>();
            this.subtotal = subtotal;
            this.discount = discount;
            this.taxGst = taxGst;
            this.grandTotal = grandTotal;
            this.paymentMode = paymentMode != null ? paymentMode : "CASH";
            this.paymentStatus = paymentStatus != null ? paymentStatus : "PAID";
            this.timestampMs = System.currentTimeMillis();
            this.dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        }
    }

    private static OrderRepository instance;
    private final List<OnOrderChangeListener> listeners = new ArrayList<>();
    private final List<PosOrder> orders = new ArrayList<>();
    private final List<BillInvoice> invoices = new ArrayList<>();
    private boolean isLoaded = false;
    private int kotCounter = 101;

    private OrderRepository() {}

    public static synchronized OrderRepository getInstance() {
        if (instance == null) {
            instance = new OrderRepository();
        }
        return instance;
    }

    public synchronized void registerListener(OnOrderChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnOrderChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnOrderChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onOrdersChanged();
            } catch (Exception e) {
                Log.e(TAG, "Listener notification failed", e);
            }
        }
    }

    private synchronized void ensureLoaded(Context context) {
        if (isLoaded) return;
        JsonToRoomMigrator.migrateIfNecessary(context);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        orders.clear();
        List<OrderEntity> orderEntities = db.orderDao().getAllOrders();
        for (OrderEntity oe : orderEntities) {
            List<OrderItemEntity> itemEntities = db.orderDao().getItemsForOrder(oe.orderId);
            List<OrderItem> itemsList = new ArrayList<>();
            for (OrderItemEntity ie : itemEntities) {
                itemsList.add(new OrderItem(ie.itemId, ie.name, ie.quantity, ie.price, ie.note));
            }
            PosOrder po = new PosOrder(oe.orderId, oe.kotNo, oe.tableKey, oe.orderType, itemsList);
            po.serverName = oe.serverName;
            po.status = oe.status;
            po.createdAtMs = oe.createdAtMs;
            po.updatedAtMs = oe.updatedAtMs;
            po.completedAtMs = oe.completedAtMs;
            po.totalAmount = oe.totalAmount;
            orders.add(po);
        }

        invoices.clear();
        List<InvoiceEntity> invEntities = db.invoiceDao().getAllInvoices();
        for (InvoiceEntity ie : invEntities) {
            List<InvoiceItemEntity> itemEntities = db.invoiceDao().getItemsForInvoice(ie.invoiceNo);
            List<OrderItem> itemsList = new ArrayList<>();
            for (InvoiceItemEntity itemE : itemEntities) {
                itemsList.add(new OrderItem(itemE.itemId, itemE.name, itemE.quantity, itemE.price, ""));
            }
            BillInvoice inv = new BillInvoice(ie.invoiceNo, ie.tableKey, ie.orderType, ie.customerName, ie.customerPhone, itemsList, ie.subtotal, ie.discount, ie.taxGst, ie.grandTotal, ie.paymentMode, ie.paymentStatus);
            inv.timestampMs = ie.timestampMs;
            inv.dateStr = ie.dateStr;
            invoices.add(inv);
        }

        if (orders.isEmpty() && invoices.isEmpty()) {
            loadDefaults(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        orders.clear();
        kotCounter = 105;

        List<OrderItem> items1 = new ArrayList<>();
        items1.add(new OrderItem("item_1", "Paneer Butter Masala", 2, 280.0, "Extra Butter"));
        items1.add(new OrderItem("item_10", "Butter Naan", 3, 40.0, ""));
        PosOrder order1 = new PosOrder("order_101", "KOT-101", "Table 1", "DINE_IN", items1);
        order1.status = "NEW";
        order1.createdAtMs = System.currentTimeMillis() - 180000;
        orders.add(order1);

        saveOrderToDb(db, order1);

        invoices.clear();
        List<OrderItem> invItems1 = new ArrayList<>();
        invItems1.add(new OrderItem("item_1", "Paneer Butter Masala", 1, 280.0, ""));
        invItems1.add(new OrderItem("item_10", "Butter Naan", 2, 40.0, ""));
        BillInvoice inv1 = new BillInvoice("INV-8812", "Table 2", "DINE_IN", "Walk-in Customer", "", invItems1, 360.0, 0.0, 18.0, 378.0, "CASH", "PAID");
        invoices.add(inv1);

        saveInvoiceToDb(db, inv1);
    }

    private void saveOrderToDb(SmartRestoDatabase db, PosOrder order) {
        OrderEntity oe = new OrderEntity(order.orderId, order.kotNo, order.tableKey, order.orderType);
        oe.serverName = order.serverName;
        oe.status = order.status;
        oe.createdAtMs = order.createdAtMs;
        oe.updatedAtMs = order.updatedAtMs;
        oe.completedAtMs = order.completedAtMs;
        oe.totalAmount = order.totalAmount;
        db.orderDao().insertOrder(oe);

        List<OrderItemEntity> orderItems = new ArrayList<>();
        for (OrderItem oi : order.items) {
            orderItems.add(new OrderItemEntity(UUID.randomUUID().toString(), order.orderId, oi.itemId, oi.name, oi.quantity, oi.price, oi.note));
        }
        db.orderDao().insertOrderItems(orderItems);
    }

    private void saveInvoiceToDb(SmartRestoDatabase db, BillInvoice inv) {
        InvoiceEntity ie = new InvoiceEntity(inv.invoiceNo, inv.tableKey, inv.orderType, inv.customerName, inv.customerPhone, inv.subtotal, inv.discount, inv.taxGst, inv.grandTotal, inv.paymentMode, inv.paymentStatus, inv.timestampMs, inv.dateStr);
        db.invoiceDao().insertInvoice(ie);

        List<InvoiceItemEntity> invItems = new ArrayList<>();
        for (OrderItem oi : inv.items) {
            invItems.add(new InvoiceItemEntity(UUID.randomUUID().toString(), inv.invoiceNo, oi.itemId, oi.name, oi.quantity, oi.price));
        }
        db.invoiceDao().insertInvoiceItems(invItems);
    }

    public synchronized List<PosOrder> getAllOrders(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(orders);
    }

    public synchronized List<PosOrder> getActiveKitchenOrders(Context context) {
        ensureLoaded(context);
        List<PosOrder> activeList = new ArrayList<>();
        for (PosOrder order : orders) {
            if (!"COMPLETED".equalsIgnoreCase(order.status)) {
                activeList.add(order);
            }
        }
        return activeList;
    }

    public synchronized List<PosOrder> getCompletedOrders(Context context) {
        ensureLoaded(context);
        List<PosOrder> completedList = new ArrayList<>();
        for (PosOrder order : orders) {
            if ("COMPLETED".equalsIgnoreCase(order.status)) {
                completedList.add(order);
            }
        }
        return completedList;
    }

    public synchronized PosOrder getOrderForTable(Context context, String tableKey) {
        ensureLoaded(context);
        for (PosOrder order : orders) {
            if (!"COMPLETED".equalsIgnoreCase(order.status) && order.tableKey.equalsIgnoreCase(tableKey)) {
                return order;
            }
        }
        return null;
    }

    public synchronized PosOrder createOrUpdateKotOrder(Context context, String tableKey, String orderType, List<MockRepository.CartItem> cartItems) {
        ensureLoaded(context);
        if (cartItems == null || cartItems.isEmpty()) return null;

        List<OrderItem> orderItems = new ArrayList<>();
        for (MockRepository.CartItem ci : cartItems) {
            orderItems.add(new OrderItem(
                    ci.item.id,
                    ci.item.name,
                    ci.quantity,
                    ci.item.price,
                    ci.note
            ));
        }

        PosOrder existingOrder = getOrderForTable(context, tableKey);
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        if (existingOrder != null) {
            existingOrder.items = orderItems;
            existingOrder.updatedAtMs = System.currentTimeMillis();
            existingOrder.totalAmount = PosOrder.calculateTotal(orderItems);
            if ("READY".equalsIgnoreCase(existingOrder.status)) {
                existingOrder.status = "NEW";
            }
            saveOrderToDb(db, existingOrder);
            notifyListeners();
            return existingOrder;
        }

        String orderId = "order_" + System.currentTimeMillis();
        String kotNo = "KOT-" + kotCounter++;
        PosOrder newOrder = new PosOrder(orderId, kotNo, tableKey, orderType, orderItems);
        orders.add(0, newOrder);

        saveOrderToDb(db, newOrder);
        notifyListeners();
        return newOrder;
    }

    public synchronized void updateOrderStatus(Context context, String orderId, String newStatus) {
        ensureLoaded(context);
        for (PosOrder order : orders) {
            if (order.orderId.equals(orderId)) {
                order.status = newStatus;
                order.updatedAtMs = System.currentTimeMillis();
                long completedAt = "COMPLETED".equalsIgnoreCase(newStatus) ? System.currentTimeMillis() : 0;
                order.completedAtMs = completedAt;

                SmartRestoDatabase.getInstance(context).orderDao().updateOrderStatus(orderId, newStatus, order.updatedAtMs, completedAt);
                notifyListeners();
                break;
            }
        }
    }

    public synchronized List<BillInvoice> getAllInvoices(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(invoices);
    }

    public synchronized void addInvoice(Context context, BillInvoice invoice) {
        ensureLoaded(context);
        invoices.add(0, invoice);
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        saveInvoiceToDb(db, invoice);

        try {
            org.json.JSONObject jsonPayload = new org.json.JSONObject();
            jsonPayload.put("invoiceNo", invoice.invoiceNo);
            jsonPayload.put("tableKey", invoice.tableKey);
            jsonPayload.put("orderType", invoice.orderType);
            jsonPayload.put("customerName", invoice.customerName);
            jsonPayload.put("customerPhone", invoice.customerPhone);
            jsonPayload.put("subtotal", invoice.subtotal);
            jsonPayload.put("taxGst", invoice.taxGst);
            jsonPayload.put("grandTotal", invoice.grandTotal);
            jsonPayload.put("paymentMode", invoice.paymentMode);
            jsonPayload.put("paymentStatus", invoice.paymentStatus);
            jsonPayload.put("timestampMs", invoice.timestampMs);

            String syncId = UUID.randomUUID().toString();
            db.syncDao().insertSyncEntry(new com.smartresto.personal.database.entity.SyncQueueEntity(
                    syncId, "INVOICE", invoice.invoiceNo, "CREATE", jsonPayload.toString()
            ));
        } catch (Exception e) {
            Log.e(TAG, "Failed to enqueue invoice sync entry", e);
        }

        notifyListeners();
    }
}