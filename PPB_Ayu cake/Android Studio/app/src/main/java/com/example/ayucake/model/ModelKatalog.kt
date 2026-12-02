package com.example.ayucake.model

import com.google.gson.annotations.SerializedName

data class Kategori(val id: Int, val nama: String)

data class Produk(
    val id: Int,
    @SerializedName("kategori_id") val kategoriId: Int,
    val kategori: String,
    val nama: String,
    val harga: Long,
    val stok: Int,
    val aktif: Int,
    @SerializedName("foto_ref") val fotoRef: String? = null,
    val deskripsi: String? = null
)

data class ResponsKatalog(
    val berhasil: Boolean,
    val pesan: String,
    val kategori: List<Kategori>?,
    val produk: List<Produk>?,
    val faq: List<Faq>? = null
)
