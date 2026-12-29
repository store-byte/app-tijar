package com.tijar.app.core.localization

import androidx.compose.ui.unit.LayoutDirection

/**
 * Supported TIJAR application languages.
 * Arabic (ar, RTL) is the primary default language; French (fr, LTR) is fully supported.
 */
enum class AppLanguage(
    val code: String,
    val layoutDirection: LayoutDirection
) {
    ARABIC(code = "ar", layoutDirection = LayoutDirection.Rtl),
    FRENCH(code = "fr", layoutDirection = LayoutDirection.Ltr);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ARABIC
    }
}
