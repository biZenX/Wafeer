package com.wafeer.app.data.csv

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CsvImportPreviewTest {
    private fun payload(errors: List<String> = emptyList()) = CsvImportPayload(
        rows = emptyList(), metadata = null, archivedBudgets = emptyList(), errors = errors,
    )

    @Test
    fun `empty files cannot be imported`() {
        assertThat(payload().toPreview().canImport).isFalse()
    }

    @Test
    fun `invalid records block import`() {
        val preview = payload(listOf("Line 2 discarded")).toPreview()
        assertThat(preview.canImport).isFalse()
        assertThat(preview.errors).containsExactly("Line 2 discarded")
    }

    @Test
    fun `valid rows can be imported`() {
        val csv = "date,amount,category\n2026-03-10 09:30,10.50,Coffee\n"
        val preview = WafeerCsvParser().parse(csv.byteInputStream()).toPreview()
        assertThat(preview.canImport).isTrue()
        assertThat(preview.transactions).isEqualTo(1)
        assertThat(preview.replacesAllData).isFalse()
    }
}
