# Phase 16.3: Master Platform Disaster Recovery Runbook

## 1. Outage Handling & Recovery Procedures

### Scenario A: Internet Outage at Restaurant
* **Behavior**: Local POS billing, KDS kitchen screens, room check-ins, staff attendance, and raw material inventory continue 100% uninterrupted.
* **Sync Recovery**: [`CloudSyncWorker.java`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/sync/CloudSyncWorker.java) queues sync records in Room table `sync_queue` with `X-Idempotency-Key` headers and flushes automatically when internet returns.

### Scenario B: Local Wi-Fi Router / LAN Gateway Outage
* **Behavior**: POS tablets operate in local standalone mode.
* **Sync Recovery**: [`LanSyncEngine.java`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/network/LanSyncEngine.java) enqueues local packets and flushes automatically upon mDNS reconnection (`_smartresto-pos._tcp.`).

### Scenario C: Device Hardware Crash / Replacement
* **Behavior**: Install signed release APK onto replacement Android tablet.
* **Data Recovery**: Restore latest SAF ZIP backup via [`BackupRestoreActivity.java`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/BackupRestoreActivity.java). Room database re-populates transactionally.
