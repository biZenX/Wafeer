package com.wafeer.app.capture

import com.wafeer.app.data.repository.SettingsRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Only used by the screenshot capture job: it reaches the app's own settings so the home screen can
 * be photographed in a settled state. It adds nothing to the running app and draws nothing.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface CaptureEntryPoint {
    fun settings(): SettingsRepository
}
