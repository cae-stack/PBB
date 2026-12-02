package com.example.ayucake.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ayucake.model.Kategori

class ViewModelKategori(sesi: ViewModelSesi) : ViewModelModul(sesi) {
    var kategori by mutableStateOf(emptyList<Kategori>())
        private set

    fun muatKategori() = jalankan { token -> ambilKategori(token) }

    fun simpanKategori(id: Int, nama: String, selesai: () -> Unit) = jalankan { token ->
        val hasil = api.kategori(token, "simpan", id, nama.trim())
        pesan = hasil.pesan
        if (hasil.berhasil) {
            selesai()
            ambilKategori(token)
        }
    }

    fun hapusKategori(id: Int, selesai: () -> Unit) = jalankan { token ->
        val hasil = api.kategori(token, "hapus", id, "")
        pesan = hasil.pesan
        if (hasil.berhasil) {
            selesai()
            ambilKategori(token)
        }
    }

    private suspend fun ambilKategori(token: String) {
        val hasil = api.katalog(token)
        if (hasil.berhasil) {
            kategori = hasil.kategori.orEmpty()
        } else {
            pesan = hasil.pesan
        }
    }
}

