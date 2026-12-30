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

public class MenuRepository {

    private static final String TAG = "MenuRepository";
    private static final String FILE_NAME = "menu_store.json";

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

                categories.clear();
                JSONArray catArray = root.optJSONArray("categories");
                if (catArray != null) {
                    for (int i = 0; i < catArray.length(); i++) {
                        JSONObject catObj = catArray.getJSONObject(i);
                        categories.add(new MockRepository.RestoCategory(
                                catObj.optString("id", UUID.randomUUID().toString()),
                                catObj.optString("name", "")
                        ));
                    }
                }

                items.clear();
                JSONArray itemArray = root.optJSONArray("items");
                if (itemArray != null) {
                    for (int i = 0; i < itemArray.length(); i++) {
                        JSONObject itemObj = itemArray.getJSONObject(i);
                        MockRepository.RestoItem item = new MockRepository.RestoItem(
                                itemObj.optString("id", UUID.randomUUID().toString()),
                                itemObj.optString("name", ""),
                                itemObj.optString("category", "Main Course"),
                                itemObj.optDouble("price", 0.0),
                                itemObj.optString("imageUrl", null)
                        );
                        item.costPrice = itemObj.optDouble("costPrice", 0.0);
                        item.stockQty = itemObj.optDouble("stockQty", 50.0);
                        item.lowStockLimit = itemObj.optDouble("lowStockLimit", 5.0);
                        item.description = itemObj.optString("description", "");
                        item.isVeg = itemObj.optBoolean("isVeg", true);
                        item.inStock = itemObj.optBoolean("inStock", true);
                        item.showOnline = itemObj.optBoolean("showOnline", true);
                        item.specialTag = itemObj.optString("specialTag", "None");
                        items.add(item);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading menu_store.json, resetting to defaults", e);
            loadDefaults(context);
            saveToFile(context);
        }

        if (categories.isEmpty() || items.isEmpty()) {
            loadDefaults(context);
            saveToFile(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        categories.clear();
        categories.addAll(MockRepository.getRestoCategories());

        items.clear();
        items.addAll(MockRepository.getRestoItems());
    }

    private synchronized void saveToFile(Context context) {
        try {
            JSONObject root = new JSONObject();

            JSONArray catArray = new JSONArray();
            for (MockRepository.RestoCategory cat : categories) {
                JSONObject catObj = new JSONObject();
                catObj.put("id", cat.id);
                catObj.put("name", cat.name);
                catArray.put(catObj);
            }
            root.put("categories", catArray);

            JSONArray itemArray = new JSONArray();
            for (MockRepository.RestoItem item : items) {
                JSONObject itemObj = new JSONObject();
                itemObj.put("id", item.id);
                itemObj.put("name", item.name);
                itemObj.put("category", item.category);
                itemObj.put("price", item.price);
                itemObj.put("costPrice", item.costPrice);
                itemObj.put("stockQty", item.stockQty);
                itemObj.put("lowStockLimit", item.lowStockLimit);
                itemObj.put("description", item.description);
                itemObj.put("imageUrl", item.imageUrl != null ? item.imageUrl : "");
                itemObj.put("isVeg", item.isVeg);
                itemObj.put("inStock", item.inStock);
                itemObj.put("showOnline", item.showOnline);
                itemObj.put("specialTag", item.specialTag != null ? item.specialTag : "None");
                itemArray.put(itemObj);
            }
            root.put("items", itemArray);

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving menu_store.json", e);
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
        categories.add(new MockRepository.RestoCategory(UUID.randomUUID().toString(), name.trim()));
        saveToFile(context);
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
            saveToFile(context);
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
        saveToFile(context);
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
        saveToFile(context);
        notifyListeners();
    }

    public synchronized void deleteItem(Context context, String itemId) {
        ensureLoaded(context);
        boolean removed = items.removeIf(item -> item.id.equals(itemId));
        if (removed) {
            saveToFile(context);
            notifyListeners();
        }
    }

    public synchronized void toggleItemStock(Context context, String itemId, boolean inStock) {
        ensureLoaded(context);
        for (MockRepository.RestoItem item : items) {
            if (item.id.equals(itemId)) {
                item.inStock = inStock;
                saveToFile(context);
                notifyListeners();
                break;
            }
        }
    }
}