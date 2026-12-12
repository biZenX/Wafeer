package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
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
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.theme.component.budget.pill.BudgetPill
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Locale

/** Scratch: the pill in Arabic, to show the amount reads ١٨١٫٣٣ in the right order. */
class ScratchPillArabicTest {

    companion object {
        init {
            System.setProperty("app.cash.paparazzi.defaultLocale", "ar")
        }
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun pillArabic() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme {
                    Box(modifier = Modifier.padding(16.dp)) {
                        BudgetPill(
                            budgetState = BudgetState(
                                remainingToday = BigDecimal("181.33"),
                                totalSpentToday = BigDecimal("18.67"),
                                dailyBudget = BigDecimal("200.00"),
                                daysRemaining = 15,
                                progress = 0.09f,
                                isOverBudget = false,
                                totalBudget = BigDecimal("5000.00"),
                                totalSpentInPeriod = BigDecimal("18.67")
                            ),
                            budgetSettings = BudgetSettings(
                                totalBudget = BigDecimal("5000.00"),
                                period = BudgetPeriod.DAILY,
                                startDate = LocalDate.now(),
                                currencyCode = "EGP"
                            ),
                            viewPeriod = BudgetPeriod.DAILY,
                            currencyCode = "EGP",
                            onOpenBudgetSheet = { },
                        )
                    }
                }
            }
        }
    }
}
