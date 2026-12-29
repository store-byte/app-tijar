package com.tijar.app.presentation.modules

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tijar.app.R
import com.tijar.app.domain.model.TijarModuleId
import com.tijar.app.presentation.components.TijarEmptyState
import com.tijar.app.presentation.components.TijarInfoBanner
import com.tijar.app.presentation.theme.Navy800
import com.tijar.app.presentation.theme.Navy900

private data class KpiSlot(
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

private val DashboardKpis = listOf(
    KpiSlot(R.string.kpi_today_sales, Icons.Outlined.PointOfSale),
    KpiSlot(R.string.kpi_month_sales, Icons.Outlined.TrendingUp),
    KpiSlot(R.string.kpi_purchases, Icons.Outlined.ShoppingCart),
    KpiSlot(R.string.kpi_inventory_value, Icons.Outlined.Inventory2),
    KpiSlot(R.string.kpi_customer_debts, Icons.Outlined.People),
    KpiSlot(R.string.kpi_supplier_debts, Icons.Outlined.LocalShipping),
    KpiSlot(R.string.kpi_expenses, Icons.Outlined.ReceiptLong),
    KpiSlot(R.string.kpi_income, Icons.Outlined.AttachMoney)
)

private data class QuickModuleItem(
    val id: TijarModuleId,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

private val QuickAccessItems = listOf(
    QuickModuleItem(TijarModuleId.SALES_INVOICES, R.string.module_sales_title, Icons.Outlined.PointOfSale),
    QuickModuleItem(TijarModuleId.PRODUCTS_INVENTORY, R.string.module_products_title, Icons.Outlined.Inventory2),
    QuickModuleItem(TijarModuleId.PURCHASES_SUPPLIERS, R.string.module_purchases_title, Icons.Outlined.ShoppingCart),
    QuickModuleItem(TijarModuleId.CUSTOMERS_DEBTS, R.string.module_customers_debts_title, Icons.Outlined.People),
    QuickModuleItem(TijarModuleId.EXPENSES_CATEGORIES, R.string.module_expenses_title, Icons.Outlined.AccountBalanceWallet),
    QuickModuleItem(TijarModuleId.REPORTS_PDF, R.string.module_reports_title, Icons.Outlined.Assessment)
)

@Composable
fun DashboardScreen(
    userEmail: String?,
    onOpenModule: (TijarModuleId) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Navy900, Navy800)))
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.dashboard_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = userEmail ?: stringResource(R.string.dashboard_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }

        item {
            TijarInfoBanner(
                title = stringResource(R.string.dashboard_audit_banner_title),
                body = stringResource(R.string.dashboard_audit_banner_body),
                isWarning = true,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Strict zero-mock KPI slots: display "—" until real SQL queries are audited and wired.
        items(DashboardKpis.chunked(2).size) { rowIndex ->
            val pair = DashboardKpis.chunked(2)[rowIndex]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { slot ->
                    KpiPlaceholderCard(
                        label = stringResource(slot.labelRes),
                        icon = slot.icon,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.dashboard_quick_access),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        items(QuickAccessItems.chunked(2).size) { rowIndex ->
            val pair = QuickAccessItems.chunked(2)[rowIndex]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { item ->
                    QuickAccessTile(
                        label = stringResource(item.labelRes),
                        icon = item.icon,
                        onClick = { onOpenModule(item.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.dashboard_recent_title),
                    style = MaterialTheme.typography.titleMedium
                )
                TijarEmptyState(
                    title = stringResource(R.string.module_empty_state_title),
                    body = stringResource(R.string.dashboard_recent_empty)
                )
            }
        }
    }
}

@Composable
private fun KpiPlaceholderCard(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.value_unavailable),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.currency_mad),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickAccessTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
