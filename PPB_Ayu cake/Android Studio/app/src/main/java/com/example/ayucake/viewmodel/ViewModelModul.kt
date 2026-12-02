package com.example.ayucake.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ayucake.data.RetrofitClient
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

// Penanganan koneksi yang dipakai bersama oleh modul dengan sesi login.
abstract class ViewModelModul(private val pengelolaSesi: ViewModelSesi) : ViewModel() {
    protected val api = RetrofitClient.api

    var sedangMemuat by mutableStateOf(false)
        private set
    var pesan by mutableStateOf("")
        protected set

    fun hapusPesan() {
        pesan = ""
    }

    protected fun jalankan(aksi: suspend (String) -> Unit) {
        val akun = pengelolaSesi.sesi ?: return
        if (sedangMemuat) return
        sedangMemuat = true
        pesan = ""

        viewModelScope.launch {
            try {
                aksi(akun.otorisasi)
            } catch (error: HttpException) {
                pesan = when (error.code()) {
                    401 -> {
                        pengelolaSesi.akhiriSesi(akun)
                        "Sesi berakhir. Silakan masuk kembali."
                    }
                    403 -> "Akun ini tidak memiliki akses."
                    else -> "Server mengembalikan error HTTP " + error.code() + "."
                }
            } catch (_: IOException) {
                pesan = "Gagal terhubung ke server. Coba lagi."
            } catch (_: JsonParseException) {
                pesan = "Respons server tidak dapat dibaca."
            } finally {
                sedangMemuat = false
            }
        }
    }
}

