package com.wafeer.app.data.di

import com.wafeer.app.data.repository.BudgetRepository
import com.wafeer.app.data.repository.BudgetRepositoryImpl
import com.wafeer.app.data.repository.NotificationRuleRepository
import com.wafeer.app.data.repository.NotificationRuleRepositoryImpl
import com.wafeer.app.data.repository.SettingsRepository
import com.wafeer.app.data.repository.SettingsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        impl: BudgetRepositoryImpl
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRuleRepository(
        impl: NotificationRuleRepositoryImpl
    ): NotificationRuleRepository
}