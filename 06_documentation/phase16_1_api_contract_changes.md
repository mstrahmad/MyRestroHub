# Phase 16.1: API Contract Changes & Security Specs

## 1. Overview

This document specifies the updated API contracts and security header requirements for `smartresto-cloud-backend`.

---

## 2. Updated API Header & Payload Specifications

### 2.1 Authentication Login (`POST /v1/auth/login`)
* **Request**: `{"username":"owner@restaurant.io","password":"SecurePassword123"}`
* **Response**: `{"status":"SUCCESS","accessToken":"<JWT_TOKEN>","tenantId":"<TENANT_UUID>","userRole":"RESTAURANT_OWNER"}`

### 2.2 Delta Sync (`POST /v1/sync/delta`)
* **Required Headers**:
  * `Authorization: Bearer <JWT_TOKEN>`
  * `X-Tenant-ID: <TENANT_UUID>` (Must match JWT claim)
  * `X-Idempotency-Key: <UUID>`
* **Response**: `{"status":"SUCCESS","tenantId":"<TENANT_UUID>","idempotencyKey":"<UUID>","processedAtMs":1735560000000}`
