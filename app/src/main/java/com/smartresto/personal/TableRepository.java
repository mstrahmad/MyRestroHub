package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.TableEntity;

import java.util.ArrayList;
import java.util.List;

public class TableRepository {

    private static final String TAG = "TableRepository";

    public interface OnTableChangeListener {
        void onTablesChanged();
    }

    public static class TableItem {
        public String id;
        public String tableName;
        public int capacity;
        public String status; // AVAILABLE, RUNNING, OCCUPIED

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
        JsonToRoomMigrator.migrateIfNecessary(context);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        tables.clear();
        List<TableEntity> tableEntities = db.roomTableDao().getAllTables();
        for (TableEntity te : tableEntities) {
            tables.add(new TableItem(te.id, te.tableName, te.capacity, te.status));
        }

        if (tables.isEmpty()) {
            loadDefaults(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        tables.clear();
        tables.add(new TableItem("t1", "Table 1", 4, "RUNNING"));
        tables.add(new TableItem("t2", "Table 2", 2, "AVAILABLE"));
        tables.add(new TableItem("t3", "Table 3", 6, "RUNNING"));
        tables.add(new TableItem("t4", "Table 4", 4, "AVAILABLE"));
        tables.add(new TableItem("t5", "Table 5", 8, "AVAILABLE"));
        tables.add(new TableItem("t6", "Table 6", 4, "AVAILABLE"));

        for (TableItem t : tables) {
            db.roomTableDao().insertTable(new TableEntity(t.id, t.tableName, t.capacity, t.status));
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
        String id = "table_" + System.currentTimeMillis();
        TableItem newTable = new TableItem(id, name.trim(), capacity, "AVAILABLE");
        tables.add(newTable);

        SmartRestoDatabase.getInstance(context).roomTableDao().insertTable(new TableEntity(newTable.id, newTable.tableName, newTable.capacity, newTable.status));
        notifyListeners();
    }

    public synchronized void updateTableStatus(Context context, String tableName, String newStatus) {
        ensureLoaded(context);
        for (TableItem item : tables) {
            if (item.tableName.equalsIgnoreCase(tableName)) {
                item.status = newStatus;
                SmartRestoDatabase.getInstance(context).roomTableDao().insertTable(new TableEntity(item.id, item.tableName, item.capacity, item.status));
                notifyListeners();
                break;
            }
        }
    }

    public synchronized boolean deleteTable(Context context, String tableId) {
        ensureLoaded(context);
        for (TableItem item : tables) {
            if (item.id.equals(tableId) && "RUNNING".equalsIgnoreCase(item.status)) {
                return false; // Cannot delete table with active order
            }
        }
        boolean removed = tables.removeIf(t -> t.id.equals(tableId));
        if (removed) {
            SmartRestoDatabase.getInstance(context).roomTableDao().deleteTableById(tableId);
            notifyListeners();
        }
        return removed;
    }
}