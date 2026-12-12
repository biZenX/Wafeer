package com.wafeer.app.presentation.ui.history

import com.google.common.truth.Truth.assertThat
import com.wafeer.app.domain.model.Transaction
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

class HistoryCategorySearchTest {
    private val names = mapOf(5L to "Food", 6L to "Food truck", 7L to "Dining out")
    private fun transaction(comment: String, categoryId: Long?) = Transaction(
        amount = BigDecimal.TEN, comment = comment, categoryId = categoryId, date = null,
    )

    @Test
    fun hashMatchesExactCategoryNotDescriptionOrPartialName() {
        val matches = historySearchMatcher("#food", Locale.US, names)
        assertThat(matches(transaction("Tacos", 5L))).isTrue()
        assertThat(matches(transaction("Food", 6L))).isFalse()
        assertThat(matches(transaction("Food", null))).isFalse()
    }

    @Test
    fun quotedCategoryCombinesWithTextAndIsNotHighlighted() {
        val matches = historySearchMatcher("#\"dining out\" tacos", Locale.US, names)
        assertThat(matches(transaction("Tacos", 7L))).isTrue()
        assertThat(matches(transaction("Burger", 7L))).isFalse()
        assertThat(historySearchHighlight("#food tacos", Locale.US).ranges("Food tacos"))
            .containsExactly(5..9)
    }

    @Test
    fun hashMatchesAnArabicCategoryName() {
        val arabicNames = mapOf(8L to "طعام", 9L to "مواصلات")
        val matches = historySearchMatcher("#طعام", Locale("ar"), arabicNames)
        assertThat(matches(transaction("غداء", 8L))).isTrue()
        assertThat(matches(transaction("غداء", 9L))).isFalse()
    }

    @Test
    fun hashIgnoresCaseInTheCategoryName() {
        val matches = historySearchMatcher("#FOOD", Locale.US, names)
        assertThat(matches(transaction("Tacos", 5L))).isTrue()
        assertThat(matches(transaction("Tacos", 6L))).isFalse()
    }

    @Test
    fun hashOnAnUnknownCategoryMatchesNothing() {
        val matches = historySearchMatcher("#pets", Locale.US, names)
        assertThat(matches(transaction("pets food", 5L))).isFalse()
        assertThat(matches(transaction("pets", null))).isFalse()
    }
}
