# Phase 15.4: Spring Boot 3 Cloud Backend Architecture Report

## 1. Executive Summary

Phase 15.4 establishes the multi-tenant cloud backend architecture for SmartResto using Java 21, Spring Boot 3.3, and PostgreSQL 16. On the Android client, background delta synchronization is managed via [`CloudSyncWorker.java`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/sync/CloudSyncWorker.java) using Android WorkManager and `sync_queue` table.

---

## 2. Cloud Stack & Component Architecture

```
   [ Android Room Client ]
              |
              | (WorkManager HTTPS Delta Sync)
              v
   +---------------------------------------+
   |   Spring Boot 3.3 Cloud Gateway REST  |
   |   - TenantInterceptor (JWT RLS)       |
   |   - IdempotencyFilter (Header Check)  |
   +---------------------------------------+
              |
              v
   +---------------------------------------+
   |  PostgreSQL 16 Multi-Tenant Database   |
   |  (Row-Level Security / RLS Schema)    |
   +---------------------------------------+
```

* **Backend Framework**: Java 21, Spring Boot 3.3, Spring Security OAuth2 / JWT (RSA256).
* **Database**: PostgreSQL 16 with Row-Level Security (RLS) enforcing `tenant_id` isolation.
* **Android WorkManager**: [`CloudSyncWorker`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/sync/CloudSyncWorker.java) executes asynchronous background sync whenever internet connectivity is restored.
