package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.AppSettingsEntity;

import java.util.ArrayList;
import java.util.List;

public class SettingsRepository {

    private static final String TAG = "SettingsRepository";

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
        JsonToRoomMigrator.migrateIfNecessary(context);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        AppSettingsEntity se = db.settingsDao().getSettings();
        if (se != null) {
            settings.shopName = se.shopName;
            settings.address = se.address;
            settings.phone = se.phone;
            settings.upiId = se.upiId;
            settings.tagline = se.tagline;
            settings.fssaiNo = se.fssaiNo;
            settings.gstNo = se.gstNo;
            settings.footerMessage = se.footerMessage;
            settings.email = se.email;
            settings.isStoreOpen = se.isStoreOpen;
            settings.minOrderValue = se.minOrderValue;
            settings.deliveryFee = se.deliveryFee;
            settings.freeDeliveryAbove = se.freeDeliveryAbove;
            settings.printerName = se.printerName;
            settings.printerMac = se.printerMac;
            settings.showGstinOnBill = se.showGstinOnBill;
            settings.showFssaiOnBill = se.showFssaiOnBill;
            settings.showQrOnBill = se.showQrOnBill;
            settings.showFooterOnBill = se.showFooterOnBill;
            settings.activePlanName = se.activePlanName;
        } else {
            saveSettingsToDb(db, settings);
        }

        isLoaded = true;
    }

    private void saveSettingsToDb(SmartRestoDatabase db, AppSettings s) {
        AppSettingsEntity se = new AppSettingsEntity();
        se.shopName = s.shopName;
        se.address = s.address;
        se.phone = s.phone;
        se.upiId = s.upiId;
        se.tagline = s.tagline;
        se.fssaiNo = s.fssaiNo;
        se.gstNo = s.gstNo;
        se.footerMessage = s.footerMessage;
        se.email = s.email;
        se.isStoreOpen = s.isStoreOpen;
        se.minOrderValue = s.minOrderValue;
        se.deliveryFee = s.deliveryFee;
        se.freeDeliveryAbove = s.freeDeliveryAbove;
        se.printerName = s.printerName;
        se.printerMac = s.printerMac;
        se.showGstinOnBill = s.showGstinOnBill;
        se.showFssaiOnBill = s.showFssaiOnBill;
        se.showQrOnBill = s.showQrOnBill;
        se.showFooterOnBill = s.showFooterOnBill;
        se.activePlanName = s.activePlanName;
        db.settingsDao().insertSettings(se);
    }

    public synchronized AppSettings getSettings(Context context) {
        ensureLoaded(context);
        return settings;
    }

    public synchronized void updateSettings(Context context, AppSettings newSettings) {
        ensureLoaded(context);
        this.settings = newSettings;
        saveSettingsToDb(SmartRestoDatabase.getInstance(context), newSettings);
        notifyListeners();
    }
}