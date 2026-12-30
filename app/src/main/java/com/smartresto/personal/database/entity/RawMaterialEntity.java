package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "raw_materials")
public class RawMaterialEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String name = "";
    public String category = "General";
    public String unit = "pcs";
    public double quantity;
    public double lowLimit = 5.0;
    public double costPerUnit;

    public RawMaterialEntity(@NonNull String id, String name, String category, String unit, double quantity, double lowLimit, double costPerUnit) {
        this.id = id;
        this.name = name != null ? name : "";
        this.category = category != null ? category : "General";
        this.unit = unit != null ? unit : "pcs";
        this.quantity = quantity;
        this.lowLimit = lowLimit;
        this.costPerUnit = costPerUnit;
    }
}