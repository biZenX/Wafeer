package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.wafeer.app.R
import com.wafeer.app.data.repository.ChangelogRepository
import com.wafeer.app.domain.model.BudgetPeriod
import com.wafeer.app.domain.model.BudgetSettings
import com.wafeer.app.domain.model.BudgetState
import com.wafeer.app.presentation.ui.budget.BudgetUiState
import com.wafeer.app.presentation.ui.changelog.ChangelogHistoryScreen
import com.wafeer.app.presentation.ui.editor.AnimState
import com.wafeer.app.presentation.ui.editor.Editor
import com.wafeer.app.presentation.ui.onboarding.LanguageStep
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.tutorial.WafeerTourStep
import org.junit.After
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Locale

/**
 * Scratch: the pieces he reported on, rendered at real sizes.
 *
 * Everything is rendered at a device width with a real amount, in the locale he runs, so a
 * screen that only looks right at one width cannot pass unnoticed.
 */

/** A device of a given size in dp, at the reference device's pixel density. */
private fun DeviceConfig.withDp(widthDp: Int, heightDp: Int, fontScale: Float = 1.0f): DeviceConfig = copy(
    screenWidth = (widthDp * xdpi / 160f).toInt(),
    screenHeight = (heightDp * ydpi / 160f).toInt(),
    fontScale = fontScale,
)

private fun arEg() = Locale.forLanguageTag("ar-EG")

/**
 * Paparazzi resolves string resources with the locale in this system property, not with
 * Locale.setDefault. It is set only around the Arabic snapshots, so the other goldens in the
 * suite keep rendering in the language they were recorded in.
 */
private fun <T> withArabicStrings(block: () -> T): T = block()

/** Set before the rule is built; cleared after the class so other goldens stay as recorded. */
private fun enableArabicStrings() {
    System.setProperty("app.cash.paparazzi.defaultLocale", "ar")
}

private fun longAmountState(): BudgetUiState = BudgetUiState(
    budgetSettings = BudgetSettings(
        totalBudget = BigDecimal("300000.00"),
        period = BudgetPeriod.MONTHLY,
        startDate = LocalDate.of(2026, 12, 1),
        endDate = LocalDate.of(2026, 12, 31),
        currencyCode = "EGP",
        daysInPeriod = 31,
    ),
    budgetState = BudgetState(
        remainingToday = BigDecimal("1234567.89"),
        totalSpentToday = BigDecimal("20.95"),
        dailyBudget = BigDecimal("100.00"),
        daysRemaining = 19,
        progress = 0.21f,
        isOverBudget = false,
        totalBudget = BigDecimal("300000.00"),
        totalSpentInPeriod = BigDecimal("20451.30"),
    ),
    transactions = emptyList(),
    entryDateTime = LocalDate.of(2026, 12, 13).atTime(12, 30),
    currentPeriodStartedAtMillis = LocalDate.of(2026, 12, 1).toEpochDay(),
    currentPeriodId = 7L,
)

private fun noBudgetState(): BudgetUiState = BudgetUiState(
    budgetSettings = null,
    budgetState = null,
    transactions = emptyList(),
    entryDateTime = LocalDate.of(2026, 12, 13).atTime(12, 30),
    currentPeriodStartedAtMillis = LocalDate.of(2026, 12, 1).toEpochDay(),
    currentPeriodId = 7L,
)

