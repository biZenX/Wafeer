package com.wafeer.app.capture

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wafeer.app.BuildConfig
import com.wafeer.app.R
import com.wafeer.app.domain.model.FirstLaunchTutorialStage
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Puts the app in the state a settled user is in, opens the real editor, and opens and closes the
 * unfold column a few times so the motion can be recorded from the device screen by the workflow
 * around this test. Nothing here draws a preview; the pixels are the app's own.
 */
@RunWith(AndroidJUnit4::class)
class UnfoldEditorRecordingTest {

    @Test
    fun recordUnfoldInEditor() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext

        val settings = EntryPointAccessors
            .fromApplication(context, CaptureSettingsEntryPoint::class.java)
            .settings()
        runBlocking {
            settings.setOnboardingCompleted(true)
            settings.setSpotlightTourV2Completed(true)
            settings.setFirstLaunchTutorialStage(FirstLaunchTutorialStage.COMPLETED)
            settings.setAnalyticsTutorialCompleted(true)
            settings.setAnalyticsSpendsTutorialCompleted(true)
            settings.setLastSeenVersionCode(BuildConfig.VERSION_CODE.toLong())
            settings.setLanguage("ar")
        }

        val launch = instrumentation.uiAutomation
            .executeShellCommand("am start -n ${context.packageName}/.presentation.MainActivity")
        val launched = java.io.FileInputStream(launch.fileDescriptor).use { it.readBytes().decodeToString() }
        launch.close()
        assertTrue("could not start the launcher activity: $launched", !launched.contains("Error"))

        val automation = instrumentation.uiAutomation
        // The anchor's place in the toolbar. A tap on the node's own bounds has not been reliable
        // here: the accessibility node is the glyph, not the button, so the coordinate that a
        // person's thumb would use is the honest one.
        // The app takes a while to reach its first frame; tapping before that lands on the
        // launcher, which is exactly what happened when this was first tried.
        waitForAppWindow(automation, context.packageName, 45_000)

        val metrics = context.resources.displayMetrics
        val tapX = (metrics.widthPixels * 0.285f).toInt()
        val tapY = (metrics.heightPixels * 0.09f).toInt()

        repeat(3) {
            automation.executeShellCommand("input tap $tapX $tapY").close()
            Thread.sleep(2_000)
            automation.executeShellCommand("input tap $tapX $tapY").close()
            Thread.sleep(1_800)
        }
    }

    /**
     * Waits until the app itself owns the active window. A window dump is not enough: it can name
     * the app while the launcher still has focus, and a tap then lands on the launcher.
     */
    private fun waitForAppWindow(
        automation: android.app.UiAutomation,
        packageName: String,
        timeoutMs: Long,
    ) {
        val deadline = System.currentTimeMillis() + timeoutMs
        var relaunched = false
        while (System.currentTimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
            if (root != null && root.packageName == packageName) {
                // One more beat so the first frame is drawn and the toolbar is laid out.
                Thread.sleep(2_500)
                return
            }
            if (!relaunched && System.currentTimeMillis() > deadline - timeoutMs + 12_000) {
                automation.executeShellCommand("am start -n $packageName/.presentation.MainActivity").close()
                relaunched = true
            }
            Thread.sleep(1_000)
        }
    }
}
