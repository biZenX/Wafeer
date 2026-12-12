package com.wafeer.app.data.csv

import com.google.common.truth.Truth.assertThat
import com.wafeer.app.domain.model.ArchivedBudget
import com.wafeer.app.domain.model.BudgetPeriod
import com.wafeer.app.domain.model.BudgetSettings
import com.wafeer.app.domain.model.PaidRecurrentOccurrence
import com.wafeer.app.domain.model.Transaction
import org.apache.commons.csv.CSVFormat
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.StringReader
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Regression test for the CSV column misalignment.
 *
 * Transaction rows used to be written with fewer values than the header declares, so the
 * trailing columns shifted and the last ones were never emitted at all. Every record the
 * exporter writes, whatever its kind, must carry exactly one value per header column.
 */
class WafeerCsvColumnAlignmentTest {

    private val exporter = WafeerCsvExporter()

    @Test
    fun `every exported record carries exactly one value per header column`() {
        val out = ByteArrayOutputStream()

        exporter.export(
            transactions = listOf(
                Transaction(
                    id = 1L,
                    amount = BigDecimal("12.50"),
                    comment = "Lunch",
                    note = "",
                    date = LocalDateTime.of(2026, 3, 10, 9, 30),
                    periodId = 7L,
                )
            ),
            archivedBudgets = listOf(
                ArchivedBudget(
                    periodId = 101L,
                    totalBudget = BigDecimal("1500.00"),
                    spentAmount = BigDecimal("1234.56"),
                    startDate = LocalDate.of(2026, 1, 1),
                    endDate = LocalDate.of(2026, 1, 31),
                    currencyCode = "EUR",
                    periodType = BudgetPeriod.MONTHLY,
                    createdAt = 1_710_000_000_000L,
                )
            ),
            metadata = CsvBackupMetadata(
                budgetSettings = BudgetSettings(
                    totalBudget = BigDecimal("1000.00"),
                    period = BudgetPeriod.MONTHLY,
                    startDate = LocalDate.of(2026, 1, 1),
                    endDate = LocalDate.of(2026, 1, 31),
                ),
                currentPeriodStartedAtMillis = 1_709_000_000_000L,
                currentPeriodId = 202L,
            ),
            paidOccurrences = setOf(
                PaidRecurrentOccurrence(
                    transactionId = 1L,
                    occurrenceDate = LocalDate.of(2026, 3, 1),
                )
            ),
            outputStream = out,
        )

        val records = CSVFormat.DEFAULT.parse(StringReader(out.toString(Charsets.UTF_8.name()))).records
        val headerSize = WafeerCsvContract.HEADERS.size

        // header, metadata, archived period, paid occurrence, transaction
        assertThat(records).hasSize(5)
        records.forEachIndexed { index, record ->
            assertThat(record.size()).isEqualTo(headerSize)
        }
        assertThat(records[0].toList()).isEqualTo(WafeerCsvContract.HEADERS.toList())
    }

    @Test
    fun `the adjustment flag keeps its own column instead of shifting the row`() {
        val out = ByteArrayOutputStream()

        exporter.export(
            transactions = listOf(
                Transaction(
                    id = 1L,
                    amount = BigDecimal("-40.00"),
                    comment = "Correction",
                    note = "",
                    date = LocalDateTime.of(2026, 3, 10, 9, 30),
                    periodId = 7L,
                    isAdjustment = true,
                )
            ),
            archivedBudgets = emptyList(),
            metadata = null,
            outputStream = out,
        )

        val record = CSVFormat.DEFAULT
            .builder()
            .setHeader(*WafeerCsvContract.HEADERS)
            .setSkipHeaderRecord(true)
            .get()
            .parse(StringReader(out.toString(Charsets.UTF_8.name())))
            .single()

        assertThat(record.get(WafeerCsvContract.COL_IS_ADJUSTMENT)).isEqualTo("1")
        assertThat(record.size()).isEqualTo(WafeerCsvContract.HEADERS.size)
    }
}
