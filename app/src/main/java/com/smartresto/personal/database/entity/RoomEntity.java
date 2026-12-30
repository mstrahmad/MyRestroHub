package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "hotel_rooms")
public class RoomEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String roomNumber = "";
    public String floor = "Ground Floor";
    public String roomType = "Deluxe AC";
    public double pricePerNight;
    public double gstPercentage = 5.0;
    public String status = "AVAILABLE";
    public String guestName = "";
    public String guestPhone = "";
    public long checkInDateMs;
    public int stayDays = 1;
    public double advanceAmount;

    public RoomEntity(@NonNull String id, String roomNumber, String floor, String roomType, double pricePerNight) {
        this.id = id;
        this.roomNumber = roomNumber != null ? roomNumber : "";
        this.floor = floor != null ? floor : "Ground Floor";
        this.roomType = roomType != null ? roomType : "Deluxe AC";
        this.pricePerNight = pricePerNight;
    }
}