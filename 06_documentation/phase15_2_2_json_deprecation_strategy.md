# Phase 15.2.2: Legacy JSON Deprecation & Migration Strategy Report

## 1. Executive Summary

With Phase 15.2.2 completed, Room SQLite database (`smartresto_database.db`) is the **single authoritative source of truth** for all live application reads and writes. Legacy JSON files in `context.getFilesDir()` are no longer modified during standard business operations.

---

## 2. Legacy JSON Roles & Restrictive Scope

Legacy JSON files are strictly restricted to the following passive support functions:
1. **One-Time Initial Import**: [`JsonToRoomMigrator.java`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/app/src/main/java/com/smartresto/personal/database/JsonToRoomMigrator.java) reads legacy JSON files upon first app launch to populate Room DB tables.
2. **SAF Backup Restore Compatibility**: Restoring a legacy ZIP backup containing JSON store files resets `room_migration_v1_done` to `false`, triggering `JsonToRoomMigrator` to re-populate Room DB transactionally.
3. **Permanent Offline Backup**: Original legacy JSON files in `context.getFilesDir()` remain untouched as fail-safe fallback copies.
