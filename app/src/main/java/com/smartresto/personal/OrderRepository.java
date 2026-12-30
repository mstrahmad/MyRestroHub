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

public class OrderRepository {

    private static final String TAG = "OrderRepository";
    private static final String FILE_NAME = "order_store.json";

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

                kotCounter = root.optInt("kotCounter", 101);
                orders.clear();

                JSONArray orderArray = root.optJSONArray("orders");
                if (orderArray != null) {
                    for (int i = 0; i < orderArray.length(); i++) {
                        JSONObject orderObj = orderArray.getJSONObject(i);

                        List<OrderItem> itemList = new ArrayList<>();
                        JSONArray itemArray = orderObj.optJSONArray("items");
                        if (itemArray != null) {
                            for (int j = 0; j < itemArray.length(); j++) {
                                JSONObject itemObj = itemArray.getJSONObject(j);
                                itemList.add(new OrderItem(
                                        itemObj.optString("itemId", ""),
                                        itemObj.optString("name", ""),
                                        itemObj.optInt("quantity", 1),
                                        itemObj.optDouble("price", 0.0),
                                        itemObj.optString("note", "")
                                ));
                            }
                        }

                        PosOrder order = new PosOrder(
                                orderObj.optString("orderId", UUID.randomUUID().toString()),
                                orderObj.optString("kotNo", "KOT-101"),
                                orderObj.optString("tableKey", "Table 1"),
                                orderObj.optString("orderType", "DINE_IN"),
                                itemList
                        );
                        order.serverName = orderObj.optString("serverName", "Server: Staff");
                        order.status = orderObj.optString("status", "NEW");
                        order.createdAtMs = orderObj.optLong("createdAtMs", System.currentTimeMillis());
                        order.updatedAtMs = orderObj.optLong("updatedAtMs", System.currentTimeMillis());
                        order.completedAtMs = orderObj.optLong("completedAtMs", 0);
                        order.totalAmount = orderObj.optDouble("totalAmount", 0.0);

                        orders.add(order);
                    }
                }

