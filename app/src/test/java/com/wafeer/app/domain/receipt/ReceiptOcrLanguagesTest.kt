package com.wafeer.app.domain.receipt

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import java.util.Locale

class ReceiptOcrLanguagesTest {

    @Test
    fun arabic_device_locale_loads_the_arabic_model() {
        assertThat(receiptOcrLanguages(listOf(Locale("ar", "EG")))).containsExactly("ara", "eng")
    }

    @Test
    fun persian_keeps_its_own_model() {
        assertThat(receiptOcrLanguages(listOf(Locale("fa", "IR")))).containsExactly("fas", "eng")
    }

    @Test
    fun every_mapped_model_is_bundled_in_the_assets() {
        val assets = File("src/main/assets/tessdata")
        assertThat(assets.isDirectory).isTrue()
        val bundled = assets.list().orEmpty().filter { it.endsWith(".traineddata") }
            .map { it.removeSuffix(".traineddata") }
            .toSet()
        assertThat(bundled).containsAtLeastElementsIn(BUNDLED_OCR_MODELS)
    }
}
