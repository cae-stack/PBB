package com.example.ayucake.data

import com.example.ayucake.model.ResponsAksi
import com.example.ayucake.model.ResponsKatalog
import com.example.ayucake.model.ResponsLogin
import com.example.ayucake.model.ResponsPesanan
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ApiAyuCake {
    @FormUrlEncoded
    @POST("login.php")
    suspend fun login(
        @Field("username") identitas: String,
        @Field("kata_sandi") kataSandi: String
    ): ResponsLogin

    @FormUrlEncoded
    @POST("daftar.php")
    suspend fun daftar(
        @Field("nama") nama: String,
        @Field("gmail") gmail: String,
        @Field("nomor_hp") nomorHp: String,
        @Field("kata_sandi") kataSandi: String,
        @Field("konfirmasi_kata_sandi") konfirmasiKataSandi: String
    ): ResponsAksi

    @POST("katalog.php")
    suspend fun katalog(@Header("X-Sesi-Ayu") token: String): ResponsKatalog

    @FormUrlEncoded
    @POST("admin_faq.php")
    suspend fun faq(
        @Header("X-Sesi-Ayu") token: String,
        @Field("aksi") aksi: String,
        @Field("id") id: Int,
        @Field("pertanyaan") pertanyaan: String = "",
        @Field("jawaban") jawaban: String = ""
    ): ResponsAksi

    @FormUrlEncoded
    @POST("admin_kategori.php")
    suspend fun kategori(
        @Header("X-Sesi-Ayu") token: String,
        @Field("aksi") aksi: String,
        @Field("id") id: Int,
        @Field("nama") nama: String
    ): ResponsAksi

    @FormUrlEncoded
    @POST("admin_produk.php")
    suspend fun produk(
        @Header("X-Sesi-Ayu") token: String,
        @Field("aksi") aksi: String,
        @Field("id") id: Int
    ): ResponsAksi

    @Multipart
    @POST("admin_produk.php")
    suspend fun simpanProduk(
        @Header("X-Sesi-Ayu") token: String,
        @PartMap isian: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part foto: MultipartBody.Part?
    ): ResponsAksi

    @Streaming
    @GET("foto_produk.php")
    suspend fun fotoProduk(
        @Query("id") id: Int,
        @Query("ref") referensi: String
    ): ResponseBody

    @FormUrlEncoded
    @POST("pesanan.php")
    suspend fun daftarPesanan(
        @Header("X-Sesi-Ayu") token: String,
        @Field("aksi") aksi: String = "lihat"
    ): ResponsPesanan

    @FormUrlEncoded
    @POST("pesanan.php")
    suspend fun buatPesanan(
        @Header("X-Sesi-Ayu") token: String,
        @Field("id") produkId: Int,
        @Field("jumlah") jumlah: Int,
        @Field("referensi") referensi: String,
        @Field("aksi") aksi: String = "buat"
    ): ResponsAksi

    @FormUrlEncoded
    @POST("pesanan.php")
    suspend fun ubahStatus(
        @Header("X-Sesi-Ayu") token: String,
        @Field("id") id: Int,
        @Field("status") status: String,
        @Field("aksi") aksi: String = "status"
    ): ResponsAksi

    @FormUrlEncoded
    @POST("pesanan.php")
    suspend fun hapusPesanan(
        @Header("X-Sesi-Ayu") token: String,
        @Field("id") id: Int,
        @Field("aksi") aksi: String = "hapus"
    ): ResponsAksi

    @POST("keluar.php")
    suspend fun keluar(@Header("X-Sesi-Ayu") token: String): ResponsAksi
}
