# Phase 15.2: Entity Relationships & Data Mapping

## 1. Entity Mapping Matrix (8 Repositories ➔ 22 Room Entities)

| Repository | Legacy JSON Store | Room Entities Created | Primary Key Strategy |
|---|---|---|---|
| `MenuRepository` | `menu_store.json` | `MenuCategoryEntity`, `MenuItemEntity` | UUID string `id` |
| `OrderRepository` | `order_store.json` | `OrderEntity`, `OrderItemEntity`, `InvoiceEntity`, `InvoiceItemEntity` | UUID `orderId`, `invoiceNo` string |
| `FinanceRepository` | `finance_store.json` | `CustomerEntity`, `LedgerTransactionEntity`, `CashbookEntryEntity`, `ExpenseEntity` | UUID string `id` |
| `InventoryRepository` | `inventory_store.json` | `RawMaterialEntity`, `StockLogEntity`, `PurchaseRecordEntity`, `PurchaseItemEntity` | UUID string `id`, `purchaseId` |
| `StaffRepository` | `staff_store.json` | `StaffMemberEntity`, `StaffAttendanceEntity`, `StaffTransactionEntity`, `DeliveryRiderEntity` | UUID string `id` |
| `RoomRepository` & `TableRepository` | `room_store.json`, `table_store.json` | `RoomEntity`, `TableEntity`, `EventEntity` | UUID string `id` |
| `SettingsRepository` | `settings_store.json` | `AppSettingsEntity` | Primary Key `"default_settings"` |

---

## 2. Relational Links & Primary Key Consistency

```
[ MenuCategoryEntity ] (1) <---> (N) [ MenuItemEntity ]

[ OrderEntity ] (1) <---> (N) [ OrderItemEntity ]

[ InvoiceEntity ] (1) <---> (N) [ InvoiceItemEntity ]

[ CustomerEntity ] (1) <---> (N) [ LedgerTransactionEntity ]

[ PurchaseRecordEntity ] (1) <---> (N) [ PurchaseItemEntity ]

[ StaffMemberEntity ] (1) <---> (N) [ StaffAttendanceEntity / StaffTransactionEntity ]
```

* All primary keys use stable 128-bit UUID strings, eliminating auto-increment collisions during multi-device synchronization.
