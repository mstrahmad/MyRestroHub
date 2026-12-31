# Phase 16.2.0: Synchronization Architecture & Event Flow

## 1. End-to-End Synchronization Event Workflow

```
 [ Local POS User Action (Bill Checkout / Expense / Stock Purchase) ]
                                |
                                v
 [ Room Database Transaction (SmartRestoDatabase.java) ]
                                |
                                v
 [ Insert Queue Record into Room table 'sync_queue' (SyncQueueEntity) ]
                                |
                                v
 [ WorkManager Trigger (CloudSyncWorker.java on Network Connectivity) ]
                                |
                                v
 [ Authenticated HTTPS REST Request (POST /v1/sync/delta) ]
   Headers: Authorization: Bearer <JWT>, X-Tenant-ID: <UUID>, X-Idempotency-Key: <UUID>
                                |
                                v
 [ Spring Boot Cloud Backend (TenantInterceptor & IdempotencyFilter) ]
                                |
                                v
 [ PostgreSQL Row-Level Security (cloud_bill_invoices table) ]
                                |
                                v
 [ HTTP 200 OK Response Acknowledgement ]
                                |
                                v
 [ Local Sync Queue Record Deletion (db.syncDao().deleteSyncEntry(id)) ]
```

---

## 2. Reliability & Resilience Policies

* **Idempotent Retries**: Requests failing due to temporary network loss are retried with exponential backoff using the exact same `X-Idempotency-Key`. The backend idempotency cache returns the previous result without duplicating business operations.
* **Financial Protection**: Financial records are append-only. Delta sync events (`REFUND`, `REVERSAL`) never overwrite historical bill snapshots via Last-Write-Wins.
