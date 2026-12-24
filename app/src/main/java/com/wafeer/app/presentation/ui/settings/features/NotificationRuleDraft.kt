package com.wafeer.app.presentation.ui.settings.features

import com.wafeer.app.domain.notification.NotificationRule
import com.wafeer.app.domain.notification.RuleAction
import com.wafeer.app.domain.notification.RuleKind

data class NotificationRuleDraft(
    val sourcePackage: String? = null,
    val containsText: String = "",
    val cardEnding: String = "",
    val action: RuleAction = RuleAction.REMIND_TO_DEDUCT,
    val kind: RuleKind = RuleKind.EXPENSE,
) {
    fun isTooBroad(): Boolean =
        sourcePackage == null && containsText.isBlank() && cardEnding.isBlank()

    fun toNotificationRule(id: String, enabled: Boolean = true): NotificationRule =
        NotificationRule(
            id = id,
            sourcePackage = sourcePackage,
            containsText = containsText.trim(),
            cardEnding = cardEnding.trim(),
            action = action,
            kind = kind,
            enabled = enabled,
        )
}

fun sanitizeCardEnding(input: String): String = input.filter { it.isDigit() }.take(4)
