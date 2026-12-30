package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "delivery_riders")
public class DeliveryRiderEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String name = "";
    public String phone = "";
    public double payPerOrder = 30.0;
    public double cashInHand;
    public boolean isOnline = true;

    public DeliveryRiderEntity(@NonNull String id, String name, String phone, double payPerOrder, double cashInHand, boolean isOnline) {
        this.id = id;
        this.name = name != null ? name : "";
        this.phone = phone != null ? phone : "";
        this.payPerOrder = payPerOrder;
        this.cashInHand = cashInHand;
        this.isOnline = isOnline;
    }
}