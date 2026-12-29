package com.tijar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tijar.app.core.localization.LanguageManager
import com.tijar.app.presentation.auth.AuthViewModel
import com.tijar.app.presentation.navigation.TijarRootNavigation
import com.tijar.app.presentation.theme.TijarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TijarApplication).container

        setContent {
            val currentLanguage by container.preferencesRepository.language
                .collectAsStateWithLifecycle()
            val currentThemeMode by container.preferencesRepository.themeMode
                .collectAsStateWithLifecycle()

            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, currentLanguage) {
                LanguageManager.createLocalizedContext(baseContext, currentLanguage)
            }

            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.Factory(container.authRepository)
            )
            val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
            val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalLayoutDirection provides currentLanguage.layoutDirection
            ) {
                TijarTheme(themeMode = currentThemeMode) {
                    TijarRootNavigation(
                        sessionState = sessionState,
                        authUiState = authUiState,
                        authViewModel = authViewModel,
                        currentLanguage = currentLanguage,
                        currentThemeMode = currentThemeMode,
                        onSelectLanguage = container.preferencesRepository::setLanguage,
                        onSelectThemeMode = container.preferencesRepository::setThemeMode
                    )
                }
            }
        }
    }
}
