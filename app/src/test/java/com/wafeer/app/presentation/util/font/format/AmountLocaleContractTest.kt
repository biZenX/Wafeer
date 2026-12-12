package com.wafeer.app.presentation.util.font.format

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

/**
 * The user's rule: an Arabic reader sees Arabic-Indic digits, an English reader sees Latin
 * digits, and the amount is one left-to-right run in both.
 */
class AmountLocaleContractTest {

    private val arabic = Locale.forLanguageTag("ar-EG")
    private val english = Locale.US

    private fun plain(formatted: String) = formatted.replace("\u2066", "").replace("\u2069", "")

    @Test
    fun arabicAmountUsesArabicIndicDigitsInOrder() {
        val formatted = formatAmount(BigDecimal("181.33"), "EGP", arabic)
        val plain = plain(formatted)
        assertEquals("١٨١٫٣٣ ج.م", plain)
        assertTrue("digits must be Arabic-Indic", plain(formatted).contains("١٨١"))
        assertTrue("no Latin digits in an Arabic amount", plain(formatted).none { it in '0'..'9' })
    }

    @Test
    fun englishAmountUsesLatinDigitsInOrder() {
        val formatted = formatAmount(BigDecimal("181.33"), "USD", english)
        assertEquals("\$181.33", plain(formatted))
        assertTrue("no Arabic-Indic digits in an English amount", plain(formatted).none { it in '\u0660'..'\u0669' })
    }

    @Test
    fun amountIsIsolatedSoAnRtlParagraphCannotReverseIt() {
        val formatted = formatAmount(BigDecimal("181.33"), "EGP", arabic)
        assertTrue("the number must sit inside an LTR isolate", formatted.contains("\u2066") && formatted.contains("\u2069"))
    }
}
