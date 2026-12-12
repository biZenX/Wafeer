package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.wafeer.app.domain.model.BudgetPeriod
import com.wafeer.app.domain.model.BudgetSettings
import com.wafeer.app.domain.model.Category
import com.wafeer.app.domain.model.Transaction
import com.wafeer.app.presentation.ui.analytics.AnalyticsState
import com.wafeer.app.presentation.ui.analytics.GraphGranularity
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.theme.component.budget.graphs.BudgetGraph
import com.wafeer.app.presentation.ui.theme.component.budget.graphs.BudgetGraphViewMode
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

class BudgetGraphScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.SHRINK,
        maxPercentDifference = 0.1,
    )

    private fun fixedDate(year: Int, month: Int, day: Int): Date {
        return Date.from(LocalDate.of(year, month, day).atStartOfDay(ZoneId.systemDefault()).toInstant())
    }

    private fun sampleSettings(start: LocalDate, end: LocalDate) = BudgetSettings(
        totalBudget = BigDecimal("1000"),
        period = BudgetPeriod.MONTHLY,
        startDate = start,
        endDate = end,
        currencyCode = "USD",
    )

    private fun mockTransactions(start: LocalDate): List<Transaction> {
        return listOf(
            Transaction(amount = BigDecimal("150.00"), date = start.atTime(10, 0)),
            Transaction(amount = BigDecimal("85.50"), date = start.plusDays(5).atTime(10, 0)),
            Transaction(amount = BigDecimal("120.00"), date = start.plusDays(10).atTime(10, 0)),
            Transaction(amount = BigDecimal("300.00"), date = start.plusDays(20).atTime(10, 0))
        )
    }

    /**
     * Header versus chart, because the two numbers are different on purpose.
     *
     * The header states the whole period's total: 150.00 + 85.50 + 120.00 + 300.00 = 655.50 over
     * 1-30 August. The chart under it is the hourly profile of the single selected day, 11 August,
     * whose only spend is 120.00 at 10:00. So the header reads 655.50 and the bars add up to 120.00.
     * That is the design, not a mismatch: the period total for the period, the hourly breakdown for
     * the day the user picked.
     */
    @Test
    fun budgetGraph_daysView_hourly() {
        Locale.setDefault(Locale.US)
        val start = LocalDate.of(2026, 8, 1)
        val end = LocalDate.of(2026, 8, 30)
        paparazzi.snapshot {
            WafeerTheme {
                Box(modifier = Modifier.padding(16.dp)) {
                    BudgetGraph(
                        state = AnalyticsState(
                            spends = mockTransactions(start),
                            startPeriodDate = fixedDate(2026, 8, 1),
                            finishPeriodDate = fixedDate(2026, 8, 30),
                            budgetSettingsForDisplay = sampleSettings(start, end),
                            graphGranularity = GraphGranularity.DAYS,
                            currencyCode = "USD",
                            isLoading = false,
                        ),
                        onGranularityChanged = {},
                        selectedDate = start.plusDays(10),
                    )
                }
            }
        }
    }

    /**
     * The same fixture as above with the selection moved to the first day of the period, 1 August,
     * which holds one spend of 150.00 at 10:00. The header is still the 655.50 period total while
     * the chart shows that one day, so this image and the previous one differ in the bars and not
     * in the header.
     */
    @Test
    fun budgetGraph_daysView_hourly_atPeriodStart() {
        Locale.setDefault(Locale.US)
        val start = LocalDate.of(2026, 8, 1)
        val end = LocalDate.of(2026, 8, 30)
        paparazzi.snapshot {
            WafeerTheme {
                Box(modifier = Modifier.padding(16.dp)) {
                    BudgetGraph(
                        state = AnalyticsState(
                            spends = mockTransactions(start),
                            startPeriodDate = fixedDate(2026, 8, 1),
                            finishPeriodDate = fixedDate(2026, 8, 30),
                            budgetSettingsForDisplay = sampleSettings(start, end),
                            graphGranularity = GraphGranularity.DAYS,
                            currencyCode = "USD",
                            isLoading = false,
                        ),
                        onGranularityChanged = {},
                        selectedDate = start,
                    )
                }
            }
        }
    }

    @Test
    fun budgetGraph_categoriesView_hourly() {
        Locale.setDefault(Locale.US)
        val start = LocalDate.of(2026, 8, 1)
        val end = LocalDate.of(2026, 8, 30)
        val selectedDay = LocalDate.of(2026, 8, 3)
        val categories = listOf(
            Category(id = 1L, name = "Groceries"),
            Category(id = 2L, name = "Transport"),
        )
        val spends = listOf(
            Transaction(amount = BigDecimal("15.00"), date = selectedDay.atTime(8, 0), categoryId = 1L),
            Transaction(amount = BigDecimal("6.00"), date = selectedDay.atTime(9, 30), categoryId = 2L),
            Transaction(amount = BigDecimal("42.00"), date = selectedDay.atTime(13, 0), categoryId = null),
            // A different day's spends must not leak into the selected day's hourly breakdown.
            Transaction(amount = BigDecimal("300.00"), date = selectedDay.plusDays(1).atTime(10, 0), categoryId = 1L),
        )
        paparazzi.snapshot {
            WafeerTheme {
                Box(modifier = Modifier.padding(16.dp)) {
                    BudgetGraph(
                        state = AnalyticsState(
                            spends = spends,
                            categories = categories,
                            startPeriodDate = fixedDate(2026, 8, 1),
                            finishPeriodDate = fixedDate(2026, 8, 30),
                            budgetSettingsForDisplay = sampleSettings(start, end),
                            graphGranularity = GraphGranularity.DAYS,
                            currencyCode = "USD",
                            isLoading = false,
                        ),
                        onGranularityChanged = {},
                        initialViewMode = BudgetGraphViewMode.CATEGORIES,
                        // Settled bars: one frame of an entry animation that starts at zero
                        // would capture the whole chart empty.
                        animateBars = false,
                        selectedDate = selectedDay,
                    )
                }
            }
        }
    }

    @Test
    fun budgetGraph_categoriesView_hourly_sameHourMultipleCategories() {
        Locale.setDefault(Locale.US)
        val start = LocalDate.of(2026, 8, 1)
        val end = LocalDate.of(2026, 8, 7)
        val selectedDay = LocalDate.of(2026, 8, 3)
        val categories = listOf(
            Category(id = 1L, name = "Groceries"),
            Category(id = 2L, name = "Transport"),
        )
        val spends = listOf(
            Transaction(amount = BigDecimal("25.00"), date = selectedDay.atTime(12, 15), categoryId = 1L),
            Transaction(amount = BigDecimal("10.00"), date = selectedDay.atTime(12, 45), categoryId = 2L),
        )
        paparazzi.snapshot {
            WafeerTheme {
                Box(modifier = Modifier.padding(16.dp)) {
                    BudgetGraph(
                        state = AnalyticsState(
                            spends = spends,
                            categories = categories,
                            startPeriodDate = fixedDate(2026, 8, 1),
                            finishPeriodDate = fixedDate(2026, 8, 7),
                            budgetSettingsForDisplay = sampleSettings(start, end),
                            graphGranularity = GraphGranularity.DAYS,
                            currencyCode = "USD",
                            isLoading = false,
                        ),
                        onGranularityChanged = {},
                        initialViewMode = BudgetGraphViewMode.CATEGORIES,
                        // Settled bars: one frame of an entry animation that starts at zero
                        // would capture the whole chart empty.
                        animateBars = false,
                        selectedDate = selectedDay,
                    )
                }
            }
        }
    }

    @Test
    fun budgetGraph_categoriesView_empty() {
        Locale.setDefault(Locale.US)
        val start = LocalDate.of(2026, 8, 1)
        val end = LocalDate.of(2026, 8, 7)
        paparazzi.snapshot {
            WafeerTheme {
                Box(modifier = Modifier.padding(16.dp)) {
                    BudgetGraph(
                        state = AnalyticsState(
                            spends = emptyList(),
                            startPeriodDate = fixedDate(2026, 8, 1),
                            finishPeriodDate = fixedDate(2026, 8, 7),
                            budgetSettingsForDisplay = sampleSettings(start, end),
                            graphGranularity = GraphGranularity.DAYS,
                            currencyCode = "USD",
                            isLoading = false,
                        ),
                        onGranularityChanged = {},
                        initialViewMode = BudgetGraphViewMode.CATEGORIES,
                        // Settled bars: one frame of an entry animation that starts at zero
                        // would capture the whole chart empty.
                        animateBars = false,
                        selectedDate = LocalDate.of(2026, 8, 3),
                    )
                }
            }
        }
    }
}