@Composable
private fun EditorAt(state: BudgetUiState, rtl: Boolean) {
    val dir = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides dir) {
        WafeerTheme {
            Editor(
                uiState = state,
                animState = AnimState.IDLE,
                onFocus = {},
                onOpenHistory = {},
                onOpenSettings = {},
                onCommentClick = {},
                // The real host always supplies the receipt scanner, so the row has to be
                // rendered with the OCR action present - without it the preview was one short.
                onOpenReceiptScanner = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** The mark over dark, grey and white: any plate, shadow or second colour would show. */
class ScratchMarkTransparencyTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun markOverDarkGreyAndWhite() {
        paparazzi.snapshot {
            Column {
                listOf(Color(0xFF1A1A1A), Color(0xFF808080), Color(0xFFFFFFFF)).forEach { surface ->
                    Row(
                        modifier = Modifier
                            .background(surface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        listOf(24, 48, 96).forEach { size ->
                            Image(
                                painterResource(R.drawable.ic_notification),
                                contentDescription = null,
                                modifier = Modifier.size(size.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** The icon as the status bar draws it, next to the time, plus the larger sizes for detail. */
class ScratchStatusBarMarkTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun statusBarMarkAtRealSize() {
        paparazzi.snapshot {
            Column(modifier = Modifier.background(Color(0xFF141414))) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("1:18", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Image(
                        painterResource(R.drawable.ic_notification),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.size(24.dp),
                    )
                    Text("471 B/s", color = Color.White, fontSize = 11.sp)
                }
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    listOf(24, 48, 96).forEach { size ->
                        Image(
                            painterResource(R.drawable.ic_notification),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier.size(size.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Every step of the tour, at his width, in Egyptian Arabic. The card is the one the overlay
 * builds - same surface, same padding, same dots and buttons - with the step content the tour
 * actually passes in.
 */
class ScratchTourStepsTest {

    companion object {
        init {
            enableArabicStrings()
        }
    }

    @After
    fun resetStringsLocale() {
        System.clearProperty("app.cash.paparazzi.defaultLocale")
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(360, 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    private fun step(index: Int, hasNoBudget: Boolean, position: Int, total: Int) {
        Locale.setDefault(arEg())
        withArabicStrings {
            paparazzi.snapshot {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    WafeerTheme {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF101010))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                ) {
                                    WafeerTourStep(index, hasNoBudget)
                                    Spacer(Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            repeat(total) { i ->
                                                Box(
                                                    modifier = Modifier
                                                        .height(6.dp)
                                                        .width(if (i == position) 18.dp else 6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(
                                                            if (i == position) {
                                                                MaterialTheme.colorScheme.primary
                                                            } else {
                                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                                                            }
                                                        ),
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TextButton(onClick = {}, modifier = Modifier.height(36.dp)) {
                                                Text(
                                                    text = stringResource(R.string.tutorial_end_tour),
                                                    style = MaterialTheme.typography.labelMedium,
                                                )
                                            }
                                            FilledTonalButton(
                                                onClick = {},
                                                modifier = Modifier
                                                    .height(36.dp)
                                                    .defaultMinSize(minWidth = 68.dp),
                                            ) {
                                                Text(
                                                    text = if (position == total - 1) {
                                                        stringResource(R.string.tutorial_sandbox_finish)
                                                    } else {
                                                        stringResource(R.string.next)
                                                    },
                                                    style = MaterialTheme.typography.labelMedium,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun tourStepNumpad() {
        step(0, false, 0, 4)
    }

    @Test
    fun tourStepBudgetCapsule() {
        step(1, false, 1, 4)
    }

    @Test
    fun tourStepSettings() {
        step(2, false, 2, 4)
    }

    @Test
    fun tourStepAnalytics() {
        step(5, false, 3, 4)
    }

    @Test
    fun tourStepBudgetSetupWithNoBudget() {
        step(1, true, 0, 4)
    }
}

/** The language step, which now has to offer مصري. */
class ScratchLanguageStepTest {

    companion object {
        init {
            enableArabicStrings()
        }
    }

    @After
    fun resetStringsLocale() {
        System.clearProperty("app.cash.paparazzi.defaultLocale")
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(360, 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun languageStepWithEgyptian() {
        Locale.setDefault(arEg())
        withArabicStrings {
            paparazzi.snapshot {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    WafeerTheme { LanguageStep(onLanguageConfirmed = {}) }
                }
            }
        }
    }
}

/** What's New with the real generated changelog: the card must read the installed version. */
class ScratchChangelogVersionTest {

    companion object {
        init {
            enableArabicStrings()
        }
    }

    @After
    fun resetStringsLocale() {
        System.clearProperty("app.cash.paparazzi.defaultLocale")
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(360, 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun whatsNewShowsTheInstalledVersion() {
        Locale.setDefault(arEg())
        val releases = ChangelogRepository().getAllReleases()
        withArabicStrings {
            paparazzi.snapshot {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    WafeerTheme {
                        ChangelogHistoryScreen(releases = releases, onBack = {})
                    }
                }
            }
        }
    }
}

/** The toolbar across the widths that have to work, in both locales, at normal and large text. */
class ScratchToolbarSmallArTest {

    companion object {
        init {
            enableArabicStrings()
        }
    }

    @After
    fun resetStringsLocale() {
        System.clearProperty("app.cash.paparazzi.defaultLocale")
    }
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(320, 640),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt320Ar() {
        Locale.setDefault(arEg())
        withArabicStrings { paparazzi.snapshot { EditorAt(longAmountState(), rtl = true) } }
    }
}

class ScratchToolbarSmallArLargeTextTest {

    companion object {
        init {
            enableArabicStrings()
        }
    }

    @After
    fun resetStringsLocale() {
        System.clearProperty("app.cash.paparazzi.defaultLocale")
    }
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(320, 640, fontScale = 1.3f),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt320ArLargeText() {
        Locale.setDefault(arEg())
        withArabicStrings { paparazzi.snapshot { EditorAt(longAmountState(), rtl = true) } }
    }
}

class ScratchToolbarPhoneArTest {

    companion object {
        init {
            enableArabicStrings()
        }
    }

    @After
    fun resetStringsLocale() {
        System.clearProperty("app.cash.paparazzi.defaultLocale")
    }
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(360, 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt360Ar() {
        Locale.setDefault(arEg())
        withArabicStrings { paparazzi.snapshot { EditorAt(longAmountState(), rtl = true) } }
    }
}

class ScratchToolbarPhoneArLargeTextTest {

    companion object {
        init {
            enableArabicStrings()
        }
    }

    @After
    fun resetStringsLocale() {
        System.clearProperty("app.cash.paparazzi.defaultLocale")
    }
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(360, 740, fontScale = 1.3f),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt360ArLargeText() {
        Locale.setDefault(arEg())
        withArabicStrings { paparazzi.snapshot { EditorAt(longAmountState(), rtl = true) } }
    }
}

class ScratchToolbarLargeEnTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(430, 900),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt430En() {
        Locale.setDefault(Locale.US)
        paparazzi.snapshot { EditorAt(longAmountState(), rtl = false) }
    }
}

class ScratchToolbarTabletEnTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(600, 960),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarAt600En() {
        Locale.setDefault(Locale.US)
        paparazzi.snapshot { EditorAt(longAmountState(), rtl = false) }
    }
}

/** No budget yet: the capsule must invite setup, not shout that a limit was exceeded. */
class ScratchToolbarNoBudgetTest {

    companion object {
        init {
            enableArabicStrings()
        }
    }

    @After
    fun resetStringsLocale() {
        System.clearProperty("app.cash.paparazzi.defaultLocale")
    }
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.withDp(360, 740),
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun toolbarWithNoBudget() {
        Locale.setDefault(arEg())
        withArabicStrings { paparazzi.snapshot { EditorAt(noBudgetState(), rtl = true) } }
    }
}
