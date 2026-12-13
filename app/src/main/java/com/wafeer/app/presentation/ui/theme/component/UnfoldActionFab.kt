package com.wafeer.app.presentation.ui.theme.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
    val closeMergeMs: Int = 190,
    val closeCollapseDelayMs: Long = 60,
    val closeCollapseMs: Int = 220,
    /** How far the capsule swells sideways while it travels. This is what reads as liquid. */
    val swell: Float = 0.06f,
    /** How far each neck opens before it breaks, as a share of the circle diameter. */
    val neckBreak: Float = 1.06f,
    /** Share of the separation each neck waits behind the one before it. */
    val stagger: Float = 0.14f,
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
 * downward out of it as one shape. It does not pop circles in: the column is a single filled path
 * and the circles are cut out of it, so while they separate they stay joined by a neck that
 * stretches and thins until it breaks, and on close the necks close again and the column is one
 * shape before it collapses into the anchor.
 *
 * The join is real geometry - boolean path operations on the column outline - rather than a blur
 * trick, so it looks the same on every device and needs no API level above the app's minimum.
 *
 * @param expanded whether the column is open. Hoisted so any screen can drive it.
 * @param onExpandedChange called when the anchor or a dismissal changes that state.
 * @param actions the circles, in the order they appear, nearest the anchor last.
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
    val windowWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.roundToPx() }
    val edgeMarginPx = with(density) { 8.dp.roundToPx() }
    val count = actions.size
    val circleWidthPx = with(density) { tokens.diameter.roundToPx() }
    // The column has to sit fully inside the window, wherever the anchor is, so a toolbar button
    // near the right edge cannot push half of it off the screen.
    val columnLeft = (anchorRight - circleWidthPx)
        .coerceIn(edgeMarginPx, (windowWidthPx - circleWidthPx - edgeMarginPx).coerceAtLeast(edgeMarginPx))
    val diameterPx = with(density) { tokens.diameter.toPx() }
    val gapPx = with(density) { tokens.gap.toPx() }
    val columnHeight = tokens.diameter * count + tokens.gap * (count - 1)
    val columnHeightPx = with(density) { columnHeight.toPx() }

    // Reused across frames: a frame builds one pill, a union of cutters and their difference,
    // and allocates nothing else.
    val pill = remember { Path() }
    val cutters = remember { Path() }
    val shape = remember { Path() }

    // A popup's offset is measured from the alignment's own corner, and in a right-to-left layout
    // that corner is the right edge, so the same number would put the column on the wrong side of
    // the screen. Anchor it to whichever corner the layout starts from.
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val popupAlignment = if (rightToLeft) Alignment.TopEnd else Alignment.TopStart
    val popupOffsetX = if (rightToLeft) {
        windowWidthPx - (columnLeft + circleWidthPx)
    } else {
        columnLeft
    }

    Popup(
        alignment = popupAlignment,
        offset = IntOffset(x = popupOffsetX, y = anchorBottom),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
        content = {
            Box(
                modifier = Modifier
                    .width(tokens.diameter)
                    .height(columnHeight),
            ) {
                Canvas(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            val s = stretch.value
                            // A slight swell while the column is travelling: that wobble is what
                            // reads as liquid rather than as a box growing.
                            scaleX = 1f + tokens.swell * (1f - s) * s * 4f
                        },
                ) {
                    val grown = columnHeightPx * stretch.value
                    if (grown <= 0.5f) return@Canvas
                    val w = size.width

                    pill.reset()
                    pill.addRoundRect(
                        RoundRect(
                            rect = Rect(0f, 0f, w, grown),
                            cornerRadius = CornerRadius(w / 2f, w / 2f),
                        ),
                    )

                    cutters.reset()
                    var cutting = false
                    for (index in 0 until count - 1) {
                        val open = ((separate.value - index * tokens.stagger) / 0.58f)
                            .coerceIn(0f, 1f)
                        if (open <= 0f) continue
                        val centreY = (index + 1) * diameterPx + index * gapPx + gapPx / 2f
                        // The cutter opens from nothing to past the column's half width, so the
                        // neck between two circles thins to a thread and then breaks.
                        val radius = (w / 2f) * tokens.neckBreak * open
                        cutters.addOval(
                            Rect(
                                center = Offset(w / 2f, centreY),
                                radius = radius,
                            ),
                        )
                        cutting = true
                    }

                    if (cutting) {
                        shape.reset()
                        shape.op(pill, cutters, PathOperation.Difference)
                        drawPath(shape, containerColor)
                    } else {
                        drawPath(pill, containerColor)
                    }
                }

                Column {
                    actions.forEachIndexed { index, action ->
                        val start = index * tokens.stagger
                        val p = ((separate.value - start) / 0.58f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .size(tokens.diameter)
                                .clickable { onAction(action) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.label,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(tokens.glyphSize)
                                    .graphicsLayer { alpha = p },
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
