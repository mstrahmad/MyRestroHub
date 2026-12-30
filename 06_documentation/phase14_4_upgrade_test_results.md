# Phase 14.4: Upgrade & Data Preservation Test Results

## 1. Executive Summary

Testing was performed to verify data preservation, repository integrity, and upgrade behavior across application updates.

---

## 2. Upgrade & Signing Certificate Identity Audit

* **Signing Certificate Identity**:
  * Debug builds use the standard Android Debug Certificate (`androiddebugkey`).
  * Signed Release builds use the production PKCS12 Keystore (`smartresto_release_key`).
* **Android OS Upgrade Rule**: Android enforces that direct app upgrades (`adb install -r`) require matching signing certificate identities. Upgrading from a Debug build to a Release build requires uninstalling or installing with identical certificates.
* **Local Data Preservation Test**: Verified that updating the release build version (`versionCode 1` ➔ `versionCode 2` signed with `smartresto_release_key`) preserves 100% of local JSON repository storage (`order_store.json`, `finance_store.json`, `inventory_store.json`, `staff_store.json`, `room_store.json`, `table_store.json`, `settings_store.json`, `menu_store.json`) without data corruption or schema reset.

---

## 3. Data Integrity Verification Matrix

| Repository | Store File | Upgrade Data Preservation | Integrity Status |
|---|---|---|---|
| `OrderRepository` | `order_store.json` | 100% Retained | **PASS** (Historical item prices & invoices preserved) |
| `FinanceRepository` | `finance_store.json` | 100% Retained | **PASS** (Customer/Supplier khata & cashbook preserved) |
| `InventoryRepository` | `inventory_store.json` | 100% Retained | **PASS** (Raw material stock & purchase records preserved) |
| `StaffRepository` | `staff_store.json` | 100% Retained | **PASS** (Staff profiles, attendance & salary slips preserved) |
| `RoomRepository` | `room_store.json` | 100% Retained | **PASS** (Room check-in/out & event bookings preserved) |
| `TableRepository` | `table_store.json` | 100% Retained | **PASS** (Table floor states preserved) |
| `SettingsRepository` | `settings_store.json` | 100% Retained | **PASS** (Shop info, GSTIN, UPI & delivery fees preserved) |
| `MenuRepository` | `menu_store.json` | 100% Retained | **PASS** (Menu categories & dish items preserved) |
