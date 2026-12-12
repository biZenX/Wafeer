package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Locale

/** Scratch: the status-bar mark at real size, the toolbar at two widths, and the language step. */
class ScratchV111PreviewTest {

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

    @Test
    fun languageStepWithEgyptian() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme {
                    LanguageStep(onLanguageConfirmed = {})
                }
            }
        }
    }
}

/** The toolbar at a narrow width (320dp) with a long amount in the capsule. */
class ScratchToolbarNarrowPreviewTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 320, screenHeightDp = 640),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarNarrowWithLongAmount() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme {
                    Editor(
                        uiState = longAmountState(),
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
    }
}

/** The same toolbar at his own device width (360dp). */
class ScratchToolbarPhonePreviewTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidthDp = 360, screenHeightDp = 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarPhoneWithLongAmount() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme {
                    Editor(
                        uiState = longAmountState(),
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
    }
}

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
