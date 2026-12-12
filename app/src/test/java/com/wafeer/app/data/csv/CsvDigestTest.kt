package com.wafeer.app.data.csv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.security.MessageDigest

class CsvDigestTest {
    private fun hash(text: String): String = MessageDigest.getInstance("SHA-256").apply {
        update(text.toByteArray(Charsets.UTF_8))
    }.hexDigest()

    @Test
    fun `digest is deterministic and detects modified input`() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", hash("abc"))
        assertNotEquals(hash("abc"), hash("abcd"))
    }
}
