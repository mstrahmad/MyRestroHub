# Phase 15.1: Commercial Implementation Roadmap

## 1. Executive Roadmap Overview

This roadmap details the phased transition of SmartResto from the single-device offline baseline to a multi-tenant, multi-device commercial platform.

```
Phase 15.1 (Done) ➔ Phase 15.2 (SQLite Migration) ➔ Phase 15.3 (LAN Gateway & Multi-Device KDS) ➔ Phase 15.4 (Spring Boot Cloud & Sync Engine) ➔ Phase 15.5 (Super Admin Portal & MVP Launch)
```

---

## 2. Phase-by-Phase Roadmap Specifications

### Phase 15.2: Local SQLite (Room DB) Architecture Migration
* **Objective**: Replace flat JSON repositories with Room SQLite relational database.
* **Technical Scope**: Define Room Entities (`OrderEntity`, `InvoiceEntity`, `CustomerEntity`, `MaterialEntity`, `StaffEntity`), DAOs, Database Migrations, and JSON importer.
* **Dependencies**: None.
* **Estimated Complexity**: Medium.

### Phase 15.3: Local LAN Gateway & Multi-Terminal POS/KDS Sync
* **Objective**: Enable real-time order broadcasting between multiple Android POS tablets and Kitchen KDS tablets over local Wi-Fi without internet.
* **Technical Scope**: Embedded WebSocket/HTTP server running on Mini PC LAN Gateway container; local network discovery (mDNS / NSD); real-time KOT order push.
* **Dependencies**: Phase 15.2.
* **Estimated Complexity**: High.

### Phase 15.4: Spring Boot 3 Cloud Backend & Sync Engine
* **Objective**: Multi-tenant cloud backend with REST APIs, OAuth2 JWT security, and background delta sync engine.
* **Technical Scope**: Spring Boot 3.3, Java 21, PostgreSQL 16 (RLS), JWT auth, WorkManager sync queue on Android.
* **Dependencies**: Phase 15.2, Phase 15.3.
* **Estimated Complexity**: High.

### Phase 15.5: Super Admin Web Portal & MVP Commercial Rollout
* **Objective**: Centralized platform management web portal and commercial release rollout.
* **Technical Scope**: React.js / Vue.js web portal, tenant management, subscription plans, platform monitoring, production APK signing.
* **Dependencies**: Phase 15.4.
* **Estimated Complexity**: Medium.
