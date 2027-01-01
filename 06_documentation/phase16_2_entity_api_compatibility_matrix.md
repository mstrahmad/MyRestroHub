# Phase 16.2: Entity API Compatibility Matrix

## 1. Executive Summary

This matrix details the API DTO schemas and mapping rules between Android Room entities and Spring Boot cloud backend controllers.

---

## 2. API Contract Matrix

| Entity Category | Android Room Model | Cloud DTO / Table | Endpoint Path | Idempotency Key Rule |
|---|---|---|---|---|
| `INVOICE` | `InvoiceEntity` | `CloudInvoiceEntity` | `POST /v1/sync/delta` | `X-Idempotency-Key: <SyncQueueUUID>` |
| `EXPENSE` | `ExpenseEntity` | `CloudInvoiceEntity` / Expense DTO | `POST /v1/sync/delta` | `X-Idempotency-Key: <SyncQueueUUID>` |
| `PURCHASE` | `PurchaseRecordEntity` | Purchase DTO | `POST /v1/sync/delta` | `X-Idempotency-Key: <SyncQueueUUID>` |
| `RAW_MATERIAL` | `RawMaterialEntity` | Material DTO | `POST /v1/sync/delta` | `X-Idempotency-Key: <SyncQueueUUID>` |
| `MENU_ITEM` | `MenuItemEntity` | Menu DTO | `POST /v1/sync/delta` | `X-Idempotency-Key: <SyncQueueUUID>` |
