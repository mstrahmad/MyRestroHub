package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "banquet_events")
public class EventEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String eventName = "";
    public String customerName = "";
    public String customerPhone = "";
    public String eventDate = "";
    public int guestCount;
    public double totalAmount;
    public double advancePaid;

    public EventEntity(@NonNull String id, String eventName, String customerName, String customerPhone, String eventDate, int guestCount, double totalAmount, double advancePaid) {
        this.id = id;
        this.eventName = eventName != null ? eventName : "";
        this.customerName = customerName != null ? customerName : "";
        this.customerPhone = customerPhone != null ? customerPhone : "";
        this.eventDate = eventDate != null ? eventDate : "";
        this.guestCount = guestCount;
        this.totalAmount = totalAmount;
        this.advancePaid = advancePaid;
    }
}