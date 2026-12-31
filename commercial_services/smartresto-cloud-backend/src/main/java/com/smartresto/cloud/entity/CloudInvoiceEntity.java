package com.smartresto.cloud.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cloud_bill_invoices")
@Data
@NoArgsConstructor
public class CloudInvoiceEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "restaurant_id", nullable = false)
    private String restaurantId;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "invoice_no", nullable = false)
    private String invoiceNo;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "customer_phone")
    private String customerPhone;

    @Column(name = "subtotal", nullable = false)
    private BigDecimal subtotal;

    @Column(name = "tax_gst", nullable = false)
    private BigDecimal taxGst;

    @Column(name = "grand_total", nullable = false)
    private BigDecimal grandTotal;

    @Column(name = "payment_mode", nullable = false)
    private String paymentMode;

    @Column(name = "payment_status", nullable = false)
    private String paymentStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public CloudInvoiceEntity(String id, String restaurantId, String tenantId, String invoiceNo, String customerName, String customerPhone, BigDecimal subtotal, BigDecimal taxGst, BigDecimal grandTotal, String paymentMode, String paymentStatus) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.tenantId = tenantId;
        this.invoiceNo = invoiceNo;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.subtotal = subtotal;
        this.taxGst = taxGst;
        this.grandTotal = grandTotal;
        this.paymentMode = paymentMode;
        this.paymentStatus = paymentStatus;
        this.createdAt = LocalDateTime.now();
    }
}