package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.wafeer.app.R
import com.wafeer.app.domain.model.BudgetPeriod
import com.wafeer.app.domain.model.BudgetSettings
import com.wafeer.app.domain.model.BudgetState
import com.wafeer.app.presentation.ui.budget.BudgetUiState
import com.wafeer.app.presentation.ui.editor.AnimState
import com.wafeer.app.presentation.ui.editor.Editor
import com.wafeer.app.presentation.ui.onboarding.LanguageStep
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.tutorial.TutorialOverlay
import com.wafeer.app.presentation.ui.tutorial.WafeerTourStep
import com.wafeer.app.presentation.ui.tutorial.wafeerTourOrder
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Locale

/**
 * Scratch: the pieces he reported on, rendered at real sizes.
 *
 * Everything here is rendered at a device width with a real amount, in the locale he runs, so a
 * screen that only looks right at one width cannot pass unnoticed.
 */

private fun arEg() = Locale.forLanguageTag("ar-EG")

private fun longAmountState(): BudgetUiState = BudgetUiState(
    budgetSettings = BudgetSettings(
        totalBudget = BigDecimal("300000.00"),
        period = BudgetPeriod.MONTHLY,
        startDate = LocalDate.of(2026, 12, 1),
        endDate = LocalDate.of(2026, 12, 31),
        currencyCode = "EGP",
        daysInPeriod = 31,
    ),
    budgetState = BudgetState(
        remainingToday = BigDecimal("1234567.89"),
        totalSpentToday = BigDecimal("20.95"),
        dailyBudget = BigDecimal("100.00"),
        daysRemaining = 19,
        progress = 0.21f,
        isOverBudget = false,
        totalBudget = BigDecimal("300000.00"),
        totalSpentInPeriod = BigDecimal("20451.30"),
    ),
    transactions = emptyList(),
    selectedDate = LocalDate.of(2026, 12, 13),
    currentPeriodStartedAtMillis = LocalDate.of(2026, 12, 1).toEpochDay(),
    currentPeriodId = 7L,
)

private fun noBudgetState(): BudgetUiState = BudgetUiState(
    budgetSettings = null,
    budgetState = null,
    transactions = emptyList(),
    selectedDate = LocalDate.of(2026, 12, 13),
    currentPeriodStartedAtMillis = LocalDate.of(2026, 12, 1).toEpochDay(),
    currentPeriodId = 7L,
)

@androidx.compose.runtime.Composable
private fun EditorAt(state: BudgetUiState, rtl: Boolean) {
    val dir = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides dir) {
        WafeerTheme {
            Editor(
                uiState = state,
                animState = AnimState.IDLE,
                onFocus = {},
                onOpenHistory = {},
                onOpenSettings = {},
                onCommentClick = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** The icon as the status bar draws it, next to the time, plus the larger sizes for detail. */
class ScratchStatusBarMarkTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun statusBarMarkAtRealSize() {
        paparazzi.snapshot {
            Column(modifier = Modifier.background(Color(0xFF141414))) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("1:18", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Image(
                        painterResource(R.drawable.ic_notification),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.size(24.dp),
                    )
                    Text("471 B/s", color = Color.White, fontSize = 11.sp)
                }
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    listOf(24, 48, 96).forEach { size ->
                        Image(
                            painterResource(R.drawable.ic_notification),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier.size(size.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Every step of the tour, at his width, in Egyptian Arabic: the card must carry its words. */
class ScratchTourStepsTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 360, screenHeightDp = 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun everyTourStepHasItsWords() {
        Locale.setDefault(arEg())
        val order = wafeerTourOrder(hasNoBudget = false)
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme {
                    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF101010))) {
                        order.forEachIndexed { position, index ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                TutorialOverlay(
                                    bounds = Rect(40f, 700f, 940f, 900f),
                                    canvasSize = Size(1080f, 2400f),
                                    index = index,
                                    currentStep = position,
                                    totalSteps = order.size,
                                    isVirtual = false,
                                    tutorialTarget = { WafeerTourStep(it, hasNoBudget = false) },
                                    onNext = {},
                                    onSkipAll = {},
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun setupFirstTourStepHasItsWords() {
        Locale.setDefault(arEg())
        val order = wafeerTourOrder(hasNoBudget = true)
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF101010))) {
                        TutorialOverlay(
                            bounds = Rect(40f, 300f, 940f, 500f),
                            canvasSize = Size(1080f, 2400f),
                            index = order.first(),
                            currentStep = 0,
                            totalSteps = order.size,
                            isVirtual = false,
                            tutorialTarget = { WafeerTourStep(it, hasNoBudget = true) },
                            onNext = {},
                            onSkipAll = {},
                        )
                    }
                }
            }
        }
    }
}

/** The language step, which now has to offer مصري. */
class ScratchLanguageStepTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 360, screenHeightDp = 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun languageStepWithEgyptian() {
        Locale.setDefault(arEg())
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme { LanguageStep(onLanguageConfirmed = {}) }
            }
        }
    }
}

/** The toolbar across the widths that have to work, in both locales, at normal and large text. */
class ScratchToolbarSmallArTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 320, screenHeightDp = 640),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt320Ar() {
        Locale.setDefault(arEg())
        paparazzi.snapshot { EditorAt(longAmountState(), rtl = true) }
    }
}

class ScratchToolbarSmallArLargeTextTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 320, screenHeightDp = 640, fontScale = 1.3f),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt320ArLargeText() {
        Locale.setDefault(arEg())
        paparazzi.snapshot { EditorAt(longAmountState(), rtl = true) }
    }
}

class ScratchToolbarPhoneArTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 360, screenHeightDp = 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt360Ar() {
        Locale.setDefault(arEg())
        paparazzi.snapshot { EditorAt(longAmountState(), rtl = true) }
    }
}

class ScratchToolbarPhoneArLargeTextTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 360, screenHeightDp = 740, fontScale = 1.3f),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt360ArLargeText() {
        Locale.setDefault(arEg())
        paparazzi.snapshot { EditorAt(longAmountState(), rtl = true) }
    }
}

class ScratchToolbarLargeEnTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 430, screenHeightDp = 900),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt430En() {
        Locale.setDefault(Locale.US)
        paparazzi.snapshot { EditorAt(longAmountState(), rtl = false) }
    }
}

class ScratchToolbarTabletEnTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 600, screenHeightDp = 960),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt600En() {
        Locale.setDefault(Locale.US)
        paparazzi.snapshot { EditorAt(longAmountState(), rtl = false) }
    }
}

/** No budget yet: the capsule must invite setup, not shout that a limit was exceeded. */
class ScratchToolbarNoBudgetTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 360, screenHeightDp = 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarWithNoBudget() {
        Locale.setDefault(arEg())
        paparazzi.snapshot { EditorAt(noBudgetState(), rtl = true) }
    }
}
