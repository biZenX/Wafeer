package com.wafeer.app.presentation.util.font.format

import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

class CurrencyFormatTest {

    private lateinit var originalLocale: Locale

    /** The numeric part is wrapped in a left-to-right isolate so bidi cannot reorder it. */
    private fun iso(number: String): String = "\u2066" + number + "\u2069"

    @Before
    fun setUp() {
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `USD gets a leading dollar sign and grouped thousands`() {
        assertThat(formatCurrencySymbolOnly(BigDecimal("1234567"), "USD"))
            .isEqualTo("$" + iso("1,234,567.00"))
    }

    @Test
    fun `USD keeps two decimals when the value has them`() {
        assertThat(formatCurrencySymbolOnly(BigDecimal("12.34"), "USD"))
            .isEqualTo("$" + iso("12.34"))
    }

    @Test
    fun `minimumFractionDigits pads a whole value`() {
        assertThat(formatCurrencySymbolOnly(BigDecimal("12"), "USD", minimumFractionDigits = 2))
            .isEqualTo("$" + iso("12.00"))
    }

    @Test
    fun `maximumFractionDigits of zero drops the fractional part`() {
        assertThat(formatCurrencySymbolOnly(BigDecimal("12.34"), "USD", maximumFractionDigits = 0))
            .isEqualTo("$" + iso("12"))
    }

    @Test
    fun `an end-position currency puts the symbol after the number`() {
        assertThat(formatCurrencySymbolOnly(BigDecimal("1000"), "VND"))
            .isEqualTo(iso("1,000") + "₫")
    }

    @Test
    fun `currency code lookup is case-insensitive`() {
        assertThat(formatCurrencySymbolOnly(BigDecimal("5"), "usd"))
            .isEqualTo("$" + iso("5.00"))
    }

    @Test
    fun `an unknown currency code falls back to prefixing the raw code`() {
        assertThat(formatCurrencySymbolOnly(BigDecimal("100"), "XyZ"))
            .isEqualTo("XyZ" + iso("100.00"))
    }

    @Test
    fun `the simple formatter concatenates the symbol before a negative number`() {
        assertThat(formatCurrencySymbolOnly(BigDecimal("-50"), "USD"))
            .isEqualTo("$" + iso("-50.00"))
    }

    @Test
    fun `the factory formatter prefixes the symbol and groups thousands`() {
        assertThat(symbolOnlyCurrencyFormat("USD").format(BigDecimal("1234")))
            .isEqualTo("$1,234")
    }

    @Test
    fun `the factory formatter honours minimumFractionDigits`() {
        assertThat(symbolOnlyCurrencyFormat("USD", minimumFractionDigits = 2).format(BigDecimal("12.5")))
            .isEqualTo("$12.50")
    }

    @Test
    fun `the factory formatter puts a real minus in front of the symbol`() {
        assertThat(symbolOnlyCurrencyFormat("USD").format(BigDecimal("-50")))
            .isEqualTo("-$50")
    }

    @Test
    fun `the factory formatter places the symbol at the end for end-position currencies`() {
        assertThat(symbolOnlyCurrencyFormat("VND").format(BigDecimal("1000")))
            .isEqualTo("1,000₫")
    }

    @Test
    fun `EGP keeps its E in English and its own mark in Arabic`() {
        // English locale (US). A bare pound sign reads as British pounds, so the Egyptian pound
        // keeps the E that tells the two apart.
        assertThat(formatCurrencySymbolOnly(BigDecimal("100"), "EGP"))
            .isEqualTo("E£ " + iso("100.00"))
        assertThat(symbolOnlyCurrencyFormat("EGP").format(BigDecimal("100")))
            .isEqualTo("E£100")

        // Arabic locale
        val arabicLocale = Locale.forLanguageTag("ar")
        assertThat(formatCurrencySymbolOnly(BigDecimal("100"), "EGP", locale = arabicLocale))
            .isEqualTo(iso("١٠٠٫٠٠") + " ج.م")
        assertThat(symbolOnlyCurrencyFormat("EGP", locale = arabicLocale).format(BigDecimal("100")))
            .isEqualTo("١٠٠ ج.م")
    }

    @Test
    fun `money always shows the currency decimal count so a list reads evenly`() {
        // 42.8 and 120 must not sit next to each other in different shapes.
        assertThat(formatCurrencySymbolOnly(BigDecimal("42.8"), "USD")).isEqualTo("$" + iso("42.80"))
        assertThat(formatCurrencySymbolOnly(BigDecimal("120"), "USD")).isEqualTo("$" + iso("120.00"))
    }

    @Test
    fun `percent points follow the reader digits`() {
        assertThat(formatPercentPoints(28, locale = Locale.US)).isEqualTo(iso("28%"))
        // CLDR data differs between JDK versions on the invisible marks around the sign,
        // so assert the digits and the sign rather than the whole string.
        val arabic = formatPercentPoints(28, locale = Locale.forLanguageTag("ar"))
        assertThat(arabic).contains("\u0662\u0668")
        assertThat(arabic).contains("\u066A")
    }

    @Test
    fun `typedFractionDigits keeps typed trailing zeros capped at two`() {
        assertThat(typedFractionDigits("12")).isEqualTo(0)
        assertThat(typedFractionDigits("12.0")).isEqualTo(1)
        assertThat(typedFractionDigits("12.50")).isEqualTo(2)
        assertThat(typedFractionDigits("12.345")).isEqualTo(2)
        assertThat(typedAmountFormat("USD", "12.50",).format(BigDecimal("12.5"))).isEqualTo("$12.50")
    }
}
