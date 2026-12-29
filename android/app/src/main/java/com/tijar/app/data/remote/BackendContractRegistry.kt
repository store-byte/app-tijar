package com.tijar.app.data.remote

/**
 * Authoritative registry of Supabase object names referenced in the TIJAR specification.
 *
 * Audit status:
 * - [FUNCTION_GRANTS_AUDIT_COMPLETE] is true: the Function Grants result has been reviewed.
 *   All 18 client RPCs below are explicitly granted EXECUTE to `authenticated`.
 *   The 4 remaining functions from the 22-function inventory are NOT granted to
 *   `authenticated` and are tracked in [triggerFunctionsPendingSecurityReview] only.
 * - [SCHEMA_AUDIT_COMPLETE] remains false until exact table columns, constraints,
 *   RLS policies, trigger definitions, and full RPC signatures/bodies are verified.
 *
 * Do NOT invoke RPCs or guess column names prior to completing the schema/signature audit.
 * Do NOT grant EXECUTE to `authenticated` for functions in [triggerFunctionsPendingSecurityReview].
 */
object BackendContractRegistry {
    const val SCHEMA_AUDIT_COMPLETE = false
    const val FUNCTION_GRANTS_AUDIT_COMPLETE = true

    val knownTables: Set<String> = setOf(
        "businesses",
        "profiles",
        "categories",
        "products",
        "stock_movements",
        "customers",
        "suppliers",
        "sales",
        "sale_items",
        "purchases",
        "purchase_items",
        "customer_debts",
        "debt_payments",
        "supplier_debts",
        "supplier_debt_payments",
        "expense_categories",
        "expenses",
        "income_entries",
        "recurring_expense_templates"
    )

    val knownViews: Set<String> = setOf(
        "customer_debt_balances",
        "supplier_debt_balances"
    )

    /**
     * All 18 client RPC functions confirmed granted EXECUTE to `authenticated`.
     * Exact parameter names, types, defaults, and return payloads remain unverified
     * until full RPC signatures and function bodies are documented.
     */
    val authenticatedExecutableRpcs: Set<String> = setOf(
        "adjust_stock",
        "archive_product",
        "create_expense",
        "create_product",
        "create_purchase",
        "create_recurring_expense",
        "create_sale",
        "delete_expense",
        "delete_product",
        "delete_recurring_expense",
        "generate_recurring_expenses",
        "pay_customer_debt",
        "pay_supplier_debt",
        "restore_product",
        "toggle_recurring_expense",
        "update_expense",
        "update_product",
        "update_recurring_expense"
    )

    /**
     * The 4 functions present in the 22-function inventory that did NOT appear in the
     * `authenticated` Function Grants result. They appear to be trigger-related functions.
     *
     * Keep their current database privileges unchanged (do NOT grant EXECUTE to clients)
     * and flag them for trigger-function security review once full definitions are inspected.
     */
    val triggerFunctionsPendingSecurityReview: Set<String> = setOf(
        "apply_stock_movement",
        "handle_new_user",
        "rls_auto_enable",
        "set_updated_at"
    )
}
