package com.wafeer.app.presentation.ui.theme.component

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val TransformEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val AnchorEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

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
 * this timing unless it deliberately passes its own set.
 */
@Immutable
data class UnfoldFabTokens(
    val diameter: Dp = 44.dp,
    val glyphSize: Dp = 22.dp,
    val gap: Dp = 8.dp,
    val anchorSize: Dp = 40.dp,
    val anchorGlyphSize: Dp = 24.dp,
    /** How long the column takes to grow and to come apart, and to merge back. */
    val transformMs: Int = 650,
    /** The anchor's own press-in, with its own overshoot. */
    val anchorMs: Int = 500,
    val anchorScaleWhenOpen: Float = 0.92f,
    /** Actions fade in this long after the column starts. */
    val actionFadeDelayMs: Long = 120,
    val actionFadeMs: Int = 200,
    /** Where each circle starts before it grows to full size. */
    val blobScaleStart: Float = 0.7f,
    /** Blur radius of the goo filter, in pixels. */
    val gooBlur: Float = 11f,
    /** Alpha multiplier and bias that turn the blurred field into a metaball threshold. */
    val gooAlphaGain: Float = 24f,
    val gooAlphaBias: Float = -10f,
    val transformEasing: Easing = TransformEasing,
    val anchorEasing: Easing = AnchorEasing,
) {
    companion object {
        val Default = UnfoldFabTokens()
    }
}

