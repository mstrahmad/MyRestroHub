package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "expenses")
public class ExpenseEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String dateStr = "";
    public String category = "Other";
    public double amount;
    public String paymentMode = "CASH";
    public String note = "";

    public ExpenseEntity(@NonNull String id, String dateStr, String category, double amount, String paymentMode, String note) {
        this.id = id;
        this.dateStr = dateStr != null ? dateStr : "";
        this.category = category != null ? category : "Other";
        this.amount = amount;
        this.paymentMode = paymentMode != null ? paymentMode : "CASH";
        this.note = note != null ? note : "";
    }
}