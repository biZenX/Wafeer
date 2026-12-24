package com.wafeer.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PillLayoutTest {

    @Test
    fun `default layout encodes and decodes round-trip`() {
        val layout = PillLayout.DEFAULT
        assertEquals("W|C,R", layout.encode())
        assertEquals(layout, PillLayout.decode("W|C,R"))
        assertEquals(0, layout.presetIndex)
    }

    @Test
    fun `all presets round-trip and report their own index`() {
        PillLayout.PRESETS.forEachIndexed { index, preset ->
            assertEquals(preset, PillLayout.decode(preset.encode()))
            assertEquals(index, preset.presetIndex)
        }
    }

    @Test
    fun `decode rejects invalid or duplicate codes`() {
        assertNull(PillLayout.decode("S|C,R"))
        assertNull(PillLayout.decode("W|W,R"))
        assertNull(PillLayout.decode("W||R"))
        assertEquals(PillLayout(emptyList()), PillLayout.decode(""))
    }

    @Test
    fun `without and toggle preserve preset grouping`() {
        val withoutCredit = PillLayout.DEFAULT.without(PillAction.CREDIT)
        assertEquals("W|R", withoutCredit.encode())
        assertEquals(PillLayout.DEFAULT, withoutCredit.toggle(PillAction.CREDIT))

        val grouped = PillLayout.DEFAULT.withPreset(3)
        assertEquals("W,C,R", grouped.encode())
        assertEquals(3, grouped.presetIndex)
    }
}
