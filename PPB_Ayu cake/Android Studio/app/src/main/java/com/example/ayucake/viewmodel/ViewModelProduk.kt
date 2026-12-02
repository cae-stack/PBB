package com.example.ayucake.viewmodel

import android.content.ContentResolver
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.ayucake.data.siapkanFotoProduk
import com.example.ayucake.model.Kategori
import com.example.ayucake.model.Produk
import java.io.IOException
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody

class ViewModelProduk(sesi: ViewModelSesi) : ViewModelModul(sesi) {
    var kategori by mutableStateOf(emptyList<Kategori>())
        private set
    var produk by mutableStateOf(emptyList<Produk>())
        private set

    var fotoPilihan by mutableStateOf<ByteArray?>(null)
        private set
    var sedangMenyiapkanFoto by mutableStateOf(false)
        private set

    fun pilihFoto(resolver: ContentResolver, uri: Uri) {
        if (sedangMemuat || sedangMenyiapkanFoto) return
        sedangMenyiapkanFoto = true
        hapusPesan()
        viewModelScope.launch {
            try {
                fotoPilihan = siapkanFotoProduk(resolver, uri)
            } catch (_: IOException) {
                pesan = "Foto tidak dapat dibaca. Coba pilih foto lain."
            } catch (_: SecurityException) {
                pesan = "Akses ke foto gagal. Pilih ulang dari galeri."
            } finally {
                sedangMenyiapkanFoto = false
            }
        }
    }

    fun bersihkanFotoPilihan() {
        fotoPilihan = null
    }

    fun muatProduk() = jalankan { token -> ambilProduk(token) }

    fun simpanProduk(
        id: Int,
        kategoriId: Int,
        nama: String,
        deskripsi: String,
        harga: Long,
        stok: Int,
        aktif: Boolean,
        selesai: () -> Unit
    ) = jalankan { token ->
        val teks = MediaType.parse("text/plain")
        val isian = mapOf(
            "aksi" to "simpan",
            "id" to id.toString(),
            "kategori_id" to kategoriId.toString(),
            "nama" to nama.trim(),
            "deskripsi" to deskripsi,
            "harga" to harga.toString(),
            "stok" to stok.toString(),
            "aktif" to if (aktif) "1" else "0"
        ).mapValues { (_, nilai) -> RequestBody.create(teks, nilai) }
        val foto = fotoPilihan?.let { data ->
            MultipartBody.Part.createFormData("foto", "produk.jpg", RequestBody.create(MediaType.parse("image/jpeg"), data))
        }
        val hasil = api.simpanProduk(token, isian, foto)
        pesan = hasil.pesan
        if (hasil.berhasil) {
            selesai()
            ambilProduk(token)
        }
    }

    fun hapusProduk(id: Int, selesai: () -> Unit) = jalankan { token ->
        val hasil = api.produk(token, "hapus", id)
        pesan = hasil.pesan
        if (hasil.berhasil) {
            selesai()
            ambilProduk(token)
        }
    }

    private suspend fun ambilProduk(token: String) {
        val hasil = api.katalog(token)
        if (hasil.berhasil) {
            kategori = hasil.kategori.orEmpty()
            produk = hasil.produk.orEmpty()
        } else {
            pesan = hasil.pesan
        }
    }
}

