# Phase 15.1: Hybrid Offline-First Architecture Proposal

## 1. Architecture Overview

The commercial SmartResto platform utilizes a **3-tier Hybrid Architecture**:
1. **Android POS/KDS Client** (Offline-First Local SQLite Database)
2. **Local Restaurant LAN Gateway** (Real-time Local Network Multi-Device Sync during Internet Outages)
3. **Cloud SaaS Platform** (Spring Boot 3 + PostgreSQL + WebSockets + Super Admin Portal)

```
 [ Android POS Tablet A ]      [ Android KDS Tablet B ]
            \                             /
             \ (Local Wi-Fi / WebSockets) /
              v                          v
         +------------------------------------+
         |   Local Restaurant LAN Gateway     | (Mini PC / Beelink Linux Docker)
         +------------------------------------+
                          |
                          | (Async Delta Sync over HTTPS)
                          v
         +------------------------------------+
         |    Cloud Platform (Spring Boot)    |
         |  PostgreSQL DB + Super Admin Portal|
         +------------------------------------+
```

---

## 2. Tier Specifications

### Tier A: Android Client
* **Tech Stack**: Java 17, Android SDK API 36, Room SQLite Database, WorkManager for background sync.
* **Capabilities**: 100% offline billing, local order creation, cashbook management, instant UI response.

### Tier B: Local Restaurant LAN Gateway
* **Deployment Choice**: Dedicated Mini PC (Intel N100 / Beelink, Ubuntu Linux, Docker container).
* **Rationale & Trade-off Evaluation**:

| Option | Pros | Cons | Recommendation |
|---|---|---|---|
| **1. Dedicated Mini PC (Intel N100)** | Ultra-reliable (24/7 uptime), $130 cost, handles 2-20 devices easily, zero OS sleep issues | Requires low-cost hardware purchase ($130) | **RECOMMENDED FOR COMMERCIAL MVP** |
| **2. Existing Restaurant Windows PC** | Reuses existing hardware | Subject to Windows updates, sleep modes, virus issues | Secondary Supported Option |
| **3. Android POS Tablet as Server** | Zero extra hardware | Android OS kills background services; battery swelling risk | Not Recommended for Multi-device |
| **4. Cloud-Only (No LAN Server)** | Zero hardware setup | Fails completely during internet outages (common in India) | Not Recommended for Multi-device |

### Tier C: Cloud Platform & Backend
* **Tech Stack**: Java 21, Spring Boot 3.3, PostgreSQL 16 (Multi-Tenant Schema / RLS), WebSockets (STOMP), Docker, Kubernetes.
* **Capabilities**: Multi-tenant data consolidation, central analytics, web ordering API integration.

### Tier D: Super Admin Portal
* **Tech Stack**: React.js / Vue.js + Tailwind CSS.
* **Capabilities**: Platform metrics, tenant onboarding, subscription billing, account suspension/reactivation, system logs.
