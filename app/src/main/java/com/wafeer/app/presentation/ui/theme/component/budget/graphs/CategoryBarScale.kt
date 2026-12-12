package com.wafeer.app.presentation.ui.theme.component.budget.graphs

/**
 * Height in pixels of one stacked segment of a category bar.
 *
 * The segment is the entry's share of [maxVal] scaled to [drawableHeight] and multiplied by
 * [progress], capped at the plot height and never thinner than the 1px floor that keeps a
 * small amount visible.
 */
/**
 * Whether the category charts animate their bars in when they first appear. Production wants the
 * animation; a fixture that renders a single frame passes false so the picture shows the chart
 * rather than its first frame. Kept as a constant so the default cannot drift unnoticed.
 */
internal const val DEFAULT_ANIMATE_CATEGORY_BARS = true

internal fun categorySegmentHeight(
    amount: Float,
    maxVal: Float,
    drawableHeight: Float,
    progress: Float,
): Float = (amount / maxVal * drawableHeight * progress)
    .coerceAtMost(drawableHeight)
    .coerceAtLeast(1f)

/**
 * Share of its final height that a bar draws at on the frame being rendered.
 *
 * The bars are drawn fully unless an entry animation is asked for and has not started yet.
 * Anything that renders a single frame without running effects or advancing a frame clock -
 * a screenshot, a preview, a layout pass - therefore gets the settled chart instead of every
 * bar at the 1px floor. On a device [shouldAnimate] is true and [animationStarted] flips on the
 * first frame, so the bars grow in exactly as before.
 */
internal fun categoryEntryProgress(shouldAnimate: Boolean, animationStarted: Boolean): Float =
    if (!shouldAnimate || animationStarted) 1f else 0f
