package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "staff_transactions")
public class StaffTransactionEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String staffId = "";
    public String dateStr = "";
    public String type = "ADVANCE";
    public double amount;
    public String note = "";

    public StaffTransactionEntity(@NonNull String id, String staffId, String dateStr, String type, double amount, String note) {
        this.id = id;
        this.staffId = staffId != null ? staffId : "";
        this.dateStr = dateStr != null ? dateStr : "";
        this.type = type != null ? type : "ADVANCE";
        this.amount = amount;
        this.note = note != null ? note : "";
    }
}