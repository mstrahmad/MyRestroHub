# Phase 15.4: Background Delta Sync Engine Protocol

## 1. Local Queueing & WorkManager Execution

1. **Local Sync Queue (`SyncQueueEntity`)**: Offline operations (POS bills, expenses, stock purchases) insert queue items into Room table `sync_queue`.
2. **WorkManager Trigger**: [`CloudSyncWorker`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/sync/CloudSyncWorker.java) is scheduled with `NetworkType.CONNECTED` constraints.
3. **HTTP Header Idempotency**: Each payload is sent to Spring Boot endpoint `POST /v1/sync/delta` with header `X-Idempotency-Key: <SyncQueueUUID>`.
4. **Queue Deletion**: Upon receiving HTTP 200 OK from the cloud backend, the local entry is deleted from `sync_queue`.
