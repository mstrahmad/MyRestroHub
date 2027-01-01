package com.smartresto.cloud.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cloud_expenses")
@Data
@NoArgsConstructor
public class CloudExpenseEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "date_str")
    private String dateStr;

    @Column(name = "category")
    private String category;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "payment_mode")
    private String paymentMode;

    @Column(name = "note")
    private String note;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public CloudExpenseEntity(String id, String tenantId, String dateStr, String category, BigDecimal amount, String paymentMode, String note) {
        this.id = id;
        this.tenantId = tenantId;
        this.dateStr = dateStr;
        this.category = category;
        this.amount = amount;
        this.paymentMode = paymentMode;
        this.note = note;
        this.createdAt = LocalDateTime.now();
    }
}