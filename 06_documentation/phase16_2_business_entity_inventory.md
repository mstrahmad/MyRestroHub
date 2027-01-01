# Phase 16.2: Business Entity Inventory Report

## 1. Executive Summary

This report catalogues all 23 Room entities and 8 repositories managed by SmartResto.

---

## 2. Entity Inventory & Synchronization Mapping

* **Sales & Billing**: `OrderEntity`, `OrderItemEntity`, `InvoiceEntity`, `InvoiceItemEntity` ➔ Synced via `entityType="INVOICE"`.
* **Finance**: `CustomerEntity`, `LedgerTransactionEntity`, `CashbookEntryEntity`, `ExpenseEntity` ➔ Synced via `entityType="EXPENSE"` & `entityType="CUSTOMER"`.
* **Inventory**: `RawMaterialEntity`, `StockLogEntity`, `PurchaseRecordEntity`, `PurchaseItemEntity` ➔ Synced via `entityType="PURCHASE"` & `entityType="RAW_MATERIAL"`.
* **Staff & Riders**: `StaffMemberEntity`, `StaffAttendanceEntity`, `StaffTransactionEntity`, `DeliveryRiderEntity` ➔ Synced via `entityType="STAFF"`.
* **Rooms & Tables**: `RoomEntity`, `TableEntity`, `EventEntity` ➔ Synced via `entityType="HOTEL_ROOM"` & `entityType="TABLE"`.
* **Menu**: `MenuCategoryEntity`, `MenuItemEntity` ➔ Synced via `entityType="MENU_ITEM"`.
* **Settings**: `AppSettingsEntity` ➔ Synced via `entityType="APP_SETTINGS"`.
* **Sync Queue**: `SyncQueueEntity` ➔ Internal Room queue for WorkManager delta sync.
