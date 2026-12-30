# Phase 15.4: PostgreSQL Multi-Tenant Schema & RLS Security

## 1. Multi-Tenant Table Schema

Every cloud table contains metadata columns (`id`, `restaurant_id`, `tenant_id`, `created_at`, `updated_at`, `version`, `deleted_at`).

```sql
CREATE TABLE cloud_bill_invoices (
    id UUID PRIMARY KEY,
    restaurant_id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    invoice_no VARCHAR(50) NOT NULL,
    customer_name VARCHAR(100),
    grand_total NUMERIC(12,2) NOT NULL,
    payment_mode VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- PostgreSQL Row-Level Security (RLS) Policy
ALTER TABLE cloud_bill_invoices ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_policy ON cloud_bill_invoices
    USING (tenant_id = NULLIF(current_setting('app.current_tenant_id', true), '')::uuid);
```

---

## 2. Server-Enforced Tenant Isolation

1. Client requests DO NOT supply `tenant_id` parameters in request bodies.
2. Spring Boot `TenantInterceptor` decodes the signed JWT access token (`X-Tenant-ID` claim).
3. The DB session sets `SET LOCAL app.current_tenant_id = 'tenant-uuid'`, guaranteeing zero cross-tenant data leaks.
