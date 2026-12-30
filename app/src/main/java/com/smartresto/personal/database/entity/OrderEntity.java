package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pos_orders")
public class OrderEntity {
    @PrimaryKey
    @NonNull
    public String orderId = "";
    public String kotNo = "";
    public String tableKey = "";
    public String orderType = "DINE_IN";
    public String serverName = "Server: Staff";
    public String status = "NEW";
    public long createdAtMs;
    public long updatedAtMs;
    public long completedAtMs;
    public double totalAmount;

    public OrderEntity(@NonNull String orderId, String kotNo, String tableKey, String orderType) {
        this.orderId = orderId;
        this.kotNo = kotNo != null ? kotNo : "";
        this.tableKey = tableKey != null ? tableKey : "";
        this.orderType = orderType != null ? orderType : "DINE_IN";
        this.createdAtMs = System.currentTimeMillis();
        this.updatedAtMs = this.createdAtMs;
    }
}