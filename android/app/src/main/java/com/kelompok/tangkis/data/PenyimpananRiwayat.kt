package com.kelompok.tangkis.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Riwayat disimpan sebagai satu file terenkripsi AES-256-GCM; kuncinya dibuat dan dijaga Android Keystore
class PenyimpananRiwayat(context: Context) {

    private val file = File(context.filesDir, "riwayat.bin")

    fun muat(): List<HasilDeteksi> {
        if (!file.exists()) return emptyList()
        // shortcut: file yang gagal didekripsi (rusak atau diubah orang lain) dianggap kosong, belum ada pesan galat ke pengguna
        return runCatching {
            val isi = file.readBytes()
            val cipher = Cipher.getInstance(TRANSFORMASI)
            cipher.init(Cipher.DECRYPT_MODE, kunci(), GCMParameterSpec(PANJANG_TAG_BIT, isi, 0, PANJANG_IV))
            dariJson(String(cipher.doFinal(isi, PANJANG_IV, isi.size - PANJANG_IV)))
        }.getOrDefault(emptyList())
    }

    fun simpan(riwayat: List<HasilDeteksi>) {
        val cipher = Cipher.getInstance(TRANSFORMASI)
        // IV acak dibuat sendiri oleh Keystore setiap enkripsi, lalu ditaruh di depan data terenkripsi
        cipher.init(Cipher.ENCRYPT_MODE, kunci())
        val data = cipher.iv + cipher.doFinal(keJson(riwayat).toByteArray())
        // Ditulis ke file sementara dulu agar riwayat lama tidak rusak bila aplikasi mati di tengah penulisan
        val sementara = File(file.path + ".tmp")
        sementara.writeBytes(data)
        sementara.renameTo(file)
    }

    fun hapus() {
        file.delete()
        KeyStore.getInstance(KEYSTORE).apply { load(null) }.deleteEntry(ALIAS)
    }

    private fun kunci(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    private fun keJson(riwayat: List<HasilDeteksi>) = JSONArray().apply {
        riwayat.forEach { hasil ->
            put(
                JSONObject()
                    .put("pesan", hasil.pesan)
                    .put("waktu", hasil.waktu)
                    .put("probabilitas", JSONObject().apply { hasil.probabilitas.forEach { (k, v) -> put(k.name, v.toDouble()) } })
                    .put("tandaBahaya", JSONArray(hasil.tandaBahaya.map { it.name })),
            )
        }
    }.toString()

    private fun dariJson(teks: String): List<HasilDeteksi> {
        val array = JSONArray(teks)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            val prob = o.getJSONObject("probabilitas")
            val tanda = o.getJSONArray("tandaBahaya")
            HasilDeteksi(
                pesan = o.getString("pesan"),
                probabilitas = Kategori.entries.associateWith { prob.optDouble(it.name, 0.0).toFloat() },
                tandaBahaya = List(tanda.length()) { TandaBahaya.valueOf(tanda.getString(it)) },
                waktu = o.getLong("waktu"),
            )
        }
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "tangkis_riwayat"
        const val TRANSFORMASI = "AES/GCM/NoPadding"
        const val PANJANG_IV = 12
        const val PANJANG_TAG_BIT = 128
    }
}
