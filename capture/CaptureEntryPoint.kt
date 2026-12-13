package com.wafeer.app.capture

import com.wafeer.app.data.local.dao.BudgetSettingsDao
import com.wafeer.app.data.local.dao.CategoryDao
import com.wafeer.app.data.local.dao.TransactionDao
import com.wafeer.app.data.repository.SettingsRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Only used by the screenshot capture job: it reaches the app's own settings and data so the home
 * screen can be photographed with a realistic month in it. It adds nothing to the running app and
 * draws nothing.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface CaptureEntryPoint {
    fun settings(): SettingsRepository
    fun transactions(): TransactionDao
    fun categories(): CategoryDao
    fun budgetSettings(): BudgetSettingsDao
}
