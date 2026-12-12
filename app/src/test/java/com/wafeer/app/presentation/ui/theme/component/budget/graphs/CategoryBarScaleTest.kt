package com.wafeer.app.presentation.ui.theme.component.budget.graphs

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The category charts scale a bar segment with [categorySegmentHeight], and they take the
 * share of its final height from [categoryEntryProgress]. These tests pin both, without
 * rendering anything, because the defect they guard against is invisible in the drawing code
 * itself: a single-frame render captured the entry animation at zero and drew every bar at
 * the 1px floor, which looks like an empty chart rather than a scaling error.
 */
class CategoryBarScaleTest {

    private val plotHeight = 400f
    private val maxVal = 100f

    @Test
    fun `a single frame render draws bars at their final height`() {
        val progress = categoryEntryProgress(animateIn = false, inInspectionMode = true)

        assertThat(progress).isEqualTo(1f)
        // 15 of 100 over a 400px plot is 60px. Before the fix this came out at the 1px floor.
        assertThat(
            categorySegmentHeight(
                amount = 15f,
                maxVal = maxVal,
                drawableHeight = plotHeight,
                progress = progress,
            ),
        ).isWithin(0.001f).of(60f)
    }

    @Test
    fun `the tallest day fills most of the plot rather than the floor`() {
        val progress = categoryEntryProgress(animateIn = false, inInspectionMode = true)
        // maxVal is the largest day total plus a 25% headroom, so a real chart's tallest bar
        // sits at 80% of the plot. Anything at or near 1px means the bars are not being drawn.
        val height = categorySegmentHeight(
            amount = 80f,
            maxVal = maxVal,
            drawableHeight = plotHeight,
            progress = progress,
        )

        assertThat(height).isWithin(0.001f).of(320f)
    }

    @Test
    fun `the on device animation still starts at zero`() {
        assertThat(categoryEntryProgress(animateIn = false, inInspectionMode = false)).isEqualTo(0f)
        assertThat(categoryEntryProgress(animateIn = true, inInspectionMode = false)).isEqualTo(1f)
        assertThat(categoryEntryProgress(animateIn = true, inInspectionMode = true)).isEqualTo(1f)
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
        val progress = categoryEntryProgress(animateIn = false, inInspectionMode = true)
        val segments = listOf(15f, 6f, 42f).map { amount ->
            categorySegmentHeight(
                amount = amount,
                maxVal = maxVal,
                drawableHeight = plotHeight,
                progress = progress,
            )
        }

        assertThat(segments).hasSize(3)
        // 63 of 100 over 400px, split across three categories, all of it above the floor.
        assertThat(segments.sum()).isWithin(0.001f).of(252f)
        assertThat(segments.all { it > 1f }).isTrue()
    }
}
