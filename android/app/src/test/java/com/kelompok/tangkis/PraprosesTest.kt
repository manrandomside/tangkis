package com.kelompok.tangkis

import com.kelompok.tangkis.data.Praproses
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// Membandingkan preprocessing Kotlin dengan hasil Python untuk seluruh pesan di dataset.
// contoh_praproses.tsv dibuat oleh notebook 02_pelatihan_model.ipynb.
class PraprosesTest {

    private val kamus = Regex(""""(\w+)":\s*"(\w+)"""")
        .findAll(File("src/main/assets/kamus_normalisasi.json").readText())
        .associate { it.groupValues[1] to it.groupValues[2] }

    @Test
    fun samaDenganPython() {
        val praproses = Praproses(kamus)
        val baris = javaClass.getResource("/contoh_praproses.tsv")!!.readText(Charsets.UTF_8).lines().filter { it.isNotEmpty() }
        assertTrue(baris.size > 1000)
        val beda = baris.mapNotNull { b ->
            val (teks, harapan) = b.split("\t")
            val hasil = praproses.token(teks).joinToString(" ")
            if (hasil == harapan) null else "$teks\n  python: $harapan\n  kotlin: $hasil"
        }
        assertEquals("Pesan dengan hasil berbeda:\n" + beda.take(5).joinToString("\n"), 0, beda.size)
    }
}
