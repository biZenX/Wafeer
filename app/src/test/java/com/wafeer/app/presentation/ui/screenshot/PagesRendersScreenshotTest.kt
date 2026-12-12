package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.wafeer.app.domain.model.BudgetPeriod
import com.wafeer.app.domain.model.BudgetSettings
import com.wafeer.app.domain.model.BudgetState
import com.wafeer.app.domain.model.Category
import com.wafeer.app.domain.model.Transaction
import com.wafeer.app.presentation.LocalWindowInsets
import com.wafeer.app.presentation.LocalWindowSize
import com.wafeer.app.presentation.ui.analytics.Analytics
import com.wafeer.app.presentation.ui.analytics.AnalyticsActions
import com.wafeer.app.presentation.ui.analytics.AnalyticsState
import com.wafeer.app.presentation.ui.analytics.GraphGranularity
import com.wafeer.app.presentation.ui.editor.sheets.BudgetPeriodSheet
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.theme.component.budget.graphs.BudgetGraphViewMode
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

/**
 * Full-frame 1080x2340 renders for the Pages site. These are exports, not goldens: nothing here
 * is committed as a baseline. Every image is the real composable at device resolution, English
 * locale, with fixed sample data and no tooltip, sheet or test chrome on top.
 */
class PagesRendersScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.NORMAL,
        useDeviceResolution = true,
        maxPercentDifference = 10.0,
    )

    @Test
    fun pagesAnalyticsTrend() {
        Locale.setDefault(Locale.US)
        paparazzi.snapshot {
            AnalyticsFrame(
                state = analyticsState(categoriesMode = false),
            )
        }
    }

    @Test
    fun pagesAnalyticsCategories() {
        Locale.setDefault(Locale.US)
        paparazzi.snapshot {
            AnalyticsFrame(
                state = analyticsState(categoriesMode = true),
                viewMode = BudgetGraphViewMode.CATEGORIES,
            )
        }
    }

    @Test
    fun pagesTotalBudgetSheetHealthy() {
        Locale.setDefault(Locale.US)
        val today = LocalDate.now()
        val settings = BudgetSettings(
            totalBudget = BigDecimal("900.00"),
            period = BudgetPeriod.MONTHLY,
            startDate = today.minusDays(9),
            endDate = today.plusDays(20),
            currencyCode = "USD",
            daysInPeriod = 30,
        )
        val state = BudgetState(
            remainingToday = BigDecimal("46.00"),
            totalSpentToday = BigDecimal("12.50"),
            dailyBudget = BigDecimal("58.50"),
            daysRemaining = 21,
            progress = 0.23f,
            isOverBudget = false,
            totalBudget = BigDecimal("900.00"),
            totalSpentInPeriod = BigDecimal("210.00"),
            periodTotalDays = 30,
        )
        paparazzi.snapshot {
            WafeerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    BudgetPeriodSheet(
                        budgetSettings = settings,
                        budgetState = state,
                        selectedPeriod = BudgetPeriod.DAILY,
                        currencyCode = "USD",
                        onPeriodSelected = {},
                        onSaveBudget = {},
                    )
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun AnalyticsFrame(
    state: AnalyticsState,
    viewMode: BudgetGraphViewMode = BudgetGraphViewMode.CUMULATIVE,
) {
    CompositionLocalProvider(
        LocalWindowSize provides WindowWidthSizeClass.Compact,
        LocalWindowInsets provides PaddingValues(0.dp),
    ) {
        WafeerTheme {
            Box(modifier = Modifier.fillMaxSize()) {
                Analytics(
                    state = state,
                    actions = AnalyticsActions(
                        onCreateNewPeriod = {},
                        onClose = {},
                        onExportCSV = {},
                    ),
                    activityResultRegistryOwner = null,
                    showTutorialOverride = false,
                    initialGraphViewMode = viewMode,
                    // One frame of the bar entry animation would capture the chart empty.
                    animateGraphBars = false,
                )
            }
        }
    }
}

private fun analyticsState(categoriesMode: Boolean): AnalyticsState {
    val today = LocalDate.of(2026, 1, 15)
    val start = today.withDayOfMonth(1)
    val end = today.withDayOfMonth(30)
    val categories = listOf(
        Category(id = 1L, name = "Groceries"),
        Category(id = 2L, name = "Dining"),
        Category(id = 3L, name = "Transport"),
        Category(id = 4L, name = "Health"),
    )
    val spends = listOf(
        spend(101L, "82.40", today.minusDays(13), 10, 1L),
        spend(102L, "34.20", today.minusDays(12), 13, 2L),
        spend(103L, "18.00", today.minusDays(12), 18, 3L),
        spend(104L, "56.75", today.minusDays(10), 11, 1L),
        spend(105L, "29.90", today.minusDays(9), 20, 4L),
        spend(106L, "44.10", today.minusDays(8), 9, 2L),
        spend(107L, "23.60", today.minusDays(7), 17, 3L),
        spend(108L, "61.30", today.minusDays(6), 12, 1L),
        spend(109L, "15.40", today.minusDays(5), 8, 4L),
        spend(110L, "38.90", today.minusDays(4), 19, 2L),
        spend(111L, "27.50", today.minusDays(3), 14, 3L),
        spend(112L, "48.60", today.minusDays(2), 11, 1L),
        spend(113L, "22.80", today.minusDays(1), 16, 2L),
        spend(114L, "19.90", today.minusDays(1), 21, 4L),
    )
    val settings = BudgetSettings(
        totalBudget = BigDecimal("1200.00"),
        period = BudgetPeriod.MONTHLY,
        startDate = start,
        endDate = end,
        currencyCode = "USD",
        daysInPeriod = 30,
    )
    val state = BudgetState(
        remainingToday = BigDecimal("58.40"),
        totalSpentToday = BigDecimal("42.70"),
        dailyBudget = BigDecimal("101.10"),
        daysRemaining = 15,
        progress = 0.44f,
        isOverBudget = false,
        totalBudget = BigDecimal("1200.00"),
        totalSpentInPeriod = spends.fold(BigDecimal.ZERO) { acc, t -> acc + t.amount },
        periodTotalDays = 30,
    )
    return AnalyticsState(
        periodFinished = false,
        transactions = spends,
        spends = spends,
        categories = if (categoriesMode) categories else emptyList(),
        wholeBudget = BigDecimal("1200.00"),
        currencyCode = "USD",
        budgetSettingsForDisplay = settings,
        budgetStateForDisplay = state,
        showRolloverStyleInBudgetDisplay = false,
        isLoading = false,
        startPeriodDate = atStartOfDay(start),
        finishPeriodDate = atStartOfDay(end),
        graphGranularity = GraphGranularity.TOTAL,
        extraAffordableDaysFromRemaining = 0,
    )
}

private fun spend(id: Long, amount: String, day: LocalDate, hour: Int, categoryId: Long) =
    Transaction(
        id = id,
        amount = BigDecimal(amount),
        comment = "",
        date = day.atTime(hour, 0),
        categoryId = categoryId,
        periodId = 7L,
    )

private fun atStartOfDay(date: LocalDate): Date =
    Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant())
