package com.wafeer.app.capture

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.wafeer.app.BuildConfig
import com.wafeer.app.R
import com.wafeer.app.data.repository.SettingsRepository
import com.wafeer.app.domain.model.FirstLaunchTutorialStage
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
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

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface SettingsEntryPoint {
        fun settings(): SettingsRepository
    }

    @Test
    fun recordUnfoldInEditor() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext

        val settings = EntryPointAccessors
            .fromApplication(context, SettingsEntryPoint::class.java)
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

        val device = UiDevice.getInstance(instrumentation)
        device.waitForIdle()

        val anchorDescription = context.getString(R.string.receipt_scan_button)
        val anchor = device.wait(Until.findObject(By.desc(anchorDescription)), 20_000)
        assertTrue("the unfold anchor was not on screen", anchor != null)

        // Three opens and closes at real speed. The recorder runs for longer than this, so there is
        // dead air at both ends to trim.
        repeat(3) {
            anchor.click()
            Thread.sleep(1_800)
            anchor.click()
            Thread.sleep(1_600)
        }
    }
}
