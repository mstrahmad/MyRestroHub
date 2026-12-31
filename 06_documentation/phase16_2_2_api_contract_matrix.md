# Phase 16.2.2: API Contract Matrix

## 1. Executive Summary

This document specifies the REST API endpoints, HTTP methods, required headers, and JSON request/response DTO schemas.

---

## 2. API Contract Matrix

| Endpoint Path | Method | Required Headers | Request Payload Schema | Response Payload Schema |
|---|---|---|---|---|
| `/v1/auth/login` | `POST` | `Content-Type: application/json` | `{"username":"...", "password":"..."}` | `{"status":"SUCCESS", "accessToken":"...", "tenantId":"...", "userRole":"..."}` |
| `/v1/auth/pair-device` | `POST` | `Content-Type: application/json` | `{"deviceName":"POS Terminal 1"}` | `{"status":"PAIRED", "deviceId":"...", "deviceName":"...", "pairedAt":1735560000000}` |
| `/v1/sync/delta` | `POST` | `Authorization: Bearer <JWT>`, `X-Tenant-ID: <UUID>`, `X-Idempotency-Key: <UUID>` | `{"entityType":"INVOICE", "entityId":"...", "action":"CREATE", "payload":{"invoiceNo":"INV-1001", "grandTotal":378.0}}` | `{"status":"SUCCESS", "tenantId":"...", "idempotencyKey":"...", "processedAtMs":1735560000000, "entityType":"INVOICE"}` |
