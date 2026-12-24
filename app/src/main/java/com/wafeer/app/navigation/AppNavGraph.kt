package com.wafeer.app.navigation

import androidx.activity.result.ActivityResultRegistryOwner
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wafeer.app.presentation.ui.analytics.AnalyticsScreen
import com.wafeer.app.presentation.ui.changelog.ChangelogHistoryScreen
import com.wafeer.app.presentation.ui.changelog.ChangelogHistoryViewModel
import com.wafeer.app.presentation.ui.home.MainScreen
import com.wafeer.app.presentation.ui.onboarding.OnboardingScreen
import com.wafeer.app.presentation.ui.settings.SettingsScreen
import com.wafeer.app.presentation.ui.settings.SettingsViewModel
import com.wafeer.app.presentation.ui.settings.appearance.AppearanceOptionsScreen
import com.wafeer.app.presentation.ui.settings.bugreport.BugReportScreen
import com.wafeer.app.presentation.ui.settings.features.FeatureLabScreen
import com.wafeer.app.presentation.ui.settings.features.NotificationAppRulesScreen
import com.wafeer.app.presentation.ui.settings.features.NotificationRulesViewModel
import com.wafeer.app.presentation.ui.settings.features.NotificationScanScreen
import com.wafeer.app.presentation.ui.settings.features.NotificationScanViewModel
import com.wafeer.app.presentation.ui.subscriptions.SubscriptionsScreen
import logcat.logcat

private const val TAG = "AppNavGraph"

private fun getScreenTransitions(
    initialState: NavBackStackEntry,
    targetState: NavBackStackEntry,
): Pair<EnterTransition, ExitTransition> {
    val isForward = targetState.destination.id > initialState.destination.id

    val enter = slideInHorizontally(
        initialOffsetX = { if (isForward) 30 else -30 },
        animationSpec = tween(300),
    ) + fadeIn(animationSpec = tween(250, delayMillis = 50))

    val exit = slideOutHorizontally(
        targetOffsetX = { if (isForward) -30 else 30 },
        animationSpec = tween(300),
    ) + fadeOut(animationSpec = tween(200))

    return enter to exit
}

