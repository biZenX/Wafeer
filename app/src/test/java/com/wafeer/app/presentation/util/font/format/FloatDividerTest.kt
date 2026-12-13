package com.wafeer.app.presentation.util.font.format

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.Locale

/**
 * The keypad's decimal key and every money string must print the same decimal mark for a
 * language, and that mark has to be the locale's own separator rather than a guess.
 */
class FloatDividerTest {

    @Test
    fun englishUsesAPeriod() {
        assertThat(floatDividerFor(Locale.US)).isEqualTo(".")
    }

    @Test
    fun arabicUsesTheArabicDecimalSeparator() {
        // U+066B ARABIC DECIMAL SEPARATOR. It is not the Arabic comma U+060C, which separates
        // clauses in prose and has no place in a number.
        assertThat(floatDividerFor(Locale("ar"))).isEqualTo("\u066B")
        assertThat(floatDividerFor(Locale("ar", "EG"))).isEqualTo("\u066B")
    }

    @Test
    fun theDividerIsNeverTheArabicComma() {
        for (tag in listOf("ar", "ar-EG", "ar-SA", "en", "en-US", "en-GB", "fr", "de")) {
            assertThat(floatDividerFor(Locale.forLanguageTag(tag))).isNotEqualTo("\u060C")
        }
    }

    @Test
    fun theDividerIsOneCharacterForEveryShippedLanguage() {
        for (tag in listOf("ar", "ar-EG", "en", "en-US", "en-GB")) {
            assertThat(floatDividerFor(Locale.forLanguageTag(tag)).length).isEqualTo(1)
        }
    }
}
