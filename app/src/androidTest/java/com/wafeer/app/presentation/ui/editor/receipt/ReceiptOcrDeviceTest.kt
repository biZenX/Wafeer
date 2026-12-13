package com.wafeer.app.presentation.ui.editor.receipt

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.math.BigDecimal

/**
 * Runs the real scanner on a device: the shipped tessdata is installed, Tesseract reads a printed
 * receipt, and the parser turns that text into items and a total. Nothing here is mocked, which is
 * the point - the unit tests cover the parser and the language table, not the engine.
 */
@RunWith(AndroidJUnit4::class)
class ReceiptOcrDeviceTest {
    @Test
    fun readsAPrintedReceiptWithTheShippedTessdata() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val receipt = File(context.cacheDir, "receipt-ocr-device-test.png")
        receipt.outputStream().use { out -> printedReceipt().compress(Bitmap.CompressFormat.PNG, 100, out) }

        val scan = runBlocking { ReceiptOcr.read(context, Uri.fromFile(receipt)) }

        assertNotNull("the scanner returned nothing for a clean printed receipt", scan)
        assertTrue("no line items were read from the receipt", scan!!.items.isNotEmpty())
        assertEquals(
            "the total on the receipt was not read correctly",
            0,
            BigDecimal("20.50").compareTo(scan.total),
        )
    }

    @Test
    fun installsTheLanguagesItIsAskedFor() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = ReceiptOcr.installTessdata(context, listOf("eng", "ara"))
        assertTrue(File(root, "tessdata/eng.traineddata").exists())
        assertTrue(File(root, "tessdata/ara.traineddata").exists())
    }

    private fun printedReceipt(): Bitmap {
        val bitmap = Bitmap.createBitmap(1000, 700, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 58f
            isFakeBoldText = true
        }
        canvas.drawText("CARREFOUR MARKET", 40f, 120f, paint)
        canvas.drawText("MILK 2L        12.00", 40f, 240f, paint)
        canvas.drawText("BREAD           8.50", 40f, 330f, paint)
        canvas.drawText("TOTAL          20.50", 40f, 460f, paint)
        return bitmap
    }
}
