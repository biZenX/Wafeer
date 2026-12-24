package com.wafeer.app.presentation.ui.editor

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateBounds
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.ManageHistory
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wafeer.app.R
import com.wafeer.app.domain.model.PillAction
import com.wafeer.app.domain.model.PillLayout
import com.wafeer.app.presentation.ui.tutorial.TutorialBoxState
import com.wafeer.app.presentation.ui.tutorial.markForTutorial
import com.wafeer.app.presentation.util.haptic.HapticUtil.performUIHaptic

private val WalletGreen = Color(0xFF10B981)

private class PillActionSpec(
    val icon: ImageVector,
    val description: String,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit,
    val tutorialIndex: Int?,
    val announced: Boolean,
    val accentColor: Color? = null,
)

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PillActionRow(
    layout: PillLayout,
    isWalletIncomeEnabled: Boolean,
    isCreditEnabled: Boolean,
    isRecurrentEnabled: Boolean,
    onWalletIncomeToggle: (Boolean) -> Unit,
    onCreditToggle: (Boolean) -> Unit,
    onRecurrentToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    tutorialBoxState: TutorialBoxState? = null,
) {
    val view = LocalView.current
    val walletDescription = stringResource(R.string.wallet_mode_tooltip)
    val creditDescription = stringResource(R.string.settings_pill_action_credit)
    val recurrentDescription = stringResource(R.string.settings_pill_action_recurring)

    val specOf: (PillAction) -> PillActionSpec = { action ->
        when (action) {
            PillAction.WALLET -> PillActionSpec(
                icon = Icons.Rounded.AccountBalanceWallet,
                description = walletDescription,
                checked = isWalletIncomeEnabled,
                onCheckedChange = {
                    performUIHaptic(view)
                    onWalletIncomeToggle(it)
                },
                tutorialIndex = null,
                announced = true,
                accentColor = WalletGreen,
            )

            PillAction.CREDIT -> PillActionSpec(
                icon = Icons.Rounded.CreditCard,
                description = creditDescription,
                checked = isCreditEnabled,
                onCheckedChange = {
                    performUIHaptic(view)
                    onCreditToggle(it)
                },
                tutorialIndex = 8,
                announced = true,
            )

            PillAction.RECURRING -> PillActionSpec(
                icon = Icons.Rounded.ManageHistory,
                description = recurrentDescription,
                checked = isRecurrentEnabled,
                onCheckedChange = {
                    performUIHaptic(view)
                    onRecurrentToggle(it)
                },
                tutorialIndex = 4,
                announced = true,
            )
        }
    }

    val placed = layout.slots
        .map { slot -> slot.map { action -> action to specOf(action) } }
        .filter { it.isNotEmpty() }

    LookaheadScope {
        Row(
            modifier = modifier.fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            placed.forEachIndexed { slotIndex, slot ->
                slot.forEachIndexed { index, (action, spec) ->
                    key(action) {
                        Box(
                            Modifier
                                .animateBounds(this@LookaheadScope)
                                .padding(
                                    start = when {
                                        index > 0 -> ButtonGroupDefaults.ConnectedSpaceBetween
                                        slotIndex > 0 -> 8.dp
                                        else -> 0.dp
                                    }
                                )
                                .fillMaxHeight()
                        ) {
                            PillActionButton(
                                spec = spec,
                                shapes = when {
                                    slot.size == 1 -> ToggleButtonDefaults.shapes()
                                    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    index == slot.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                tooltipAnchor = if (slot.size == 1) TooltipAnchorPosition.Below else TooltipAnchorPosition.Above,
                                tutorialBoxState = tutorialBoxState,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PillActionButton(
    spec: PillActionSpec,
    shapes: ToggleButtonShapes,
    tooltipAnchor: TooltipAnchorPosition,
    tutorialBoxState: TutorialBoxState?,
) {
    val accent = spec.accentColor
    val button: @Composable () -> Unit = {
        ToggleButton(
            checked = spec.checked,
            onCheckedChange = spec.onCheckedChange,
            shapes = shapes,
            modifier = Modifier
                .fillMaxHeight()
                .let { m -> if (spec.announced) m.semantics { role = Role.RadioButton } else m }
                .let { m ->
                    if (tutorialBoxState != null && spec.tutorialIndex != null) {
                        m.markForTutorial(tutorialBoxState, index = spec.tutorialIndex)
                    } else {
                        m
                    }
                },
            colors = if (accent != null) {
                ToggleButtonDefaults.toggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    checkedContainerColor = accent,
                    contentColor = accent,
                    checkedContentColor = Color.White,
                )
            } else {
                ToggleButtonDefaults.toggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    checkedContainerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.tertiary,
                    checkedContentColor = MaterialTheme.colorScheme.onTertiary,
                )
            },
        ) {
            Icon(imageVector = spec.icon, contentDescription = spec.description)
        }
    }

    if (!spec.announced) {
        button()
        return
    }

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(tooltipAnchor),
        tooltip = {
            PlainTooltip(
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Assertive
                    paneTitle = spec.description
                }
            ) { Text(spec.description) }
        },
        state = rememberTooltipState(),
    ) {
        button()
    }
}
