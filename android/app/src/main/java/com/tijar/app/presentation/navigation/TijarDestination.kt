package com.tijar.app.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.tijar.app.R
import com.tijar.app.domain.model.TijarModuleId

object TijarRoutes {
    const val LOGIN = "auth/login"
    const val SIGN_UP = "auth/signup"
    const val FORGOT_PASSWORD = "auth/forgot_password"
    const val BUSINESS_SELECTION = "app/business_selection"
    const val DASHBOARD = "app/dashboard"
    const val SALES = "app/sales"
    const val PRODUCTS = "app/products"
    const val MODULES = "app/modules"
    const val SETTINGS = "app/settings"
    const val MODULE_DETAIL_PATTERN = "app/module/{moduleId}"

    fun moduleDetail(id: TijarModuleId): String = "app/module/${id.name}"
}

enum class MainTab(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    DASHBOARD(TijarRoutes.DASHBOARD, R.string.nav_dashboard, Icons.Outlined.Dashboard),
    SALES(TijarRoutes.SALES, R.string.nav_sales, Icons.Outlined.PointOfSale),
    PRODUCTS(TijarRoutes.PRODUCTS, R.string.nav_products, Icons.Outlined.Inventory2),
    MODULES(TijarRoutes.MODULES, R.string.nav_modules, Icons.Outlined.GridView),
    SETTINGS(TijarRoutes.SETTINGS, R.string.nav_settings, Icons.Outlined.Settings)
}
