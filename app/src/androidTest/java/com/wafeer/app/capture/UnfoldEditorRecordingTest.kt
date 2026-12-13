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
        val metrics = context.resources.displayMetrics
        // Tapping by coordinate is what actually opens the column: an accessibility click on a
        // Compose icon button does nothing here. The node's own bounds are used when the tree
        // exposes it, and the anchor's fixed place in the toolbar otherwise.
        val tapX: Int
        val tapY: Int
        if (anchor != null) {
            val bounds = android.graphics.Rect()
            anchor.getBoundsInScreen(bounds)
            tapX = bounds.centerX()
            tapY = bounds.centerY()
        } else {
            tapX = (metrics.widthPixels * 0.285f).toInt()
            tapY = (metrics.heightPixels * 0.09f).toInt()
        }

        repeat(3) {
            automation.executeShellCommand("input tap $tapX $tapY").close()
            Thread.sleep(1_800)
            automation.executeShellCommand("input tap $tapX $tapY").close()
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
