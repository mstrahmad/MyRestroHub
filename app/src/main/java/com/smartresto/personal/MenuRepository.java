package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.MenuCategoryEntity;
import com.smartresto.personal.database.entity.MenuItemEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MenuRepository {

    private static final String TAG = "MenuRepository";

    public interface OnMenuChangeListener {
        void onMenuChanged();
    }

    private static MenuRepository instance;
    private final List<OnMenuChangeListener> listeners = new ArrayList<>();
    private final List<MockRepository.RestoCategory> categories = new ArrayList<>();
    private final List<MockRepository.RestoItem> items = new ArrayList<>();
    private boolean isLoaded = false;

    private MenuRepository() {}

    public static synchronized MenuRepository getInstance() {
        if (instance == null) {
            instance = new MenuRepository();
        }
        return instance;
    }

    public synchronized void registerListener(OnMenuChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnMenuChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnMenuChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onMenuChanged();
            } catch (Exception e) {
                Log.e(TAG, "Listener notification failed", e);
            }
        }
    }

    private synchronized void ensureLoaded(Context context) {
        if (isLoaded) return;
        JsonToRoomMigrator.migrateIfNecessary(context);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        categories.clear();
        List<MenuCategoryEntity> catEntities = db.menuDao().getAllCategories();
        for (MenuCategoryEntity entity : catEntities) {
            categories.add(new MockRepository.RestoCategory(entity.id, entity.name));
        }

        items.clear();
        List<MenuItemEntity> itemEntities = db.menuDao().getAllItems();
        for (MenuItemEntity entity : itemEntities) {
            MockRepository.RestoItem item = new MockRepository.RestoItem(
                    entity.id,
                    entity.name,
                    entity.category,
                    entity.price,
                    entity.imageUrl
            );
            item.costPrice = entity.costPrice;
            item.stockQty = entity.stockQty;
            item.lowStockLimit = entity.lowStockLimit;
            item.description = entity.description;
            item.isVeg = entity.isVeg;
            item.inStock = entity.inStock;
            item.showOnline = entity.showOnline;
            item.specialTag = entity.specialTag != null ? entity.specialTag : "None";
            items.add(item);
        }

        if (categories.isEmpty() || items.isEmpty()) {
            loadDefaults(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        categories.clear();
        List<MockRepository.RestoCategory> defCats = MockRepository.getRestoCategories();
        for (int i = 0; i < defCats.size(); i++) {
            MockRepository.RestoCategory cat = defCats.get(i);
            categories.add(cat);
            db.menuDao().insertCategory(new MenuCategoryEntity(cat.id, cat.name, i));
        }

        items.clear();
        List<MockRepository.RestoItem> defItems = MockRepository.getRestoItems();
        for (MockRepository.RestoItem item : defItems) {
            items.add(item);
            MenuItemEntity entity = new MenuItemEntity(item.id, item.name, item.category, item.price);
            entity.costPrice = item.costPrice;
            entity.stockQty = item.stockQty;
            entity.lowStockLimit = item.lowStockLimit;
            entity.description = item.description;
            entity.imageUrl = item.imageUrl;
            entity.isVeg = item.isVeg;
            entity.inStock = item.inStock;
            entity.showOnline = item.showOnline;
            entity.specialTag = item.specialTag;
            db.menuDao().insertItem(entity);
        }
    }

    public synchronized List<MockRepository.RestoCategory> getCategories(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(categories);
    }

    public synchronized void addCategory(Context context, String name) {
        ensureLoaded(context);
        if (name == null || name.trim().isEmpty()) return;
        for (MockRepository.RestoCategory cat : categories) {
            if (cat.name.equalsIgnoreCase(name.trim())) {
                return;
            }
        }
        String id = UUID.randomUUID().toString();
        MockRepository.RestoCategory newCat = new MockRepository.RestoCategory(id, name.trim());
        categories.add(newCat);

        SmartRestoDatabase.getInstance(context).menuDao().insertCategory(new MenuCategoryEntity(id, name.trim(), categories.size() - 1));
        notifyListeners();
    }

    public synchronized boolean deleteCategory(Context context, String name) {
        ensureLoaded(context);
        if ("ALL".equalsIgnoreCase(name)) return false;

        for (MockRepository.RestoItem item : items) {
            if (item.category.equalsIgnoreCase(name)) {
                return false;
            }
        }

        boolean removed = categories.removeIf(cat -> cat.name.equalsIgnoreCase(name));
        if (removed) {
            SmartRestoDatabase.getInstance(context).menuDao().deleteCategoryByName(name);
            notifyListeners();
        }
        return removed;
    }

    public synchronized List<MockRepository.RestoItem> getAllItems(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(items);
    }

    public synchronized List<MockRepository.RestoItem> getAvailableItemsForPos(Context context) {
        ensureLoaded(context);
        List<MockRepository.RestoItem> list = new ArrayList<>();
        for (MockRepository.RestoItem item : items) {
            if (item.inStock) {
                list.add(item);
            }
        }
        return list;
    }

    public synchronized void addItem(Context context, MockRepository.RestoItem item) {
        ensureLoaded(context);
        if (item.id == null || item.id.isEmpty()) {
            item.id = UUID.randomUUID().toString();
        }
        items.add(0, item);

        MenuItemEntity entity = new MenuItemEntity(item.id, item.name, item.category, item.price);
        entity.costPrice = item.costPrice;
        entity.stockQty = item.stockQty;
        entity.lowStockLimit = item.lowStockLimit;
        entity.description = item.description;
        entity.imageUrl = item.imageUrl;
        entity.isVeg = item.isVeg;
        entity.inStock = item.inStock;
        entity.showOnline = item.showOnline;
        entity.specialTag = item.specialTag;

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        db.menuDao().insertItem(entity);

        try {
            org.json.JSONObject payload = new org.json.JSONObject();
            payload.put("id", item.id);
            payload.put("name", item.name);
            payload.put("category", item.category);
            payload.put("price", item.price);
            payload.put("inStock", item.inStock);

            db.syncDao().insertSyncEntry(new com.smartresto.personal.database.entity.SyncQueueEntity(
                    UUID.randomUUID().toString(), "MENU_ITEM", item.id, "CREATE", payload.toString()
            ));
        } catch (Exception e) {
            Log.e(TAG, "Error enqueuing menu item sync entry", e);
        }

        notifyListeners();
    }

    public synchronized void updateItem(Context context, MockRepository.RestoItem updatedItem) {
        ensureLoaded(context);
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id.equals(updatedItem.id)) {
                items.set(i, updatedItem);
                break;
            }
        }

        MenuItemEntity entity = new MenuItemEntity(updatedItem.id, updatedItem.name, updatedItem.category, updatedItem.price);
        entity.costPrice = updatedItem.costPrice;
        entity.stockQty = updatedItem.stockQty;
        entity.lowStockLimit = updatedItem.lowStockLimit;
        entity.description = updatedItem.description;
        entity.imageUrl = updatedItem.imageUrl;
        entity.isVeg = updatedItem.isVeg;
        entity.inStock = updatedItem.inStock;
        entity.showOnline = updatedItem.showOnline;
        entity.specialTag = updatedItem.specialTag;

        SmartRestoDatabase.getInstance(context).menuDao().insertItem(entity);
        notifyListeners();
    }

    public synchronized void deleteItem(Context context, String itemId) {
        ensureLoaded(context);
        boolean removed = items.removeIf(item -> item.id.equals(itemId));
        if (removed) {
            SmartRestoDatabase.getInstance(context).menuDao().deleteItemById(itemId);
            notifyListeners();
        }
    }

    public synchronized void toggleItemStock(Context context, String itemId, boolean inStock) {
        ensureLoaded(context);
        for (MockRepository.RestoItem item : items) {
            if (item.id.equals(itemId)) {
                item.inStock = inStock;
                updateItem(context, item);
                break;
            }
        }
    }
}