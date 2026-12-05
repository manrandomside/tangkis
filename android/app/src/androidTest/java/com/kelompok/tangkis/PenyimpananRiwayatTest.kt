package com.kelompok.tangkis

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kelompok.tangkis.data.PendeteksiSementara
import com.kelompok.tangkis.data.PenyimpananRiwayat
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

// Dijalankan di HP/emulator karena butuh Android Keystore
@RunWith(AndroidJUnit4::class)
class PenyimpananRiwayatTest {

    private val konteks = InstrumentationRegistry.getInstrumentation().targetContext
    private val penyimpanan = PenyimpananRiwayat(konteks)
    private val pesan = "Selamat! Anda menang undian, kirim kode OTP ke 081234567890"

    @After
    fun bersihkan() = penyimpanan.hapus()

    @Test
    fun simpanLaluMuatHasilnyaSama() {
        val riwayat = listOf(PendeteksiSementara.deteksi(pesan, waktu = 1_000L))
        penyimpanan.simpan(riwayat)
        assertEquals(riwayat, penyimpanan.muat())
    }

    @Test
    fun isiFileTidakMemuatTeksAsli() {
        penyimpanan.simpan(listOf(PendeteksiSementara.deteksi(pesan, waktu = 1_000L)))
        val isi = String(File(konteks.filesDir, "riwayat.bin").readBytes(), Charsets.ISO_8859_1)
        assertFalse(isi.contains("undian"))
        assertFalse(isi.contains("081234567890"))
    }

    @Test
    fun hapusMengosongkanRiwayat() {
        penyimpanan.simpan(listOf(PendeteksiSementara.deteksi(pesan)))
        penyimpanan.hapus()
        assertTrue(penyimpanan.muat().isEmpty())
    }
}
