package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "invoice_items")
public class InvoiceItemEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String invoiceNo = "";
    public String itemId = "";
    public String name = "";
    public int quantity;
    public double price;

    public InvoiceItemEntity(@NonNull String id, String invoiceNo, String itemId, String name, int quantity, double price) {
        this.id = id;
        this.invoiceNo = invoiceNo != null ? invoiceNo : "";
        this.itemId = itemId != null ? itemId : "";
        this.name = name != null ? name : "";
        this.quantity = quantity;
        this.price = price;
    }
}