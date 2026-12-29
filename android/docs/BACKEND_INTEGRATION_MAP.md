# TIJAR — Backend Integration Mapping & Audit Status

> **Audit Status:**
> - **Function Grants Audit: COMPLETE** (all 22 inventory functions accounted for: 18 granted `EXECUTE` to `authenticated`, 4 trigger-related functions excluded from `authenticated` grants and flagged for security review).
> - **Schema & RPC Contract Audit: PENDING** (exact table columns, constraints, RLS policies, trigger definitions, view definitions, and full RPC signatures/bodies are still required before Phase 3 business-data implementation).
>
> Per project rules:
> - **Zero column names** have been invented.
> - **Zero RPC parameter names or JSON response schemas** have been invented.
> - **Zero database modifications, migrations, or privilege changes** have been made.

---

## 1. Confirmed Function Grants Inventory (22 Functions Total)

### A. Client RPCs Granted `EXECUTE` to `authenticated` (18/18 Confirmed)

| # | Function Name | Grant (`authenticated`) | Signature / Body Audit |
| :--- | :--- | :--- | :--- |
| 1 | `adjust_stock` | CONFIRMED (`EXECUTE`) | PENDING |
| 2 | `archive_product` | CONFIRMED (`EXECUTE`) | PENDING |
| 3 | `create_expense` | CONFIRMED (`EXECUTE`) | PENDING |
| 4 | `create_product` | CONFIRMED (`EXECUTE`) | PENDING |
| 5 | `create_purchase` | CONFIRMED (`EXECUTE`) | PENDING |
| 6 | `create_recurring_expense` | CONFIRMED (`EXECUTE`) | PENDING |
| 7 | `create_sale` | CONFIRMED (`EXECUTE`) | PENDING |
| 8 | `delete_expense` | CONFIRMED (`EXECUTE`) | PENDING |
| 9 | `delete_product` | CONFIRMED (`EXECUTE`) | PENDING |
| 10 | `delete_recurring_expense` | CONFIRMED (`EXECUTE`) | PENDING |
| 11 | `generate_recurring_expenses` | CONFIRMED (`EXECUTE`) | PENDING |
| 12 | `pay_customer_debt` | CONFIRMED (`EXECUTE`) | PENDING |
| 13 | `pay_supplier_debt` | CONFIRMED (`EXECUTE`) | PENDING |
| 14 | `restore_product` | CONFIRMED (`EXECUTE`) | PENDING |
| 15 | `toggle_recurring_expense` | CONFIRMED (`EXECUTE`) | PENDING |
| 16 | `update_expense` | CONFIRMED (`EXECUTE`) | PENDING |
| 17 | `update_product` | CONFIRMED (`EXECUTE`) | PENDING |
| 18 | `update_recurring_expense` | CONFIRMED (`EXECUTE`) | PENDING |

### B. Functions Absent From `authenticated` Grants (4/22 — Trigger Security Review)

These four functions appeared in the 22-function inventory but did **not** appear in the `authenticated` Function Grants result. They appear to be trigger-related functions.

| # | Function Name | Grant (`authenticated`) | Action / Status |
| :--- | :--- | :--- | :--- |
| 19 | `apply_stock_movement` | Not granted | **Do NOT modify grants.** Flagged for trigger-function security review (`SECURITY DEFINER`, `search_path`, calling trigger, `PUBLIC` ACL check). |
| 20 | `handle_new_user` | Not granted | **Do NOT modify grants.** Flagged for trigger-function security review (expected `auth.users` trigger, `SECURITY DEFINER`, `search_path`, `PUBLIC` ACL check). |
| 21 | `rls_auto_enable` | Not granted | **Do NOT modify grants.** Flagged for trigger-function security review (verify event trigger/scope and `PUBLIC` ACL). |
| 22 | `set_updated_at` | Not granted | **Do NOT modify grants.** Flagged for trigger-function security review (verify trigger bindings and `search_path`). |

> **Privilege Rule:** Do **not** grant `EXECUTE` or modify database privileges on these four functions. They must never be called directly from the Android client.

---

## 2. Module-to-Backend Mapping

