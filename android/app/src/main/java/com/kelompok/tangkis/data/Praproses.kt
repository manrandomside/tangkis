package com.kelompok.tangkis.data

// Preprocessing yang sama persis dengan fungsi preprocessing() di notebook Python.
// Regex Android (ICU) sudah membaca \s, \d, dan \b secara Unicode seperti Python 3 (flag (?U) tidak didukung ICU).
class Praproses(private val kamus: Map<String, String>) {

    fun token(teks: String): List<String> {
        var t = teks.lowercase()
        t = POLA_TAUTAN.replace(t, " tokentautan ")
        t = POLA_KODE_LAYANAN.replace(t, " tokenkode ")
        t = POLA_NOMOR_HP.replace(t, " tokennomor ")
        t = POLA_UANG.replace(t, " tokenuang ")
        t = POLA_ANGKA.replace(t, " tokenangka ")
        t = POLA_SIMBOL.replace(t, " ")
        return t.split(POLA_SPASI)
            .filter { it.isNotEmpty() }
            .map { kamus[it] ?: it }
            .filter { it.length > 1 }
    }

    private companion object {
        val POLA_TAUTAN = Regex(
            """https?://\S+|www\.\S+|\b[a-z0-9-]+(?:\.[a-z0-9-]+)*\.""" +
                """(?:com|id|net|org|info|xyz|me|ly|co|biz|site|online|top|link|io)\b(?:/\S*)?""",
        )
        val POLA_NOMOR_HP = Regex("""(?:\+?62|\b0)8\d{7,12}\b""")
        val POLA_UANG = Regex(
            """\brp\.?\s*\d[\d.,]*(?:\s*(?:rb|ribu|jt|juta|miliar))?\b|\b\d[\d.,]*\s*(?:rb|ribu|jt|juta|miliar)\b""",
        )
        val POLA_KODE_LAYANAN = Regex("""\*\d+(?:\*\d+)*#""")
        val POLA_ANGKA = Regex("""\d+""")
        val POLA_SIMBOL = Regex("""[^a-z\s]""")
        val POLA_SPASI = Regex("""\s+""")
    }
}
