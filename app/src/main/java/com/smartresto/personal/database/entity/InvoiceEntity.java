package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bill_invoices")
public class InvoiceEntity {
    @PrimaryKey
    @NonNull
    public String invoiceNo = "";
    public String tableKey = "";
    public String orderType = "DINE_IN";
    public String customerName = "Walk-in";
    public String customerPhone = "";
    public String serverName = "Staff";
    public double subtotal;
    public double discount;
    public double taxGst;
    public double grandTotal;
    public String paymentMode = "CASH";
    public String paymentStatus = "PAID";
    public long timestampMs;
    public String dateStr = "";

    public InvoiceEntity(@NonNull String invoiceNo, String tableKey, String orderType, String customerName, String customerPhone, double subtotal, double discount, double taxGst, double grandTotal, String paymentMode, String paymentStatus, long timestampMs, String dateStr) {
        this.invoiceNo = invoiceNo;
        this.tableKey = tableKey != null ? tableKey : "";
        this.orderType = orderType != null ? orderType : "DINE_IN";
        this.customerName = customerName != null ? customerName : "Walk-in";
        this.customerPhone = customerPhone != null ? customerPhone : "";
        this.subtotal = subtotal;
        this.discount = discount;
        this.taxGst = taxGst;
        this.grandTotal = grandTotal;
        this.paymentMode = paymentMode != null ? paymentMode : "CASH";
        this.paymentStatus = paymentStatus != null ? paymentStatus : "PAID";
        this.timestampMs = timestampMs;
        this.dateStr = dateStr != null ? dateStr : "";
    }
}