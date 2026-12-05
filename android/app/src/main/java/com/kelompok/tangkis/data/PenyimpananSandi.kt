package com.kelompok.tangkis.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// Kata sandi tidak pernah disimpan; yang disimpan hanya salt acak dan hash PBKDF2-nya
class PenyimpananSandi(context: Context) {

    private val prefs = context.getSharedPreferences("tangkis_sandi", Context.MODE_PRIVATE)

    fun sudahDibuat(): Boolean = prefs.contains(KUNCI_HASH)

    fun simpan(sandi: String) {
        val salt = ByteArray(PANJANG_SALT).also { SecureRandom().nextBytes(it) }
        prefs.edit()
            .putString(KUNCI_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KUNCI_HASH, Base64.encodeToString(hash(sandi, salt, ITERASI), Base64.NO_WRAP))
            // Jumlah iterasi ikut disimpan agar hash lama tetap bisa dicek bila nilainya diubah nanti
            .putInt(KUNCI_ITERASI, ITERASI)
            .apply()
    }

    fun cocok(sandi: String): Boolean {
        val salt = prefs.getString(KUNCI_SALT, null) ?: return false
        val tersimpan = prefs.getString(KUNCI_HASH, null) ?: return false
        val hasil = hash(sandi, Base64.decode(salt, Base64.NO_WRAP), prefs.getInt(KUNCI_ITERASI, ITERASI))
        // Perbandingan waktu-konstan agar lama proses tidak membocorkan seberapa mirip tebakannya
        return MessageDigest.isEqual(hasil, Base64.decode(tersimpan, Base64.NO_WRAP))
    }

    fun hapus() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val PANJANG_MINIMAL = 8
        const val ITERASI = 120_000
        private const val PANJANG_SALT = 16
        private const val PANJANG_HASH_BIT = 256
        private const val KUNCI_SALT = "salt"
        private const val KUNCI_HASH = "hash"
        private const val KUNCI_ITERASI = "iterasi"

        fun hash(sandi: String, salt: ByteArray, iterasi: Int): ByteArray {
            val spec = PBEKeySpec(sandi.toCharArray(), salt, iterasi, PANJANG_HASH_BIT)
            return try {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
        }
    }
}
