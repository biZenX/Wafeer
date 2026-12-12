package com.wafeer.app.presentation.util.font.format

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class PersianDateFormattingTest {
    private fun normalizeDigits(value: String) = value.map {
        if (it.isDigit()) it.digitToInt().digitToChar() else it
    }.joinToString("")

    @Test
    fun persianLocaleFormatsNowruzWithoutChangingStoredDate() {
        val storedDate = LocalDate.of(2026, 3, 21)
        assertThat(normalizeDigits(storedDate.formatLocalized("yyyy-MM-dd", Locale.forLanguageTag("fa-IR"))))
            .isEqualTo("1405-01-01")
        assertThat(storedDate).isEqualTo(LocalDate.of(2026, 3, 21))
    }

    @Test
    fun englishAndArabicKeepGregorianDates() {
        val date = LocalDate.of(2026, 3, 21)
        listOf(Locale.US, Locale.forLanguageTag("ar-EG")).forEach { locale ->
            assertThat(normalizeDigits(date.formatLocalized("yyyy-MM-dd", locale))).isEqualTo("2026-03-21")
        }
    }
}
