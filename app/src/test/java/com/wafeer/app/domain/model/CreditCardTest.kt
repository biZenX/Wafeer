package com.wafeer.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CreditCardTest {

    @Test
    fun `test calculatePaymentDueDate - normal case`() {
        val card = CreditCard(cutoffDay = 15, gracePeriodDays = 20)
        val today = LocalDate.of(2024, 7, 10)
        val dueDate = calculatePaymentDueDate(card, today)
        
        assertEquals(LocalDate.of(2024, 7, 5), dueDate)
    }

    @Test
    fun `test calculatePaymentDueDate - saturday adjustment`() {
        val card = CreditCard(cutoffDay = 5, gracePeriodDays = 20)
        val today = LocalDate.of(2024, 5, 26)
        val dueDate = calculatePaymentDueDate(card, today)
        
        assertEquals(LocalDate.of(2024, 5, 27), dueDate)
    }

    @Test
    fun `test calculatePaymentDueDate - sunday adjustment`() {
        val card = CreditCard(cutoffDay = 6, gracePeriodDays = 20)
        val today = LocalDate.of(2024, 5, 28)
        val dueDate = calculatePaymentDueDate(card, today)
        
        assertEquals(LocalDate.of(2024, 5, 27), dueDate)
    }

    @Test
    fun `test calculatePaymentDueDate - transition to next month`() {
        val card = CreditCard(cutoffDay = 15, gracePeriodDays = 20)
        val today = LocalDate.of(2024, 6, 10)
        val dueDate = calculatePaymentDueDate(card, today)
        
        assertEquals(LocalDate.of(2024, 6, 4), dueDate)
    }

    @Test
    fun `cutoff on the 31st is not clamped in the previous month`() {
        // February has no 31st, so the cutoff for February is its last day. The cutoff that has
        // already passed is January's, which does have a 31st. Clamping first and then stepping
        // back a month used to produce 28 January, and therefore a due date three days early.
        val card = CreditCard(cutoffDay = 31, gracePeriodDays = 20)
        val today = LocalDate.of(2026, 2, 15)

        val dueDate = calculatePaymentDueDate(card, today)

        assertEquals(LocalDate.of(2026, 2, 20), dueDate)
    }
}
