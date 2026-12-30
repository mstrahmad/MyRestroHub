package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ledger_transactions")
public class LedgerTransactionEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String partyId = "";
    public String dateStr = "";
    public String type = "GAVE"; // GAVE or GOT
    public double amount;
    public String note = "";

    public LedgerTransactionEntity(@NonNull String id, String partyId, String dateStr, String type, double amount, String note) {
        this.id = id;
        this.partyId = partyId != null ? partyId : "";
        this.dateStr = dateStr != null ? dateStr : "";
        this.type = type != null ? type : "GAVE";
        this.amount = amount;
        this.note = note != null ? note : "";
    }
}