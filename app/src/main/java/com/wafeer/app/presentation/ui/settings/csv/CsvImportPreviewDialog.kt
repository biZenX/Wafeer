package com.wafeer.app.presentation.ui.settings.csv

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wafeer.app.R
import com.wafeer.app.presentation.ui.settings.CsvPreviewDialog

@Composable
fun CsvImportPreviewDialog(
    dialog: CsvPreviewDialog?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (dialog == null) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.csv_preview_title)) },
        text = {
            when (dialog) {
                CsvPreviewDialog.Loading -> Text(stringResource(R.string.csv_preview_loading))
                CsvPreviewDialog.Unreadable -> Text(stringResource(R.string.csv_preview_unreadable))
                is CsvPreviewDialog.Ready -> {
                    val summary = dialog.summary
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(stringResource(R.string.csv_preview_transactions, summary.transactions))
                        Text(stringResource(R.string.csv_preview_recurring, summary.recurringPayments))
                        Text(stringResource(R.string.csv_preview_archived, summary.archivedPeriods))
                        Text(stringResource(R.string.csv_preview_occurrences, summary.paidOccurrences))
                        Text(
                            stringResource(if (summary.replacesAllData) R.string.csv_preview_replace else R.string.csv_preview_merge),
                            modifier = Modifier.padding(top = 12.dp),
                            color = MaterialTheme.colorScheme.error,
                        )
                        if (summary.errors.isNotEmpty()) {
                            Text(stringResource(R.string.csv_preview_errors, summary.errors.size), modifier = Modifier.padding(top = 12.dp))
                            summary.errors.take(5).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                        } else if (!summary.canImport) {
                            Text(stringResource(R.string.csv_preview_empty), modifier = Modifier.padding(top = 12.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (dialog is CsvPreviewDialog.Ready) {
                Button(onClick = onConfirm, enabled = dialog.summary.canImport) {
                    Text(stringResource(R.string.csv_preview_confirm))
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.csv_preview_cancel)) } },
    )
}
