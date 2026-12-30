# Phase 15.4: Idempotency & Financial Conflict Resolution Rules

## 1. Absolute Prohibition of Last-Write-Wins (LWW) for Financials

* **Rule**: Last-Write-Wins (LWW) is **STRICTLY FORBIDDEN** for financial entities (`BillInvoice`, `LedgerTransaction`, `CashbookEntry`, `ExpenseEntry`).
* **Conflict Strategy**: Financial records are append-only. Reversals or adjustments generate distinct delta records (`REFUND`, `REVERSAL`, `CORRECTION`) linked to the original transaction UUID.

---

## 2. Idempotency Key Handling

* **Header**: `X-Idempotency-Key` (UUID string).
* **Spring Boot Cache**: If the cloud receives a duplicate request with the same `X-Idempotency-Key`, it returns the previously cached HTTP 200 response without duplicating invoices or ledger entries.
