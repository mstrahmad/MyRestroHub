package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "stock_logs")
public class StockLogEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String materialId = "";
    public String materialName = "";
    public String dateStr = "";
    public String operationType = "STOCK_IN";
    public double quantityChange;
    public double currentQtyAfter;
    public String remark = "";

    public StockLogEntity(@NonNull String id, String materialId, String materialName, String dateStr, String operationType, double quantityChange, double currentQtyAfter, String remark) {
        this.id = id;
        this.materialId = materialId != null ? materialId : "";
        this.materialName = materialName != null ? materialName : "";
        this.dateStr = dateStr != null ? dateStr : "";
        this.operationType = operationType != null ? operationType : "STOCK_IN";
        this.quantityChange = quantityChange;
        this.currentQtyAfter = currentQtyAfter;
        this.remark = remark != null ? remark : "";
    }
}