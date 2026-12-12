package com.wafeer.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

data class CreditCard(
    val cutoffDay: Int,
    val gracePeriodDays: Long = 20
)

fun calculatePaymentDueDate(card: CreditCard, targetDate: LocalDate = LocalDate.now()): LocalDate {
    // The cutoff day is clamped inside each month separately. Clamping first and subtracting the
    // month afterwards gives the wrong day whenever the earlier month is the longer one: a cutoff
    // of the 31st evaluated in February used to land on 28 January instead of 31 January.
    fun cutoffIn(month: YearMonth): LocalDate = month.atDay(minOf(card.cutoffDay, month.lengthOfMonth()))

    val thisMonth = YearMonth.from(targetDate)
    val currentMonthCutoff = cutoffIn(thisMonth)

    val actualCutoffDate = if (targetDate.isAfter(currentMonthCutoff)) {
        currentMonthCutoff
    } else {
        cutoffIn(thisMonth.minusMonths(1))
    }

    val rawDueDate = actualCutoffDate.plusDays(card.gracePeriodDays)

    return when (rawDueDate.dayOfWeek) {
        DayOfWeek.SATURDAY -> rawDueDate.plusDays(2)
        DayOfWeek.SUNDAY -> rawDueDate.plusDays(1)
        else -> rawDueDate
    }
}
