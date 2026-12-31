# Phase 16.0: Platform Component Inventory

## 1. Subsystem Component Inventory Matrix

| Subsystem Component | Tech Stack | Implementation Status | Source File / Artifact | Evidence & Audit Finding |
|---|---|---|---|---|
| **Android POS Client** | Java 17, Android API 36 | `IMPLEMENTED_AND_VERIFIED` | `app/src/main/java/com/smartresto/personal/` | 35 Java activities, POS billing, PDF export |
| **Room SQLite Database** | Android Room 2.6.1 | `IMPLEMENTED_AND_VERIFIED` | `SmartRestoDatabase.java` | 23 Room Entities, 9 DAOs, single source of truth |
| **JSON-to-Room Migrator** | Java, Room Transaction | `IMPLEMENTED_AND_VERIFIED` | `JsonToRoomMigrator.java` | Idempotent one-time legacy JSON import |
| **SAF Backup Engine** | Android SAF, Zip | `IMPLEMENTED_AND_VERIFIED` | `BackupRestoreEngine.java` | SHA-256 manifest validation & safety rollback |
| **LAN NSD Discovery** | Android NsdManager | `IMPLEMENTED_AND_VERIFIED` | `LanDeviceManager.java` | Resolves `_smartresto-pos._tcp.` services |
| **LAN Sync Engine** | Java ConcurrentQueue | `IMPLEMENTED_AND_VERIFIED` | `LanSyncEngine.java` | Thread-safe LAN order packet queueing |
| **WorkManager Sync Queue** | Android WorkManager | `IMPLEMENTED_AND_VERIFIED` | `CloudSyncWorker.java` | Syncs `sync_queue` table with `X-Idempotency-Key` |
| **Cloud Backend Service** | Java 21, Spring Boot 3.3 | `PARTIALLY_IMPLEMENTED` | `smartresto-cloud-backend/` | REST controllers, interceptors, mock responses |
| **PostgreSQL RLS DDL** | PostgreSQL 16 SQL | `PARTIALLY_IMPLEMENTED` | `V1__init_multitenant_schema.sql` | RLS policy DDL created |
| **Super Admin Web Portal** | React.js / TypeScript | `PARTIALLY_IMPLEMENTED` | `smartresto-admin-portal/src/App.tsx` | React UI dashboard & local `useState` |
| **Mini PC LAN Gateway** | Spring Boot 3.3, Docker | `IMPLEMENTED_AND_VERIFIED` | `smartresto-lan-gateway/` | STOMP WebSocket broker & Dockerfile |
| **Release APK Artifact** | Android Release Build | `IMPLEMENTED_AND_VERIFIED` | `app/build/outputs/apk/release/app-release.apk` | Signed PKCS12 release APK (~3.14 MB) |
