package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.wafeer.app.presentation.ui.settings.about.AboutBottomSheet
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Locale

/** Scratch: the About screen in Arabic, for a before/after comparison. Not a golden. */
class ScratchAboutArabicTest {

    companion object {
        init {
            System.setProperty("app.cash.paparazzi.defaultLocale", "ar")
        }
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.NORMAL,
        useDeviceResolution = true,
    )

    @Before
    fun arabic() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
    }

    @Test
    fun aboutArabic() {
        paparazzi.snapshot {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WafeerTheme {
                    AboutBottomSheet(onDismiss = {})
                }
            }
        }
    }
}
