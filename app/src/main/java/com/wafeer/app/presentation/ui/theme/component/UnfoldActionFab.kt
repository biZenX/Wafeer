package com.wafeer.app.presentation.ui.theme.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** One circle inside the unfolded column. */
data class UnfoldFabAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

private val LiquidEasing = CubicBezierEasing(0.30f, 1.30f, 0.45f, 1.00f)

private val AnchorSize = 40.dp
private val CircleSize = 44.dp
private val Gap = 8.dp

// One liquid move, not three pops: the anchor stretches into a capsule first, then that single
// capsule separates into the circles. Total is the 460 ms the user approved, split so the stretch
// owns the first half and the separation the second.
private const val STRETCH_MS = 230
private const val SEPARATE_DELAY_MS = 190L
private const val SEPARATE_MS = 270
private const val CLOSE_MERGE_MS = 170
private const val CLOSE_COLLAPSE_DELAY_MS = 60L
private const val CLOSE_COLLAPSE_MS = 220

/**
 * The liquid unfold button. The anchor keeps its own mark in both states - no cross, no rotation.
 * Opening: it stretches away from itself into a capsule of the same corner radius, the capsule
 * reaches full height, and only then does it separate into the action circles, each peeling off
 * one after another starting at the far end. Closing: the circles merge back into the capsule and
 * the capsule collapses into the anchor.
 */
@Composable
fun UnfoldActionFab(
    actions: List<UnfoldFabAction>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    mark: ImageVector = Icons.Rounded.Menu,
    contentDescription: String? = null,
    // 1f is the approved speed. Anything above 1 stretches the same motion for a slow-motion
    // recording; nothing in the app passes it.
    durationScale: Float = 1f,
) {
    val open = expanded
    var composed by remember { mutableStateOf(false) }
    var anchorRight by remember { mutableStateOf(0) }
    var anchorBottom by remember { mutableStateOf(0) }

    LaunchedEffect(open) {
        if (open) {
            composed = true
        } else if (composed) {
            delay((CLOSE_MERGE_MS + CLOSE_COLLAPSE_DELAY_MS + CLOSE_COLLAPSE_MS).toLong())
            composed = false
        }
    }

    Box {
        IconButton(
            onClick = { onExpandedChange(!open) },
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
                durationScale = durationScale,
                anchorRight = anchorRight,
                anchorBottom = anchorBottom,
                onDismiss = { onExpandedChange(false) },
                onAction = { action ->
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
    durationScale: Float,
    anchorRight: Int,
    anchorBottom: Int,
    onDismiss: () -> Unit,
    onAction: (UnfoldFabAction) -> Unit,
) {
    val stretch = remember { Animatable(0f) }
    val separate = remember { Animatable(0f) }

    LaunchedEffect(open) {
        if (open) {
            separate.snapTo(0f)
            stretch.snapTo(0f)
            coroutineScope {
                launch {
                    stretch.animateTo(
                        1f,
                        tween((STRETCH_MS * durationScale).toInt(), easing = LiquidEasing),
                    )
                }
                delay((SEPARATE_DELAY_MS * durationScale).toLong())
                separate.animateTo(
                    1f,
                    tween((SEPARATE_MS * durationScale).toInt(), easing = LiquidEasing),
                )
            }
        } else {
            separate.animateTo(
                0f,
                tween((CLOSE_MERGE_MS * durationScale).toInt(), easing = LiquidEasing),
            )
            delay((CLOSE_COLLAPSE_DELAY_MS * durationScale).toLong())
            stretch.animateTo(
                0f,
                tween((CLOSE_COLLAPSE_MS * durationScale).toInt(), easing = LiquidEasing),
            )
        }
    }

    val density = LocalDensity.current
    val circleWidthPx = with(density) { CircleSize.roundToPx() }
    val circlePx = with(density) { CircleSize.toPx() }
    val gapPx = with(density) { Gap.toPx() }
    val fullHeight = actions.size * circlePx + (actions.size - 1) * gapPx

    val capsuleHeight = fullHeight * stretch.value
    val capsuleAlpha = 1f - separate.value
    // A slight swell while the capsule is travelling: that wobble is what reads as liquid rather
    // than as a box growing.
    val capsuleWidthScale = 1f + 0.06f * (1f - stretch.value) * stretch.value * 4f

    Popup(
        alignment = Alignment.TopStart,
        offset = IntOffset(x = anchorRight - circleWidthPx, y = anchorBottom),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
        content = {
            Box(
                modifier = Modifier
                    .width(CircleSize)
                    .height(CircleSize * actions.size + Gap * (actions.size - 1)),
            ) {
                if (capsuleHeight > 0.5f && capsuleAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .width(CircleSize)
                            .height(with(density) { capsuleHeight.toDp() })
                            .graphicsLayer {
                                scaleX = capsuleWidthScale
                                alpha = capsuleAlpha
                            }
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    )
                }

                Column {
                    // Index 0 is the circle furthest from the anchor, so it peels off first and
                    // the column separates from the far end back towards the button.
                    actions.forEachIndexed { index, action ->
                        val start = index * 0.16f
                        val p = ((separate.value - start) / 0.52f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .size(CircleSize)
                                .graphicsLayer {
                                    alpha = p
                                    scaleX = 0.55f + 0.45f * p
                                    scaleY = 0.55f + 0.45f * p
                                }
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .clickable { onAction(action) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.label,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        if (index != actions.lastIndex) {
                            Box(Modifier.height(Gap))
                        }
                    }
                }
            }
        },
    )
}
