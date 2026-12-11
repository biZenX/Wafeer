package com.wafeer.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportedCurrencyUpdatesTest {
    @Test
    fun `new currencies are available in both currency registries`() {
        listOf("LKR" to "LKR", "NPR" to "रु").forEach { (code, symbol) ->
            assertEquals(symbol, SupportedCurrency.findByCode(code.lowercase())?.symbol)
            val data = SupportedCurrencyData.findByCode(code.lowercase())
            assertNotNull(data)
            assertEquals(symbol, data?.symbol)
            assertEquals(SymbolPosition.START, data?.symbolPosition)
        }
    }

    @Test
    fun `sri lankan rupee supports thousands shortcut`() {
        assertTrue(SupportedCurrencyData.findByCode("LKR")!!.shouldShowThousandsShortcut)
    }
}
