package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "app_settings")
public class AppSettingsEntity {
    @PrimaryKey
    @NonNull
    public String id = "default_settings";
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

    public AppSettingsEntity() {}
}