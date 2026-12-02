package com.example.ayucake.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ayucake.model.Faq

class ViewModelFaq(sesi: ViewModelSesi) : ViewModelModul(sesi) {
    var faq by mutableStateOf(emptyList<Faq>())
        private set

    fun muatFaq() = jalankan { token -> ambilFaq(token) }

    fun simpanFaq(id: Int, pertanyaan: String, jawaban: String, selesai: () -> Unit) = jalankan { token ->
        val hasil = api.faq(token, "simpan", id, pertanyaan.trim(), jawaban.trim())
        pesan = hasil.pesan
        if (hasil.berhasil) {
            selesai()
            ambilFaq(token)
        }
    }

    fun hapusFaq(id: Int, selesai: () -> Unit) = jalankan { token ->
        val hasil = api.faq(token, "hapus", id)
        pesan = hasil.pesan
        if (hasil.berhasil) {
            selesai()
            ambilFaq(token)
        }
    }

    private suspend fun ambilFaq(token: String) {
        val hasil = api.katalog(token)
        if (hasil.berhasil) {
            faq = hasil.faq.orEmpty()
        } else {
            pesan = hasil.pesan
        }
    }
}
