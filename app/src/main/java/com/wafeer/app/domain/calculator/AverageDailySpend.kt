package com.wafeer.app.domain.calculator

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

fun averageSpendDays(start: LocalDate, end: LocalDate, today: LocalDate = LocalDate.now()): Int =
    (ChronoUnit.DAYS.between(start, minOf(end, today)) + 1).toInt().coerceAtLeast(1)

fun averageDailySpend(amounts: List<BigDecimal>, days: Int): BigDecimal? {
    val spends = amounts.filter { it > BigDecimal.ZERO }
    if (spends.isEmpty()) return null
    return spends.sumOf { it }.divide(days.coerceAtLeast(1).toBigDecimal(), 2, RoundingMode.HALF_EVEN)
}

/**
 * Day count for a budget period that may have been closed early.
 *
 * When a period is closed before its planned finish date the divisor is the day the
 * period actually ended, not the day it was scheduled to end; using the planned date
 * spreads the same spending over days that never happened and understates the average.
 */
fun averageSpendDays(
    start: LocalDate,
    finish: LocalDate,
    actualFinish: LocalDate?,
    today: LocalDate = LocalDate.now(),
): Int = averageSpendDays(start, actualFinish?.let { minOf(it, finish) } ?: finish, today)
