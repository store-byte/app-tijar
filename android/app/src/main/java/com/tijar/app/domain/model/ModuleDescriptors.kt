package com.tijar.app.domain.model

import androidx.annotation.StringRes
import com.tijar.app.R

enum class ModuleAuditStatus {
    READY,
    SCHEMA_AUDIT_PENDING,
    GRANTS_AUDIT_PENDING
}

enum class TijarModuleId {
    AUTH_BUSINESS,
    DASHBOARD,
    PRODUCTS_INVENTORY,
    SALES_INVOICES,
    PURCHASES_SUPPLIERS,
    CUSTOMERS_DEBTS,
    SUPPLIER_DEBTS,
    EXPENSES_CATEGORIES,
    RECURRING_EXPENSES,
    INCOME_ENTRIES,
    REPORTS_PDF,
    PROFILE_SETTINGS
}

/**
 * Architectural descriptor mapping each TIJAR module to the Supabase object names
 * referenced by the project specification. Column names and RPC parameter signatures
 * remain intentionally unmapped until the real SQL schema export is audited.
 */
data class ModuleDescriptor(
    val id: TijarModuleId,
    @StringRes val titleResId: Int,
    @StringRes val descriptionResId: Int,
    val status: ModuleAuditStatus,
    val tables: List<String>,
    val views: List<String>,
    val rpcs: List<String>
)

object TijarModulesCatalog {
    val all: List<ModuleDescriptor> = listOf(
        ModuleDescriptor(
            id = TijarModuleId.AUTH_BUSINESS,
            titleResId = R.string.module_auth_business_title,
            descriptionResId = R.string.module_auth_business_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("businesses", "profiles"),
            views = emptyList(),
            rpcs = emptyList()
        ),
        ModuleDescriptor(
            id = TijarModuleId.DASHBOARD,
            titleResId = R.string.module_dashboard_title,
            descriptionResId = R.string.module_dashboard_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("sales", "purchases", "products", "expenses", "income_entries"),
            views = listOf("customer_debt_balances", "supplier_debt_balances"),
            rpcs = emptyList()
        ),
        ModuleDescriptor(
            id = TijarModuleId.PRODUCTS_INVENTORY,
            titleResId = R.string.module_products_title,
            descriptionResId = R.string.module_products_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("categories", "products", "stock_movements"),
            views = emptyList(),
            rpcs = listOf(
                "create_product",
                "update_product",
                "archive_product",
                "restore_product",
                "delete_product",
                "adjust_stock"
            )
        ),
        ModuleDescriptor(
            id = TijarModuleId.SALES_INVOICES,
            titleResId = R.string.module_sales_title,
            descriptionResId = R.string.module_sales_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("sales", "sale_items", "customers", "products"),
            views = emptyList(),
            rpcs = listOf("create_sale")
        ),
        ModuleDescriptor(
            id = TijarModuleId.PURCHASES_SUPPLIERS,
            titleResId = R.string.module_purchases_title,
            descriptionResId = R.string.module_purchases_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("purchases", "purchase_items", "suppliers", "products"),
            views = emptyList(),
            rpcs = listOf("create_purchase")
        ),
        ModuleDescriptor(
            id = TijarModuleId.CUSTOMERS_DEBTS,
            titleResId = R.string.module_customers_debts_title,
            descriptionResId = R.string.module_customers_debts_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("customers", "customer_debts", "debt_payments"),
            views = listOf("customer_debt_balances"),
            rpcs = listOf("pay_customer_debt")
        ),
        ModuleDescriptor(
            id = TijarModuleId.SUPPLIER_DEBTS,
            titleResId = R.string.module_supplier_debts_title,
            descriptionResId = R.string.module_supplier_debts_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("suppliers", "supplier_debts", "supplier_debt_payments"),
            views = listOf("supplier_debt_balances"),
            rpcs = listOf("pay_supplier_debt")
        ),
        ModuleDescriptor(
            id = TijarModuleId.EXPENSES_CATEGORIES,
            titleResId = R.string.module_expenses_title,
            descriptionResId = R.string.module_expenses_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("expense_categories", "expenses"),
            views = emptyList(),
            rpcs = listOf("create_expense", "update_expense", "delete_expense")
        ),
        ModuleDescriptor(
            id = TijarModuleId.RECURRING_EXPENSES,
            titleResId = R.string.module_recurring_title,
            descriptionResId = R.string.module_recurring_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("recurring_expense_templates", "expenses"),
            views = emptyList(),
            rpcs = listOf(
                "create_recurring_expense",
                "update_recurring_expense",
                "toggle_recurring_expense",
                "delete_recurring_expense",
                "generate_recurring_expenses"
            )
        ),
        ModuleDescriptor(
            id = TijarModuleId.INCOME_ENTRIES,
            titleResId = R.string.module_income_title,
            descriptionResId = R.string.module_income_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("income_entries"),
            views = emptyList(),
            rpcs = emptyList()
        ),
        ModuleDescriptor(
            id = TijarModuleId.REPORTS_PDF,
            titleResId = R.string.module_reports_title,
            descriptionResId = R.string.module_reports_desc,
            status = ModuleAuditStatus.SCHEMA_AUDIT_PENDING,
            tables = listOf("sales", "sale_items", "purchases", "purchase_items", "products", "expenses", "income_entries"),
            views = listOf("customer_debt_balances", "supplier_debt_balances"),
            rpcs = emptyList()
        ),
        ModuleDescriptor(
            id = TijarModuleId.PROFILE_SETTINGS,
            titleResId = R.string.module_profile_title,
            descriptionResId = R.string.module_profile_desc,
            status = ModuleAuditStatus.READY,
            tables = listOf("profiles", "businesses"),
            views = emptyList(),
            rpcs = emptyList()
        )
    )

    fun findById(id: TijarModuleId): ModuleDescriptor =
        all.first { it.id == id }
}
