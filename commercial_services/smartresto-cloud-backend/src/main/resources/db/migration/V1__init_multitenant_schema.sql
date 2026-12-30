-- PostgreSQL Multi-Tenant Database Schema with Row-Level Security (RLS)

CREATE TABLE IF NOT EXISTS tenants (
    tenant_id UUID PRIMARY KEY,
    restaurant_name VARCHAR(255) NOT NULL,
    owner_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20) NOT NULL,
    subscription_plan VARCHAR(50) DEFAULT 'PRO_PLAN',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cloud_bill_invoices (
    id UUID PRIMARY KEY,
    restaurant_id UUID NOT NULL,
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    invoice_no VARCHAR(50) NOT NULL,
    customer_name VARCHAR(100),
    customer_phone VARCHAR(20),
    subtotal NUMERIC(12,2) NOT NULL,
    tax_gst NUMERIC(12,2) NOT NULL,
    grand_total NUMERIC(12,2) NOT NULL,
    payment_mode VARCHAR(20) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Enable Row-Level Security on Invoices Table
ALTER TABLE cloud_bill_invoices ENABLE ROW LEVEL SECURITY;

-- Row-Level Security Policy for Strict Tenant Isolation
CREATE POLICY tenant_isolation_policy ON cloud_bill_invoices
    FOR ALL
    USING (tenant_id = NULLIF(current_setting('app.current_tenant_id', true), '')::uuid);