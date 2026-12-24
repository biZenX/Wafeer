@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.wafeer.app.presentation.ui.settings.features

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Help
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.YoutubeSearchedFor
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wafeer.app.R
import com.wafeer.app.presentation.ui.settings.SettingsUiState
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.theme.bodySmallCondensed
import com.wafeer.app.presentation.ui.theme.component.CustomPaddedListItem
import com.wafeer.app.presentation.ui.theme.component.PaddedListGroup
import com.wafeer.app.presentation.ui.theme.component.PaddedListItemPosition
import com.wafeer.app.presentation.ui.theme.component.SettingsLeadingIcon
import com.wafeer.app.presentation.ui.theme.component.SettingsToggleItem

@Composable
fun FeatureLabScreen(
    state: SettingsUiState,
    onShowPastTransactionsToggle: () -> Unit,
    onReserveUpcomingChargesToggle: () -> Unit,
    onNavigateToNotificationScan: () -> Unit = {},
    onBack: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState()
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { FeatureLabTopBar(onBack, scrollBehavior) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item { FeatureLabIntro() }

            item {
                PaddedListGroup(
                    title = stringResource(R.string.settings_feature_group_transactions)
                ) {
                    SettingsToggleItem(
                        icon = Icons.Rounded.YoutubeSearchedFor,
                        title = stringResource(R.string.settings_feature_show_past_transactions_title),
                        description = stringResource(R.string.settings_feature_show_past_transactions_subtitle),
                        checked = state.showPastTransactions,
                        onToggle = onShowPastTransactionsToggle,
                        position = PaddedListItemPosition.Single,
                        modifier = Modifier.testTag("FeatureLabShowPastTransactions"),
                    )
                }
            }

            item {
                PaddedListGroup(
                    title = stringResource(R.string.settings_feature_group_budget)
                ) {
                    SettingsToggleItem(
                        icon = Icons.Rounded.EventRepeat,
                        title = stringResource(R.string.settings_feature_reserve_upcoming_charges_title),
                        description = stringResource(R.string.settings_feature_reserve_upcoming_charges_description),
                        checked = state.isReserveUpcomingChargesEnabled,
                        onToggle = onReserveUpcomingChargesToggle,
                        position = PaddedListItemPosition.Single,
                        modifier = Modifier.testTag("FeatureLabReserveUpcomingCharges"),
                    )
                }
            }

            item {
                PaddedListGroup(
                    title = stringResource(R.string.settings_feature_group_notifications)
                ) {
                    CustomPaddedListItem(
                        onClick = onNavigateToNotificationScan,
                        position = PaddedListItemPosition.Single,
                        modifier = Modifier.testTag("FeatureLabNotificationScan"),
                    ) {
                        SettingsLeadingIcon(icon = Icons.Rounded.NotificationsActive)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_feature_notification_scan_title),
                                style = MaterialTheme.typography.bodyMediumEmphasized,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_feature_notification_scan_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun FeatureLabIntro() {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Help,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.settings_what_is_this_for),
                style = MaterialTheme.typography.bodySmallCondensed,
                color = MaterialTheme.colorScheme.outline
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.settings_feature_lab_header),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FeatureLabTopBar(
    onBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    LargeTopAppBar(
        title = {
            Text(
                text = stringResource(R.string.settings_feature_lab_title),
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@PreviewLightDark
@Composable
private fun FeatureLabScreenPreview() {
    WafeerTheme {
        FeatureLabScreen(
            state = SettingsUiState(
                isCreditQuickToggleEnabled = true,
                showPastTransactions = true,
                isCategoryPickerDirectPopupEnabled = false,
                isCategoryGridModeEnabled = false,
                isExtraNoteEnabled = true,
            ),
            onShowPastTransactionsToggle = {},
            onReserveUpcomingChargesToggle = {},
            onBack = {},
        )
    }
}
