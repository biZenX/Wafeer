package com.wafeer.app.data.csv

/** A read-only summary. Any malformed record blocks confirmation to avoid silent data loss. */
data class CsvImportPreview(
    val transactions: Int,
    val recurringPayments: Int,
    val archivedPeriods: Int,
    val paidOccurrences: Int,
    val replacesAllData: Boolean,
    val errors: List<String>,
) {
    val canImport: Boolean
        get() = errors.isEmpty() && (replacesAllData || transactions > 0 || archivedPeriods > 0 || paidOccurrences > 0)
}

fun CsvImportPayload.toPreview() = CsvImportPreview(
    transactions = rows.size,
    recurringPayments = rows.count { it.isRecurrent },
    archivedPeriods = archivedBudgets.size,
    paidOccurrences = paidOccurrences.size,
    replacesAllData = metadata != null,
    errors = errors,
)
