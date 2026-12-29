package com.tijar.app.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tijar.app.R
import com.tijar.app.TijarApplication
import com.tijar.app.core.localization.AppLanguage
import com.tijar.app.domain.model.AuthUser
import com.tijar.app.domain.model.SessionState
import com.tijar.app.domain.model.ThemeMode
import com.tijar.app.domain.model.TijarModuleId
import com.tijar.app.domain.model.TijarModulesCatalog
import com.tijar.app.domain.repository.BusinessSummary
import com.tijar.app.presentation.auth.AuthUiState
import com.tijar.app.presentation.auth.AuthViewModel
import com.tijar.app.presentation.auth.BusinessSelectionScreen
import com.tijar.app.presentation.auth.ForgotPasswordScreen
import com.tijar.app.presentation.auth.LoginScreen
import com.tijar.app.presentation.auth.SessionExpiredScreen
import com.tijar.app.presentation.auth.SignUpScreen
import com.tijar.app.presentation.components.TijarLoadingState
import com.tijar.app.presentation.modules.DashboardScreen
import com.tijar.app.presentation.modules.ModuleShellScreen
import com.tijar.app.presentation.modules.ModulesHubScreen
import com.tijar.app.presentation.modules.ProfileSettingsScreen
import com.tijar.app.presentation.modules.ProductsInventoryScreen

@Composable
fun TijarRootNavigation(
    sessionState: SessionState,
    authUiState: AuthUiState,
    authViewModel: AuthViewModel,
    currentLanguage: AppLanguage,
    currentThemeMode: ThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    when (sessionState) {
        is SessionState.Initializing -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                TijarLoadingState(message = stringResource(R.string.auth_initializing))
            }
        }
        is SessionState.SessionExpired -> {
            SessionExpiredScreen(
                isLoading = authUiState.isLoading,
                errorMessageRes = authUiState.errorMessageRes,
                onRetryRefresh = authViewModel::retrySessionRefresh,
                onSignOutToLogin = authViewModel::signOut
            )
        }
        is SessionState.NotAuthenticated, is SessionState.Unconfigured -> {
            AuthNavGraph(
                uiState = authUiState,
                authViewModel = authViewModel,
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage
            )
        }
        is SessionState.Authenticated -> {
            MainAppNavGraph(
                currentUser = sessionState.user,
                isConfigured = authUiState.isConfigured,
                currentLanguage = currentLanguage,
                currentThemeMode = currentThemeMode,
                onSelectLanguage = onSelectLanguage,
                onSelectThemeMode = onSelectThemeMode,
                onSignOut = authViewModel::signOut
            )
        }
    }
}

@Composable
private fun AuthNavGraph(
    uiState: AuthUiState,
    authViewModel: AuthViewModel,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = TijarRoutes.LOGIN) {
        composable(TijarRoutes.LOGIN) {
            LoginScreen(
                uiState = uiState,
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onSignInClick = authViewModel::signIn,
                onNavigateToSignUp = {
                    authViewModel.clearFeedback()
                    navController.navigate(TijarRoutes.SIGN_UP)
                },
                onNavigateToForgotPassword = {
                    authViewModel.clearFeedback()
                    navController.navigate(TijarRoutes.FORGOT_PASSWORD)
                }
            )
        }
        composable(TijarRoutes.SIGN_UP) {
            SignUpScreen(
                uiState = uiState,
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onConfirmPasswordChange = authViewModel::onConfirmPasswordChange,
                onSignUpClick = authViewModel::signUp,
                onNavigateToLogin = {
                    authViewModel.clearFeedback()
                    navController.popBackStack()
                }
            )
        }
        composable(TijarRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                uiState = uiState,
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage,
                onEmailChange = authViewModel::onEmailChange,
                onSendResetClick = authViewModel::sendPasswordReset,
                onBackToLogin = {
                    authViewModel.clearFeedback()
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
private fun MainAppNavGraph(
    currentUser: AuthUser,
    isConfigured: Boolean,
    currentLanguage: AppLanguage,
    currentThemeMode: ThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = MainTab.entries.any { it.route == currentRoute }
    var selectedBusiness by remember { mutableStateOf<BusinessSummary?>(null) }

    val navigateToModule: (TijarModuleId) -> Unit = { moduleId ->
        when (moduleId) {
            TijarModuleId.DASHBOARD -> navController.navigate(TijarRoutes.DASHBOARD)
            TijarModuleId.AUTH_BUSINESS -> navController.navigate(TijarRoutes.BUSINESS_SELECTION)
            TijarModuleId.PROFILE_SETTINGS -> navController.navigate(TijarRoutes.SETTINGS)
            else -> navController.navigate(TijarRoutes.moduleDetail(moduleId))
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TijarRoutes.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TijarRoutes.BUSINESS_SELECTION) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as TijarApplication
                BusinessSelectionScreen(
                    businessRepository = app.container.businessRepository,
                    onBusinessSelected = { business ->
                        selectedBusiness = business
                        navController.navigate(TijarRoutes.DASHBOARD) {
                            popUpTo(TijarRoutes.BUSINESS_SELECTION) { inclusive = true }
                        }
                    }
                )
            }
            composable(TijarRoutes.DASHBOARD) {
                DashboardScreen(
                    userEmail = selectedBusiness?.displayName ?: currentUser.email,
                    onOpenModule = navigateToModule
                )
            }
            composable(TijarRoutes.SALES) {
                ModuleShellScreen(
                    descriptor = TijarModulesCatalog.findById(TijarModuleId.SALES_INVOICES),
                    showBackButton = false
                )
            }
            composable(TijarRoutes.PRODUCTS) {
                val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as TijarApplication
                ProductsInventoryScreen(
                    businessRepository = app.container.businessRepository,
                    productRepository = app.container.productRepository
                )
            }
            composable(TijarRoutes.MODULES) {
                ModulesHubScreen(onOpenModule = navigateToModule)
            }
            composable(TijarRoutes.SETTINGS) {
                ProfileSettingsScreen(
                    currentUser = currentUser,
                    isConfigured = isConfigured,
                    currentLanguage = currentLanguage,
                    currentThemeMode = currentThemeMode,
                    onSelectLanguage = onSelectLanguage,
                    onSelectThemeMode = onSelectThemeMode,
                    onSignOut = onSignOut
                )
            }
            composable(
                route = TijarRoutes.MODULE_DETAIL_PATTERN,
                arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
            ) { entry ->
                val rawId = entry.arguments?.getString("moduleId")
                val moduleId = TijarModuleId.entries.firstOrNull { it.name == rawId }
                    ?: TijarModuleId.DASHBOARD
                ModuleShellScreen(
                    descriptor = TijarModulesCatalog.findById(moduleId),
                    showBackButton = true,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
