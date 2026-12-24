package com.wafeer.app.data.repository

import com.wafeer.app.domain.notification.NotificationRule
import kotlinx.coroutines.flow.Flow

interface NotificationRuleRepository {
    fun observeRules(): Flow<List<NotificationRule>>
    suspend fun getRules(): List<NotificationRule>
    suspend fun saveRules(rules: List<NotificationRule>)
}
