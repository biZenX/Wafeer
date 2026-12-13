package com.wafeer.app.presentation.ui.theme.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * One action inside the unfold column: a circle of its own and a short label beside it.
 */
@Immutable
data class UnfoldFabAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

/**
 * The unfold's design tokens. One set of numbers, shared by every screen that uses the component.
 */
@Immutable
data class UnfoldFabTokens(
    val mainSize: Dp = 54.dp,
    val subSize: Dp = 46.dp,
    val spacing: Dp = 64.dp,
    val glyphSize: Dp = 22.dp,
    val mainGlyphSize: Dp = 24.dp,
    /** Slack on each side of the container, so no circle is ever clipped by the bounds. */
    val containerSlack: Dp = 16.dp,
    /** Room beside each circle for its own label capsule. */
    val labelMaxWidth: Dp = 190.dp,
    val labelHeight: Dp = 40.dp,
    val labelGap: Dp = 12.dp,
    val anchorSize: Dp = 54.dp,
    val anchorGlyphSize: Dp = 24.dp,
    val anchorRotationWhenOpen: Float = 90f,
    val springDamping: Float = 0.78f,
    val springStiffnessBase: Float = 180f,
    val springStiffnessStep: Float = 15f,
    val anchorSpringDamping: Float = 0.75f,
    val iconThreshold: Float = 0.35f,
    /** Metaball bridge tuning: how thin the neck gets, and how hard it hugs the waist. */
    val bridgeWaistRatio: Float = 0.32f,
    val bridgeHandleHug: Float = 0.9f,
    val bridgeMaxDistanceFactor: Float = 1.45f,
) {
    companion object {
        val Default = UnfoldFabTokens()
    }
}

