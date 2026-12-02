package com.example.ayucake.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ayucake.model.Faq
import com.example.ayucake.model.Kategori
import com.example.ayucake.model.Produk
import java.util.UUID

class ViewModelKatalog(sesi: ViewModelSesi) : ViewModelModul(sesi) {
    private val referensiPesanan = mutableMapOf<Pair<Int, Int>, String>()

    var produk by mutableStateOf(emptyList<Produk>())
        private set

    var kategori by mutableStateOf(emptyList<Kategori>())
        private set

    var faq by mutableStateOf(emptyList<Faq>())
        private set

    var kategoriTerpilihId by mutableStateOf<Int?>(null)
        private set

    val produkTampil: List<Produk>
        get() {
            val kategoriId = kategoriTerpilihId ?: return produk
            return produk.filter { it.kategoriId == kategoriId }
        }

    fun pilihKategori(kategoriId: Int?) {
        kategoriTerpilihId = kategoriId
    }

    fun muatKatalog() = jalankan { token -> ambilKatalog(token) }

    fun buatPesanan(produkId: Int, jumlah: Int, selesai: () -> Unit) = jalankan { token ->
        val kunci = produkId to jumlah
        val referensi = referensiPesanan.getOrPut(kunci) { UUID.randomUUID().toString() }
        val hasil = api.buatPesanan(token, produkId, jumlah, referensi)
        referensiPesanan.remove(kunci)
        pesan = hasil.pesan
        if (hasil.berhasil) selesai()
        ambilKatalog(token)
    }

    private suspend fun ambilKatalog(token: String) {
        val hasil = api.katalog(token)
        if (hasil.berhasil) {
            produk = hasil.produk.orEmpty()
            kategori = hasil.kategori.orEmpty()
            faq = hasil.faq.orEmpty()
            if (kategori.none { it.id == kategoriTerpilihId }) {
                kategoriTerpilihId = null
            }
        } else {
            pesan = hasil.pesan
        }
    }
}

