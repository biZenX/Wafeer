package com.wafeer.app.domain.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class NotificationRuleMatcherTest {

    @Test
    fun `matches enabled rule by package phrase and card ending`() {
        val rule = NotificationRule(
            id = "1",
            sourcePackage = "com.bank.app",
            containsText = "Card purchase",
            cardEnding = "2561",
        )
        assertTrue(NotificationRuleMatcher.matches(rule, "com.bank.app", "Card purchase at Cafe with *2561 for $12.50"))
        assertFalse(NotificationRuleMatcher.matches(rule, "com.other.app", "Card purchase at Cafe with *2561 for $12.50"))
        assertFalse(NotificationRuleMatcher.matches(rule, "com.bank.app", "Card purchase at Cafe with *9999 for $12.50"))
    }

    @Test
    fun `disabled rule never matches`() {
        val rule = NotificationRule(id = "1", sourcePackage = "com.bank.app", enabled = false)
        assertFalse(NotificationRuleMatcher.matches(rule, "com.bank.app", "Spent $10.00"))
    }

    @Test
    fun `card ending does not match inside longer number or amount`() {
        val rule = NotificationRule(id = "1", cardEnding = "1234")
        assertFalse(NotificationRuleMatcher.matches(rule, "com.bank.app", "Balance $1234.50"))
        assertFalse(NotificationRuleMatcher.matches(rule, "com.bank.app", "Ref 912340"))
        assertTrue(NotificationRuleMatcher.matches(rule, "com.bank.app", "Card ending *1234 charged $5.00"))
    }

    @Test
    fun `normalizes non-breaking spaces when matching phrase`() {
        val rule = NotificationRule(id = "1", containsText = "debit card")
        assertTrue(NotificationRuleMatcher.matches(rule, "com.bank.app", "Paid with debit\u00A0card $9.99"))
    }
}

class NotificationRuleTesterTest {

    @Test
    fun `income rule ignores deny words and marks amount as income`() {
        val rule = NotificationRule(
            id = "inc",
            sourcePackage = "com.bank.app",
            containsText = "deposited",
            kind = RuleKind.INCOME,
        )
        val result = NotificationRuleTester.test(
            rule = rule,
            text = "Salary deposited USD 1500.00",
            currencyCode = "USD",
            denyWords = listOf("deposited"),
        )
        assertTrue(result.matches)
        assertEquals(SignedAmount(BigDecimal("1500.00"), isIncome = true), result.amount)
    }

    @Test
    fun `non-matching rule returns null amount`() {
        val rule = NotificationRule(id = "exp", sourcePackage = "com.bank.app", containsText = "TDC")
        val result = NotificationRuleTester.test(rule, "Coffee $5.00", "USD", emptyList())
        assertFalse(result.matches)
        assertNull(result.amount)
    }
}

class NotificationAppGroupsTest {

    @Test
    fun `groups rules by package and toggles group enabled state`() {
        val rules = listOf(
            NotificationRule(id = "1", sourcePackage = "com.a", kind = RuleKind.EXPENSE, enabled = true),
            NotificationRule(id = "2", sourcePackage = "com.a", kind = RuleKind.INCOME, enabled = false),
            NotificationRule(id = "3", sourcePackage = "com.b", kind = RuleKind.EXPENSE, enabled = true),
        )
        val groups = NotificationAppGroups.build(rules)
        assertEquals(2, groups.size)
        assertTrue(groups.first { it.sourcePackage == "com.a" }.enabled)

        val disabledA = NotificationAppGroups.withEnabled(rules, "com.a", false)
        assertFalse(NotificationAppGroups.build(disabledA).first { it.sourcePackage == "com.a" }.enabled)
        assertTrue(NotificationAppGroups.build(disabledA).first { it.sourcePackage == "com.b" }.enabled)
        assertEquals(1, NotificationAppGroups.ofKind(rules, RuleKind.INCOME).size)
    }
}

class ActiveNotificationCheckerTest {

    @Test
    fun `checks active notifications against matching rules`() {
        val rules = listOf(
            NotificationRule(id = "1", sourcePackage = "com.bank", containsText = "paid", kind = RuleKind.EXPENSE),
            NotificationRule(id = "2", sourcePackage = "com.bank", containsText = "refund", kind = RuleKind.INCOME),
        )
        val active = listOf(
            "com.bank" to "You paid $25.50 at Store",
            "com.other" to "You paid $10.00",
        )
        val matches = ActiveNotificationChecker.check(rules, active, "USD", listOf("refund"))
        assertEquals(1, matches.size)
        assertEquals("1", matches[0].ruleId)
        assertEquals(SignedAmount(BigDecimal("25.50"), isIncome = false), matches[0].amount)
    }
}
