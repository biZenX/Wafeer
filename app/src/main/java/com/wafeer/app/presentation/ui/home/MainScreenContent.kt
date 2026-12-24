package com.wafeer.app.presentation.ui.home

import android.content.res.Configuration
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.wear.compose.material.ExperimentalWearMaterialApi
import androidx.wear.compose.material.SwipeableState
import androidx.wear.compose.material.rememberSwipeableState
import com.wafeer.app.R
import com.wafeer.app.domain.calculator.pickCategory
import com.wafeer.app.domain.model.BudgetPeriod
import com.wafeer.app.domain.model.BudgetSettings
import com.wafeer.app.domain.model.BudgetState
import com.wafeer.app.domain.model.FirstLaunchTutorialStage
import com.wafeer.app.domain.model.LeftoverChoice
import com.wafeer.app.domain.model.SupportedCurrency
import com.wafeer.app.domain.model.Transaction
import com.wafeer.app.presentation.LocalWindowInsets
import com.wafeer.app.presentation.LocalWindowSize
import com.wafeer.app.presentation.ui.budget.BudgetUiState
import com.wafeer.app.presentation.ui.budget.mvi.intent.BudgetEditorIntent
import com.wafeer.app.presentation.ui.budget.mvi.intent.BudgetNumpadIntent
import com.wafeer.app.presentation.ui.editor.AnimState
import com.wafeer.app.presentation.ui.editor.Editor
import com.wafeer.app.presentation.ui.editor.category.CategoryLimitsUi
import com.wafeer.app.presentation.ui.history.HistoryScreen
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.theme.colorButton
import com.wafeer.app.presentation.ui.theme.colorEditor
import com.wafeer.app.presentation.ui.theme.colorOnEditor
import com.wafeer.app.presentation.ui.theme.component.TopSheetLayout
import com.wafeer.app.presentation.ui.theme.component.TopSheetValue
import com.wafeer.app.presentation.ui.theme.component.animatedHeightPx
import com.wafeer.app.presentation.ui.theme.component.animatedRequiredHeightPx
import com.wafeer.app.presentation.ui.theme.component.numpad.EditStage
import com.wafeer.app.presentation.ui.theme.component.numpad.EditorState
import com.wafeer.app.presentation.ui.theme.component.numpad.LeftoverChoiceList
import com.wafeer.app.presentation.ui.theme.component.numpad.Numpad
import com.wafeer.app.presentation.ui.theme.component.numpad.SavedCategoriesGrid
import com.wafeer.app.presentation.ui.theme.isNightMode
import com.wafeer.app.presentation.ui.tutorial.TutorialBoxState
import com.wafeer.app.presentation.ui.tutorial.markForTutorial
import com.wafeer.app.presentation.util.LocalCensorMode
import com.wafeer.app.presentation.util.StatusBarPadding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import com.wafeer.app.presentation.ui.editor.EditMode as EditorEditMode
import com.wafeer.app.presentation.ui.theme.component.numpad.EditMode as NumpadEditMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalWearMaterialApi::class)
@Composable
fun MainScreenContent(
    mainScreenState: MainScreenUiState,
    budgetUiState: BudgetUiState,
    actions: MainScreenActions,
    openWalletOnStart: Boolean,
    tutorialBoxState: TutorialBoxState? = null,
) {
    val onboardingCompleted = mainScreenState.onboardingCompleted
    val tutorialStage = mainScreenState.tutorialStage
    val showCreditQuickToggleFeature = mainScreenState.showCreditQuickToggleFeature
    val directCategoryPopupEnabled = mainScreenState.directCategoryPopupEnabled
    val categoryGridModeEnabled = mainScreenState.categoryGridModeEnabled
    val extraNoteEnabled = mainScreenState.extraNoteEnabled
    val newCategoryTagEnabled = mainScreenState.newCategoryTagEnabled
    val entryDateTimePickerEnabled = mainScreenState.entryDateTimePickerEnabled
    val pillLayout = mainScreenState.pillLayout
    val showBudgetPeriodSheet = mainScreenState.showBudgetPeriodSheet
    val forceBudgetPeriodSheetSetup = mainScreenState.forceBudgetPeriodSheetSetup
    val selectedViewPeriod = mainScreenState.selectedViewPeriod

    val topSheetState = rememberSwipeableState(TopSheetValue.HalfExpanded)
    var nightMode by remember { mutableStateOf(false) }
    var showCategoryGrid by remember { mutableStateOf(false) }
    var leftoverChoiceOpen by remember { mutableStateOf(false) }
    val hasPendingLeftover = !budgetUiState.hasUnresolvedRolloverSurplus &&
        (budgetUiState.budgetState?.pendingLeftover?.signum() ?: 0) > 0
    LaunchedEffect(hasPendingLeftover) {
        if (!hasPendingLeftover) leftoverChoiceOpen = false
    }
    val showLeftoverChoice = leftoverChoiceOpen && hasPendingLeftover
    BackHandler(enabled = showLeftoverChoice) { leftoverChoiceOpen = false }

    LaunchedEffect(budgetUiState.numpadInput) {
        if (budgetUiState.numpadInput.isEmpty() && showCategoryGrid) {
            showCategoryGrid = false
        }
    }

    val coroutineScope = rememberCoroutineScope()

    val localDensity = LocalDensity.current
    val windowSizeClass = LocalWindowSize.current
    val windowInsets = LocalWindowInsets.current
    val configuration = LocalConfiguration.current
    val shouldExpandRail =
        windowSizeClass == WindowWidthSizeClass.Expanded && configuration.screenWidthDp > configuration.screenHeightDp

    val isHistoryVisible =
        windowSizeClass != WindowWidthSizeClass.Compact ||
            topSheetState.currentValue == TopSheetValue.Expanded ||
            topSheetState.targetValue == TopSheetValue.Expanded

    LaunchedEffect(isHistoryVisible) {
        actions.onHistoryVisibilityChanged(isHistoryVisible)
    }

    LaunchedEffect(showCategoryGrid) {
        actions.onCategoryGridVisibilityChanged(showCategoryGrid)
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(
        mainScreenState.isSnackbarVisible,
        mainScreenState.snackbarMessage,
        mainScreenState.snackbarActionLabel,
    ) {
        if (mainScreenState.isSnackbarVisible) {
            val result =
                snackbarHostState.showSnackbar(
                    message = mainScreenState.snackbarMessage,
                    actionLabel = mainScreenState.snackbarActionLabel,
                    duration = SnackbarDuration.Short,
                )
            when (result) {
                SnackbarResult.ActionPerformed -> actions.onProcessIntent(MainScreenUiIntent.CancelPendingDelete)
                SnackbarResult.Dismissed -> actions.onProcessIntent(MainScreenUiIntent.DismissSnackbar)
            }
        }
    }

    fun queueDeleteWithUndo(
        transaction: Transaction,
        message: String,
    ) {
        actions.onProcessIntent(MainScreenUiIntent.QueueDeleteWithUndo(transaction, message))
    }

    fun cancelPendingDelete() {
        actions.onProcessIntent(MainScreenUiIntent.CancelPendingDelete)
    }

    fun showInfoSnackbar(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    val quickLogSwipeModifier =
        Modifier.pointerInput(isHistoryVisible) {
            if (!isHistoryVisible) return@pointerInput
            var totalDrag = 0f
            detectHorizontalDragGestures(
                onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount },
                onDragEnd = {
                    if (abs(totalDrag) > 120f) {
                        actions.onProcessIntent(
                            MainScreenUiIntent.ProcessBudgetEditorIntent(
                                BudgetEditorIntent.SetAnimState(AnimState.EDITING),
                            ),
                        )
                        coroutineScope.launch {
                            runCatching { topSheetState.animateTo(TopSheetValue.HalfExpanded) }
                        }
                    }
                    totalDrag = 0f
                },
            )
        }

    LaunchedEffect(
        tutorialStage,
        onboardingCompleted,
        budgetUiState.numpadInput,
        isHistoryVisible,
    ) {
        if (!onboardingCompleted || tutorialStage == FirstLaunchTutorialStage.COMPLETED) return@LaunchedEffect
        if (mainScreenState.shownStage == tutorialStage) return@LaunchedEffect
        actions.onProcessIntent(MainScreenUiIntent.SetShownStage(tutorialStage))
    }

    nightMode = isNightMode()

    LaunchedEffect(windowSizeClass) {
        if (windowSizeClass != WindowWidthSizeClass.Compact && !budgetUiState.isCalculation) {
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.SetCalculationMode(true),
                ),
            )
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (windowSizeClass == WindowWidthSizeClass.Expanded) {
            MainNavigationRail(
                expanded = shouldExpandRail,
                onNavigateToAnalytics = actions.onNavigateToAnalytics,
                onNavigateToSettings = actions.onNavigateToSettings,
                tutorialBoxState = tutorialBoxState,
            )
        }

        BoxWithConstraints(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surface),
        ) {
            val contentHeight = constraints.maxHeight.toFloat()
            val contentWidth = constraints.maxWidth.toFloat()

            if (windowSizeClass != WindowWidthSizeClass.Expanded) {
                val actionsForLayout =
                    remember(actions, snackbarHostState) {
                        actions.copy(
                            onShowSnackbar = { message ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = message,
                                        duration = SnackbarDuration.Short,
                                    )
                                }
                            },
                        )
                    }

                val featureFlagsForLayout =
                    remember(
                        showCreditQuickToggleFeature,
                        directCategoryPopupEnabled,
                        categoryGridModeEnabled,
                        extraNoteEnabled,
                        newCategoryTagEnabled,
                        entryDateTimePickerEnabled,
                        pillLayout,
                    ) {
                        MainScreenFeatureFlags(
                            showCreditQuickToggleFeature = showCreditQuickToggleFeature,
                            directCategoryPopupEnabled = directCategoryPopupEnabled,
                            categoryGridModeEnabled = categoryGridModeEnabled,
                            extraNoteEnabled = extraNoteEnabled,
                            newCategoryTagEnabled = newCategoryTagEnabled,
                            entryDateTimePickerEnabled = entryDateTimePickerEnabled,
                            pillLayout = pillLayout,
                        )
                    }

                val budgetPeriodStateForLayout =
                    remember(
                        showBudgetPeriodSheet,
                        forceBudgetPeriodSheetSetup,
                        selectedViewPeriod,
                        actions,
                        showLeftoverChoice,
                    ) {
                        MainScreenBudgetPeriodState(
                            showBudgetPeriodSheet = showBudgetPeriodSheet,
                            forceBudgetPeriodSheetSetup = forceBudgetPeriodSheetSetup,
                            selectedViewPeriod = selectedViewPeriod,
                            onPeriodSelected = actions.onPeriodSelected,
                            showLeftoverChoice = showLeftoverChoice,
                            onLeftoverChoiceVisible = { leftoverChoiceOpen = it },
                        )
                    }

                PhoneLayout(
                    budgetUiState = budgetUiState,
                    actions = actionsForLayout,
                    featureFlags = featureFlagsForLayout,
                    budgetPeriodState = budgetPeriodStateForLayout,
                    topSheetState = topSheetState,
                    contentHeight = contentHeight,
                    contentWidth = contentWidth,
                    localDensity = localDensity,
                    windowInsets = windowInsets,
                    showCategoryGrid = showCategoryGrid,
                    onShowCategoryGrid = { showCategoryGrid = true },
                    onHideCategoryGrid = { showCategoryGrid = false },
                    openWalletOnStart = openWalletOnStart,
                    quickLogSwipeModifier = quickLogSwipeModifier,
                    queueDeleteWithUndo = ::queueDeleteWithUndo,
                    cancelPendingDelete = ::cancelPendingDelete,
                    showInfoSnackbar = ::showInfoSnackbar,
                    snackbarHostState = snackbarHostState,
                    tutorialBoxState = tutorialBoxState,
                )
            } else {
                val actionsForLayout =
                    remember(actions, snackbarHostState) {
                        actions.copy(
                            onShowSnackbar = { message ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = message,
                                        duration = SnackbarDuration.Short,
                                    )
                                }
                            },
                        )
                    }

                val featureFlagsForLayout =
                    remember(
                        showCreditQuickToggleFeature,
                        directCategoryPopupEnabled,
                        categoryGridModeEnabled,
                        extraNoteEnabled,
                        newCategoryTagEnabled,
                        entryDateTimePickerEnabled,
                        pillLayout,
                    ) {
                        MainScreenFeatureFlags(
                            showCreditQuickToggleFeature = showCreditQuickToggleFeature,
                            directCategoryPopupEnabled = directCategoryPopupEnabled,
                            categoryGridModeEnabled = categoryGridModeEnabled,
                            extraNoteEnabled = extraNoteEnabled,
                            newCategoryTagEnabled = newCategoryTagEnabled,
                            entryDateTimePickerEnabled = entryDateTimePickerEnabled,
                            pillLayout = pillLayout,
                        )
                    }

                val budgetPeriodStateForLayout =
                    remember(
                        showBudgetPeriodSheet,
                        forceBudgetPeriodSheetSetup,
                        selectedViewPeriod,
                        actions,
                        showLeftoverChoice,
                    ) {
                        MainScreenBudgetPeriodState(
                            showBudgetPeriodSheet = showBudgetPeriodSheet,
                            forceBudgetPeriodSheetSetup = forceBudgetPeriodSheetSetup,
                            selectedViewPeriod = selectedViewPeriod,
                            onPeriodSelected = actions.onPeriodSelected,
                            showLeftoverChoice = showLeftoverChoice,
                            onLeftoverChoiceVisible = { leftoverChoiceOpen = it },
                        )
                    }

                // Expanded (>= 840dp): two-pane tablet layout
                TabletLayout(
                    budgetUiState = budgetUiState,
                    actions = actionsForLayout,
                    featureFlags = featureFlagsForLayout,
                    budgetPeriodState = budgetPeriodStateForLayout,
                    contentHeight = contentHeight,
                    contentWidth = contentWidth,
                    localDensity = localDensity,
                    windowInsets = windowInsets,
                    showCategoryGrid = showCategoryGrid,
                    onShowCategoryGrid = { showCategoryGrid = true },
                    onHideCategoryGrid = { showCategoryGrid = false },
                    openWalletOnStart = openWalletOnStart,
                    quickLogSwipeModifier = quickLogSwipeModifier,
                    queueDeleteWithUndo = ::queueDeleteWithUndo,
                    cancelPendingDelete = ::cancelPendingDelete,
                    showInfoSnackbar = ::showInfoSnackbar,
                    snackbarHostState = snackbarHostState,
                    tutorialBoxState = tutorialBoxState,
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .navigationBarsPadding(),
            ) { snackbarData ->
                Snackbar(
                    snackbarData = snackbarData,
                    actionColor = MaterialTheme.colorScheme.tertiaryContainer,
                )
            }
        }
    }
}

