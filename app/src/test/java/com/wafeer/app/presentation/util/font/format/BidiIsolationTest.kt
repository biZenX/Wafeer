package com.wafeer.app.presentation.util.font.format

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

class BidiIsolationTest {

    private val arabic = Locale.forLanguageTag("ar-EG")
    private val lri = '\u2066'
    private val pdi = '\u2069'

    @Test
    fun an_arabic_amount_keeps_its_number_as_one_left_to_right_run() {
        val formatted = formatCurrencySymbolOnly(BigDecimal("114.00"), "EGP", locale = arabic)
        // The digits sit between the isolates, in logical order, so bidi cannot reverse them.
        val start = formatted.indexOf(lri)
        val end = formatted.indexOf(pdi)
        assertThat(start).isAtLeast(0)
        assertThat(end).isGreaterThan(start)
        val isolated = formatted.substring(start + 1, end)
        assertThat(isolated.filter { it.isDigit() }).isEqualTo("\u0661\u0661\u0664\u0660\u0660")
    }

    @Test
    fun the_currency_symbol_stays_outside_the_isolate() {
        val formatted = formatCurrencySymbolOnly(BigDecimal("114.00"), "EGP", locale = arabic)
        val withoutNumber = formatted.substring(0, formatted.indexOf(lri)) +
            formatted.substring(formatted.indexOf(pdi) + 1)
        assertThat(withoutNumber).contains("ج.م")
    }

    @Test
    fun plain_numbers_and_percentages_are_isolated_too() {
        assertThat(formatNumber(BigDecimal("1234.50"), 2, arabic)).startsWith(lri.toString())
        assertThat(formatNumber(BigDecimal("1234.50"), 2, arabic)).endsWith(pdi.toString())
        assertThat(formatPercentPoints(28, locale = arabic)).startsWith(lri.toString())
    }
}
