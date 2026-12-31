package com.smartresto.cloud.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tenants")
@Data
@NoArgsConstructor
public class TenantEntity {

    @Id
    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "restaurant_name", nullable = false)
    private String restaurantName;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "subscription_plan")
    private String subscriptionPlan = "PRO_PLAN";

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public TenantEntity(String tenantId, String restaurantName, String ownerName, String email, String phone) {
        this.tenantId = tenantId;
        this.restaurantName = restaurantName;
        this.ownerName = ownerName;
        this.email = email;
        this.phone = phone;
        this.subscriptionPlan = "PRO_PLAN";
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
    }
}