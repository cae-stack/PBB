package com.example.ayucake.model

import com.google.gson.annotations.SerializedName

data class Pesanan(
    val id: Int,
    @SerializedName("nama_produk") val namaProduk: String,
    @SerializedName("harga_satuan") val hargaSatuan: Long,
    val jumlah: Int,
    val total: Long,
    val status: String,
    val pelanggan: String,
    val dibuat: String,
    val batas: String,
    @SerializedName("lewat_batas") val lewatBatas: Int
)

data class ResponsPesanan(val berhasil: Boolean, val pesan: String, val pesanan: List<Pesanan>?)
