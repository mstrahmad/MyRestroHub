package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "purchase_items")
public class PurchaseItemEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String purchaseId = "";
    public String materialId = "";
    public String name = "";
    public double quantity;
    public String unit = "pcs";
    public double buyRate;
    public double gstPercent;
    public double lineTotal;

    public PurchaseItemEntity(@NonNull String id, String purchaseId, String materialId, String name, double quantity, String unit, double buyRate, double gstPercent, double lineTotal) {
        this.id = id;
        this.purchaseId = purchaseId != null ? purchaseId : "";
        this.materialId = materialId != null ? materialId : "";
        this.name = name != null ? name : "";
        this.quantity = quantity;
        this.unit = unit != null ? unit : "pcs";
        this.buyRate = buyRate;
        this.gstPercent = gstPercent;
        this.lineTotal = lineTotal;
    }
}