# Phase 15.1: Commercial Product Gap Assessment

## 1. Executive Summary

While the existing workspace application provides a complete, robust, 100% offline-first single-device POS system, transforming it into a commercial multi-restaurant SaaS product requires addressing key architectural and operational gaps.

---

## 2. Key Architectural Gaps

| Area | Current Single-Device Baseline | Commercial Multi-Tenant Product Target | Required Transformation |
|---|---|---|---|
| **Data Storage** | Flat JSON files (`context.getFilesDir()`) | Relational SQLite (Room DB) locally + PostgreSQL on Cloud | Migrate JSON singletons to Room SQLite DB with relational schema |
| **Multi-Tenancy** | Single implicit local data context | Multi-tenant isolation (`restaurant_id` & `tenant_id`) | Add tenant IDs to all DB entities; enforce RLS in Spring Boot backend |
| **Multi-Device Support** | Single standalone tablet operation | Multiple POS billing tablets + KDS kitchen screens per restaurant | Local LAN Gateway server for real-time WebSocket order broadcasting |
| **Cloud Synchronization** | Zero cloud connection (100% offline) | Asynchronous background delta synchronization | Offline sync queue (`SyncQueueEntity`) + Spring Boot REST APIs |
| **Authentication** | Local PIN / mock OTP login | Centralized OAuth2 / JWT authentication | JWT tokens signed with RSA256; device pairing & token refresh |
| **Super Admin** | None | Centralized platform management web portal | Spring Boot + React/Angular web portal for subscription & tenant control |
| **Printing** | PDF export & share preview | Thermal ESC/POS hardware printing over Bluetooth/LAN | Native ESC/POS driver integration for raw thermal printers |

---

## 3. Detailed Feature Gap Analysis

1. **Multi-Terminal KDS & Order Routing**:
   * *Current*: KDS runs on the same device or relies on local storage re-reading.
   * *Target*: Orders submitted on POS Tablet A broadcast instantly over local Wi-Fi to Kitchen Tablet B.
2. **Centralized Super Admin & Subscription Control**:
   * *Current*: Static subscription UI displaying `Resto Pro Plan (Active)`.
   * *Target*: Real subscription billing engine with 14-day offline grace period heartbeat verification.
3. **Multi-Location Inventory & Supplier Network**:
   * *Current*: Local inventory per device.
   * *Target*: Centralized supplier purchase catalog and central warehouse stock transfer.
