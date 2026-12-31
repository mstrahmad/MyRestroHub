# Phase 16.2.2: Offline Retry & Outage Recovery Report

## 1. Executive Summary

This report documents the offline POS queueing, WorkManager retry policies, and network recovery mechanisms.

---

## 2. Offline Retry & Recovery Architecture

1. **Offline POS Billing**: POS checkout saves `InvoiceEntity` into Room DB and enqueues sync item into Room table `sync_queue`. POS operations function 100% offline without forcing internet connectivity.
2. **WorkManager Network Constraints**: `CloudSyncWorker` is scheduled with `NetworkType.CONNECTED`. When Wi-Fi/Mobile data connects, WorkManager automatically triggers sync processing.
3. **Idempotency Key Retention**: Every sync queue item retains its original `id` (UUID v4) as the `X-Idempotency-Key` header across all retries, preventing duplicate bill creation on backend servers.
4. **Device Restart Recovery**: Pending sync entries in `sync_queue` table persist across device reboots and application restarts.
