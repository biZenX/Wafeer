package com.wafeer.app.presentation.ui.theme.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val LiquidEasing = CubicBezierEasing(0.30f, 1.30f, 0.45f, 1.00f)

/**
 * One action inside the unfold column. The column is data: which actions appear, and in what
 * order, is a list the caller builds, so a screen changes its actions without touching the
 * component.
 */
@Immutable
data class UnfoldFabAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

/**
 * The unfold's design tokens. Every screen that uses the component gets these proportions and
 * this timing unless it deliberately passes its own set, so the motion is the same everywhere
 * instead of a copy per screen.
 *
 * The motion is one liquid move, not three pops: the anchor stretches away from itself into a
 * capsule, the capsule reaches full height, and only then does it separate into the circles, each
 * one a beat behind the one before it, starting at the far end. Closing merges the circles back
 * into the capsule and collapses the capsule into the anchor.
 */
@Immutable
data class UnfoldFabTokens(
    val diameter: Dp = 44.dp,
    val glyphSize: Dp = 22.dp,
    val gap: Dp = 8.dp,
    val anchorSize: Dp = 40.dp,
    val anchorGlyphSize: Dp = 24.dp,
    val stretchMs: Int = 230,
    val separateDelayMs: Long = 190,
    val separateMs: Int = 270,
    val closeMergeMs: Int = 170,
    val closeCollapseDelayMs: Long = 60,
    val closeCollapseMs: Int = 220,
    /** How far the capsule swells sideways while it travels. This is what reads as liquid. */
    val swell: Float = 0.06f,
    /** How much the circles are compressed before they settle, per circle. */
    val circlePop: Float = 0.55f,
    /** Share of the separation each circle waits behind the previous one. */
    val stagger: Float = 0.16f,
    val easing: Easing = LiquidEasing,
) {
    companion object {
        val Default = UnfoldFabTokens()
    }

    internal val closeTotalMs: Long
        get() = (closeMergeMs + closeCollapseDelayMs + closeCollapseMs).toLong()
}

/**
 * The liquid unfold button.
 *
 * The anchor keeps its own mark in both states - no cross, no rotation - and the column grows
 * downward out of it. Everything the animation touches is drawn in the graphics layer, so a frame
 * costs a draw, not a measure or a layout pass, and nothing is allocated per frame.
 *
 * @param expanded whether the column is open. Hoisted so any screen can drive it.
 * @param onExpandedChange called when the anchor or a dismissal changes that state.
 * @param actions the circles, in the order they should appear, nearest the anchor last.
 */
@Composable
fun UnfoldActionFab(
    actions: List<UnfoldFabAction>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    tokens: UnfoldFabTokens = UnfoldFabTokens.Default,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    mark: ImageVector = Icons.Rounded.Menu,
    contentDescription: String? = null,
    // 1f is the approved speed. Anything above 1 stretches the same motion for a slow-motion
    // recording; nothing in the app passes it.
    durationScale: Float = 1f,
) {
    var composed by remember { mutableStateOf(false) }
    var anchorRight by remember { mutableStateOf(0) }
    var anchorBottom by remember { mutableStateOf(0) }

    LaunchedEffect(expanded) {
        if (expanded) {
            composed = true
        } else if (composed) {
            delay((tokens.closeTotalMs * durationScale).toLong())
            composed = false
        }
    }

    Box {
        IconButton(
            onClick = { onExpandedChange(!expanded) },
            modifier = modifier
                .size(tokens.anchorSize)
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
                modifier = Modifier.size(tokens.anchorGlyphSize),
            )
        }

        if (composed && anchorRight > 0) {
            UnfoldColumn(
                actions = actions,
                open = expanded,
                tokens = tokens,
                containerColor = containerColor,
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
private fun UnfoldColumn(
    actions: List<UnfoldFabAction>,
    open: Boolean,
    tokens: UnfoldFabTokens,
    containerColor: Color,
    durationScale: Float,
    anchorRight: Int,
    anchorBottom: Int,
    onDismiss: () -> Unit,
    onAction: (UnfoldFabAction) -> Unit,
) {
    val stretch = remember { Animatable(0f) }
    val separate = remember { Animatable(0f) }
    val easing = tokens.easing

    LaunchedEffect(open) {
        if (open) {
            separate.snapTo(0f)
            stretch.snapTo(0f)
            coroutineScope {
                launch {
                    stretch.animateTo(
                        1f,
                        tween((tokens.stretchMs * durationScale).toInt(), easing = easing),
                    )
                }
                delay((tokens.separateDelayMs * durationScale).toLong())
                separate.animateTo(
                    1f,
                    tween((tokens.separateMs * durationScale).toInt(), easing = easing),
                )
            }
        } else {
            separate.animateTo(
                0f,
                tween((tokens.closeMergeMs * durationScale).toInt(), easing = easing),
            )
            delay((tokens.closeCollapseDelayMs * durationScale).toLong())
            stretch.animateTo(
                0f,
                tween((tokens.closeCollapseMs * durationScale).toInt(), easing = easing),
            )
        }
    }

    val density = LocalDensity.current
    val count = actions.size
    val circleWidthPx = with(density) { tokens.diameter.roundToPx() }
    val columnHeight = tokens.diameter * count + tokens.gap * (count - 1)

    Popup(
        alignment = Alignment.TopStart,
        offset = IntOffset(x = anchorRight - circleWidthPx, y = anchorBottom),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
        content = {
            Box(
                modifier = Modifier
                    .width(tokens.diameter)
                    .height(columnHeight),
            ) {
                // The capsule is a fixed-size box scaled on the y axis, so growing it costs a draw
                // rather than a layout pass every frame.
                Box(
                    modifier = Modifier
                        .width(tokens.diameter)
                        .height(columnHeight)
                        .graphicsLayer {
                            val s = stretch.value
                            scaleY = s
                            scaleX = 1f + tokens.swell * (1f - s) * s * 4f
                            alpha = 1f - separate.value
                            transformOrigin = TransformOrigin(0.5f, 0f)
                        }
                        .clip(RoundedCornerShape(50))
                        .background(containerColor),
                )

                Column {
                    actions.forEachIndexed { index, action ->
                        val start = index * tokens.stagger
                        val p = ((separate.value - start) / 0.52f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .size(tokens.diameter)
                                .graphicsLayer {
                                    alpha = p
                                    val scale = tokens.circlePop + (1f - tokens.circlePop) * p
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(50))
                                .background(containerColor)
                                .clickable { onAction(action) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.label,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(tokens.glyphSize),
                            )
                        }
                        if (index != count - 1) {
                            Box(Modifier.height(tokens.gap))
                        }
                    }
                }
            }
        },
    )
}
