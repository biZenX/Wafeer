package com.wafeer.app.presentation.ui.editor.category

import androidx.compose.ui.unit.LayoutDirection
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OrderedChipsTest {

    private val tags = listOf("مطاعم", "أصدقاء", "قهوة", "بقالة", "تاكسي", "مواصلات")

    @Test
    fun arabic_keeps_the_reading_order_because_the_row_starts_at_the_right() {
        assertThat(orderedChips(tags, 5, LayoutDirection.Rtl))
            .containsExactly("مطاعم", "أصدقاء", "قهوة", "بقالة", "تاكسي").inOrder()
    }

    @Test
    fun english_reverses_because_the_row_is_right_aligned() {
        assertThat(orderedChips(tags, 5, LayoutDirection.Ltr))
            .containsExactly("تاكسي", "بقالة", "قهوة", "أصدقاء", "مطاعم").inOrder()
    }

    @Test
    fun the_limit_is_applied_before_ordering() {
        assertThat(orderedChips(tags, 2, LayoutDirection.Rtl)).containsExactly("مطاعم", "أصدقاء").inOrder()
        assertThat(orderedChips(tags, 2, LayoutDirection.Ltr)).containsExactly("أصدقاء", "مطاعم").inOrder()
    }
}
