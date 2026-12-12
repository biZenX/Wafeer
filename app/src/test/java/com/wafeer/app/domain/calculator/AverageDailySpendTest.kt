package com.wafeer.app.domain.calculator

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class AverageDailySpendTest {

    private val start = LocalDate.of(2026, 12, 1)
    private val end = LocalDate.of(2026, 12, 30)

    @Test
    fun mid_period_divides_by_elapsed_days_including_today() {
        assertThat(averageSpendDays(start, end, today = LocalDate.of(2026, 12, 5))).isEqualTo(5)
    }

    @Test
    fun finished_period_counts_every_day_including_the_last() {
        assertThat(averageSpendDays(start, end, today = LocalDate.of(2027, 1, 10))).isEqualTo(30)
    }

    @Test
    fun first_day_counts_as_one() {
        assertThat(averageSpendDays(start, end, today = start)).isEqualTo(1)
    }

    @Test
    fun future_start_still_divides_by_at_least_one() {
        assertThat(averageSpendDays(start, end, today = LocalDate.of(2026, 11, 20))).isEqualTo(1)
    }

    @Test
    fun spring_forward_dst_does_not_lose_a_day() {
        val dstStart = LocalDate.of(2026, 3, 1)
        val dstEnd = LocalDate.of(2026, 3, 31)
        assertThat(averageSpendDays(dstStart, dstEnd, today = LocalDate.of(2026, 4, 5))).isEqualTo(31)
    }

    @Test
    fun average_is_total_over_elapsed_days() {
        val average = averageDailySpend(
            amounts = listOf(BigDecimal("600"), BigDecimal("400"), BigDecimal("-50")),
            days = 5,
        )
        assertThat(average).isEqualTo(BigDecimal("200.00"))
    }

    @Test
    fun no_spends_has_no_average() {
        assertThat(averageDailySpend(emptyList(), days = 5)).isNull()
    }

    @Test
    fun early_closed_period_counts_days_until_the_actual_finish() {
        val actual = LocalDate.of(2026, 12, 10)
        assertThat(
            averageSpendDays(start, end, actualFinish = actual, today = LocalDate.of(2026, 12, 12))
        ).isEqualTo(10)
    }

    @Test
    fun early_closed_period_uses_the_earlier_of_planned_and_actual_finish() {
        // An actual finish later than the plan must not stretch the divisor past the period.
        assertThat(
            averageSpendDays(start, end, actualFinish = LocalDate.of(2027, 1, 15), today = LocalDate.of(2027, 2, 1))
        ).isEqualTo(30)
    }

    @Test
    fun missing_actual_finish_keeps_the_planned_window() {
        assertThat(
            averageSpendDays(start, end, actualFinish = null, today = LocalDate.of(2026, 12, 5))
        ).isEqualTo(5)
    }

    @Test
    fun early_close_lowers_the_divisor_versus_the_planned_end() {
        // The bug this guards: dividing an early-closed period by the planned end date
        // spreads the spending over days that never happened.
        val actual = LocalDate.of(2026, 12, 10)
        val today = LocalDate.of(2026, 12, 12)
        val plannedDays = averageSpendDays(start, end, today = today)
        val actualDays = averageSpendDays(start, end, actualFinish = actual, today = today)
        assertThat(plannedDays).isEqualTo(12)
        assertThat(actualDays).isEqualTo(10)
        assertThat(
            averageDailySpend(listOf(BigDecimal("120.00")), actualDays)
        ).isEqualTo(BigDecimal("12.00"))
        assertThat(
            averageDailySpend(listOf(BigDecimal("120.00")), plannedDays)
        ).isEqualTo(BigDecimal("10.00"))
    }
}
