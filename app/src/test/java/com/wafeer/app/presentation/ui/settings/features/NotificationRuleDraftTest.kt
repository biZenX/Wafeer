package com.wafeer.app.presentation.ui.settings.features

import com.wafeer.app.domain.notification.RuleAction
import com.wafeer.app.domain.notification.RuleKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationRuleDraftTest {

    @Test
    fun `blank draft is too broad`() {
        assertTrue(NotificationRuleDraft().isTooBroad())
        assertFalse(NotificationRuleDraft(sourcePackage = "com.bank").isTooBroad())
        assertFalse(NotificationRuleDraft(containsText = "card").isTooBroad())
        assertFalse(NotificationRuleDraft(cardEnding = "1234").isTooBroad())
    }

    @Test
    fun `sanitizeCardEnding keeps up to four digits`() {
        assertEquals("2561", sanitizeCardEnding("*256199"))
        assertEquals("12", sanitizeCardEnding("ab1c2"))
    }

    @Test
    fun `toNotificationRule trims text fields`() {
        val rule = NotificationRuleDraft(
            sourcePackage = "com.bank",
            containsText = "  TDC Oro  ",
            cardEnding = " 2561 ",
            action = RuleAction.AUTO_SAVE,
            kind = RuleKind.INCOME,
        ).toNotificationRule(id = "r1", enabled = false)

        assertEquals("TDC Oro", rule.containsText)
        assertEquals("2561", rule.cardEnding)
        assertEquals(RuleAction.AUTO_SAVE, rule.action)
        assertEquals(RuleKind.INCOME, rule.kind)
        assertFalse(rule.enabled)
    }
}
