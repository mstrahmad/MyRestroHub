package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cashbook_entries")
public class CashbookEntryEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String dateStr = "";
    public String type = "CASH_IN"; // CASH_IN or CASH_OUT
    public double amount;
    public String paymentMode = "CASH";
    public String category = "General";
    public String note = "";

    public CashbookEntryEntity(@NonNull String id, String dateStr, String type, double amount, String paymentMode, String category, String note) {
        this.id = id;
        this.dateStr = dateStr != null ? dateStr : "";
        this.type = type != null ? type : "CASH_IN";
        this.amount = amount;
        this.paymentMode = paymentMode != null ? paymentMode : "CASH";
        this.category = category != null ? category : "General";
        this.note = note != null ? note : "";
    }
}