/**
 * The liquid unfold button.
 *
 * The anchor is a circle of its own. Opening puts every action in its own circle below it, each
 * with a separate label capsule beside it, and a metaball neck joins each circle to the one above
 * so the column leaves the anchor as one connected mass and the joins thin as the circles part.
 *
 * The necks are real geometry drawn in the same Canvas as the circles; the glyphs and the labels
 * are a second layer above it, so text is never melted or blurred. The container is wider and
 * taller than the whole column, so nothing is ever clipped.
 *
 * @param expanded whether the column is open. Hoisted so any screen can drive it.
 * @param onExpandedChange called when the anchor or a dismissal changes that state.
 * @param actions the circles, in the order they appear, nearest the anchor last.
 * @param growsDownward whether the column travels down from the anchor.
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
    /** The anchor's own circle, when the toolbar wants it to differ from the menu's circles. */
    anchorContainerColor: Color = Color.Unspecified,
    glyphTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    labelContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    labelContentColor: Color = MaterialTheme.colorScheme.onSurface,
    mark: ImageVector = Icons.Rounded.Menu,
    contentDescription: String? = null,
    growsDownward: Boolean = true,
) {
    var composed by remember { mutableStateOf(false) }
    var anchorCenterX by remember { mutableStateOf(0) }
    var anchorCenterY by remember { mutableStateOf(0) }

    LaunchedEffect(expanded) {
        if (expanded) {
            composed = true
        } else {
            kotlinx.coroutines.delay(700)
            composed = false
        }
    }

    Box {
        Box(
            modifier = modifier
                .size(tokens.anchorSize)
                .background(
                    if (anchorContainerColor == Color.Unspecified) containerColor else anchorContainerColor,
                    RoundedCornerShape(50),
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onExpandedChange(!expanded) }
                .onGloballyPositioned { coordinates ->
                    val bounds = coordinates.boundsInWindow()
                    anchorCenterX = bounds.center.x.roundToInt()
                    anchorCenterY = bounds.center.y.roundToInt()
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = mark,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(tokens.anchorGlyphSize),
            )
        }

        if (composed && anchorCenterX > 0) {
            UnfoldColumn(
                actions = actions,
                open = expanded,
                tokens = tokens,
                containerColor = containerColor,
                glyphTint = glyphTint,
                labelContainerColor = labelContainerColor,
                labelContentColor = labelContentColor,
                mark = mark,
                contentDescription = contentDescription,
                growsDownward = growsDownward,
                anchorCenterX = anchorCenterX,
                anchorCenterY = anchorCenterY,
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
    glyphTint: Color,
    labelContainerColor: Color,
    labelContentColor: Color,
    mark: ImageVector,
    contentDescription: String?,
    growsDownward: Boolean,
    anchorCenterX: Int,
    anchorCenterY: Int,
    onDismiss: () -> Unit,
    onAction: (UnfoldFabAction) -> Unit,
) {
    val count = actions.size
    val progress = actions.indices.map { index ->
        animateFloatAsState(
            targetValue = if (open) 1f else 0f,
            animationSpec = spring(
                dampingRatio = tokens.springDamping,
                stiffness = tokens.springStiffnessBase - index * tokens.springStiffnessStep,
            ),
            label = "unfold$index",
        ).value
    }
    val rotation by animateFloatAsState(
        targetValue = if (open) tokens.anchorRotationWhenOpen else 0f,
        animationSpec = spring(
            dampingRatio = tokens.anchorSpringDamping,
            stiffness = Spring.StiffnessLow,
        ),
        label = "unfoldAnchorRotation",
    )

    val density = LocalDensity.current
    val mainPx = with(density) { tokens.mainSize.toPx() }
    val subPx = with(density) { tokens.subSize.toPx() }
    val spacingPx = with(density) { tokens.spacing.toPx() }
    val slackPx = with(density) { tokens.containerSlack.toPx() }
    val labelMaxPx = with(density) { tokens.labelMaxWidth.toPx() }
    val glyphPx = with(density) { tokens.glyphSize.toPx() }
    // The glyphs are drawn in the same canvas as the circles, so a glyph can never end up
    // somewhere other than the centre of its circle.
    val glyphPainters = actions.map { rememberVectorPainter(it.icon) }
    val labelGapPx = with(density) { tokens.labelGap.toPx() }
    val containerWidthPx = mainPx + slackPx * 2 + labelMaxPx
    val containerHeightPx = mainPx + spacingPx * count

    val windowWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.roundToPx() }
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val left = (anchorCenterX - containerWidthPx / 2f)
        .coerceIn(0f, (windowWidthPx - containerWidthPx).coerceAtLeast(0f))
    val top = if (growsDownward) {
        anchorCenterY - mainPx / 2f
    } else {
        anchorCenterY - (containerHeightPx - mainPx / 2f)
    }
    val popupAlignment = when {
        growsDownward && rightToLeft -> Alignment.TopEnd
        growsDownward -> Alignment.TopStart
        rightToLeft -> Alignment.BottomEnd
        else -> Alignment.BottomStart
    }
    val popupOffsetX = if (rightToLeft) windowWidthPx - (left + containerWidthPx) else left

    // The circles keep the anchor's own column: hard against the edge the anchor sits on, so the
    // labels have room on the reading side.
    val circleCentreX = if (rightToLeft) {
        containerWidthPx - mainPx / 2f - slackPx
    } else {
        mainPx / 2f + slackPx
    }
    val circleCentres = remember(count, circleCentreX, mainPx, spacingPx, growsDownward) {
        List(count) { index ->
            val offset = spacingPx * (index + 1)
            Offset(circleCentreX, mainPx / 2f + if (growsDownward) offset else -offset)
        }
    }

    val bridgePath = remember { Path() }

    Popup(
        alignment = popupAlignment,
        offset = IntOffset(x = popupOffsetX.roundToInt(), y = top.roundToInt()),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
        content = {
            Box(
                modifier = Modifier
                    .size(with(density) { containerWidthPx.toDp() }, with(density) { containerHeightPx.toDp() }),
            ) {
                Canvas(Modifier.matchParentSize()) {
                    // The anchor draws its own circle in the toolbar, so the column starts with its
                    // first action instead of repeating a blob under the pill.
                    var previous = Offset(circleCentreX, mainPx / 2f)
                    var previousRadius = mainPx / 2f
                    actions.forEachIndexed { index, _ ->
                        val p = progress[index]
                        val radius = (subPx / 2f) * p.coerceIn(0f, 1.1f)
                        val centre = circleCentres[index]
                        if (radius > 0.5f) {
                            drawCircle(containerColor, radius = radius, center = centre)
                            drawBridge(
                                path = bridgePath,
                                from = previous,
                                fromRadius = previousRadius,
                                to = centre,
                                toRadius = radius,
                                tokens = tokens,
                                maxDistance = spacingPx * tokens.bridgeMaxDistanceFactor,
                            )
                            // The neck is part of the travel: once the circle has arrived the
                            // column reads as separate circles, which is what the reference shows.
                            val neckAlpha = if (index == 0) 0f else (1f - p).coerceIn(0f, 1f)
                            if (neckAlpha > 0.02f) {
                                drawPath(bridgePath, containerColor, alpha = neckAlpha)
                            }
                            previous = centre
                            previousRadius = radius
                        }
                    }

                    actions.forEachIndexed { index, _ ->
                        val alpha = glyphAlpha(progress[index], tokens.iconThreshold)
                        if (alpha > 0f) {
                            val centre = circleCentres[index]
                            translate(centre.x - glyphPx / 2f, centre.y - glyphPx / 2f) {
                                with(glyphPainters[index]) {
                                    draw(
                                        size = Size(glyphPx, glyphPx),
                                        alpha = alpha,
                                        colorFilter = ColorFilter.tint(glyphTint),
                                    )
                                }
                            }
                        }
                    }
                }

                // Each action: its own circle with its glyph on it, and its own label capsule
                // beside it, both placed by the same geometry as the shapes.
                actions.forEachIndexed { index, action ->
                    val p = progress[index]
                    val centre = circleCentres[index]
                    val alpha = ((p - tokens.iconThreshold) / (1f - tokens.iconThreshold)).coerceIn(0f, 1f)
                    if (alpha > 0f) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    translationX = centre.x - subPx / 2f
                                    translationY = centre.y - subPx / 2f
                                }
                                .size(tokens.subSize)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { onAction(action) },
                        )

                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    val labelWidth = labelMaxPx
                                    translationX = if (rightToLeft) {
                                        centre.x - subPx / 2f - labelGapPx - labelWidth
                                    } else {
                                        centre.x + subPx / 2f + labelGapPx
                                    }
                                    translationY = centre.y - with(density) { tokens.labelHeight.toPx() } / 2f
                                }
                                .width(tokens.labelMaxWidth)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { onAction(action) },
                            contentAlignment = if (rightToLeft) Alignment.CenterEnd else Alignment.CenterStart,
                        ) {
                            LabelCapsule(action.label, labelContainerColor, labelContentColor, tokens, alpha)
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun LabelCapsule(
    label: String,
    containerColor: Color,
    contentColor: Color,
    tokens: UnfoldFabTokens,
    alpha: Float,
) {
    Box(
        modifier = Modifier
            .height(tokens.labelHeight)
            .widthIn(max = tokens.labelMaxWidth)
            .background(containerColor, RoundedCornerShape(percent = 50))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor.copy(alpha = alpha),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * The neck between two circles: it leaves each circle where a waist of [waistRatio] times the
 * smaller radius would meet it, and both edges hug that waist, so the join thins to a thread
 * instead of staying as wide as the circles.
 */
private fun drawBridge(
    path: Path,
    from: Offset,
    fromRadius: Float,
    to: Offset,
    toRadius: Float,
    tokens: UnfoldFabTokens,
    maxDistance: Float,
) {
    val dx = to.x - from.x
    val dy = to.y - from.y
    val distance = kotlin.math.sqrt(dx * dx + dy * dy)
    if (distance <= 0.001f || distance > maxDistance || distance <= abs(fromRadius - toRadius)) return

    val angle = atan2(dy, dx)
    val waist = min(fromRadius, toRadius) * tokens.bridgeWaistRatio
    val spreadFrom = acos((waist / fromRadius).coerceIn(-1f, 1f))
    val spreadTo = acos((waist / toRadius).coerceIn(-1f, 1f))

    val p1 = from + Offset(cos(angle + spreadFrom), sin(angle + spreadFrom)) * fromRadius
    val p4 = from + Offset(cos(angle - spreadFrom), sin(angle - spreadFrom)) * fromRadius
    val p2 = to + Offset(cos(angle + spreadTo), sin(angle + spreadTo)) * toRadius
    val p3 = to + Offset(cos(angle - spreadTo), sin(angle - spreadTo)) * toRadius

    val mid = Offset((from.x + to.x) / 2f, (from.y + to.y) / 2f)
    val normal = Offset(cos(angle + (Math.PI / 2).toFloat()), sin(angle + (Math.PI / 2).toFloat()))
    val waistUp = mid + normal * waist
    val waistDown = mid - normal * waist
    val hug = tokens.bridgeHandleHug

    path.reset()
    path.moveTo(p1.x, p1.y)
    path.cubicTo(
        p1.x + (waistUp.x - p1.x) * hug, p1.y + (waistUp.y - p1.y) * hug,
        p2.x + (waistUp.x - p2.x) * hug, p2.y + (waistUp.y - p2.y) * hug,
        p2.x, p2.y,
    )
    path.lineTo(p3.x, p3.y)
    path.cubicTo(
        p3.x + (waistDown.x - p3.x) * hug, p3.y + (waistDown.y - p3.y) * hug,
        p4.x + (waistDown.x - p4.x) * hug, p4.y + (waistDown.y - p4.y) * hug,
        p4.x, p4.y,
    )
    path.close()
}

private fun glyphAlpha(progress: Float, threshold: Float): Float =
    ((progress - threshold) / (1f - threshold)).coerceIn(0f, 1f)
