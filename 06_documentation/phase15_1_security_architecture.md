# Phase 15.1: Commercial Security & Compliance Architecture

## 1. Authentication & Session Management

* **Token Architecture**: Dual-token OAuth2 / JWT framework signed with RSA256 private key.
  * Access Token: Short-lived (15 minutes), contains `user_id`, `restaurant_id`, `tenant_id`, and `roles`.
  * Refresh Token: Long-lived (30 days), stored securely in Android EncryptedSharedPreferences.
* **Device Pairing & Revocation**: Every POS/KDS tablet generates a local 2048-bit RSA key pair during initial pairing with the Local Gateway and Cloud. The Super Admin / Owner can revoke device access instantly from the web portal.

---

## 2. Role-Based Access Control (RBAC) Hierarchy

1. `SUPER_ADMIN`: Complete platform access across all restaurant tenants.
2. `RESTAURANT_OWNER`: Full administrative access to single tenant's analytics, pricing, staff, and financial ledgers.
3. `STORE_MANAGER`: POS billing, stock management, room check-in, and staff attendance.
4. `CASHIER`: POS order creation, bill printing, and payment collection.
5. `WAITER`: Table order taking and KOT print only.
6. `KITCHEN_STAFF`: KDS order status transitions (`COOKING` ➔ `READY`).

---

## 3. Local Data Security & Compliance

* **Database Encryption**: SQLite database encrypted using SQLCipher (`256-bit AES`).
* **Offline Subscription Grace Period**: Allows 14 days of offline operation without cloud heartbeat before prompting local owner verification.
* **Indian GST Compliance**: Retains immutable sales invoices, CGST/SGST tax logs, and customer/supplier khata ledgers for a minimum of 6 years in accordance with Indian tax audit standards.
