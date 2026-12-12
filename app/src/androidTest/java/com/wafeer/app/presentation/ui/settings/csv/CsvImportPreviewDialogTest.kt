package com.wafeer.app.presentation.ui.settings.csv

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import com.wafeer.app.R
import com.wafeer.app.data.csv.CsvImportPreview
import com.wafeer.app.presentation.ui.settings.CsvPreviewDialog
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import org.junit.Rule
import org.junit.Test

class CsvImportPreviewDialogTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun label(id: Int) = compose.activity.getString(id)
    private fun summary(errors: List<String> = emptyList()) = CsvImportPreview(
        transactions = 2, recurringPayments = 1, archivedPeriods = 0, paidOccurrences = 0,
        replacesAllData = true, errors = errors,
    )

    @Test
    fun validBackupWarnsAndRequiresConfirmation() {
        var confirmed = false
        compose.setContent {
            WafeerTheme {
                CsvImportPreviewDialog(CsvPreviewDialog.Ready("uri", summary(), "hash"), { confirmed = true }, {})
            }
        }
        compose.onNodeWithText(label(R.string.csv_preview_replace)).assertIsDisplayed()
        assertThat(confirmed).isFalse()
        compose.onNodeWithText(label(R.string.csv_preview_confirm)).performClick()
        assertThat(confirmed).isTrue()
    }

    @Test
    fun errorsPreventConfirmationAndCancelRemainsAvailable() {
        var dismissed = false
        compose.setContent {
            WafeerTheme {
                CsvImportPreviewDialog(CsvPreviewDialog.Ready("uri", summary(listOf("Line 2 discarded")), "hash"), {}, { dismissed = true })
            }
        }
        compose.onNodeWithText(label(R.string.csv_preview_confirm)).assertIsNotEnabled()
        compose.onNodeWithText(label(R.string.csv_preview_cancel)).performClick()
        assertThat(dismissed).isTrue()
    }
}
