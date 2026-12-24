package com.wafeer.app.presentation.util.font.format

import android.content.Context
import com.wafeer.app.domain.model.SupportedCurrency
import com.wafeer.app.presentation.util.LocaleHelper
import com.wafeer.app.domain.model.SymbolPosition
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * The decimal mark for [locale]: the character that separates the whole part from the fraction in
 * every number this app prints. Read straight from the locale's own number symbols rather than
 * sliced out of a formatted string, which broke whenever a locale formatted 1.0 without a
 * fraction, with a leading mark, or with digits that are not one char wide.
 */
internal fun floatDividerFor(locale: Locale): String =
    DecimalFormatSymbols.getInstance(locale).decimalSeparator.toString()

/** The decimal mark for the language the app is currently reading in. */
fun getFloatDivider(): String = floatDividerFor(LocaleHelper.appLocale())

/**
 * Formats a currency value using only the symbol (e.g., "$1,234.56" instead of "USD $1,234.56").
 * Uses the [SupportedCurrency] list for symbol lookup, falling back to the system locale formatter.
 * [maximumFractionDigits] defaults to the currency's natural decimal count (-1 = use currency default).
 */
fun formatCurrencySymbolOnly(
    value: BigDecimal,
    currencyCode: String,
    maximumFractionDigits: Int = -1, // -1 means use currency's default
    minimumFractionDigits: Int = -1, // -1 means match the currency's decimal count
    locale: Locale = LocaleHelper.appLocale(),
): String {
    val supported = SupportedCurrency.findByCode(currencyCode)
    val resolvedMaxDigits = if (maximumFractionDigits < 0) {
        supported?.defaultFractionDigits ?: 2
    } else {
        maximumFractionDigits
    }
    val resolvedMinDigits = if (minimumFractionDigits < 0) resolvedMaxDigits else minimumFractionDigits
    val symbol = supported?.localizedSymbol(locale)
    val symbolPos = supported?.localizedPosition(locale) ?: SymbolPosition.START
    if (symbol != null) {
        val numberFormatter = NumberFormat.getNumberInstance(locale).apply {
            this.maximumFractionDigits = resolvedMaxDigits
            this.minimumFractionDigits = resolvedMinDigits
        }
        val separator = if (symbol.any { it.isLetter() }) " " else ""
        val formatted = isolateLtr(numberFormatter.format(value))
        return if (symbolPos == SymbolPosition.END) {
            "$formatted$separator$symbol"
        } else {
            "$symbol$separator$formatted"
        }
    }
    return try {
        val formatter = NumberFormat.getCurrencyInstance(locale).apply {
            currency = Currency.getInstance(currencyCode)
            this.maximumFractionDigits = resolvedMaxDigits
            this.minimumFractionDigits = resolvedMinDigits
        }
        isolateLtr(formatter.format(value))
    } catch (e: Exception) {
        val numberFormatter = NumberFormat.getNumberInstance(locale).apply {
            this.maximumFractionDigits = resolvedMaxDigits
            this.minimumFractionDigits = resolvedMinDigits
        }
        "$currencyCode${isolateLtr(numberFormatter.format(value))}"
    }
}

fun currencyFractionDigits(currencyCode: String): Int =
    SupportedCurrency.findByCode(currencyCode)?.defaultFractionDigits ?: 2

fun typedFractionDigits(input: String): Int = input.substringAfter('.', "").length.coerceAtMost(2)

fun typedAmountFormat(currencyCode: String, input: String): NumberFormat =
    symbolOnlyCurrencyFormat(currencyCode, minimumFractionDigits = typedFractionDigits(input))

/**
 * Creates a NumberFormat that renders currency with symbol only (no currency code).
 * [maximumFractionDigits] defaults to the currency's natural decimal count (-1 = use currency default).
 */
fun symbolOnlyCurrencyFormat(
    currencyCode: String,
    maximumFractionDigits: Int = -1,  // -1 means use currency's default
    minimumFractionDigits: Int = 0,
    locale: Locale = LocaleHelper.appLocale(),
): NumberFormat {
    val supported = SupportedCurrency.findByCode(currencyCode)
    val resolvedMaxDigits = if (maximumFractionDigits < 0) {
        supported?.defaultFractionDigits ?: 2
    } else {
        maximumFractionDigits
    }
    val currencySymbol = supported?.localizedSymbol(locale) ?: "$"
    val symbolAtEnd = (supported?.localizedPosition(locale) ?: SymbolPosition.START) == SymbolPosition.END
    val separator = if (currencySymbol.any { it.isLetter() }) " " else ""
    return (NumberFormat.getNumberInstance(locale) as DecimalFormat).apply {
        this.maximumFractionDigits = resolvedMaxDigits
        this.minimumFractionDigits = minimumFractionDigits
        if (symbolAtEnd) {
            positivePrefix = ""
            positiveSuffix = "$separator$currencySymbol"
            negativePrefix = "-"
            negativeSuffix = "$separator$currencySymbol"
        } else {
            positivePrefix = currencySymbol
            positiveSuffix = ""
            negativePrefix = "-$currencySymbol"
            negativeSuffix = ""
        }
    }
}

fun numberFormat(
    context: Context,
    value: BigDecimal,
    currency: String,
    trimDecimalPlaces: Boolean = false,
    forceShowAfterDot: Boolean = false,
    maximumFractionDigits: Int = if (forceShowAfterDot) 5 else 2,
    minimumFractionDigits: Int = if (forceShowAfterDot) 1 else -1,
): String {
    return formatCurrencySymbolOnly(
        value = value,
        currencyCode = currency,
        maximumFractionDigits = maximumFractionDigits,
        minimumFractionDigits = minimumFractionDigits,
    )
}

fun BigDecimal.isZero(): Boolean = this.signum() == 0

fun String.join(third: Boolean = false): String {
    return this
}

/**
 * The app's canonical money format: the currency symbol plus the currency's own decimal
 * count, in the reader's digits (Arabic-Indic for Arabic, Latin for English).
 */
fun formatAmount(value: BigDecimal, currencyCode: String, locale: Locale = LocaleHelper.appLocale()): String =
    formatCurrencySymbolOnly(
        value = value,
        currencyCode = currencyCode,
        maximumFractionDigits = -1,
        minimumFractionDigits = -1,
        locale = locale,
    )

/** A plain number in the reader's digits with a fixed decimal count. */
fun formatNumber(value: Number, fractionDigits: Int = 2, locale: Locale = LocaleHelper.appLocale()): String =
    isolateLtr(
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = fractionDigits
            minimumFractionDigits = fractionDigits
        }.format(value),
    )

/** Locale-aware percent from whole percentage points: 28 becomes 28% or the Arabic form. */
fun formatPercentPoints(
    points: Number,
    maximumFractionDigits: Int = 0,
    locale: Locale = LocaleHelper.appLocale(),
): String = isolateLtr(
    NumberFormat.getPercentInstance(locale).apply {
        this.maximumFractionDigits = maximumFractionDigits
        this.minimumFractionDigits = 0
    }.format(points.toDouble() / 100.0),
)

private const val LRI = "\u2066" // LEFT-TO-RIGHT ISOLATE
private const val PDI = "\u2069" // POP DIRECTIONAL ISOLATE

/**
 * Keeps a number a left-to-right run inside Arabic text. Without the isolate the digits are
 * reordered by the bidi algorithm when the paragraph is right to left, so 114 draws as 411.
 */
internal fun isolateLtr(number: String): String = "$LRI$number$PDI"
