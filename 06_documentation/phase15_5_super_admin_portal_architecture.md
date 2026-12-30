# Phase 15.5: Super Admin Web Portal Architecture Report

## 1. Executive Summary

Phase 15.5 specifies the centralized platform administration web portal for platform owners to onboard new restaurant tenants, manage subscription billing, monitor system health, and control device entitlements.

---

## 2. Portal Component Specifications

```
 [ Super Admin Web Portal ] (React.js + Tailwind CSS)
            |
            | (HTTPS REST APIs / OAuth2 JWT - Role: SUPER_ADMIN)
            v
 [ Spring Boot Cloud Backend ]
            |
            v
 [ PostgreSQL Multi-Tenant DB ]
```

* **Frontend Stack**: React.js / TypeScript, Tailwind CSS, Recharts for analytics.
* **Backend Authorization**: Secured with `ROLE_SUPER_ADMIN` JWT claims.
* **Capabilities**:
  * Tenant Onboarding & Restaurant Branch Provisioning.
  * Subscription Plan Assignment (Lite ₹2,999, Pro ₹3,999, Max ₹6,999, Ultra ₹9,999).
  * License Key Activation / Suspension.
  * Platform Analytics & Real-Time System Health Monitoring.
