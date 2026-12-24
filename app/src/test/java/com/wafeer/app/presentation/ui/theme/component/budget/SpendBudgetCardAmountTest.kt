package com.wafeer.app.presentation.ui.theme.component.budget

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class SpendBudgetCardAmountTest {

    @Test
    fun `returns spend when available is hidden and remaining when shown`() {
        assertEquals(
            BigDecimal("40"),
            spendBudgetCardAmount(BigDecimal("100"), BigDecimal("40"), showAvailable = false),
        )
        assertEquals(
            BigDecimal("60"),
            spendBudgetCardAmount(BigDecimal("100"), BigDecimal("40"), showAvailable = true),
        )
    }

    @Test
    fun `returns negative available when overspent`() {
        assertEquals(
            BigDecimal("-25"),
            spendBudgetCardAmount(BigDecimal("100"), BigDecimal("125"), showAvailable = true),
        )
    }
}
