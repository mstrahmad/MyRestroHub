# Phase 14.2: Backup & Restore Architecture Report

## 1. Executive Summary

A complete, user-controlled local Backup & Restore facility has been implemented using Android's native Storage Access Framework (SAF). Restaurant owners can export full ZIP backups of all restaurant data and restore backups atomically with automatic safety rollback.

---

## 2. Backup Archive Specification

* **Storage Format**: Standard ZIP Archive (`application/zip`)
* **Storage Access API**: Android SAF (`Intent.ACTION_CREATE_DOCUMENT` & `Intent.ACTION_OPEN_DOCUMENT`)
* **Archive Structure**:
  * `backup_manifest.json`: Versioned manifest containing `backupVersion`, `applicationId`, `appVersion`, `timestampMs`, `dateStr`, and individual repository file sizes & SHA-256 checksums.
  * `data/order_store.json`
  * `data/finance_store.json`
  * `data/inventory_store.json`
  * `data/staff_store.json`
  * `data/room_store.json`
  * `data/table_store.json`
  * `data/settings_store.json`
  * `data/menu_store.json`

---

## 3. Validation & Safe Restore Workflow

1. **Pre-Restore Manifest & SHA-256 Checksum Validation**:
   * Reads `backup_manifest.json` from the target ZIP stream.
   * Verifies `applicationId` matches `com.smartresto.personal`.
   * Calculates SHA-256 hash for each repository file in `data/` and verifies 100% integrity against the manifest.
   * Path Traversal Protection: Rejects zip entries containing `..` or absolute paths.
2. **Safety Backup**: Copies current repository JSON files into `context.getCacheDir()/safety_backup` before modifying local data.
3. **Coordinated Atomic Restore**: Atomically overwrites all 8 repository JSON files using `AtomicFileUtil.writeString`.
4. **Automatic Safety Rollback**: If an exception occurs during extraction, original data is automatically restored from `safety_backup/`, ensuring zero data loss.
5. **UI Confirmation**: [`BackupRestoreActivity`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/BackupRestoreActivity.java) presents a user confirmation dialog prior to executing restore.
