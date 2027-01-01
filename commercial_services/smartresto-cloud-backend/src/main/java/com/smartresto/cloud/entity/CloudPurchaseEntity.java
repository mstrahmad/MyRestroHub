package com.smartresto.cloud.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cloud_purchases")
@Data
@NoArgsConstructor
public class CloudPurchaseEntity {

    @Id
    @Column(name = "purchase_id", nullable = false)
    private String purchaseId;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "supplier_name")
    private String supplierName;

    @Column(name = "bill_no")
    private String billNo;

    @Column(name = "date_str")
    private String dateStr;

    @Column(name = "grand_total", nullable = false)
    private BigDecimal grandTotal;

    @Column(name = "paid_amount", nullable = false)
    private BigDecimal paidAmount;

    @Column(name = "due_amount", nullable = false)
    private BigDecimal dueAmount;

    @Column(name = "payment_mode")
    private String paymentMode;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public CloudPurchaseEntity(String purchaseId, String tenantId, String supplierName, String billNo, String dateStr, BigDecimal grandTotal, BigDecimal paidAmount, BigDecimal dueAmount, String paymentMode) {
        this.purchaseId = purchaseId;
        this.tenantId = tenantId;
        this.supplierName = supplierName;
        this.billNo = billNo;
        this.dateStr = dateStr;
        this.grandTotal = grandTotal;
        this.paidAmount = paidAmount;
        this.dueAmount = dueAmount;
        this.paymentMode = paymentMode;
        this.createdAt = LocalDateTime.now();
    }
}