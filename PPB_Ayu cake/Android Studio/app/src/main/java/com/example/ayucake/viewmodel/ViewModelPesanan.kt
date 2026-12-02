package com.example.ayucake.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ayucake.model.Pesanan

class ViewModelPesanan(sesi: ViewModelSesi) : ViewModelModul(sesi) {
    var pesanan by mutableStateOf(emptyList<Pesanan>())
        private set

    fun muatPesanan() = jalankan { token -> ambilPesanan(token) }

    fun ubahStatus(id: Int, status: String, selesai: () -> Unit) = jalankan { token ->
        val hasil = api.ubahStatus(token, id, status)
        pesan = hasil.pesan
        selesai()
        ambilPesanan(token)
    }

    fun hapusPesanan(id: Int, selesai: () -> Unit) = jalankan { token ->
        val hasil = api.hapusPesanan(token, id)
        pesan = hasil.pesan
        if (hasil.berhasil) {
            pesanan = pesanan.filterNot { it.id == id }
            selesai()
        } else {
            ambilPesanan(token)
        }
    }

    private suspend fun ambilPesanan(token: String) {
        val hasil = api.daftarPesanan(token)
        if (hasil.berhasil) {
            pesanan = hasil.pesanan.orEmpty()
        } else {
            pesan = hasil.pesan
        }
    }
}

