# Phase 12: Remediation Plan & Gap Closure

## 1. Executive Summary

Based on the Phase 11 audit, 26 activities were fully reconstructed, 7 were partially consolidated, 7 were simulated due to cloud backends, and 4 secondary activities were missing. 

Phase 12 closes the remaining reconstruction gaps by creating dedicated activities and layouts for the missing modules (`EventManagementActivity`, `RoomHistoryActivity`, `TutorialsActivity`, `WebPolicyActivity`), enhancing partially consolidated activities (`RawMaterialActivity`, `SupplierDetailActivity`, `StaffKhataActivity`, `GstReportActivity`, `PosSettingsActivity`), and linking them directly into the SmartResto Hub navigation without breaking any working Task 1–10 features.

---

## 2. Prioritized Remediation Targets

| # | Original Activity | Target File | Action / Correction | Priority | Verification Method |
|---|---|---|---|---|---|
| 1 | `EventManagementActivity` | `EventManagementActivity.java` / `activity_event_management.xml` | Reconstruct Banquet & Event Booking Manager with event date, guest count, package price, and advance payment tracking | High | Open from Hub ➔ Book Event ➔ Verify Persistence |
| 2 | `RoomHistoryActivity` | `RoomHistoryActivity.java` / `activity_room_history.xml` | Reconstruct historical room reservation log viewer listing completed stay records | High | Open from Room Management ➔ Verify historical room stays |
| 3 | `GstReportActivity` | `GstReportActivity.java` / `activity_gst_report.xml` | Reconstruct dedicated GSTR-1 & GSTR-3B tax calculation and filing summary screen | High | Open from Reports ➔ Verify GST tax math |
| 4 | `PosSettingsActivity` | `PosSettingsActivity.java` / `activity_pos_settings.xml` | Reconstruct dedicated POS layout, quick parcel toggle, and receipt customization settings | Medium | Open from Settings Hub ➔ Update POS options |
| 5 | `TutorialsActivity` | `TutorialsActivity.java` / `activity_tutorials.xml` | Reconstruct SmartResto Video Guides and user manual hub with topic list | Medium | Open from Hub ➔ View Tutorial items |
| 6 | `WebPolicyActivity` | `WebPolicyActivity.java` / `activity_web_policy.xml` | Reconstruct Privacy Policy, Terms of Service, and EULA agreement viewer | Medium | Open from Settings Hub ➔ View Terms text |
| 7 | `RawMaterialActivity` | `RawMaterialActivity.java` / `activity_raw_material.xml` | Reconstruct dedicated Raw Material Manager screen extending `InventoryRepository` | Medium | Open from Inventory ➔ Verify stock updates |
| 8 | `SupplierDetailActivity` | `SupplierDetailActivity.java` | Create dedicated alias activity wrapping `CustomerDetailActivity` in `SUPPLIER` mode | Low | Open from Khata ➔ Verify supplier transactions |
| 9 | `StaffKhataActivity` | `StaffKhataActivity.java` | Create dedicated alias activity wrapping `StaffDetailActivity` | Low | Open from Staff Hub ➔ Verify staff salary ledger |

---

## 3. Implementation Plan

1. Reconstruct missing layouts (`activity_event_management.xml`, `activity_room_history.xml`, `activity_gst_report.xml`, `activity_pos_settings.xml`, `activity_tutorials.xml`, `activity_web_policy.xml`, `activity_raw_material.xml`).
2. Write activity classes in `com.smartresto.personal`.
3. Register all new activities in `app/src/main/AndroidManifest.xml`.
4. Update `DashboardActivity.java` and `SettingsHubActivity.java` to expose navigation options.
5. Verify build with `app:assembleDebug`.
