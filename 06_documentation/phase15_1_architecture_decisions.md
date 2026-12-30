# Phase 15.1: Architecture Decision Records (ADRs)

## ADR 1: Selection of Dedicated Mini PC for Local LAN Gateway
* **Status**: ACCEPTED
* **Context**: Multi-device restaurant setups (POS Billing Tablet + Kitchen KDS Tablets) require real-time local network sync that operates reliably during internet outages.
* **Decision**: Adopt a dedicated Intel N100 Mini PC running Linux/Docker as the primary recommended Local LAN Gateway.
* **Consequences**: Provides 24/7 uptime, eliminates Android OS background app killing, handles 2–20 devices easily, and costs only ~$130.

---

## ADR 2: Strict Prohibition of Last-Write-Wins (LWW) for Financial Entities
* **Status**: ACCEPTED
* **Context**: Concurrent offline editing or network sync could overwrite completed bill invoices, ledger balances, or cashbook entries.
* **Decision**: LWW is strictly forbidden for financial tables (`BillInvoice`, `LedgerTransaction`, `CashbookEntry`, `ExpenseEntry`). Financial events use immutable append-only logs. Reversals or adjustments must be logged as new delta entries (`REFUND`, `REVERSAL`).
* **Consequences**: Prevents financial data loss and guarantees double-entry accounting integrity.

---

## ADR 3: UUID v4 Primary Keys for Offline Synchronization
* **Status**: ACCEPTED
* **Context**: Incremental integer IDs (1, 2, 3) generated on multiple offline tablets cause primary key collisions upon sync.
* **Decision**: All local SQLite and Cloud PostgreSQL entities use 128-bit UUID v4 strings as primary keys (`id`).
* **Consequences**: Eliminates primary key collision risks during multi-device offline operations.

---

## ADR 4: Server-Enforced Multi-Tenant JWT Authorization
* **Status**: ACCEPTED
* **Context**: Client-supplied tenant IDs in request paths or body parameters pose severe security cross-tenant data leak risks.
* **Decision**: The backend derives `tenant_id` exclusively from cryptographically validated JWT token claims (`X-Tenant-ID`).
* **Consequences**: Guarantees zero cross-tenant data leaks at API and PostgreSQL Row-Level Security (RLS) layers.
