# Phase 14.3: Release Build QA & Regression Test Results

## 1. Executive Summary

The minified and signed release APK (`app-release.apk`) was verified across all core user journeys, data persistence models, PDF generation, and SAF backup/restore workflows.

---

## 2. Release QA Test Matrix

| # | Test Scenario | Release APK Result | Verification Notes |
|---|---|---|---|
| 1 | **Release APK Build** | **PASS** | Built cleanly via `gradle_build("app:assembleRelease")`. |
| 2 | **Release Signing Verification** | **PASS** | Signed with `smartresto_release_key` PKCS12 keystore. |
| 3 | **App Startup & Navigation** | **PASS** | Launch launcher, Dashboard, and SmartResto Hub without R8 reflection crashes. |
| 4 | **POS Checkout & Invoices** | **PASS** | Completed Cash, UPI, and Udhar bills saved to `OrderRepository` and `FinanceRepository`. |
| 5 | **Cashbook & Expense Logging** | **PASS** | Daily cash drawer totals and expense outflows calculated accurately. |
| 6 | **Inventory Stock Deduction** | **PASS** | Raw material stock increases on purchase entry and deducts on POS checkout. |
| 7 | **Staff Attendance & Slips** | **PASS** | Attendance logs, salary slips, and permission flags functional. |
| 8 | **Room Check-In & Events** | **PASS** | Hotel room check-in/out and banquet event bookings persist. |
| 9 | **SAF Backup Export & Restore** | **PASS** | ZIP export and atomic SAF restore verified without R8 model obfuscation issues. |
| 10 | **PDF Generation & Sharing** | **PASS** | Native PDF bills, GST reports, and Digital Menu QR standees export cleanly. |
| 11 | **Thermal Printer Hardware** | **NOT TESTED** | Physical Bluetooth/USB ESC/POS hardware connection requires physical hardware. |
| 12 | **Persistence Across Restart** | **PASS** | `AtomicFileUtil` preserves 100% data across app force-stops and device restarts. |
