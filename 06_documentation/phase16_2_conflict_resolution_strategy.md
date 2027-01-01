# Phase 16.2: Conflict Resolution Strategy Report

## 1. Executive Summary

This report specifies the conflict detection and resolution policies across financial and operational entities.

---

## 2. Conflict Policies

* **Financial Records**: Last-Write-Wins (LWW) is **STRICTLY PROHIBITED** for invoices, cashbook entries, and expenses. Financial records are append-only. Reversals or adjustments generate distinct delta records (`REFUND`, `REVERSAL`).
* **Menu & Settings**: Server-defined timestamps take precedence over local offline edits.
