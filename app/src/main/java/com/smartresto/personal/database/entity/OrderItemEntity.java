package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "order_items")
public class OrderItemEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String orderId = "";
    public String itemId = "";
    public String name = "";
    public int quantity;
    public double price;
    public String note = "";

    public OrderItemEntity(@NonNull String id, String orderId, String itemId, String name, int quantity, double price, String note) {
        this.id = id;
        this.orderId = orderId != null ? orderId : "";
        this.itemId = itemId != null ? itemId : "";
        this.name = name != null ? name : "";
        this.quantity = quantity;
        this.price = price;
        this.note = note != null ? note : "";
    }
}