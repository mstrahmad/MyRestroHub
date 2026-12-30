package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class SettingsRepository {

    private static final String TAG = "SettingsRepository";
    private static final String FILE_NAME = "settings_store.json";

    public interface OnSettingsChangeListener {
        void onSettingsChanged();
    }

    public static class AppSettings {
        public String shopName = "Smart Resto";
        public String address = "123 Main Street, Patna, Bihar";
        public String phone = "9876543210";
        public String upiId = "smartresto@upi";
        public String tagline = "Taste of Happiness";
        public String fssaiNo = "10020033004455";
        public String gstNo = "10AAAAA0000A1Z5";
        public String footerMessage = "Thank you! Visit again!";
        public String email = "info@smartresto.com";

        // Delivery
        public boolean isStoreOpen = true;
        public double minOrderValue = 100.0;
        public double deliveryFee = 30.0;
        public double freeDeliveryAbove = 500.0;

        // Printer & Invoice
        public String printerName = "Thermal Printer (Default)";
        public String printerMac = "00:11:22:33:44:55";
        public boolean showGstinOnBill = true;
        public boolean showFssaiOnBill = true;
        public boolean showQrOnBill = true;
        public boolean showFooterOnBill = true;

        // Active Subscription
        public String activePlanName = "Resto Pro Plan";
    }

    private static SettingsRepository instance;
    private final List<OnSettingsChangeListener> listeners = new ArrayList<>();
    private AppSettings settings = new AppSettings();
    private boolean isLoaded = false;

    private SettingsRepository() {}

    public static synchronized SettingsRepository getInstance() {
        if (instance == null) {
            instance = new SettingsRepository();
        }
        return instance;
    }

    public synchronized void registerListener(OnSettingsChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnSettingsChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnSettingsChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onSettingsChanged();
            } catch (Exception e) {
                Log.e(TAG, "Listener notification error", e);
            }
        }
    }

    private synchronized void ensureLoaded(Context context) {
        if (isLoaded) return;

        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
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

                settings.shopName = root.optString("shopName", "Smart Resto");
                settings.address = root.optString("address", "123 Main Street, Patna, Bihar");
                settings.phone = root.optString("phone", "9876543210");
                settings.upiId = root.optString("upiId", "smartresto@upi");
                settings.tagline = root.optString("tagline", "Taste of Happiness");
                settings.fssaiNo = root.optString("fssaiNo", "10020033004455");
                settings.gstNo = root.optString("gstNo", "10AAAAA0000A1Z5");
                settings.footerMessage = root.optString("footerMessage", "Thank you! Visit again!");
                settings.email = root.optString("email", "info@smartresto.com");

                settings.isStoreOpen = root.optBoolean("isStoreOpen", true);
                settings.minOrderValue = root.optDouble("minOrderValue", 100.0);
                settings.deliveryFee = root.optDouble("deliveryFee", 30.0);
                settings.freeDeliveryAbove = root.optDouble("freeDeliveryAbove", 500.0);

                settings.printerName = root.optString("printerName", "Thermal Printer (Default)");
                settings.printerMac = root.optString("printerMac", "00:11:22:33:44:55");
                settings.showGstinOnBill = root.optBoolean("showGstinOnBill", true);
                settings.showFssaiOnBill = root.optBoolean("showFssaiOnBill", true);
                settings.showQrOnBill = root.optBoolean("showQrOnBill", true);
                settings.showFooterOnBill = root.optBoolean("showFooterOnBill", true);
                settings.activePlanName = root.optString("activePlanName", "Resto Pro Plan");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error reading settings_store.json", e);
        }

        isLoaded = true;
    }

    private synchronized void saveToFile(Context context) {
        try {
            JSONObject root = new JSONObject();
            root.put("shopName", settings.shopName);
            root.put("address", settings.address);
            root.put("phone", settings.phone);
            root.put("upiId", settings.upiId);
            root.put("tagline", settings.tagline);
            root.put("fssaiNo", settings.fssaiNo);
            root.put("gstNo", settings.gstNo);
            root.put("footerMessage", settings.footerMessage);
            root.put("email", settings.email);

            root.put("isStoreOpen", settings.isStoreOpen);
            root.put("minOrderValue", settings.minOrderValue);
            root.put("deliveryFee", settings.deliveryFee);
            root.put("freeDeliveryAbove", settings.freeDeliveryAbove);

            root.put("printerName", settings.printerName);
            root.put("printerMac", settings.printerMac);
            root.put("showGstinOnBill", settings.showGstinOnBill);
            root.put("showFssaiOnBill", settings.showFssaiOnBill);
            root.put("showQrOnBill", settings.showQrOnBill);
            root.put("showFooterOnBill", settings.showFooterOnBill);
            root.put("activePlanName", settings.activePlanName);

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving settings_store.json", e);
        }
    }

    public synchronized AppSettings getSettings(Context context) {
        ensureLoaded(context);
        return settings;
    }

    public synchronized void updateSettings(Context context, AppSettings newSettings) {
        ensureLoaded(context);
        this.settings = newSettings;
        saveToFile(context);
        notifyListeners();
    }
}