@Composable
private fun MainNavigationRail(
    expanded: Boolean,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToSettings: () -> Unit,
    tutorialBoxState: TutorialBoxState? = null,
) {
    val itemModifier = if (expanded) Modifier.fillMaxWidth() else Modifier
    val analyticsItemModifier = itemModifier.let { base ->
        if (tutorialBoxState != null) base.markForTutorial(tutorialBoxState, index = 5)
        else base
    }

    NavigationRail(
        modifier = if (expanded) Modifier.width(104.dp) else Modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Spacer(Modifier.weight(1f))
        NavigationRailItem(
            modifier = analyticsItemModifier,
            selected = false,
            onClick = onNavigateToAnalytics,
            icon = {
                Icon(
                    Icons.Rounded.BarChart,
                    contentDescription = stringResource(R.string.analytics_title)
                )
            },
            label = { Text(stringResource(R.string.analytics_title)) },
        )
        NavigationRailItem(
            modifier = itemModifier,
            selected = false,
            onClick = onNavigateToSettings,
            icon = {
                val isCensored = LocalCensorMode.current
                BadgedBox(
                    badge = { if (isCensored) Badge() },
                ) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.settings_title)
                    )
                }
            },
            label = { Text(text = stringResource(R.string.settings_title)) },
        )
        Spacer(Modifier.weight(1f))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalWearMaterialApi::class)
