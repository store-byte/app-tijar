package com.tijar.app.domain.repository

import com.tijar.app.core.localization.AppLanguage
import com.tijar.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface PreferencesRepository {
    val language: StateFlow<AppLanguage>
    val themeMode: StateFlow<ThemeMode>

    fun setLanguage(language: AppLanguage)
    fun setThemeMode(mode: ThemeMode)
}
