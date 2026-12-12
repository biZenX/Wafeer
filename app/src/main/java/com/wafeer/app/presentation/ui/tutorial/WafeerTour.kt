package com.wafeer.app.presentation.ui.tutorial

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.wafeer.app.R

/**
 * The home tour, in one place: the order the steps are walked in and the words each one shows.
 *
 * They live together on purpose. When the walk order and the words lived apart, a control that
 * registered itself could slip into the walk and the tour showed an empty card with a Next
 * button. Every id in [WafeerTourOrder] has words here, and nothing else may be walked.
 */
internal val WafeerTourOrder: List<Int> = listOf(0, 1, 2, 5)

/** With no budget yet, the budget capsule is the first thing to explain. */
internal val WafeerTourSetupFirstOrder: List<Int> = listOf(1, 0, 2, 5)

internal fun wafeerTourOrder(hasNoBudget: Boolean): List<Int> =
    if (hasNoBudget) WafeerTourSetupFirstOrder else WafeerTourOrder

@Composable
internal fun WafeerTourStep(index: Int, hasNoBudget: Boolean) {
    val practiceBadge = stringResource(R.string.tutorial_practice_mode)
    when (index) {
        0 -> TutorialTooltip(
            title = stringResource(R.string.tutorial_numpad_title),
            description = stringResource(R.string.tutorial_numpad_description),
            icon = Icons.Rounded.Dialpad,
            badgeText = practiceBadge,
        )

        1 -> TutorialTooltip(
            title = if (hasNoBudget) {
                stringResource(R.string.tutorial_budget_pill_setup_title)
            } else {
                stringResource(R.string.tutorial_budget_pill_title)
            },
            description = if (hasNoBudget) {
                stringResource(R.string.tutorial_budget_pill_setup_description)
            } else {
                stringResource(R.string.tutorial_budget_pill_description)
            },
            icon = Icons.Rounded.AccountBalanceWallet,
            badgeText = practiceBadge,
        )

        2 -> TutorialTooltip(
            title = stringResource(R.string.tutorial_settings_title),
            description = stringResource(R.string.tutorial_settings_description),
            icon = Icons.Rounded.Tune,
            badgeText = practiceBadge,
        )

        5 -> TutorialTooltip(
            title = stringResource(R.string.tutorial_analytics_title),
            description = stringResource(R.string.tutorial_analytics_description),
            icon = Icons.Rounded.BarChart,
            badgeText = practiceBadge,
        )
    }
}
