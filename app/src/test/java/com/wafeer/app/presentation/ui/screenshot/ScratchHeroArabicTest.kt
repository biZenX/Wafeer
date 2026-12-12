package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.wafeer.app.domain.model.BudgetPeriod
import com.wafeer.app.domain.model.BudgetSettings
import com.wafeer.app.domain.model.BudgetState
import com.wafeer.app.domain.model.FirstLaunchTutorialStage
import com.wafeer.app.domain.model.Transaction
import com.wafeer.app.presentation.LocalWindowInsets
import com.wafeer.app.presentation.LocalWindowSize
import com.wafeer.app.presentation.ui.budget.BudgetUiState
import com.wafeer.app.presentation.ui.editor.AnimState
import com.wafeer.app.presentation.ui.editor.Editor
import com.wafeer.app.presentation.ui.home.MainScreenActions
import com.wafeer.app.presentation.ui.home.MainScreenContent
import com.wafeer.app.presentation.ui.home.MainScreenUiState
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.util.font.format.formatCurrencySymbolOnly
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Locale

/**
 * Scratch export of the marketing screens in Arabic at device resolution.
 *
 * Nothing here is a golden and nothing is committed: the Record screenshot goldens workflow
 * uploads the renders and this class is deleted afterwards.
 */
class ScratchHeroArabicTest {

    companion object {
        init {
            // Paparazzi resolves its resources when the rule is created, so the locale has to be
            // set before that: the gradle test config pins the property to "en" for the suite.
            System.setProperty("app.cash.paparazzi.defaultLocale", "ar")
        }
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.NORMAL,
        useDeviceResolution = true,
    )

    @Before
    fun arabic() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
    }

    @Test
    fun heroHomeArabic() {
        paparazzi.snapshot {
            MainScreenArabic(budgetUiState = arabicBudgetState().copy(numpadInput = ""))
        }
    }

    @Test
    fun heroEditorArabic() {
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme {
                    Editor(
                        uiState = arabicBudgetState().copy(
                            numpadInput = "114.00",
                            isNumpadValid = true,
                            animState = AnimState.EDITING,
                            currentComment = "عشاء مع الأصدقاء",
                            tags = listOf("مطاعم", "أصدقاء"),
                        ),
                        animState = AnimState.EDITING,
                        onFocus = {},
                        onOpenHistory = {},
                        onOpenSettings = {},
                        onCommentClick = {},
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    /** Renders the digit run and a formatted amount alone, to see how each one lays out. */
    @Test
    fun heroDigitsProbe() {
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "١٢٣٤٥٦٧٨٩٠",
                    fontSize = TextUnit(48f, TextUnitType.Sp),
                )
                Text(
                    text = "بدون عزل: ١١٤",
                    fontSize = TextUnit(48f, TextUnitType.Sp),
                )
                Text(
                    text = "بعزل: " + com.wafeer.app.presentation.util.font.format.isolateLtr("١١٤"),
                    fontSize = TextUnit(48f, TextUnitType.Sp),
                )
                Text(
                    text = formatCurrencySymbolOnly(
                        value = BigDecimal("420.00"),
                        currencyCode = "EGP",
                        locale = Locale.forLanguageTag("ar-EG"),
                    ),
                    fontSize = TextUnit(48f, TextUnitType.Sp),
                )
            }
            }
        }
    }
}

@Composable
private fun MainScreenArabic(budgetUiState: BudgetUiState) {
    CompositionLocalProvider(
        LocalWindowSize provides WindowWidthSizeClass.Compact,
        LocalWindowInsets provides PaddingValues(0.dp),
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        WafeerTheme {
            MainScreenContent(
                mainScreenState = MainScreenUiState(
                    onboardingCompleted = true,
                    tutorialStage = FirstLaunchTutorialStage.COMPLETED,
                    showCreditQuickToggleFeature = true,
                    directCategoryPopupEnabled = false,
                    categoryGridModeEnabled = false,
                    showBudgetPeriodSheet = false,
                    forceBudgetPeriodSheetSetup = false,
                    selectedViewPeriod = BudgetPeriod.DAILY,
                ),
                budgetUiState = budgetUiState,
                actions = MainScreenActions(
                    onProcessIntent = {},
                    onAdvanceTutorial = {},
                ),
                openWalletOnStart = false,
            )
        }
    }
}

private fun arabicBudgetState(): BudgetUiState = BudgetUiState(
    budgetSettings = BudgetSettings(
        totalBudget = BigDecimal("12000.00"),
        period = BudgetPeriod.MONTHLY,
        startDate = LocalDate.of(2026, 12, 1),
        endDate = LocalDate.of(2026, 12, 30),
        currencyCode = "EGP",
        daysInPeriod = 30,
    ),
    budgetState = BudgetState(
        remainingToday = BigDecimal("420.00"),
        totalSpentToday = BigDecimal("245.50"),
        dailyBudget = BigDecimal("665.50"),
        daysRemaining = 18,
        progress = 0.42f,
        isOverBudget = false,
        totalBudget = BigDecimal("12000.00"),
        totalSpentInPeriod = BigDecimal("5012.75"),
    ),
    transactions = listOf(
        Transaction(
            id = 1L,
            amount = BigDecimal("245.50"),
            comment = "عشاء مع الأصدقاء",
            date = LocalDate.of(2026, 12, 12).atTime(20, 30),
            periodId = 7L,
        ),
        Transaction(
            id = 2L,
            amount = BigDecimal("180.00"),
            comment = "بقالة الأسبوع",
            date = LocalDate.of(2026, 12, 12).atTime(11, 5),
            periodId = 7L,
        ),
        Transaction(
            id = 3L,
            amount = BigDecimal("75.00"),
            comment = "تاكسي",
            date = LocalDate.of(2026, 12, 11).atTime(9, 20),
            periodId = 7L,
        ),
    ),
    selectedDate = LocalDate.of(2026, 12, 12),
    currentPeriodStartedAtMillis = LocalDate.of(2026, 12, 1).toEpochDay(),
    currentPeriodId = 7L,
)
