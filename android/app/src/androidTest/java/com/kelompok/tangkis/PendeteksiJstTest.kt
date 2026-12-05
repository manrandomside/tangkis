package com.kelompok.tangkis

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kelompok.tangkis.data.Kategori
import com.kelompok.tangkis.data.PendeteksiJst
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

// Peluang dari model di HP harus sama dengan model Keras di notebook (contoh_model.tsv dibuat notebook 02)
@RunWith(AndroidJUnit4::class)
class PendeteksiJstTest {

    @Test
    fun samaDenganPython() {
        val instrumentasi = InstrumentationRegistry.getInstrumentation()
        val pendeteksi = PendeteksiJst(instrumentasi.targetContext)
        val baris = instrumentasi.context.assets.open("contoh_model.tsv").bufferedReader().readLines().filter { it.isNotEmpty() }
        baris.forEach { b ->
            val (teks, peluang) = b.split("\t")
            val harapan = peluang.split(" ").map { it.toFloat() }
            val hasil = pendeteksi.deteksi(teks).probabilitas
            Kategori.entries.forEach { k ->
                assertEquals("$k untuk: $teks", harapan[k.ordinal], hasil.getValue(k), 1e-4f)
            }
        }
    }
}