                invoices.clear();
                JSONArray invArray = root.optJSONArray("invoices");
                if (invArray != null) {
                    for (int i = 0; i < invArray.length(); i++) {
                        JSONObject invObj = invArray.getJSONObject(i);
                        List<OrderItem> itemList = new ArrayList<>();
                        JSONArray itemArray = invObj.optJSONArray("items");
                        if (itemArray != null) {
                            for (int j = 0; j < itemArray.length(); j++) {
                                JSONObject itemObj = itemArray.getJSONObject(j);
                                itemList.add(new OrderItem(
                                        itemObj.optString("itemId", ""),
                                        itemObj.optString("name", ""),
                                        itemObj.optInt("quantity", 1),
                                        itemObj.optDouble("price", 0.0),
                                        itemObj.optString("note", "")
                                ));
                            }
                        }
                        BillInvoice inv = new BillInvoice(
                                invObj.optString("invoiceNo", "INV-1001"),
                                invObj.optString("tableKey", "Table 1"),
                                invObj.optString("orderType", "DINE_IN"),
                                invObj.optString("customerName", "Walk-in"),
                                invObj.optString("customerPhone", ""),
                                itemList,
                                invObj.optDouble("subtotal", 0.0),
                                invObj.optDouble("discount", 0.0),
                                invObj.optDouble("taxGst", 0.0),
                                invObj.optDouble("grandTotal", 0.0),
                                invObj.optString("paymentMode", "CASH"),
                                invObj.optString("paymentStatus", "PAID")
                        );
                        inv.timestampMs = invObj.optLong("timestampMs", System.currentTimeMillis());
                        inv.dateStr = invObj.optString("dateStr", new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
                        invoices.add(inv);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading order_store.json, loading defaults", e);
            loadDefaults(context);
            saveToFile(context);
        }

        if (invoices.isEmpty()) {
            loadDefaults(context);
            saveToFile(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        orders.clear();
        kotCounter = 105;

        // Table 1 - NEW
        List<OrderItem> items1 = new ArrayList<>();
        items1.add(new OrderItem("item_1", "Paneer Butter Masala", 2, 280.0, "Extra Butter"));
        items1.add(new OrderItem("item_10", "Butter Naan", 3, 40.0, ""));
        PosOrder order1 = new PosOrder("order_101", "KOT-101", "Table 1", "DINE_IN", items1);
        order1.status = "NEW";
        order1.createdAtMs = System.currentTimeMillis() - 180000;
        orders.add(order1);

        // Sample completed bill invoices
        invoices.clear();

        List<OrderItem> invItems1 = new ArrayList<>();
        invItems1.add(new OrderItem("item_1", "Paneer Butter Masala", 1, 280.0, ""));
        invItems1.add(new OrderItem("item_10", "Butter Naan", 2, 40.0, ""));
        BillInvoice inv1 = new BillInvoice("INV-8812", "Table 2", "DINE_IN", "Walk-in Customer", "", invItems1, 360.0, 0.0, 18.0, 378.0, "CASH", "PAID");
        invoices.add(inv1);

        List<OrderItem> invItems2 = new ArrayList<>();
        invItems2.add(new OrderItem("item_4", "Chicken Dum Biryani", 2, 320.0, ""));
        invItems2.add(new OrderItem("item_13", "Lassi", 2, 80.0, ""));
        BillInvoice inv2 = new BillInvoice("INV-8813", "Table 4", "DINE_IN", "Rahul Sharma", "9876543210", invItems2, 800.0, 0.0, 40.0, 840.0, "UPI", "PAID");
        invoices.add(inv2);

        List<OrderItem> invItems3 = new ArrayList<>();
        invItems3.add(new OrderItem("item_18", "Veg Cheese Pizza", 2, 250.0, ""));
        BillInvoice inv3 = new BillInvoice("INV-8814", "Parcel #102", "PARCEL", "Amit Kumar", "9876500000", invItems3, 500.0, 0.0, 25.0, 525.0, "UDHAR", "DUE");
        invoices.add(inv3);
    }

    private synchronized void saveToFile(Context context) {
        try {
            JSONObject root = new JSONObject();
            root.put("kotCounter", kotCounter);

            JSONArray orderArray = new JSONArray();
            for (PosOrder order : orders) {
                JSONObject orderObj = new JSONObject();
                orderObj.put("orderId", order.orderId);
                orderObj.put("kotNo", order.kotNo);
                orderObj.put("tableKey", order.tableKey);
                orderObj.put("orderType", order.orderType);
                orderObj.put("serverName", order.serverName);
                orderObj.put("status", order.status);
                orderObj.put("createdAtMs", order.createdAtMs);
                orderObj.put("updatedAtMs", order.updatedAtMs);
                orderObj.put("completedAtMs", order.completedAtMs);
                orderObj.put("totalAmount", order.totalAmount);

                JSONArray itemArray = new JSONArray();
                for (OrderItem item : order.items) {
                    JSONObject itemObj = new JSONObject();
                    itemObj.put("itemId", item.itemId);
                    itemObj.put("name", item.name);
                    itemObj.put("quantity", item.quantity);
                    itemObj.put("price", item.price);
                    itemObj.put("note", item.note);
                    itemArray.put(itemObj);
                }
                orderObj.put("items", itemArray);
                orderArray.put(orderObj);
            }
            root.put("orders", orderArray);

            JSONArray invArray = new JSONArray();
            for (BillInvoice inv : invoices) {
                JSONObject invObj = new JSONObject();
                invObj.put("invoiceNo", inv.invoiceNo);
                invObj.put("tableKey", inv.tableKey);
                invObj.put("orderType", inv.orderType);
                invObj.put("customerName", inv.customerName);
                invObj.put("customerPhone", inv.customerPhone);
                invObj.put("subtotal", inv.subtotal);
                invObj.put("discount", inv.discount);
                invObj.put("taxGst", inv.taxGst);
                invObj.put("grandTotal", inv.grandTotal);
                invObj.put("paymentMode", inv.paymentMode);
                invObj.put("paymentStatus", inv.paymentStatus);
                invObj.put("timestampMs", inv.timestampMs);
                invObj.put("dateStr", inv.dateStr);

                JSONArray itemArray = new JSONArray();
                for (OrderItem item : inv.items) {
                    JSONObject itemObj = new JSONObject();
                    itemObj.put("itemId", item.itemId);
                    itemObj.put("name", item.name);
                    itemObj.put("quantity", item.quantity);
                    itemObj.put("price", item.price);
                    itemObj.put("note", item.note);
                    itemArray.put(itemObj);
                }
                invObj.put("items", itemArray);
                invArray.put(invObj);
            }
            root.put("invoices", invArray);

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving order_store.json", e);
        }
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

        // Check if active order already exists for this table
        PosOrder existingOrder = getOrderForTable(context, tableKey);
        if (existingOrder != null) {
            existingOrder.items = orderItems;
            existingOrder.updatedAtMs = System.currentTimeMillis();
            existingOrder.totalAmount = PosOrder.calculateTotal(orderItems);
            if ("READY".equalsIgnoreCase(existingOrder.status)) {
                existingOrder.status = "NEW";
            }
            saveToFile(context);
            notifyListeners();
            return existingOrder;
        }

        String orderId = "order_" + System.currentTimeMillis();
        String kotNo = "KOT-" + kotCounter++;
        PosOrder newOrder = new PosOrder(orderId, kotNo, tableKey, orderType, orderItems);
        orders.add(0, newOrder);

        saveToFile(context);
        notifyListeners();
        return newOrder;
    }

    public synchronized void updateOrderStatus(Context context, String orderId, String newStatus) {
        ensureLoaded(context);
        for (PosOrder order : orders) {
            if (order.orderId.equals(orderId)) {
                order.status = newStatus;
                order.updatedAtMs = System.currentTimeMillis();
                if ("COMPLETED".equalsIgnoreCase(newStatus)) {
                    order.completedAtMs = System.currentTimeMillis();
                }
                saveToFile(context);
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
        saveToFile(context);
        notifyListeners();
    }
}