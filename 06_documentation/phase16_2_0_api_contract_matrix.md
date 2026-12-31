# Phase 16.2.0: API Contract & Payload Schema Matrix

## 1. Executive Summary

This document specifies the exact REST API endpoints, HTTP methods, required headers, and JSON request/response DTO schemas between Android and Spring Boot.

---

## 2. Comprehensive API Contract Matrix

| Endpoint Path | HTTP Method | Required Headers | Request Body Schema | Response Body Schema | Idempotent |
|---|---|---|---|---|---|
| `/v1/auth/login` | `POST` | `Content-Type: application/json` | `{"username":"...", "password":"..."}` | `{"status":"SUCCESS", "accessToken":"...", "tenantId":"...", "userRole":"..."}` | No |
| `/v1/auth/pair-device` | `POST` | `Content-Type: application/json` | `{"deviceName":"POS Terminal 1"}` | `{"status":"PAIRED", "deviceId":"...", "deviceName":"...", "pairedAt":1735560000000}` | Yes |
| `/v1/tenant/register` | `POST` | `Content-Type: application/json` | `{"restaurantName":"...", "ownerName":"...", "email":"...", "phone":"..."}` | `{"status":"REGISTERED", "tenantId":"...", "restaurantName":"...", "subscriptionPlan":"PRO_PLAN"}` | No |
| `/v1/tenant/profile` | `GET` | `Authorization: Bearer <JWT>`, `X-Tenant-ID: <UUID>` | None | `{"tenantId":"...", "restaurantName":"...", "ownerName":"...", "email":"...", "phone":"..."}` | Yes |
| `/v1/subscription/verify` | `GET` | `Authorization: Bearer <JWT>`, `X-Tenant-ID: <UUID>` | None | `{"tenantId":"...", "status":"ACTIVE", "planName":"Resto Pro Plan", "expiryTimestampMs":1767110400000, "offlineGracePeriodDays":14}` | Yes |
| `/v1/sync/delta` | `POST` | `Authorization: Bearer <JWT>`, `X-Tenant-ID: <UUID>`, `X-Idempotency-Key: <UUID>` | `{"entityType":"INVOICE", "entityId":"...", "invoiceNo":"INV-1001", "subtotal":250.0, "taxGst":12.5, "grandTotal":262.5, "paymentMode":"CASH"}` | `{"status":"SUCCESS", "tenantId":"...", "idempotencyKey":"...", "processedAtMs":1735560000000, "entityType":"INVOICE"}` | **YES (DB Cached)** |
