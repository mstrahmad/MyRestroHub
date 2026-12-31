# Phase 16.2.0: Phase 16.2.1 Implementation Sequence Plan

## 1. Executive Implementation Sequence for Phase 16.2.1

1. **Step 1: Android Repository Sync Queue Integration**:
   * Wire `OrderRepository.addInvoice()`, `FinanceRepository.addExpense()`, and `InventoryRepository.recordPurchase()` to insert queue records into `SmartRestoDatabase.getInstance(context).syncDao()`.
2. **Step 2: Real HTTP REST Client in CloudSyncWorker**:
   * Replace simulated delay in [`CloudSyncWorker.java`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/sync/CloudSyncWorker.java) with real `HttpURLConnection` / OkHttp client executing `POST /v1/sync/delta`.
3. **Step 3: Android Encrypted JWT Token Manager**:
   * Store `accessToken` and `tenantId` returned from `POST /v1/auth/login` securely in Android `SharedPreferences`.
4. **Step 4: End-to-End Integration Verification**:
   * Verify full flow from local POS checkout ➔ Room DB ➔ `sync_queue` ➔ `CloudSyncWorker` ➔ Cloud Backend ➔ PostgreSQL.