| # | TIJAR Module | Named Tables | Named Views | Named Client RPCs (`EXECUTE` Confirmed) | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Authentication & Business Selection | `businesses`, `profiles` | — | *(none listed)* | Auth SDK ready; business queries `SCHEMA_AUDIT_PENDING` |
| 2 | Dashboard & Business Overview | `sales`, `purchases`, `products`, `expenses`, `income_entries` | `customer_debt_balances`, `supplier_debt_balances` | *(none listed)* | `SCHEMA_AUDIT_PENDING` |
| 3 | Products & Inventory | `categories`, `products`, `stock_movements` | — | `create_product`, `update_product`, `archive_product`, `restore_product`, `delete_product`, `adjust_stock` | `SCHEMA_AUDIT_PENDING` |
| 4 | Sales & Invoices | `sales`, `sale_items`, `customers`, `products` | — | `create_sale` | `SCHEMA_AUDIT_PENDING` |
| 5 | Purchases & Suppliers | `purchases`, `purchase_items`, `suppliers`, `products` | — | `create_purchase` | `SCHEMA_AUDIT_PENDING` |
| 6 | Customers & Customer Debts | `customers`, `customer_debts`, `debt_payments` | `customer_debt_balances` | `pay_customer_debt` | `SCHEMA_AUDIT_PENDING` |
| 7 | Supplier Debts & Payments | `suppliers`, `supplier_debts`, `supplier_debt_payments` | `supplier_debt_balances` | `pay_supplier_debt` | `SCHEMA_AUDIT_PENDING` |
| 8 | Expenses & Expense Categories | `expense_categories`, `expenses` | — | `create_expense`, `update_expense`, `delete_expense` | `SCHEMA_AUDIT_PENDING` |
| 9 | Recurring Expenses | `recurring_expense_templates`, `expenses` | — | `create_recurring_expense`, `update_recurring_expense`, `toggle_recurring_expense`, `delete_recurring_expense`, `generate_recurring_expenses` | `SCHEMA_AUDIT_PENDING` |
| 10 | Income Entries | `income_entries` | — | *(none listed)* | `SCHEMA_AUDIT_PENDING` |
| 11 | Financial & Inventory Reports / PDF | `sales`, `sale_items`, `purchases`, `purchase_items`, `products`, `expenses`, `income_entries` | `customer_debt_balances`, `supplier_debt_balances` | *(none listed)* | `SCHEMA_AUDIT_PENDING` |
| 12 | User Profile & Settings | `profiles`, `businesses` | — | *(none listed — local language/theme & Auth signOut ready)* | `READY` (local prefs + Auth) |

---

## 3. Remaining Blockers Before Phase 3 Implementation

1. **Full schema contract details not yet provided** — Exact column names, data types, numeric precision/scale, defaults, foreign keys, unique/check constraints, and indexes for all 19 tables are still unverified.
2. **Exact RPC signatures & function bodies not yet provided** — Parameter names, order, defaults, `SECURITY DEFINER` checks, `search_path`, ownership checks, stock-locking logic, error conditions, and JSON return shapes for all 18 RPCs must be verified before writing repository calls.
3. **Trigger-function security review** — Full bodies, trigger bindings (including `auth.users`), and `PUBLIC` ACL checks for `apply_stock_movement`, `handle_new_user`, `rls_auto_enable`, and `set_updated_at` remain pending review.
4. **RLS policies & view definitions** — Exact `USING` / `WITH CHECK` policies and `security_invoker` view options on `customer_debt_balances` and `supplier_debt_balances` remain unverified.
5. **Ambiguous operations (no named RPC listed):**
   - Business creation / switching / editing (`businesses`, `profiles`)
   - Category CRUD (`categories`)
   - Customer & Supplier CRUD (`customers`, `suppliers`)
   - Expense category CRUD (`expense_categories`)
   - Income entries CRUD (`income_entries`)
   - Sale cancellation / void / refund support
   - Recurring expense duplicate-period guard (`schedule_anchor_date` / unique constraint)
   - Server-side idempotency key support
6. **Build environment limitation** — Native Android compilation, unit tests, and runtime testing remain pending local Android Studio execution (no JDK, Gradle, Kotlin compiler, or Android SDK in this cloud container).
