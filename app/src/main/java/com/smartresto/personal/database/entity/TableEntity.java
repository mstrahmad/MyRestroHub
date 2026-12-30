package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tables")
public class TableEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String tableName = "";
    public int capacity;
    public String status = "AVAILABLE";

    public TableEntity(@NonNull String id, String tableName, int capacity, String status) {
        this.id = id;
        this.tableName = tableName != null ? tableName : "";
        this.capacity = capacity;
        this.status = status != null ? status : "AVAILABLE";
    }
}