@Composable
private fun PhoneLayout(
    budgetUiState: BudgetUiState,
    actions: MainScreenActions,
    featureFlags: MainScreenFeatureFlags,
    budgetPeriodState: MainScreenBudgetPeriodState,
    topSheetState: SwipeableState<TopSheetValue>,
    contentHeight: Float,
    contentWidth: Float,
    localDensity: Density,
    windowInsets: PaddingValues,
    showCategoryGrid: Boolean,
    onShowCategoryGrid: () -> Unit,
    onHideCategoryGrid: () -> Unit,
    openWalletOnStart: Boolean,
    quickLogSwipeModifier: Modifier,
    queueDeleteWithUndo: (Transaction, String) -> Unit,
    cancelPendingDelete: () -> Unit,
    showInfoSnackbar: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    tutorialBoxState: TutorialBoxState? = null,
) {
    val coroutineScope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var isCategoryEditorFocused by remember { mutableStateOf(false) }
    val navigationBarOffset = windowInsets.calculateBottomPadding()
    val navBarHeightPx = with(localDensity) { navigationBarOffset.toPx() }

    val hasHardKeyboard =
        configuration.keyboard == Configuration.KEYBOARD_QWERTY
    val isSquareScreen =
        configuration.screenWidthDp.toFloat() / configuration.screenHeightDp.toFloat() > 0.8f

    var isNumpadExpandedManually by remember { mutableStateOf<Boolean?>(null) }
    val isNumpadCollapsed = !budgetPeriodState.showLeftoverChoice &&
        isNumpadExpandedManually?.let { !it } ?: (hasHardKeyboard && isSquareScreen)

    val heightFactor = if (isSquareScreen) 0.35f else 0.45f
    val defaultInternalKeyboardHeightBase =
        contentWidth
            .coerceAtMost(with(localDensity) { 500.dp.toPx() })
            .coerceAtMost(contentHeight * heightFactor)
    val rowHeightPx = defaultInternalKeyboardHeightBase / 4
    val defaultInternalKeyboardHeight =
        if (isNumpadCollapsed) with(localDensity) { 64.dp.toPx() } else rowHeightPx * 4
    val calcModeKeyboardHeight =
        if (isNumpadCollapsed || hasHardKeyboard) defaultInternalKeyboardHeight else rowHeightPx * 5

    var localDragProgress by remember { mutableFloatStateOf(0f) }

    var externalSheetDragOffset by remember { mutableFloatStateOf(0f) }
    val collapseDragEndJob = remember { mutableStateOf<Job?>(null) }
    val topSheetStateRef = rememberUpdatedState(topSheetState)

    val systemKeyboardHeight = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val systemKeyboardHeightPx = with(localDensity) { systemKeyboardHeight.toPx() }

    var lastImeHeightPx by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(systemKeyboardHeightPx) {
        if (systemKeyboardHeightPx > 0f) {
            delay(ImeSettleDelay)
            lastImeHeightPx = systemKeyboardHeightPx
        } else {
            delay(ImeHideDelay)
            lastImeHeightPx = 0f
        }
    }
    val isImeLayoutCommitted = lastImeHeightPx > 0f

    val effectiveProgress =
        if (budgetUiState.isCalculation) 1f - localDragProgress else localDragProgress

    val internalKeyboardTarget =
        defaultInternalKeyboardHeight + (calcModeKeyboardHeight - defaultInternalKeyboardHeight) * effectiveProgress

    val currentKeyboardHeight = if (isImeLayoutCommitted) {
        lastImeHeightPx
    } else {
        internalKeyboardTarget
    }

    val editorHeight by remember(
        contentHeight,
        currentKeyboardHeight,
        isImeLayoutCommitted,
        navBarHeightPx,
        budgetUiState.isCalculation,
        localDragProgress,
    ) {
        derivedStateOf {
            val additionalOffset = with(localDensity) {
                if (isImeLayoutCommitted) {
                    (EditorBottomInset + ImeExtraGap).toPx()
                } else {
                    EditorBottomInset.toPx()
                }
            }
            contentHeight
                .minus(
                    currentKeyboardHeight.plus(navBarHeightPx).plus(additionalOffset)
                        .coerceAtLeast(0f),
                )
                .coerceAtMost(contentHeight - (navBarHeightPx + with(localDensity) { 98.dp.toPx() }))
        }
    }

    val keyboardAnimationSpec =
        remember<AnimationSpec<Float>>(localDragProgress) {
            if (localDragProgress > 0f && localDragProgress < 1f) {
                tween(durationMillis = 0)
            } else {
                tween(durationMillis = 200, easing = FastOutSlowInEasing)
            }
        }

    val editorHeightAnimatedState = animateFloatAsState(
        label = "editorHeightAnimatedValue",
        targetValue = editorHeight,
        animationSpec = keyboardAnimationSpec,
    )

    val keyboardHeightAnimatedState = animateFloatAsState(
        label = "keyboardHeightAnimatedValue",
        targetValue = currentKeyboardHeight,
        animationSpec = keyboardAnimationSpec,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (isCategoryEditorFocused) {
                    return@onKeyEvent false
                }
                if (keyEvent.type == KeyEventType.KeyUp) {
                    when (keyEvent.key) {
                        Key.Zero, Key.NumPad0 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("0")
                                )
                            ); true
                        }

                        Key.One, Key.NumPad1 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("1")
                                )
                            ); true
                        }

                        Key.Two, Key.NumPad2 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("2")
                                )
                            ); true
                        }

                        Key.Three, Key.NumPad3 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("3")
                                )
                            ); true
                        }

                        Key.Four, Key.NumPad4 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("4")
                                )
                            ); true
                        }

                        Key.Five, Key.NumPad5 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("5")
                                )
                            ); true
                        }

                        Key.Six, Key.NumPad6 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("6")
                                )
                            ); true
                        }

                        Key.Seven, Key.NumPad7 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("7")
                                )
                            ); true
                        }

                        Key.Eight -> {
                            if (keyEvent.isShiftPressed) {
                                actions.onProcessIntent(
                                    MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                        BudgetNumpadIntent.OperatorTapped('×')
                                    )
                                ); true
                            } else {
                                actions.onProcessIntent(
                                    MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                        BudgetNumpadIntent.NumberTapped("8")
                                    )
                                ); true
                            }
                        }

                        Key.Nine, Key.NumPad9 -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.NumberTapped("9")
                                )
                            ); true
                        }

                        Key.Period, Key.NumPadDot -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.DotTapped
                                )
                            ); true
                        }

                        Key.Backspace -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.BackspaceTapped
                                )
                            ); true
                        }

                        Key.Enter, Key.NumPadEnter -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.ApplyTapped
                                )
                            ); true
                        }

                        Key.Plus, Key.NumPadAdd -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.OperatorTapped('+')
                                )
                            ); true
                        }

                        Key.Minus, Key.NumPadSubtract -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.OperatorTapped('-')
                                )
                            ); true
                        }

                        Key.Multiply, Key.NumPadMultiply -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.OperatorTapped('×')
                                )
                            ); true
                        }

                        Key.Slash, Key.NumPadDivide -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.OperatorTapped('÷')
                                )
                            ); true
                        }

                        Key.Equals, Key.NumPadEquals -> {
                            if (keyEvent.isShiftPressed) {
                                actions.onProcessIntent(
                                    MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                        BudgetNumpadIntent.OperatorTapped('+')
                                    )
                                ); true
                            } else {
                                actions.onProcessIntent(
                                    MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                        BudgetNumpadIntent.EqualsTapped
                                    )
                                ); true
                            }
                        }

                        Key.Escape -> {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                    BudgetNumpadIntent.ResetInputTapped
                                )
                            ); true
                        }

                        else -> false
                    }
                } else false
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
        LaunchedEffect(budgetUiState.animState) {
            if (budgetUiState.animState == AnimState.EDITING) {
                focusRequester.requestFocus()
            }
        }
        val isSheetExpanding by remember {
            derivedStateOf {
                val halfExpandedOffsetPx = with(localDensity) {
                    (-contentHeight + navBarHeightPx + 18.dp.toPx() + editorHeightAnimatedState.value).coerceAtMost(0f)
                }
                topSheetState.offset.value > halfExpandedOffsetPx + 10f
            }
        }

        Card(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .animatedHeightPx {
                        keyboardHeightAnimatedState.value + navBarHeightPx + with(localDensity) { 16.dp.toPx() }
                    }
                    .zIndex(if (isSheetExpanding) 0f else 1f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp)
                    .pointerInput(isNumpadCollapsed) {
                        detectVerticalDragGestures { change, dragAmount ->
                            if (dragAmount < -20f && isNumpadCollapsed) {
                                isNumpadExpandedManually = true
                                focusManager.clearFocus()
                            } else if (dragAmount > 20f && !isNumpadCollapsed && (hasHardKeyboard || isSquareScreen)) {
                                isNumpadExpandedManually = false
                            }
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (hasHardKeyboard || isSquareScreen) {
                            isNumpadExpandedManually = !isNumpadCollapsed
                            focusManager.clearFocus()
                            focusRequester.requestFocus()
                        }
                    },
                contentAlignment = Alignment.BottomCenter,
            ) {
                if (isNumpadCollapsed) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ExpandLess,
                            contentDescription = stringResource(R.string.expand_numpad),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    MainScreenNumpadSection(
                        budgetUiState = budgetUiState,
                        showCategoryGrid = showCategoryGrid,
                        actions = actions,
                        featureFlags = featureFlags,
                        budgetPeriodState = budgetPeriodState,
                        effectiveProgress = effectiveProgress,
                        onDragProgressChanged = { progress -> localDragProgress = progress },
                        hasHardKeyboard = hasHardKeyboard,
                        tutorialBoxState = tutorialBoxState,
                    )
                }
            }
        }

        val expandHeightPx = contentHeight - navBarHeightPx - with(localDensity) { 18.dp.toPx() }
        TopSheetLayout(
            swipeableState = topSheetState,
            customHalfHeight = { editorHeightAnimatedState.value },
            customCardHeight = {
                val halfHeightPx = editorHeightAnimatedState.value
                val maxOffset = (-(expandHeightPx - halfHeightPx)).coerceAtMost(0f)
                val offset = runCatching { topSheetState.offset.value }.getOrDefault(maxOffset)
                val progress =
                    if (maxOffset == 0f) 1f else (1f - (offset / maxOffset)).coerceIn(0f, 1f)
                halfHeightPx + (expandHeightPx - halfHeightPx) * progress
            },
            cardOffsetAdjustment = {
                runCatching { -topSheetState.offset.value }.getOrDefault(0f)
            },
            isLockSwipeable = {
                budgetUiState.lockSwipeable || localDragProgress > 0f || showCategoryGrid ||
                        (budgetUiState.isCalculation && effectiveProgress < 1f) ||
                        (!budgetUiState.isCalculation && effectiveProgress > 0f)
            },
            isLockDraggable = {
                budgetUiState.lockDraggable || localDragProgress > 0f || showCategoryGrid ||
                        (budgetUiState.isCalculation && effectiveProgress < 1f) ||
                        (!budgetUiState.isCalculation && effectiveProgress > 0f)
            },
            canDismissBySwipeUp = { true },
            externalDragOffset = { externalSheetDragOffset },
            onDismiss = {},
            sheetContentHalfExpand = {
                MainScreenEditorSection(
                    budgetUiState = budgetUiState,
                    actions = actions,
                    featureFlags = featureFlags,
                    budgetPeriodState = budgetPeriodState,
                    showCategoryGrid = showCategoryGrid,
                    onShowCategoryGrid = onShowCategoryGrid,
                    onHideCategoryGrid = onHideCategoryGrid,
                    modifier = Modifier.animatedRequiredHeightPx {
                        with(localDensity) {
                            val statusOffsetPx = 18.dp.toPx()
                            val halfExpanedOffsetPxLocal =
                                (-contentHeight + navBarHeightPx + statusOffsetPx + editorHeightAnimatedState.value)
                                    .coerceAtMost(0f)
                            val computed =
                                topSheetState.offset.value.coerceIn(halfExpanedOffsetPxLocal, 0f) +
                                        contentHeight - navBarHeightPx - statusOffsetPx
                            minOf(computed, editorHeightAnimatedState.value)
                        }
                    },
                    onNavigateToSettings = actions.onNavigateToSettings,
                    onNavigateToAnalytics = actions.onNavigateToAnalytics,
                    onOpenSmartTools = actions.onOpenSmartTools,
                    openWalletOnStart = openWalletOnStart,
                    tutorialBoxState = tutorialBoxState,
                    onCategoryEditingChanged = { isCategoryEditorFocused = it },
                    onFocus = {
                        focusRequester.requestFocus()
                        if (budgetUiState.numpadInput.isNotEmpty() && budgetUiState.animState != AnimState.EDITING) {
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetEditorIntent(
                                    BudgetEditorIntent.SetAnimState(AnimState.EDITING),
                                ),
                            )
                        }
                    },
                    onApply = {
                        actions.onProcessIntent(
                            MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                BudgetNumpadIntent.ApplyTapped,
                            ),
                        )
                    }
                )
            },
            sheetContentExpand = {
                if (topSheetState.targetValue == TopSheetValue.Expanded || topSheetState.currentValue == TopSheetValue.Expanded) {
                    HistoryScreen(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(colorButton)
                                .then(quickLogSwipeModifier),
                        onCollapseDragDelta = { delta ->
                            externalSheetDragOffset += delta
                            collapseDragEndJob.value?.cancel()
                            collapseDragEndJob.value = coroutineScope.launch {
                                delay(120.milliseconds)
                                val committed = externalSheetDragOffset
                                if (committed != 0f) {
                                    val settleSpec = tween<Float>(300)
                                    val targetState =
                                        if (committed < -120f) TopSheetValue.Dismissed
                                        else TopSheetValue.HalfExpanded
                                    val dragAnim = launch {
                                        val durationMs = 300L
                                        val frameMs = 16L
                                        val startNanos = System.nanoTime()
                                        val startValue = committed
                                        while (true) {
                                            val elapsedMs =
                                                (System.nanoTime() - startNanos) / 1_000_000L
                                            if (elapsedMs >= durationMs) {
                                                externalSheetDragOffset = 0f
                                                break
                                            }
                                            val fraction =
                                                elapsedMs.toFloat() / durationMs
                                            val eased = FastOutSlowInEasing
                                                .transform(fraction)
                                            externalSheetDragOffset =
                                                startValue * (1f - eased)
                                            delay(frameMs)
                                        }
                                    }
                                    val swipeAnim = launch {
                                        runCatching {
                                            topSheetStateRef.value
                                                .animateTo(targetState, settleSpec)
                                        }
                                    }
                                    dragAnim.join()
                                    swipeAnim.join()
                                }
                            }
                        },
                        onQueueDeleteWithUndo = { tx, msg, _ -> queueDeleteWithUndo(tx, msg) },
                        onCancelPendingDelete = { cancelPendingDelete() },
                        onShowInfoSnackbar = { msg -> showInfoSnackbar(msg) },
                    )
                }
            },
        )

        ReceiptCameraHost(
            scanner = actions.receiptScanner,
            budgetUiState = budgetUiState,
            selectedViewPeriod = budgetPeriodState.selectedViewPeriod,
            startHeightPx = editorHeightAnimatedState.value,
        )

        LaunchedEffect(budgetUiState.isCalculation) {
            localDragProgress = 0f
            externalSheetDragOffset = 0f
            collapseDragEndJob.value?.cancel()
        }
    }
    StatusBarPadding()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabletLayout(
    budgetUiState: BudgetUiState,
    actions: MainScreenActions,
    featureFlags: MainScreenFeatureFlags,
    budgetPeriodState: MainScreenBudgetPeriodState,
    contentHeight: Float,
    contentWidth: Float,
    localDensity: Density,
    windowInsets: PaddingValues,
    showCategoryGrid: Boolean,
    onShowCategoryGrid: () -> Unit,
    onHideCategoryGrid: () -> Unit,
    openWalletOnStart: Boolean,
    quickLogSwipeModifier: Modifier,
    queueDeleteWithUndo: (Transaction, String) -> Unit,
    cancelPendingDelete: () -> Unit,
    showInfoSnackbar: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    tutorialBoxState: TutorialBoxState? = null,
) {
    val configuration = LocalConfiguration.current
    val hasHardKeyboard =
        configuration.keyboard == Configuration.KEYBOARD_QWERTY
    val navigationBarOffset = windowInsets.calculateBottomPadding()
    val navBarHeightPx = with(localDensity) { navigationBarOffset.toPx() }

    val defaultInternalKeyboardHeightBase =
        (contentWidth / 2f)
            .coerceAtMost(with(localDensity) { 500.dp.toPx() })
            .coerceAtMost(contentHeight / 2.5f)
    val rowHeightPx = defaultInternalKeyboardHeightBase / 4
    val defaultInternalKeyboardHeight = rowHeightPx * 4
    val calcModeKeyboardHeight =
        if (hasHardKeyboard) defaultInternalKeyboardHeight else rowHeightPx * 5

    var localDragProgress by remember { mutableFloatStateOf(0f) }

    val effectiveProgressState = remember(budgetUiState.isCalculation) {
        derivedStateOf {
            if (budgetUiState.isCalculation) 1f - localDragProgress else localDragProgress
        }
    }
    val effectiveProgress by effectiveProgressState

    val internalKeyboardTargetState = remember(
        defaultInternalKeyboardHeight,
        calcModeKeyboardHeight,
        budgetUiState.isCalculation
    ) {
        derivedStateOf {
            defaultInternalKeyboardHeight + (calcModeKeyboardHeight - defaultInternalKeyboardHeight) * effectiveProgressState.value
        }
    }

    val keyboardAnimationSpec =
        remember<AnimationSpec<Float>>(localDragProgress) {
            if (localDragProgress > 0f && localDragProgress < 1f) {
                tween(durationMillis = 0)
            } else {
                tween(durationMillis = 200, easing = FastOutSlowInEasing)
            }
        }

    val keyboardHeightAnimatedState = animateFloatAsState(
        targetValue = internalKeyboardTargetState.value,
        animationSpec = keyboardAnimationSpec,
        label = "keyboardHeightAnimatedValue",
    )

    Row(modifier = Modifier.fillMaxSize()) {
        // The editor and numpad pane is deliberately pinned to the trailing edge in both
        // languages: the numpad is the hand side of the screen. In Arabic that means the
        // history pane takes the leading edge, so the child order is explicit rather than
        // left to the layout direction.
        val panes = tabletPaneOrder(LocalLayoutDirection.current)
        panes.forEachIndexed { index, pane ->
            when (pane) {
                TabletPane.EDITOR -> {
        // Editor and Numpad pane (50%)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
        ) {
            Card(
                shape = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = colorEditor,
                        contentColor = colorOnEditor,
                    ),
                modifier = Modifier.weight(1f),
            ) {
                MainScreenEditorSection(
                    budgetUiState = budgetUiState,
                    actions = actions,
                    featureFlags = featureFlags,
                    budgetPeriodState = budgetPeriodState,
                    showCategoryGrid = showCategoryGrid,
                    onShowCategoryGrid = onShowCategoryGrid,
                    onHideCategoryGrid = onHideCategoryGrid,
                    modifier = Modifier.fillMaxSize(),
                    openWalletOnStart = openWalletOnStart,
                    tutorialBoxState = tutorialBoxState,
                    showAnalyticsButton = false,
                    showSettingsButton = false,
                    onApply = {
                        actions.onProcessIntent(
                            MainScreenUiIntent.ProcessBudgetNumpadIntent(
                                BudgetNumpadIntent.ApplyTapped,
                            ),
                        )
                    }
                )
            }

            Card(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .animatedHeightPx { keyboardHeightAnimatedState.value + navBarHeightPx },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    MainScreenNumpadSection(
                        budgetUiState = budgetUiState,
                        showCategoryGrid = showCategoryGrid,
                        actions = actions,
                        featureFlags = featureFlags,
                        budgetPeriodState = budgetPeriodState,
                        effectiveProgress = effectiveProgress,
                        onDragProgressChanged = { progress -> localDragProgress = progress },
                        hasHardKeyboard = hasHardKeyboard,
                        tutorialBoxState = tutorialBoxState,
                    )
                }
            }
        }

        ReceiptCameraHost(
            scanner = actions.receiptScanner,
            budgetUiState = budgetUiState,
            selectedViewPeriod = budgetPeriodState.selectedViewPeriod,
            startHeightPx = 0f,
        )
                }
                TabletPane.HISTORY -> {
        // History pane (50%)
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(colorEditor)
                    .navigationBarsPadding(),
        ) {
            HistoryScreen(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(colorButton)
                        .then(quickLogSwipeModifier),
                onQueueDeleteWithUndo = { tx, msg, _ -> queueDeleteWithUndo(tx, msg) },
                onCancelPendingDelete = { cancelPendingDelete() },
                onShowInfoSnackbar = { msg -> showInfoSnackbar(msg) },
            )
        }

                }
            }
            if (index != panes.lastIndex) {
        VerticalDivider(
            modifier = Modifier.padding(horizontal = 8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        )

            }
        }
    }
}

