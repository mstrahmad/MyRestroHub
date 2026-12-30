package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ledger_parties")
public class CustomerEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String name = "";
    public String phone = "";
    public String partyType = "CUSTOMER"; // CUSTOMER or SUPPLIER
    public double openingBalance;
    public double currentBalance;
    public String address = "";
    public String email = "";
    public String notes = "";

    public CustomerEntity(@NonNull String id, String name, String phone, String partyType, double openingBalance, double currentBalance) {
        this.id = id;
        this.name = name != null ? name : "";
        this.phone = phone != null ? phone : "";
        this.partyType = partyType != null ? partyType : "CUSTOMER";
        this.openingBalance = openingBalance;
        this.currentBalance = currentBalance;
    }
}