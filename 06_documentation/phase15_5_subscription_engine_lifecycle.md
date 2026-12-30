# Phase 15.5: Subscription Engine & License Lifecycle Protocol

## 1. Subscription Tiers & Entitlements

| Tier Name | Price (Annual) | Device Limit | Entitlements & Capabilities |
|---|---|---|---|
| **Resto Lite** | ₹ 2,999 / yr | 1 Device | Single-device POS billing, basic reports |
| **Resto Pro** | ₹ 3,999 / yr | 3 Devices | POS billing, LAN KDS, stock inventory, staff khata |
| **Resto Max** | ₹ 6,999 / yr | 10 Devices | Multi-terminal POS/KDS, hotel rooms, banquet events, CA GSTR reports |
| **Resto Ultra** | ₹ 9,999 / yr | Unlimited | Multi-branch chain, cloud web ordering API, dedicated SLA support |

---

## 2. Server-Verified Subscription Verification

* **Rule**: Payment status and subscription expiry date are verified **server-side** by Spring Boot backend API `GET /v1/subscription/verify`.
* **Tamper Protection**: Subscription claims are signed with RSA256 private key and cached in Android EncryptedSharedPreferences.