@Composable
private fun ReceiptCameraHost(
    scanner: com.wafeer.app.presentation.ui.editor.receipt.ReceiptScannerState?,
    budgetUiState: BudgetUiState,
    selectedViewPeriod: BudgetPeriod?,
    startHeightPx: Float,
) {
    if (scanner == null) return
    com.wafeer.app.presentation.ui.editor.receipt.ReceiptCameraSheet(
        visible = scanner.isOpen,
        state = scanner.camera,
        startHeightPx = startHeightPx,
        budgetState = budgetUiState.budgetState,
        viewPeriod = selectedViewPeriod ?: BudgetPeriod.DAILY,
        splitMode = budgetUiState.budgetSettings?.splitMode ?: com.wafeer.app.domain.model.BudgetSplitMode.DYNAMIC,
        currencyCode = budgetUiState.budgetSettings?.currencyCode ?: "USD",
        onClose = scanner.close,
        onCapture = scanner.capture,
        onPickImage = scanner.pickImage,
        onSwitchCamera = scanner.switchCamera,
        onToggleTorch = scanner.toggleTorch,
        onToggleScanMode = scanner.toggleScanMode,
        onSwitchToQrMode = scanner.switchToQrMode,
        onDismissQrPrompt = scanner.dismissQrPrompt,
        cameraPreview = scanner.preview,
        modifier = Modifier.zIndex(2f),
    )
}

