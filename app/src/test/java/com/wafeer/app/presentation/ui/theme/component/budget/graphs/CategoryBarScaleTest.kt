package com.wafeer.app.presentation.ui.theme.component.budget.graphs

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The category charts scale a bar segment with [categorySegmentHeight] and take the share of its
 * final height from [categoryEntryProgress]. These tests pin both without rendering anything,
 * because the defect they guard against is invisible in the drawing code itself: the height was
 * multiplied by an entry animation that starts at zero, so a single frame came out with every bar
 * at the 1px floor and the chart looked empty. The golden that image was compared against had
 * been recorded from the same broken frame, so no screenshot could ever have caught it.
 */
class CategoryBarScaleTest {

    private val plotHeight = 400f
    private val maxVal = 100f

    /** What a screenshot, a preview or any other single-frame render gets. */
    private val settled = categoryEntryProgress(shouldAnimate = false, animationStarted = false)

    @Test
    fun `a single frame render draws bars at their final height`() {
        assertThat(settled).isEqualTo(1f)
        // 15 of 100 over a 400px plot is 60px. With the old rule this came out at the 1px floor.
        assertThat(
            categorySegmentHeight(
                amount = 15f,
                maxVal = maxVal,
                drawableHeight = plotHeight,
                progress = settled,
            ),
        ).isWithin(0.001f).of(60f)
    }

    @Test
    fun `the tallest day fills most of the plot rather than the floor`() {
        // maxVal is the largest day total plus 25% headroom, so a real chart's tallest bar sits
        // at 80% of the plot. Anything at or near 1px means the bars are not being drawn.
        val height = categorySegmentHeight(
            amount = 80f,
            maxVal = maxVal,
            drawableHeight = plotHeight,
            progress = settled,
        )

        assertThat(height).isWithin(0.001f).of(320f)
    }

    @Test
    fun `the on device animation still starts at zero`() {
        // Requested but not started yet: the first frame of the entry animation.
        assertThat(categoryEntryProgress(shouldAnimate = true, animationStarted = false)).isEqualTo(0f)
        assertThat(categoryEntryProgress(shouldAnimate = true, animationStarted = true)).isEqualTo(1f)
        // Not requested at all: always settled.
        assertThat(categoryEntryProgress(shouldAnimate = false, animationStarted = true)).isEqualTo(1f)
    }

    @Test
    fun `a segment keeps a visible floor when the amount is tiny`() {
        val height = categorySegmentHeight(
            amount = 0.01f,
            maxVal = maxVal,
            drawableHeight = plotHeight,
            progress = 1f,
        )

        assertThat(height).isEqualTo(1f)
    }

    @Test
    fun `a segment never grows past the plot`() {
        val height = categorySegmentHeight(
            amount = 10_000f,
            maxVal = maxVal,
            drawableHeight = plotHeight,
            progress = 1f,
        )

        assertThat(height).isEqualTo(plotHeight)
    }

    @Test
    fun `stacked segments of one day stay inside the plot`() {
        val segments = listOf(15f, 6f, 42f).map { amount ->
            categorySegmentHeight(
                amount = amount,
                maxVal = maxVal,
                drawableHeight = plotHeight,
                progress = settled,
            )
        }

        assertThat(segments).hasSize(3)
        // 63 of 100 over 400px, split across three categories, all of it above the floor.
        assertThat(segments.sum()).isWithin(0.001f).of(252f)
        assertThat(segments.all { it > 1f }).isTrue()
    }
}
