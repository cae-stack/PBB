package com.example.ayucake.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ayucake.data.RetrofitClient
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ViewModelDaftar : ViewModel() {
    private val polaGmail = Regex("[a-z0-9]+(?:[.][a-z0-9]+)*(?:[+][a-z0-9._-]+)?@gmail[.]com")
    private val polaNomorHp = Regex("[+]628[0-9]{8,11}")

    var nama by mutableStateOf("")
    var gmail by mutableStateOf("")
    var nomorHp by mutableStateOf("")
    var kataSandi by mutableStateOf("")
    var konfirmasiKataSandi by mutableStateOf("")

    var pesan by mutableStateOf("")
        private set

    var sedangDaftar by mutableStateOf(false)
        private set

    fun daftar() {
        if (sedangDaftar) return

        val namaDikirim = nama.trim()
        val gmailDikirim = gmail.trim().lowercase()
        val nomorDikirim = nomorHp.trim().replace(" ", "").replace("-", "")
        val nomorInternasional = when {
            nomorDikirim.startsWith("08") -> "+62" + nomorDikirim.drop(1)
            nomorDikirim.startsWith("628") -> "+" + nomorDikirim
            else -> nomorDikirim
        }
        val masalah = when {
            namaDikirim.isEmpty() -> "Nama wajib diisi."
            namaDikirim.codePointCount(0, namaDikirim.length) > 100 -> "Nama maksimal 100 karakter."
            gmailDikirim.length > 254 || !polaGmail.matches(gmailDikirim) -> "Masukkan alamat Gmail yang valid."
            !polaNomorHp.matches(nomorInternasional) -> "Masukkan nomor HP Indonesia yang valid."
            kataSandi.isBlank() || kataSandi.codePointCount(0, kataSandi.length) < 8 ->
                "Kata sandi minimal 8 karakter."
            kataSandi.toByteArray(Charsets.UTF_8).size > 72 -> "Kata sandi maksimal 72 byte."
            kataSandi != konfirmasiKataSandi -> "Konfirmasi kata sandi tidak sama."
            else -> ""
        }
        if (masalah.isNotEmpty()) {
            pesan = masalah
            return
        }

        pesan = ""
        sedangDaftar = true

        viewModelScope.launch {
            try {
                val hasil = RetrofitClient.api.daftar(
                    nama = namaDikirim,
                    gmail = gmailDikirim,
                    nomorHp = nomorInternasional,
                    kataSandi = kataSandi,
                    konfirmasiKataSandi = konfirmasiKataSandi
                )
                pesan = hasil.pesan

                if (hasil.berhasil) {
                    kataSandi = ""
                    konfirmasiKataSandi = ""
                }
            } catch (error: IOException) {
                pesan = "Gagal terhubung ke server. Cek Apache dan alamat API."
            } catch (error: HttpException) {
                pesan = "Server mengembalikan error HTTP ${error.code()}."
            } finally {
                sedangDaftar = false
            }
        }
    }
}