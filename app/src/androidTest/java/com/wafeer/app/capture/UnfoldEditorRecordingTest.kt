package com.wafeer.app.capture

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wafeer.app.BuildConfig
import com.wafeer.app.domain.model.FirstLaunchTutorialStage
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Puts the app in the state a settled user is in and then gets out of the way. The recording
 * workflow starts the app itself, waits for it to own the screen, and taps the toolbar; doing it
 * from the host is the only way that has actually put a tap on the app rather than the launcher.
 */
@RunWith(AndroidJUnit4::class)
class UnfoldEditorRecordingTest {

    @Test
    fun seedSettledUser() {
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
    }
}
