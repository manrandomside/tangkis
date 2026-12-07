package com.kelompok.tangkis

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kelompok.tangkis.data.Praproses
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

// Sama dengan PraprosesTest, tetapi memakai mesin regex Android (ICU) yang berbeda dari Java di laptop
@RunWith(AndroidJUnit4::class)
class PraprosesAndroidTest {

    @Test
    fun samaDenganPython() {
        val instrumentasi = InstrumentationRegistry.getInstrumentation()
        val json = JSONObject(instrumentasi.targetContext.assets.open("kamus_normalisasi.json").bufferedReader().readText())
        val praproses = Praproses(json.keys().asSequence().associateWith { json.getString(it) })
        val baris = instrumentasi.context.assets.open("contoh_praproses.tsv").bufferedReader().readLines().filter { it.isNotEmpty() }
        assertTrue(baris.size > 1000)
        val beda = baris.mapNotNull { b ->
            val (teks, harapan) = b.split("\t")
            val hasil = praproses.token(teks).joinToString(" ")
            if (hasil == harapan) null else "$teks\n  python: $harapan\n  kotlin: $hasil"
        }
        assertEquals("Pesan dengan hasil berbeda:\n" + beda.take(5).joinToString("\n"), 0, beda.size)
    }
}
