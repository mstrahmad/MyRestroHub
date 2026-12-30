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

public class TableRepository {

    private static final String TAG = "TableRepository";
    private static final String FILE_NAME = "table_store.json";

    public interface OnTableChangeListener {
        void onTablesChanged();
    }

    public static class TableItem {
        public String id;
        public String tableName;
        public int capacity;
        public String status; // AVAILABLE, RUNNING, BILL_PENDING, RESERVED, CLEANING

        public TableItem(String id, String tableName, int capacity, String status) {
            this.id = id;
            this.tableName = tableName;
            this.capacity = capacity;
            this.status = status != null ? status : "AVAILABLE";
        }
    }

    private static TableRepository instance;
    private final List<OnTableChangeListener> listeners = new ArrayList<>();
    private final List<TableItem> tables = new ArrayList<>();
    private boolean isLoaded = false;

    private TableRepository() {}

    public static synchronized TableRepository getInstance() {
        if (instance == null) {
            instance = new TableRepository();
        }
        return instance;
    }

    public synchronized void registerListener(OnTableChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnTableChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnTableChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onTablesChanged();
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

                tables.clear();
                JSONArray array = root.optJSONArray("tables");
                if (array != null) {
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);
                        tables.add(new TableItem(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("tableName", "Table 1"),
                                obj.optInt("capacity", 4),
                                obj.optString("status", "AVAILABLE")
                        ));
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading table_store.json, resetting to defaults", e);
            loadDefaults(context);
            saveToFile(context);
        }

        if (tables.isEmpty()) {
            loadDefaults(context);
            saveToFile(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        tables.clear();
        for (int i = 1; i <= 9; i++) {
            tables.add(new TableItem("table_" + i, "Table " + i, i % 2 == 0 ? 6 : 4, "AVAILABLE"));
        }
    }

    private synchronized void saveToFile(Context context) {
        try {
            JSONObject root = new JSONObject();
            JSONArray array = new JSONArray();

            for (TableItem item : tables) {
                JSONObject obj = new JSONObject();
                obj.put("id", item.id);
                obj.put("tableName", item.tableName);
                obj.put("capacity", item.capacity);
                obj.put("status", item.status);
                array.put(obj);
            }
            root.put("tables", array);

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving table_store.json", e);
        }
    }

    public synchronized List<TableItem> getTables(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(tables);
    }

    public synchronized void addTable(Context context, String name, int capacity) {
        ensureLoaded(context);
        if (name == null || name.trim().isEmpty()) return;
        for (TableItem item : tables) {
            if (item.tableName.equalsIgnoreCase(name.trim())) {
                return;
            }
        }
        tables.add(new TableItem("table_" + System.currentTimeMillis(), name.trim(), capacity, "AVAILABLE"));
        saveToFile(context);
        notifyListeners();
    }

    public synchronized boolean deleteTable(Context context, String tableName) {
        ensureLoaded(context);
        // Check if table has active order in OrderRepository
        OrderRepository.PosOrder activeOrder = OrderRepository.getInstance().getOrderForTable(context, tableName);
        if (activeOrder != null) {
            return false; // Prevent deleting table with active order!
        }

        boolean removed = tables.removeIf(item -> item.tableName.equalsIgnoreCase(tableName));
        if (removed) {
            saveToFile(context);
            notifyListeners();
        }
        return removed;
    }

    public synchronized void updateTableStatus(Context context, String tableName, String newStatus) {
        ensureLoaded(context);
        for (TableItem item : tables) {
            if (item.tableName.equalsIgnoreCase(tableName)) {
                item.status = newStatus;
                saveToFile(context);
                notifyListeners();
                break;
            }
        }
    }
}