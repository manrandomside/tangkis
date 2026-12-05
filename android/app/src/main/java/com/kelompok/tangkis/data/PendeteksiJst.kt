package com.kelompok.tangkis.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

// Inferensi Multilayer Perceptron hasil pelatihan (model.tflite) langsung di HP dengan LiteRT
class PendeteksiJst(context: Context) {

    private val praproses: Praproses
    private val indeksKata: Map<String, Int>
    private val model: Interpreter

    init {
        val kamus = JSONObject(context.assets.open("kamus_normalisasi.json").bufferedReader().readText())
        praproses = Praproses(kamus.keys().asSequence().associateWith { kamus.getString(it) })
        val kosakata = JSONArray(context.assets.open("kosakata.json").bufferedReader().readText())
        // Posisi kata di kosakata = nomor neuron input
        indeksKata = (0 until kosakata.length()).associateBy { kosakata.getString(it) }

        val isiModel = context.assets.open("model.tflite").readBytes()
        model = Interpreter(ByteBuffer.allocateDirect(isiModel.size).order(ByteOrder.nativeOrder()).put(isiModel).apply { rewind() })
    }

    // Satu model dipakai bersama, jadi pemanggilan dibuat bergiliran
    @Synchronized
    fun deteksi(pesan: String, waktu: Long = System.currentTimeMillis()): HasilDeteksi {
        // Bag-of-words biner: 1 jika kata ada di pesan, 0 jika tidak
        val vektor = FloatArray(indeksKata.size)
        praproses.token(pesan).forEach { kata -> indeksKata[kata]?.let { vektor[it] = 1f } }

        val keluaran = arrayOf(FloatArray(Kategori.entries.size))
        model.run(arrayOf(vektor), keluaran)
        val peluang = keluaran[0]

        // Urutan keluaran softmax = urutan label di notebook = urutan enum Kategori
        val probabilitas = Kategori.entries.associateWith { peluang[it.ordinal] }
        return HasilDeteksi(pesan, probabilitas, TandaBahaya.periksa(pesan), waktu)
    }
}
