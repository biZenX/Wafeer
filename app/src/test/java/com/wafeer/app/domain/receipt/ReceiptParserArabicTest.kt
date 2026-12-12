package com.wafeer.app.domain.receipt

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.math.BigDecimal

class ReceiptParserArabicTest {

    @Test
    fun arabic_indic_digits_parse_as_amounts() {
        val receiptText = """
            سوبرماركت البركة
            التاريخ ٢٠٢٦/١٢/١٢
            جبنة دومتي فيتا ٥٠٠جم   ٤٥٫٠٠
            أرز مصري ١كجم           ٣٥٫٠٠
            المجموع                ٨٠٫٠٠
        """.trimIndent()

        val scan = ReceiptParser.parse(receiptText)

        assertThat(scan).isNotNull()
        assertThat(scan?.total).isEqualTo(BigDecimal("80.00"))
        assertThat(scan?.items).hasSize(2)
        assertThat(scan?.items?.get(0)?.price).isEqualTo(BigDecimal("45.00"))
        assertThat(scan?.items?.get(1)?.price).isEqualTo(BigDecimal("35.00"))
    }

    @Test
    fun arabic_merchant_name_is_kept() {
        val receiptText = """
            مطعم أبو طارق
            كشري كبير              ٦٠٫٠٠
            الإجمالي               ٦٠٫٠٠
        """.trimIndent()

        val scan = ReceiptParser.parse(receiptText)

        assertThat(scan?.merchant).isEqualTo("مطعم أبو طارق")
        assertThat(scan?.total).isEqualTo(BigDecimal("60.00"))
    }
}
