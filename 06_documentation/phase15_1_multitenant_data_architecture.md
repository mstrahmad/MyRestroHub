# Phase 15.1: Multi-Tenant Data & Synchronization Architecture

## 1. Data Model & SQLite Transition

All single-device JSON repositories will be migrated to a structured SQLite (Room) relational database.

### 1.1 Core Entity Primary Keys & Metadata
Every entity table in SQLite and PostgreSQL MUST contain these standard metadata columns:

```sql
CREATE TABLE orders (
    id VARCHAR(36) PRIMARY KEY, -- UUID v4
    restaurant_id VARCHAR(36) NOT NULL,
    tenant_id VARCHAR(36) NOT NULL,
    device_id VARCHAR(36) NOT NULL,
    created_at_ms BIGINT NOT NULL,
    updated_at_ms BIGINT NOT NULL,
    deleted_at_ms BIGINT DEFAULT NULL, -- Soft Delete
    sync_status INT DEFAULT 0, -- 0=PENDING, 1=SYNCED, 2=CONFLICT
    version INT DEFAULT 1
);
```

---

## 2. Multi-Tenant Isolation Strategy

1. **Client Isolation**: The Android client never specifies `tenant_id` in API paths or JSON request bodies.
2. **Backend Enforcement**: Spring Boot `TenantInterceptor` extracts `tenant_id` directly from the cryptographically validated JWT access token claim (`X-Tenant-ID`).
3. **Database RLS**: PostgreSQL Row-Level Security (RLS) ensures SQL queries automatically filter `WHERE tenant_id = current_setting('app.current_tenant_id')`.

---

## 3. Synchronization & Conflict Resolution Rules

### 3.1 Financial & Transaction Event Sourcing (No Last-Write-Wins!)
* **Rule**: Last-Write-Wins (LWW) is **STRICTLY FORBIDDEN** for financial entities (`BillInvoice`, `LedgerTransaction`, `CashbookEntry`, `ExpenseEntry`).
* **Mechanism**: Financial transactions are immutable append-only logs. Reversals or adjustments must be recorded as new delta transactions (`REFUND`, `REVERSAL`, `ADJUSTMENT`) with explicit references to the parent invoice/transaction.

### 3.2 Menu & Master Data Conflicts
* **Rule**: Master data changes (Menu items, categories, settings) made on the Cloud Super Admin / Owner portal take precedence over local offline edits.

### 3.3 Offline Sync Queue (`SyncQueueEntity`)
* Operations performed offline are enqueued into local table `sync_queue`.
* `WorkManager` retries synchronization with exponential backoff. All API calls use idempotent headers (`X-Idempotency-Key: <UUID>`).