@Composable
private fun MainScreenNumpadSection(
    budgetUiState: BudgetUiState,
    showCategoryGrid: Boolean,
    actions: MainScreenActions,
    featureFlags: MainScreenFeatureFlags,
    budgetPeriodState: MainScreenBudgetPeriodState,
    effectiveProgress: Float,
    onDragProgressChanged: (Float) -> Unit,
    hasHardKeyboard: Boolean = false,
    modifier: Modifier = Modifier,
    tutorialBoxState: TutorialBoxState? = null,
) {
    val editorState =
        remember(budgetUiState) {
            EditorState(
                mode =
                    when (budgetUiState.editMode) {
                        EditorEditMode.ADD -> NumpadEditMode.ADD
                        EditorEditMode.EDIT -> NumpadEditMode.EDIT
                    },
                rawSpentValue = budgetUiState.numpadInput,
                stage = if (budgetUiState.numpadInput.isNotEmpty()) EditStage.EDIT_SPENT else EditStage.IDLE,
                currentSpent = budgetUiState.numpadInput,
                currentComment = budgetUiState.currentComment,
                editedTransaction = null,
            )
        }
    val categoryGridContent: (@Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit)? =
        if (showCategoryGrid && featureFlags.categoryGridModeEnabled) {
            {
                SavedCategoriesGrid(
                    tags = budgetUiState.tags,
                    selectedCategory = budgetUiState.currentComment,
                    onCategorySelected = { category ->
                        val comment = pickCategory(
                            comment = budgetUiState.currentComment,
                            tag = category,
                            input = budgetUiState.numpadInput,
                        )
                        actions.onProcessIntent(
                            MainScreenUiIntent.ProcessBudgetEditorIntent(
                                BudgetEditorIntent.CommentUpdated(comment),
                            ),
                        )
                    },
                    applyWindowInsets = false,
                    limits = CategoryLimitsUi(
                        statuses = budgetUiState.categoryLimits,
                        pendingAmount = budgetUiState.numpadInput.toBigDecimalOrNull(),
                        currencyCode = budgetUiState.budgetSettings?.currencyCode ?: "USD",
                        onSetLimit = { name, amount, unit ->
                            actions.onProcessIntent(
                                MainScreenUiIntent.ProcessBudgetEditorIntent(
                                    BudgetEditorIntent.SetCategoryLimit(name, amount, unit),
                                ),
                            )
                        },
                    ),
                )
            }
        } else {
            null
        }
    val budgetState = budgetUiState.budgetState
    val choosingLeftover = budgetPeriodState.showLeftoverChoice && budgetState != null
    var leftoverChoice by remember(choosingLeftover) {
        mutableStateOf(budgetUiState.lastLeftoverChoice ?: LeftoverChoice.SPREAD)
    }
    val closeLeftoverChoice = { budgetPeriodState.onLeftoverChoiceVisible(false) }
    val leftoverChoiceContent: (@Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit)? =
        if (choosingLeftover && budgetState != null) {
            {
                LeftoverChoiceList(
                    amount = budgetState.pendingLeftover,
                    remainingToday = budgetState.remainingToday,
                    dailyBudget = budgetState.dailyBudget,
                    daysRemaining = budgetState.daysRemaining,
                    currencyCode = budgetUiState.budgetSettings?.currencyCode ?: "USD",
                    selected = leftoverChoice,
                    onSelect = { leftoverChoice = it },
                )
            }
        } else {
            null
        }

    Numpad(
        modifier =
            modifier.then(
                tutorialBoxState?.let { state ->
                    Modifier.markForTutorial(state, index = 0)
                } ?: Modifier,
            ),
        editorState = if (choosingLeftover) editorState.copy(mode = NumpadEditMode.ADD) else editorState,
        hasHardKeyboard = hasHardKeyboard && !choosingLeftover,
        numberHintAnchorModifier = Modifier,
        applyHintAnchorModifier = Modifier,
        showThousandsShortcut = remember(budgetUiState.budgetSettings?.currencyCode) {
            SupportedCurrency.findByCode(budgetUiState.budgetSettings?.currencyCode ?: "USD")?.shouldShowThousandsShortcut == true
        },
        onNumberInput = { digit ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.NumberTapped(digit.toString()),
                ),
            )
            actions.onAdvanceTutorial(FirstLaunchTutorialStage.TAP_ANY_NUMBER)
        },
        onDotInput = {
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.DotTapped,
                ),
            )
        },
        onThousandsInput = {
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.NumberTapped("000"),
                ),
            )
            actions.onAdvanceTutorial(FirstLaunchTutorialStage.TAP_ANY_NUMBER)
        },
        onBackspace = {
            if (choosingLeftover) {
                closeLeftoverChoice()
            } else {
                actions.onProcessIntent(
                    MainScreenUiIntent.ProcessBudgetNumpadIntent(
                        BudgetNumpadIntent.BackspaceTapped,
                    ),
                )
            }
        },
        onBackspaceLongPress = {
            if (choosingLeftover) {
                closeLeftoverChoice()
            } else {
                actions.onProcessIntent(
                    MainScreenUiIntent.ProcessBudgetNumpadIntent(
                        BudgetNumpadIntent.ResetInputTapped,
                    ),
                )
            }
        },
        onOperatorInput = { op ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.OperatorTapped(op),
                ),
            )
        },
        onEqualsInput = {
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.EqualsTapped,
                ),
            )
        },
        onApply = {
            if (choosingLeftover) {
                actions.onLeftoverChoice(leftoverChoice)
                closeLeftoverChoice()
            } else {
                Log.d("MainScreen", "Numpad check/save button pressed")
                actions.onProcessIntent(
                    MainScreenUiIntent.ProcessBudgetNumpadIntent(
                        BudgetNumpadIntent.ApplyTapped,
                    ),
                )
                actions.onAdvanceTutorial(FirstLaunchTutorialStage.TAP_DONE_SAVE)
            }
        },
        onDragProgressChanged = onDragProgressChanged,
        dragProgress = effectiveProgress,
        isCalculation = budgetUiState.isCalculation && !choosingLeftover,
        onCalculationModeChanged = { enabled ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.SetCalculationMode(enabled),
                ),
            )
        },
        onShowSnackbar = actions.onShowSnackbar,
        onApplyLongPress = if (choosingLeftover) null else actions.receiptScanner?.launch,
        onTestNotifications = {
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.TriggerTestNotifications,
                ),
            )
        },
        enableCalculationMode = true,
        enableCalcModeSwipe = !showCategoryGrid && !choosingLeftover,
        leftContent = leftoverChoiceContent ?: categoryGridContent,
        backspaceIcon = if (choosingLeftover) {
            Icons.AutoMirrored.Rounded.ArrowBack
        } else {
            Icons.AutoMirrored.Rounded.Backspace
        },
        tutorialBoxState = tutorialBoxState,
    )
}

