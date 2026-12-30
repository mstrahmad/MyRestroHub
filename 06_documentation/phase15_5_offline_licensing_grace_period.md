# Phase 15.5: Offline Licensing Grace Period & Resilience Report

## 1. 14-Day Offline Grace Period Protocol

1. **Heartbeat Attempt**: When internet connectivity is available, [`CloudSyncWorker`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/sync/CloudSyncWorker.java) sends a license heartbeat ping to the Cloud Backend.
2. **Offline Outage Handling**: During internet outages, Android clients allow up to **14 consecutive days** of full offline billing operations without blocking POS sales or kitchen KDS slips.
3. **Grace Period Expiry**: If 14 days elapse without internet connectivity, the app displays a soft notification warning the owner to connect briefly to verify license status.
4. **Data Protection**: Subscription expiry or grace period warnings NEVER delete or reset local restaurant data.
