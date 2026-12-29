package com.tijar.app.core.localization

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Creates a locale-scoped Context for Compose resource resolution without leaking Activity references.
 */
object LanguageManager {

    fun createLocalizedContext(baseContext: Context, language: AppLanguage): Context {
        val locale = Locale.forLanguageTag(language.code)
        Locale.setDefault(locale)
        val configuration = Configuration(baseContext.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        return baseContext.createConfigurationContext(configuration)
    }
}