@Composable
private fun MainScreenEditorSection(
    budgetUiState: BudgetUiState,
    actions: MainScreenActions,
    featureFlags: MainScreenFeatureFlags,
    budgetPeriodState: MainScreenBudgetPeriodState,
    showCategoryGrid: Boolean,
    onShowCategoryGrid: () -> Unit,
    onHideCategoryGrid: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToSettings: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onOpenSmartTools: () -> Unit = {},
    onOpenReceiptScanner: (() -> Unit)? = actions.receiptScanner?.launch,
    openWalletOnStart: Boolean = false,
    tutorialBoxState: TutorialBoxState? = null,
    showAnalyticsButton: Boolean = true,
    showSettingsButton: Boolean = true,
    onFocus: () -> Unit = {},
    onApply: () -> Unit = {},
    onCategoryEditingChanged: (Boolean) -> Unit = {},
) {
    Editor(
        uiState = budgetUiState,
        animState = budgetUiState.animState,
        modifier = modifier,
        onApply = onApply,
        onOpenHistory = {},
        onOpenSettings = onNavigateToSettings,
        onOpenAnalytics = onNavigateToAnalytics,
        onOpenSmartTools = onOpenSmartTools,
        onOpenReceiptScanner = onOpenReceiptScanner,
        onUnresolvedSurplusBannerClick = actions.onUnresolvedSurplusBannerClick,
        onPendingLeftoverClick = { budgetPeriodState.onLeftoverChoiceVisible(true) },
        leftoverChoiceOpen = budgetPeriodState.showLeftoverChoice,
        onOpenWallet = {
            val noBudget =
                budgetUiState.budgetSettings == null || budgetUiState.budgetSettings.endDate == null
            actions.onProcessIntent(
                MainScreenUiIntent.ShowBudgetPeriodSheet(forceSetup = noBudget)
            )
        },
        openWalletOnStart = openWalletOnStart,
        showBudgetPeriodSheet = budgetPeriodState.showBudgetPeriodSheet,
        forceBudgetPeriodSheetSetup = budgetPeriodState.forceBudgetPeriodSheetSetup,
        selectedViewPeriod = budgetPeriodState.selectedViewPeriod,
        onPeriodSelected = budgetPeriodState.onPeriodSelected,
        onShowBudgetPeriodSheet = {
            val noBudget =
                budgetUiState.budgetSettings == null || budgetUiState.budgetSettings.endDate == null
            actions.onProcessIntent(
                MainScreenUiIntent.ShowBudgetPeriodSheet(forceSetup = noBudget)
            )
        },
        onHideBudgetPeriodSheet = {
            actions.onProcessIntent(MainScreenUiIntent.HideBudgetPeriodSheet)
        },
        onAnalyticsClickForTutorial = {
            actions.onAdvanceTutorial(FirstLaunchTutorialStage.TAP_ANALYTICS)
        },
        onFocus = onFocus,
        onCategoryEditingChanged = onCategoryEditingChanged,
        onCommentClick = {},
        onCommentUpdate = { comment ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.CommentUpdated(comment),
                ),
            )
        },
        onNoteUpdate = { note ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.NoteUpdated(note),
                ),
            )
        },
        onDeleteTag = { tag ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.DeleteTag(tag),
                ),
            )
        },
        onSetCategoryLimit = { name, amount, unit ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.SetCategoryLimit(name, amount, unit),
                ),
            )
        },
        onCreateCategory = actions.onCreateCategory,
        onRecurrentToggle = { enabled ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.SetRecurrentEnabled(enabled),
                ),
            )
        },
        onCreditToggle = { enabled ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.SetCreditEnabled(enabled),
                ),
            )
        },
        onWalletIncomeToggle = { enabled ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.SetWalletIncomeEnabled(enabled),
                ),
            )
        },
        onDismissTip = { tipId ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.DismissFinancialTip(tipId),
                ),
            )
        },
        onEntryDateTimeSelected = if (!featureFlags.entryDateTimePickerEnabled) null else { dateTime ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.EntryDateTimeSelected(dateTime),
                ),
            )
        },
        showCreditQuickToggleFeature = featureFlags.showCreditQuickToggleFeature,
        pillLayout = featureFlags.pillLayout,
        extraNoteEnabled = featureFlags.extraNoteEnabled,
        newCategoryTagEnabled = featureFlags.newCategoryTagEnabled,
        directCategoryPopupEnabled = featureFlags.directCategoryPopupEnabled,
        categoryGridModeEnabled = featureFlags.categoryGridModeEnabled,
        isCategoryGridVisible = showCategoryGrid,
        isCalculation = budgetUiState.isCalculation,
        onShowCategoryGrid = onShowCategoryGrid,
        onHideCategoryGrid = onHideCategoryGrid,
        onDisableCalculationMode = {
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetNumpadIntent(
                    BudgetNumpadIntent.SetCalculationMode(false),
                ),
            )
        },
        onDismissRecurrentDialog = {
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.DismissRecurrentDialog,
                ),
            )
        },
        onDismissCreditCutoffDialog = {
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.DismissCreditCutoffDialog,
                ),
            )
        },
        onRecurrentExpenseConfirm = { freq, date, day, fallbackComment ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.RecurrentExpenseApplied(
                        freq,
                        date,
                        day,
                        fallbackComment
                    ),
                ),
            )
        },
        onCreditCutoffConfirm = { day ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.CreditCutoffDayConfirmed(day),
                ),
            )
        },
        onSaveBudget = { settings ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.UpdateSettings(settings),
                ),
            )
        },
        onSaveAllowanceDays = { enabled, days ->
            actions.onProcessIntent(
                MainScreenUiIntent.ProcessBudgetEditorIntent(
                    BudgetEditorIntent.UpdateAllowanceDays(enabled, days),
                ),
            )
        },
        showAnalyticsButton = showAnalyticsButton,
        showSettingsButton = showSettingsButton,
        budgetPillHintAnchorModifier = tutorialBoxState
            ?.let { state -> Modifier.markForTutorial(state, index = 1) }
            ?: Modifier,
        analyticsHintAnchorModifier = tutorialBoxState
            ?.let { state -> Modifier.markForTutorial(state, index = 5) }
            ?: Modifier,
        tutorialBoxState = tutorialBoxState,
    )
}

