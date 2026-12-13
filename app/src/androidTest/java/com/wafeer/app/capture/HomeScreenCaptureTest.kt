package com.wafeer.app.capture

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wafeer.app.BuildConfig
import com.wafeer.app.data.repository.SettingsRepository
import com.wafeer.app.domain.model.FirstLaunchTutorialStage
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@EntryPoint
@InstallIn(SingletonComponent::class)
interface CaptureEntryPoint {
    fun settings(): SettingsRepository
}

/**
 * Captures the real home screen of the installed build for the site.
 *
 * Run with -e lang=<tag> -e name=<file>: it puts the app in the state a settled user is in (onboarding
 * and both tours done, changelog already seen, chosen language), starts the launcher activity, and
 * screenshots the device screen. Nothing here draws a Compose preview; the pixels come from the app.
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenCaptureTest {
    @Test
    fun captureHomeScreen() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val arguments = InstrumentationRegistry.getArguments()
        val language = arguments.getString("lang") ?: "ar"
        val name = arguments.getString("name") ?: "home"

        val settings = EntryPointAccessors.fromApplication(context, CaptureEntryPoint::class.java).settings()
        runBlocking {
            settings.setOnboardingCompleted(true)
            settings.setSpotlightTourV2Completed(true)
            settings.setFirstLaunchTutorialStage(FirstLaunchTutorialStage.COMPLETED)
            settings.setAnalyticsTutorialCompleted(true)
            settings.setAnalyticsSpendsTutorialCompleted(true)
            settings.setLastSeenVersionCode(BuildConfig.VERSION_CODE.toLong())
            settings.setLanguage(language)
        }

        val launch = instrumentation.uiAutomation
            .executeShellCommand("am start -n ${context.packageName}/.presentation.MainActivity")
        val launched = java.io.FileInputStream(launch.fileDescriptor).use { it.readBytes().decodeToString() }
        launch.close()
        assertTrue("could not start the launcher activity: $launched", !launched.contains("Error"))

        val shot = waitForHomeScreen(instrumentation.uiAutomation)
        assertNotNull("the device screen was empty", shot)
        File(context.filesDir, "$name.png").outputStream().use {
            shot!!.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    /** Waits for something that is not a blank screen, so a slow first frame cannot be captured. */
    private fun waitForHomeScreen(uiAutomation: android.app.UiAutomation): Bitmap? {
        var last: Bitmap? = null
        repeat(20) {
            Thread.sleep(1000)
            val shot = uiAutomation.takeScreenshot() ?: return@repeat
            last = shot
            if (!isBlank(shot)) return shot
        }
        return last
    }

    private fun isBlank(bitmap: Bitmap): Boolean {
        val width = bitmap.width
        val height = bitmap.height
        val colours = mutableSetOf<Int>()
        var y = 0
        while (y < height) {
            var x = 0
            while (x < width) {
                colours += bitmap.getPixel(x, y)
                if (colours.size > 12) return false
                x += width / 24
            }
            y += height / 40
        }
        return true
    }
}
