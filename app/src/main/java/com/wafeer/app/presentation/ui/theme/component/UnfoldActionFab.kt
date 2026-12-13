package com.wafeer.app.presentation.ui.theme.component

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** One circle inside the unfolded column. */
data class UnfoldFabAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

private const val OPEN_MS = 460
private const val CLOSE_MS = 380
private const val STAGGER_MS = 55f

/**
 * The liquid unfold button. The anchor keeps its own mark in both states - no cross, no rotation -
 * and the action circles pinch out of it downwards, each a beat behind the one below, with a
 * slight vertical stretch while they travel. The column pinches back into the anchor on close.
 */
private val LiquidEasing = CubicBezierEasing(0.30f, 1.30f, 0.45f, 1.00f)

private val AnchorSize = 40.dp
private val CircleSize = 44.dp
private val OpenGap = 8f

@Composable
fun UnfoldActionFab(
    actions: List<UnfoldFabAction>,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    mark: ImageVector = Icons.Rounded.Menu,
    contentDescription: String? = null,
    onExpandedChange: (Boolean) -> Unit = {},
) {
    var open by remember { mutableStateOf(false) }
    var composed by remember { mutableStateOf(false) }
    var anchorRight by remember { mutableStateOf(0) }
    var anchorBottom by remember { mutableStateOf(0) }

    LaunchedEffect(open) {
        if (open) {
            composed = true
        } else if (composed) {
            delay(CLOSE_MS.toLong())
            composed = false
        }
    }

    Box {
        IconButton(
            onClick = {
                open = !open
                onExpandedChange(open)
            },
            modifier = modifier
                .size(AnchorSize)
                .onGloballyPositioned { coordinates ->
                    val bounds = coordinates.boundsInWindow()
                    anchorRight = bounds.right.roundToInt()
                    anchorBottom = bounds.bottom.roundToInt()
                },
        ) {
            Icon(
                imageVector = mark,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(24.dp),
            )
        }

        if (composed && anchorRight > 0) {
            UnfoldPopup(
                actions = actions,
                open = open,
                anchorRight = anchorRight,
                anchorBottom = anchorBottom,
                onDismiss = {
                    open = false
                    onExpandedChange(false)
                },
                onAction = { action ->
                    open = false
                    onExpandedChange(false)
                    action.onClick()
                },
            )
        }
    }
}

@Composable
private fun UnfoldPopup(
    actions: List<UnfoldFabAction>,
    open: Boolean,
    anchorRight: Int,
    anchorBottom: Int,
    onDismiss: () -> Unit,
    onAction: (UnfoldFabAction) -> Unit,
) {
    val duration = if (open) OPEN_MS else CLOSE_MS
    val progress = actions.indices.map { index ->
        animateFloatAsState(
            targetValue = if (open) 1f else 0f,
            animationSpec = tween(
                durationMillis = (duration * 0.8f).toInt(),
                delayMillis = if (open) {
                    (index * STAGGER_MS * duration / OPEN_MS).toInt()
                } else {
                    ((actions.size - 1 - index) * 30f * duration / OPEN_MS).toInt()
                },
                easing = LiquidEasing,
            ),
            label = "unfoldAction$index",
        ).value
    }
    val gap by animateFloatAsState(
        targetValue = if (open) OpenGap else 0f,
        animationSpec = tween(durationMillis = (duration * 0.8f).toInt(), easing = LiquidEasing),
        label = "unfoldGap",
    )
    val density = LocalDensity.current
    val circleWidthPx = with(density) { CircleSize.roundToPx() }

    Popup(
        alignment = Alignment.TopStart,
        offset = IntOffset(x = anchorRight - circleWidthPx, y = anchorBottom),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
        content = {
            Column(
                modifier = Modifier
                    .width(CircleSize)
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                // Bottom-up: the circle nearest the anchor leaves first, so the column peels out
                // of the button instead of appearing all at once.
                actions.indices.reversed().forEach { index ->
                    val p = progress[index]
                    if (p > 0.01f) {
                        Box(
                            modifier = Modifier
                                .size(CircleSize)
                                .graphicsLayer {
                                    scaleX = p
                                    scaleY = p * (1f + 0.45f * (1f - p))
                                    alpha = p
                                }
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .clickable { onAction(actions[index]) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = actions[index].icon,
                                contentDescription = actions[index].label,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.height(gap.dp))
                    }
                }
            }
        },
    )
}