@Preview
@PreviewScreenSizes
@Composable
private fun MainScreenPreview() {
    val configuration = LocalConfiguration.current
    val windowSizeClass =
        when {
            configuration.screenWidthDp < 600 -> WindowWidthSizeClass.Compact
            configuration.screenWidthDp < 840 -> WindowWidthSizeClass.Medium
            else -> WindowWidthSizeClass.Expanded
        }
    CompositionLocalProvider(LocalWindowSize provides windowSizeClass) {
        WafeerTheme {
            MainScreenContent(
                mainScreenState = MainScreenUiState(),
                budgetUiState =
                    BudgetUiState(
                        budgetSettings =
                            BudgetSettings(
                                totalBudget = BigDecimal("500.00"),
                                period = BudgetPeriod.DAILY,
                                startDate = LocalDate.now(),
                                currencyCode = "USD",
                            ),
                        budgetState =
                            BudgetState(
                                remainingToday = BigDecimal("110.00"),
                                totalSpentToday = BigDecimal("12.50"),
                                dailyBudget = BigDecimal("122.50"),
                                daysRemaining = 15,
                                progress = 0.1f,
                                isOverBudget = false,
                                totalBudget = BigDecimal("500.00"),
                                totalSpentInPeriod = BigDecimal("12.50"),
                            ),
                        transactions = emptyList(),
                        numpadInput = "12",
                        isNumpadValid = false,
                    ),
                actions =
                    MainScreenActions(
                        onProcessIntent = {},
                        onAdvanceTutorial = {},
                        onNavigateToAnalytics = {},
                        onNavigateToSettings = {},
                        onNavigateToWallet = {},
                        onPeriodSelected = {},
                    ),
                openWalletOnStart = false,
            )
        }
    }
}

private val EditorBottomInset = 8.dp
private val ImeExtraGap = 8.dp
private val ImeSettleDelay = 80.milliseconds
private val ImeHideDelay = 140.milliseconds

/** The two panes of the tablet layout, in the order they are drawn from the leading edge. */
internal enum class TabletPane { HISTORY, EDITOR }

/**
 * The editor and numpad pane stays on the trailing edge in both languages, so in Arabic the
 * history pane moves to the leading edge instead of the numpad moving to the left.
 */
internal fun tabletPaneOrder(layoutDirection: LayoutDirection): List<TabletPane> =
    if (layoutDirection == LayoutDirection.Rtl) {
        listOf(TabletPane.EDITOR, TabletPane.HISTORY)
    } else {
        listOf(TabletPane.HISTORY, TabletPane.EDITOR)
    }