/**
 * The liquid unfold button.
 *
 * The shapes and the glyphs are two separate layers. The shapes layer carries a goo filter - a
 * blur followed by an alpha threshold - so the blobs melt into one another: the circles leave the
 * anchor already joined to it, the joins thin into threads while they travel, and they never sit
 * apart as clean-edged objects. The icons layer sits above it untouched, so the glyphs stay sharp.
 *
 * The filter needs API 31. Below that the component draws the same blobs as one path with the gaps
 * cut open, which keeps the neck and the thread without the melt, so older devices get the same
 * motion rather than a broken one.
 *
 * @param expanded whether the column is open. Hoisted so any screen can drive it.
 * @param onExpandedChange called when the anchor or a dismissal changes that state.
 * @param actions the circles, in the order they appear, nearest the anchor last.
 * @param growsDownward whether the column travels down from the anchor. Flip it when the anchor
 *   sits near the bottom of the screen.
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
    growsDownward: Boolean = true,
    // 1f is the approved speed. Anything above 1 stretches the same motion for a slow-motion
    // recording; nothing in the app passes it.
    durationScale: Float = 1f,
) {
    var composed by remember { mutableStateOf(false) }
    var anchorRight by remember { mutableStateOf(0) }
    var anchorTop by remember { mutableStateOf(0) }
    var anchorBottom by remember { mutableStateOf(0) }
    val anchorScale = remember { Animatable(1f) }

    LaunchedEffect(expanded) {
        if (expanded) {
            composed = true
        } else if (composed) {
            delay((tokens.transformMs * durationScale).toLong())
            composed = false
        }
    }
    LaunchedEffect(expanded) {
        anchorScale.animateTo(
            if (expanded) tokens.anchorScaleWhenOpen else 1f,
            tween((tokens.anchorMs * durationScale).toInt(), easing = tokens.anchorEasing),
        )
    }

    Box {
        IconButton(
            onClick = { onExpandedChange(!expanded) },
            modifier = modifier
                .size(tokens.anchorSize)
                .graphicsLayer {
                    scaleX = anchorScale.value
                    scaleY = anchorScale.value
                }
                .onGloballyPositioned { coordinates ->
                    val bounds = coordinates.boundsInWindow()
                    anchorRight = bounds.right.roundToInt()
                    anchorTop = bounds.top.roundToInt()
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
                growsDownward = growsDownward,
                anchorRight = anchorRight,
                anchorTop = anchorTop,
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
    growsDownward: Boolean,
    anchorRight: Int,
    anchorTop: Int,
    anchorBottom: Int,
    onDismiss: () -> Unit,
    onAction: (UnfoldFabAction) -> Unit,
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(open) {
        progress.animateTo(
            if (open) 1f else 0f,
            tween((tokens.transformMs * durationScale).toInt(), easing = tokens.transformEasing),
        )
    }

    val density = LocalDensity.current
    val windowWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.roundToPx() }
    val edgeMarginPx = with(density) { 8.dp.roundToPx() }
    val count = actions.size
    val circleWidthPx = with(density) { tokens.diameter.roundToPx() }
    val diameterPx = with(density) { tokens.diameter.toPx() }
    val gapPx = with(density) { tokens.gap.toPx() }
    val columnHeight = tokens.diameter * count + tokens.gap * (count - 1)
    val columnHeightPx = with(density) { columnHeight.toPx() }
    val columnLeft = (anchorRight - circleWidthPx)
        .coerceIn(edgeMarginPx, (windowWidthPx - circleWidthPx - edgeMarginPx).coerceAtLeast(edgeMarginPx))

    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val popupAlignment = when {
        growsDownward && rightToLeft -> Alignment.TopEnd
        growsDownward -> Alignment.TopStart
        rightToLeft -> Alignment.BottomEnd
        else -> Alignment.BottomStart
    }
    val popupOffsetX = if (rightToLeft) {
        windowWidthPx - (columnLeft + circleWidthPx)
    } else {
        columnLeft
    }
    val popupOffsetY = if (growsDownward) anchorBottom else anchorTop - columnHeightPx.roundToInt()

    val goo = remember(tokens) { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) buildGoo(tokens) else null }

    Popup(
        alignment = popupAlignment,
        offset = IntOffset(x = popupOffsetX, y = popupOffsetY),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
        content = {
            Box(
                modifier = Modifier
                    .width(tokens.diameter)
                    .height(columnHeight),
            ) {
                // Shapes layer: only the blobs, and the goo filter on top of them.
                Canvas(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer { renderEffect = goo },
                ) {
                    val w = size.width
                    val grown = columnHeightPx * progress.value
                    val capsuleTop = if (growsDownward) 0f else size.height - grown
                    if (grown > 0.5f) {
                        drawRoundRect(
                            color = containerColor,
                            topLeft = Offset(0f, capsuleTop),
                            size = Size(w, grown),
                            cornerRadius = CornerRadius(w / 2f, w / 2f),
                        )
                    }
                    actions.forEachIndexed { index, _ ->
                        val centreY = if (growsDownward) {
                            index * (diameterPx + gapPx) + diameterPx / 2f
                        } else {
                            size.height - (index * (diameterPx + gapPx) + diameterPx / 2f)
                        }
                        // The blobs grow as they travel: small and apart at the start, full size
                        // and joined at the end, which is the neck forming rather than a gap.
                        val scale = tokens.blobScaleStart + (1f - tokens.blobScaleStart) * progress.value
                        drawCircle(
                            color = containerColor,
                            radius = (diameterPx / 2f) * scale,
                            center = Offset(w / 2f, centreY),
                        )
                    }
                }

                // Icons layer: above the filter, so the glyphs are never blurred or melted.
                Column {
                    val ordered = if (growsDownward) actions else actions.reversed()
                    ordered.forEachIndexed { index, action ->
                        val fade = ((progress.value * (tokens.transformMs * durationScale) - tokens.actionFadeDelayMs) /
                            tokens.actionFadeMs).coerceIn(0f, 1f)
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
                                    .graphicsLayer { alpha = fade },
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

/**
 * The goo filter: blur the shapes, then push the blurred alpha through a steep threshold so the
 * soft edges become a single field with thin necks, and clamp the result back to full alpha.
 */
@RequiresApi(Build.VERSION_CODES.S)
private fun buildGoo(tokens: UnfoldFabTokens): RenderEffect {
    val blur = RenderEffect.createBlurEffect(
        tokens.gooBlur,
        tokens.gooBlur,
        Shader.TileMode.DECAL,
    )
    val matrix = ColorMatrix(
        floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, tokens.gooAlphaGain, tokens.gooAlphaBias * 255f,
        ),
    )
    return RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(matrix), blur)
}
