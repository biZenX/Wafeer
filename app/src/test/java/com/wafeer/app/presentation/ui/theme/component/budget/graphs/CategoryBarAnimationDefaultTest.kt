package com.wafeer.app.presentation.ui.theme.component.budget.graphs

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

/**
 * Guards the production side of the category bar animation.
 *
 * The charts draw settled bars when they are not asked to animate, which is what lets a single
 * frame render show a chart instead of an empty plot. The risk that comes with that is a future
 * refactor flipping the default or hard-coding false on the production path, which would leave
 * the app with charts that never animate in and nothing to notice it. A composable cannot be
 * called from a JVM test, so these checks read the declarations that carry the default.
 */
class CategoryBarAnimationDefaultTest {

    private val graphsPackage = "com/wafeer/app/presentation/ui/theme/component/budget/graphs"

    private fun source(name: String): String {
        val candidates = listOf(
            File("src/main/java/$graphsPackage/$name"),
            File("app/src/main/java/$graphsPackage/$name"),
        )
        val file = candidates.firstOrNull { it.exists() }
        assertThat(file).isNotNull()
        return file!!.readText()
    }

    @Test
    fun `the default keeps the entry animation on`() {
        assertThat(DEFAULT_ANIMATE_CATEGORY_BARS).isTrue()
    }

    @Test
    fun `both charts default to the animation on`() {
        for (name in listOf("MultiCategoryChart.kt", "MultiCategoryHourChart.kt")) {
            assertThat(source(name)).contains("animateBars: Boolean = DEFAULT_ANIMATE_CATEGORY_BARS,")
        }
    }

    @Test
    fun `the production graph forwards the flag instead of turning it off`() {
        val trending = source("TrendingGraph.kt")

        assertThat(trending).contains("animateBars: Boolean = DEFAULT_ANIMATE_CATEGORY_BARS,")
        assertThat(trending.split("animateBars = animateBars").size - 1).isEqualTo(2)
        assertThat(trending).doesNotContain("animateBars = false")
    }
}
