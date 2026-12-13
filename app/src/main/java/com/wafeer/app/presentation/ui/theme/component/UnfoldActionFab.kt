package com.wafeer.app.presentation.ui.theme.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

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
    /** The anchor's own press-in. */
    val anchorSize: Dp = 40.dp,
    val anchorGlyphSize: Dp = 24.dp,
    val anchorRotationWhenOpen: Float = 90f,
    val springDamping: Float = 0.78f,
    val springStiffnessBase: Float = 180f,
    val springStiffnessStep: Float = 15f,
    val anchorSpringDamping: Float = 0.75f,
    /** Icons appear once their circle is this far open. */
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
 * One Canvas draws the whole liquid: the anchor's own blob, every action circle, and a metaball
 * bridge between each circle and the one before it. The bridges are real geometry, so the column
 * leaves the anchor as one connected mass with necks that stretch, instead of circles that appear
 * apart from it. Nothing is clipped: the container is wider than the largest circle and taller
 * than the whole column.
 *
 * The glyphs are a second layer above the Canvas, positioned by the same offsets, with no ripple
 * and no rectangular touch highlight.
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
    glyphTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            // Keep the popup alive long enough for the springs to settle back before it goes.
            kotlinx.coroutines.delay(700)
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
                    anchorCenterX = bounds.center.x.roundToInt()
                    anchorCenterY = bounds.center.y.roundToInt()
                },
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
    val containerWidthPx = mainPx + slackPx * 2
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

    val bridgePath = remember { Path() }
    val circleCentres = remember(count, mainPx, spacingPx, containerWidthPx, growsDownward) {
        List(count) { index ->
            val offset = spacingPx * (index + 1)
            Offset(containerWidthPx / 2f, mainPx / 2f + if (growsDownward) offset else -offset)
        }
    }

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
                    val anchorBlob = Offset(size.width / 2f, mainPx / 2f)
                    drawCircle(containerColor, radius = mainPx / 2f, center = anchorBlob)

                    var previous = anchorBlob
                    var previousRadius = mainPx / 2f
                    actions.forEachIndexed { index, _ ->
                        val p = progress[index]
                        val radius = (subPx / 2f) * p.coerceIn(0f, 1.1f)
                        val centre = circleCentres[index]
                        if (radius > 0.5f) {
                            drawCircle(containerColor, radius = radius, center = centre)
                            bridgePath.reset()
                            drawBridge(
                                path = bridgePath,
                                from = previous,
                                fromRadius = previousRadius,
                                to = centre,
                                toRadius = radius,
                                tokens = tokens,
                                maxDistance = spacingPx * tokens.bridgeMaxDistanceFactor,
                            )
                            drawPath(bridgePath, containerColor)
                            previous = centre
                            previousRadius = radius
                        }
                    }
                }

                // Glyphs, above the liquid and never melted by it.
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = containerWidthPx / 2f - mainPx / 2f
                            translationY = 0f
                        }
                        .size(tokens.mainSize)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = mark,
                        contentDescription = contentDescription,
                        tint = glyphTint,
                        modifier = Modifier
                            .size(tokens.mainGlyphSize)
                            .graphicsLayer { rotationZ = rotation },
                    )
                }

                actions.forEachIndexed { index, action ->
                    val p = progress[index]
                    val centre = circleCentres[index]
                    val alpha = ((p - tokens.iconThreshold) / (1f - tokens.iconThreshold)).coerceIn(0f, 1f)
                    if (alpha > 0f) {
                        val half = with(density) { tokens.subSize.toPx() } / 2f
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    translationX = centre.x - half
                                    translationY = centre.y - half
                                }
                                .size(tokens.subSize)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { onAction(action) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.label,
                                tint = glyphTint,
                                modifier = Modifier
                                    .size(tokens.glyphSize)
                                    .graphicsLayer { this.alpha = alpha },
                            )
                        }
                    }
                }
            }
        },
    )
}

/**
 * The standard metaball bridge: the two tangent points on each circle, joined by two cubics whose
 * handles are sized from the distance between the circles, so the join thins as they part.
 */
/**
 * The neck between two circles: it leaves each circle at the point where a waist of [waistRatio]
 * times the smaller radius would meet it, and both edges are drawn as cubics whose handles sit at
 * that waist. The join therefore thins to a thread instead of staying as wide as the circles, which
 * is what separates a metaball from a capsule.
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