@Composable
fun AppNavGraph(
    activityResultRegistryOwner: ActivityResultRegistryOwner?,
    startDestination: String,
    onOnboardingComplete: () -> Unit,
    onRequestNotificationPermission: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
) {
    val tag = TAG
    logcat(tag) { "Created with startDestination: $startDestination" }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { getScreenTransitions(initialState, targetState).first },
        exitTransition = { getScreenTransitions(initialState, targetState).second },
        popEnterTransition = { getScreenTransitions(initialState, targetState).first },
        popExitTransition = { getScreenTransitions(initialState, targetState).second },
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onOnboardingCompleted = {
                    onOnboardingComplete()
                    navController.navigate(
                        Screen.Main.createRoute(openWallet = false, forceWalletSetup = false),
                    ) { popUpTo(Screen.Onboarding.route) { inclusive = true } }
                },
            )
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                activityResultRegistryOwner = activityResultRegistryOwner,
                onNavigateToMainWithWallet = {
                    navController.navigate(
                        Screen.Main.createRoute(openWallet = true, forceWalletSetup = true),
                    ) { popUpTo(0) { inclusive = true } }
                },
                onNavigateToMain = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToSubscriptions = {
                    navController.navigate(Screen.Subscriptions.route)
                },
            )
        }

        composable(Screen.Subscriptions.route) {
            SubscriptionsScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Screen.Main.route,
            arguments = listOf(
                navArgument(Screen.Main.ARG_OPEN_WALLET) {
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument(Screen.Main.ARG_FORCE_WALLET_SETUP) {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
        ) { backStackEntry ->
            logcat(tag) { "Navigating to Main" }

            val openWallet =
                backStackEntry.arguments?.getBoolean(Screen.Main.ARG_OPEN_WALLET) ?: false
            val forceWalletSetup =
                backStackEntry.arguments?.getBoolean(Screen.Main.ARG_FORCE_WALLET_SETUP) ?: false

            LaunchedEffect(backStackEntry.id) {
                if (openWallet || forceWalletSetup) {
                    backStackEntry.arguments?.putBoolean(Screen.Main.ARG_OPEN_WALLET, false)
                    backStackEntry.arguments?.putBoolean(Screen.Main.ARG_FORCE_WALLET_SETUP, false)
                }
            }

            MainScreen(
                openWalletOnStart = openWallet,
                onNavigateToAnalytics = {
                    navController.navigate(Screen.Analytics.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onRequestNotificationPermission = onRequestNotificationPermission,
            )
        }

        composable(Screen.Settings.route) {
            logcat(tag) { "Navigating to Settings" }

            SettingsScreen(
                onNavigateToBugReport = {
                    navController.navigate(Screen.BugReport.route)
                },
                onNavigateToChangelog = {
                    navController.navigate(Screen.Changelog.route)
                },
                onNavigateToAppearance = {
                    navController.navigate(Screen.Appearance.route)
                },
                onNavigateToCategoryManagement = {
                    navController.navigate(Screen.CategoryManagement.route)
                },
                onNavigateToFeatureLab = {
                    navController.navigate(Screen.FeatureLab.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }

        composable(Screen.CategoryManagement.route) {
            com.wafeer.app.presentation.ui.settings.categories.CategoryManagementScreen(
                onBack = { navController.popBackStack() }
            )
        }


        composable(Screen.FeatureLab.route) {
            val viewModel: SettingsViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            FeatureLabScreen(
                state = uiState,
                onShowPastTransactionsToggle = viewModel::onShowPastTransactionsToggle,
                onReserveUpcomingChargesToggle = viewModel::onReserveUpcomingChargesToggle,
                onNavigateToNotificationScan = {
                    navController.navigate(Screen.NotificationScan.route)
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Screen.NotificationScan.route) {
            val viewModel: NotificationScanViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val rulesViewModel: NotificationRulesViewModel = hiltViewModel()
            val rulesState by rulesViewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

            LaunchedEffect(lifecycleOwner) {
                lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
                    viewModel.refreshAccess()
                    rulesViewModel.refreshLastSeen()
                }
            }

            NotificationScanScreen(
                state = uiState,
                onEnabledToggle = viewModel::onEnabledToggle,
                onAppToggle = viewModel::onAppToggle,
                onQueryChange = viewModel::onQueryChange,
                onOpenAccessSettings = viewModel::openAccessSettings,
                rules = rulesState,
                onSaveRule = rulesViewModel::saveRule,
                onOpenApp = { navController.navigate(Screen.NotificationAppRules.createRoute(it)) },
                onSetAppEnabled = rulesViewModel::setAppEnabled,
                onRefreshRules = rulesViewModel::refreshCurrentNotifications,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Screen.NotificationAppRules.route,
            arguments = listOf(
                navArgument(Screen.NotificationAppRules.ARG_PACKAGE) {
                    type = NavType.StringType
                },
            ),
        ) { backStackEntry ->
            val packageArg = backStackEntry.arguments?.getString(Screen.NotificationAppRules.ARG_PACKAGE).orEmpty()
            val rulesViewModel: NotificationRulesViewModel = hiltViewModel()
            val rulesState by rulesViewModel.uiState.collectAsStateWithLifecycle()

            NotificationAppRulesScreen(
                sourcePackage = packageArg.takeUnless { it == Screen.NotificationAppRules.ANY_APP },
                state = rulesState,
                onSave = rulesViewModel::saveRule,
                onToggleRule = rulesViewModel::setEnabled,
                onDeleteRule = rulesViewModel::deleteRule,
                onSetAppEnabled = rulesViewModel::setAppEnabled,
            )
        }

        composable(Screen.Appearance.route) {
            val viewModel: SettingsViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            AppearanceOptionsScreen(
                state = uiState,
                onThemeChange = viewModel::onThemeChange,
                onTypographyChange = viewModel::onTypographyChange,
                onContrastChange = viewModel::onContrastChange,
                onColorSchemeChange = viewModel::onColorSchemeChange,
                onLanguageChange = viewModel::onLanguageChange,
                onMaterialYouToggle = viewModel::onMaterialYouToggle,
                onRoundedFontToggle = viewModel::onRoundedFontToggle,
                onAmoledToggle = viewModel::onAmoledToggle,
                onEntryDateTimePickerToggle = viewModel::onEntryDateTimePickerToggle,
                onCreditQuickToggle = viewModel::onCreditQuickToggleFeatureToggle,
                onPillPresetSelected = viewModel::onPillPresetSelected,
                onPillActionToggle = viewModel::onPillActionToggle,
                onExtraNoteToggle = viewModel::onExtraNoteToggle,
                onNewCategoryTagToggle = viewModel::onNewCategoryTagToggle,
                onCategoryPickerDirectPopupToggle = viewModel::onCategoryPickerDirectPopupFeatureToggle,
                onCategoryGridModeToggle = viewModel::onCategoryGridModeToggle,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Changelog.route) {
            logcat(tag) { "Navigating to Changelog" }

            val viewModel = hiltViewModel<ChangelogHistoryViewModel>()
            val releases by viewModel.releases.collectAsStateWithLifecycle()

            ChangelogHistoryScreen(
                releases = releases,
                onBack = { navController.popBackStack() },
            )
        }

        composable(Screen.BugReport.route) {
            BugReportScreen(
                onBack = {
                    navController.popBackStack()
                },
            )
        }
    }
}
