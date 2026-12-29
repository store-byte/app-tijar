
package com.tijar.app

import android.content.Intent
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
import io.github.jan.supabase.auth.handleDeeplinks

class MainActivity : ComponentActivity() {

    private val container
        get() = (application as TijarApplication).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleAuthDeepLink(intent)

        setContent {
            val currentLanguage by container.preferencesRepository.language
                .collectAsStateWithLifecycle()

            val currentThemeMode by container.preferencesRepository.themeMode
                .collectAsStateWithLifecycle()

            val baseContext = LocalContext.current

            val localizedContext = remember(baseContext, currentLanguage) {
                LanguageManager.createLocalizedContext(
                    baseContext,
                    currentLanguage
                )
            }

            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.Factory(container.authRepository)
            )

            val sessionState by authViewModel.sessionState
                .collectAsStateWithLifecycle()

            val authUiState by authViewModel.uiState
                .collectAsStateWithLifecycle()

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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthDeepLink(intent)
    }

    private fun handleAuthDeepLink(intent: Intent?) {
        val client = container.supabaseClient ?: return
        intent ?: return

        if (intent.action != Intent.ACTION_VIEW) return

        val uri = intent.data ?: return

        if (
            uri.scheme != "com.tijar.app" ||
            uri.host != "auth-callback"
        ) return

        client.handleDeeplinks(intent)
    }
}
