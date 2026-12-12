package com.wafeer.app.presentation.ui.home

import androidx.compose.ui.unit.LayoutDirection
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TabletPaneOrderTest {

    @Test
    fun english_puts_the_numpad_pane_on_the_right() {
        assertThat(tabletPaneOrder(LayoutDirection.Ltr))
            .containsExactly(TabletPane.HISTORY, TabletPane.EDITOR).inOrder()
    }

    @Test
    fun arabic_keeps_the_numpad_pane_on_the_right() {
        assertThat(tabletPaneOrder(LayoutDirection.Rtl))
            .containsExactly(TabletPane.EDITOR, TabletPane.HISTORY).inOrder()
    }
}
