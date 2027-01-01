package com.smartresto.cloud.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cloud_menu_items")
@Data
@NoArgsConstructor
public class CloudMenuItemEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "category")
    private String category;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "in_stock")
    private boolean inStock = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public CloudMenuItemEntity(String id, String tenantId, String name, String category, BigDecimal price, boolean inStock) {
        this.id = id;
        this.tenantId = tenantId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.inStock = inStock;
        this.createdAt = LocalDateTime.now();
    }
}