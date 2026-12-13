package com.wafeer.app.capture

import android.view.accessibility.AccessibilityNodeInfo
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
        val anchorDescription = context.getString(R.string.receipt_scan_button)
        val anchor = waitForNode(automation, anchorDescription, 20_000)
        if (anchor == null) {
            // The accessibility tree does not always expose a Compose icon button's description on
            // a headless emulator. The anchor sits at a fixed place in the toolbar, so tapping that
            // place is the same action the user takes.
            val metrics = context.resources.displayMetrics
            val x = (metrics.widthPixels * 0.285f).toInt()
            val y = (metrics.heightPixels * 0.09f).toInt()
            repeat(3) {
                automation.executeShellCommand("input tap $x $y").close()
                Thread.sleep(1_800)
                automation.executeShellCommand("input tap $x $y").close()
                Thread.sleep(1_600)
            }
            return
        }

        // Three opens and closes at real speed. The recorder runs longer than this, so there is
        // dead air at both ends to trim.
        repeat(3) {
            anchor!!.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            Thread.sleep(1_800)
            anchor.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            Thread.sleep(1_600)
        }
    }

    private fun waitForNode(
        automation: android.app.UiAutomation,
        description: String,
        timeoutMs: Long,
    ): AccessibilityNodeInfo? {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val found = findByDescription(automation.rootInActiveWindow, description)
            if (found != null) return found
            Thread.sleep(500)
        }
        return null
    }

    private fun findByDescription(
        node: AccessibilityNodeInfo?,
        description: String,
    ): AccessibilityNodeInfo? {
        if (node == null) return null
        val nodeDescription = node.contentDescription?.toString()
        if (nodeDescription != null && nodeDescription.contains(description)) return node
        val nodeText = node.text?.toString()
        if (nodeText != null && nodeText.contains(description)) return node
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            findByDescription(child, description)?.let { return it }
        }
        return null
    }
}
