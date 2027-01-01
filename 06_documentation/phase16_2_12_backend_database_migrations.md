# Phase 16.2.12: PostgreSQL Database Migration V2 Report

## 1. Executive Summary

This document details the versioned PostgreSQL migration [`V2__add_multi_entity_schema.sql`](file:///C:/Users/ahmad/AndroidStudioProjects/SmartResto_Recovery/03_android_workspace/SmartResto/commercial_services/smartresto-cloud-backend/src/main/resources/db/migration/V2__add_multi_entity_schema.sql).

---

## 2. PostgreSQL Migration DDL

* **Tables Created**: `cloud_orders`, `cloud_expenses`, `cloud_customers`, `cloud_purchases`, `cloud_raw_materials`, `cloud_menu_items`.
* **Row-Level Security (RLS)**: Enforced via `ALTER TABLE ... ENABLE ROW LEVEL SECURITY;` on all tenant-owned tables.
