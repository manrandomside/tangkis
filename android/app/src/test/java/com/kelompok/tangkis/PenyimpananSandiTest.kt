package com.kelompok.tangkis

import com.kelompok.tangkis.data.PenyimpananSandi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PenyimpananSandiTest {

    private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }

    // Vektor uji resmi PBKDF2-HMAC-SHA256 dari RFC 7914 bagian 11 (32 byte pertama)
    @Test
    fun hashSesuaiVektorRfc() {
        val hasil = PenyimpananSandi.hash("passwd", "salt".toByteArray(), 1)
        assertEquals("55ac046e56e3089fec1691c22544b605f94185216dde0465e68b9d57c20dacbc", hex(hasil))
    }

    @Test
    fun saltBerbedaMenghasilkanHashBerbeda() {
        val a = PenyimpananSandi.hash("rahasia123", byteArrayOf(1, 2, 3), 1000)
        val b = PenyimpananSandi.hash("rahasia123", byteArrayOf(4, 5, 6), 1000)
        assertFalse(a.contentEquals(b))
    }
}
