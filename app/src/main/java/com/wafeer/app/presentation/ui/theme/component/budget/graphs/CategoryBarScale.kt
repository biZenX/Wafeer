package com.wafeer.app.presentation.ui.theme.component.budget.graphs

/**
 * Height in pixels of one stacked segment of a category bar.
 *
 * The segment is the entry's share of [maxVal] scaled to [drawableHeight] and multiplied by
 * [progress], capped at the plot height and never thinner than the 1px floor that keeps a
 * small amount visible.
 */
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
 * The entry animation starts at zero so the bars grow in on a device. A single-frame render
 * never reaches the end of that animation, so taken at face value it captures every bar at
 * zero and the chart comes out empty. [inInspectionMode] is true for exactly those renders
 * (Paparazzi, the Compose preview and any other layout-only pass), and they get the settled
 * chart instead. On a device the flag is false and the animation is untouched.
 */
internal fun categoryEntryProgress(animateIn: Boolean, inInspectionMode: Boolean): Float =
    if (animateIn || inInspectionMode) 1f else 0f
