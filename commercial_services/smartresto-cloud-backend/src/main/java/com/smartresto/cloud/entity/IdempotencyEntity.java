package com.smartresto.cloud.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "idempotency_keys")
@Data
@NoArgsConstructor
public class IdempotencyEntity {

    @Id
    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "request_uri", nullable = false)
    private String requestUri;

    @Column(name = "response_payload", length = 4000)
    private String responsePayload;

    @Column(name = "status_code")
    private int statusCode;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public IdempotencyEntity(String idempotencyKey, String tenantId, String requestUri, String responsePayload, int statusCode) {
        this.idempotencyKey = idempotencyKey;
        this.tenantId = tenantId;
        this.requestUri = requestUri;
        this.responsePayload = responsePayload;
        this.statusCode = statusCode;
        this.createdAt = LocalDateTime.now();
    }
}