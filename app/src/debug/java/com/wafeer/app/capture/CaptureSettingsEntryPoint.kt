package com.wafeer.app.capture

import com.wafeer.app.data.repository.SettingsRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Debug builds only: reaches the settings repository from instrumentation so the recording
 * harness can put the app in the state a settled user is in. Hilt generates this entry point
 * because it is part of the app's own compilation, not the test's.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface CaptureSettingsEntryPoint {
    fun settings(): SettingsRepository
}
