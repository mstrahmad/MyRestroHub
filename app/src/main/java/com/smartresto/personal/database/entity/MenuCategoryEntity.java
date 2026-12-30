package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "menu_categories")
public class MenuCategoryEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String name = "";
    public int displayOrder;

    public MenuCategoryEntity(@NonNull String id, String name, int displayOrder) {
        this.id = id;
        this.name = name != null ? name : "";
        this.displayOrder = displayOrder;
    }
}