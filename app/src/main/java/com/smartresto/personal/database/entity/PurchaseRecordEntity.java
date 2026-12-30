package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "purchase_records")
public class PurchaseRecordEntity {
    @PrimaryKey
    @NonNull
    public String purchaseId = "";
    public String supplierName = "";
    public String billNo = "";
    public String dateStr = "";
    public double subtotal;
    public double freight;
    public double discount;
    public double grandTotal;
    public double paidAmount;
    public double dueAmount;
    public String paymentMode = "CASH";

    public PurchaseRecordEntity(@NonNull String purchaseId, String supplierName, String billNo, String dateStr, double subtotal, double freight, double discount, double grandTotal, double paidAmount, double dueAmount, String paymentMode) {
        this.purchaseId = purchaseId;
        this.supplierName = supplierName != null ? supplierName : "";
        this.billNo = billNo != null ? billNo : "";
        this.dateStr = dateStr != null ? dateStr : "";
        this.subtotal = subtotal;
        this.freight = freight;
        this.discount = discount;
        this.grandTotal = grandTotal;
        this.paidAmount = paidAmount;
        this.dueAmount = dueAmount;
        this.paymentMode = paymentMode != null ? paymentMode : "CASH";
    }
}