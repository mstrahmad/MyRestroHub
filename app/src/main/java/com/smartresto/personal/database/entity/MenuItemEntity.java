package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "menu_items")
public class MenuItemEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String name = "";
    public String category = "Main Course";
    public double price;
    public double costPrice;
    public double stockQty;
    public double lowStockLimit;
    public String description = "";
    public String imageUrl;
    public boolean isVeg = true;
    public boolean inStock = true;
    public boolean showOnline = true;
    public String specialTag = "None";

    public MenuItemEntity(@NonNull String id, String name, String category, double price) {
        this.id = id;
        this.name = name != null ? name : "";
        this.category = category != null ? category : "Main Course";
        this.price = price;
    }
}