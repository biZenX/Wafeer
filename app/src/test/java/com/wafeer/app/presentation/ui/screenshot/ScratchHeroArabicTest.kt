package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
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
 * uploads the renders and this class is deleted afterwards. The gradle test config pins
 * `app.cash.paparazzi.defaultLocale=en` for the whole suite, so each test sets it back to
 * Arabic before the snapshot is rendered.
 */
class ScratchHeroArabicTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.NORMAL,
        useDeviceResolution = true,
    )

    companion object {
        init {
            // Paparazzi resolves its resources when the rule is created, so the locale has to
            // be set before that: the gradle test config pins the property to "en" for the suite.
            System.setProperty("app.cash.paparazzi.defaultLocale", "ar")
        }
    }

    @Before
    fun arabic() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
    }

    @Test
    fun heroHomeArabic() {
        paparazzi.snapshot {
            MainScreenArabic(
                budgetUiState = arabicBudgetState().copy(numpadInput = ""),
            )
        }
    }

    @Test
    fun heroEditorArabic() {
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            WafeerTheme {
                Editor(
                    uiState = arabicBudgetState().copy(
                        numpadInput = "245.50",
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

    @Test
    fun heroDigitsProbe() {
        paparazzi.snapshot {
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxSize()) {
                androidx.compose.material3.Text(
                    text = "١٢٣٤٥٦٧٨٩٠",
                    fontSize = androidx.compose.ui.unit.TextUnit(48f, androidx.compose.ui.unit.TextUnitType.Sp),
                )
                androidx.compose.material3.Text(
                    text = com.wafeer.app.presentation.util.font.format.formatCurrencySymbolOnly(
                        value = java.math.BigDecimal("420.00"),
                        currencyCode = "EGP",
                        locale = java.util.Locale.forLanguageTag("ar-EG"),
                    ),
                    fontSize = androidx.compose.ui.unit.TextUnit(48f, androidx.compose.ui.unit.TextUnitType.Sp),
                )
            }
        }
    }
}
