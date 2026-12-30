# Phase 15.6: Disaster Recovery & Outage Operational Runbook

## 1. Failure Scenarios & Operational Protocols

### Scenario A: Total Internet Outage
* **Impact**: Cloud sync paused.
* **Resolution**: POS billing, KDS kitchen screens, cashbook, rooms, and local inventory continue 100% uninterrupted over local Wi-Fi. [`CloudSyncWorker`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/sync/CloudSyncWorker.java) queues sync events locally and flushes automatically when internet returns.

### Scenario B: Local Wi-Fi Router / LAN Gateway Failure
* **Impact**: Multi-device order broadcasting paused.
* **Resolution**: Tablets operate independently in local standalone mode. Orders enqueued in [`LanSyncEngine`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/network/LanSyncEngine.java) flush automatically when Wi-Fi is restored.

### Scenario C: Device Hardware Crash / Replacement
* **Impact**: Single device inoperable.
* **Resolution**: Restore latest SAF ZIP backup via [`BackupRestoreActivity`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/BackupRestoreActivity.java) onto replacement Android device. Room database re-populates transactionally.
