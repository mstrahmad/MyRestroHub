-- PostgreSQL Multi-Tenant Database Schema Expansion (Phase 16.2.12)
-- Enables Row-Level Security (RLS) on all multi-tenant entity tables

CREATE TABLE IF NOT EXISTS cloud_orders (
    id VARCHAR(36) PRIMARY KEY,
    restaurant_id VARCHAR(36) NOT NULL,
    tenant_id VARCHAR(36) NOT NULL,
    kot_no VARCHAR(50),
    table_key VARCHAR(50),
    order_type VARCHAR(50),
    status VARCHAR(50),
    total_amount NUMERIC(12,2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cloud_expenses (
    id VARCHAR(36) PRIMARY KEY,
    tenant_id VARCHAR(36) NOT NULL,
    date_str VARCHAR(20),
    category VARCHAR(100),
    amount NUMERIC(12,2) NOT NULL,
    payment_mode VARCHAR(50),
    note VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cloud_customers (
    id VARCHAR(36) PRIMARY KEY,
    tenant_id VARCHAR(36) NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    party_type VARCHAR(50) DEFAULT 'CUSTOMER',
    opening_balance NUMERIC(12,2) DEFAULT 0.00,
    current_balance NUMERIC(12,2) DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cloud_purchases (
    purchase_id VARCHAR(36) PRIMARY KEY,
    tenant_id VARCHAR(36) NOT NULL,
    supplier_name VARCHAR(100),
    bill_no VARCHAR(50),
    date_str VARCHAR(20),
    grand_total NUMERIC(12,2) NOT NULL,
    paid_amount NUMERIC(12,2) NOT NULL,
    due_amount NUMERIC(12,2) NOT NULL,
    payment_mode VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cloud_raw_materials (
    id VARCHAR(36) PRIMARY KEY,
    tenant_id VARCHAR(36) NOT NULL,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    quantity NUMERIC(12,2) DEFAULT 0.00,
    unit VARCHAR(20) DEFAULT 'pcs',
    cost_per_unit NUMERIC(12,2) DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cloud_menu_items (
    id VARCHAR(36) PRIMARY KEY,
    tenant_id VARCHAR(36) NOT NULL,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    price NUMERIC(12,2) NOT NULL,
    in_stock BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Enable RLS on all tenant tables
ALTER TABLE cloud_orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE cloud_expenses ENABLE ROW LEVEL SECURITY;
ALTER TABLE cloud_customers ENABLE ROW LEVEL SECURITY;
ALTER TABLE cloud_purchases ENABLE ROW LEVEL SECURITY;
ALTER TABLE cloud_raw_materials ENABLE ROW LEVEL SECURITY;
ALTER TABLE cloud_menu_items ENABLE ROW LEVEL SECURITY;