package com.smartresto.cloud.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cloud_raw_materials")
@Data
@NoArgsConstructor
public class CloudRawMaterialEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "category")
    private String category;

    @Column(name = "quantity")
    private BigDecimal quantity;

    @Column(name = "unit")
    private String unit;

    @Column(name = "cost_per_unit")
    private BigDecimal costPerUnit;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public CloudRawMaterialEntity(String id, String tenantId, String name, String category, BigDecimal quantity, String unit, BigDecimal costPerUnit) {
        this.id = id;
        this.tenantId = tenantId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.unit = unit;
        this.costPerUnit = costPerUnit;
        this.createdAt = LocalDateTime.now();
    }
}