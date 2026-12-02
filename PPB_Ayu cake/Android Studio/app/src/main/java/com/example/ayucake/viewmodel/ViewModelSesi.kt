package com.example.ayucake.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ayucake.data.RetrofitClient
import com.example.ayucake.model.SesiLogin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ViewModelSesi : ViewModel() {
    var sesi by mutableStateOf<SesiLogin?>(null)
        private set
    var sedangKeluar by mutableStateOf(false)
        private set

    fun mulaiSesi(akun: SesiLogin) {
        sesi = akun
    }

    internal fun akhiriSesi(akun: SesiLogin) {
        if (sesi == akun) sesi = null
    }

    fun keluar() {
        val akun = sesi ?: return
        if (sedangKeluar) return
        sedangKeluar = true

        viewModelScope.launch {
            try {
                RetrofitClient.api.keluar(akun.otorisasi)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // Pengguna tetap keluar secara lokal jika server belum bisa dijangkau.
            } finally {
                akhiriSesi(akun)
                sedangKeluar = false
            }
        }
    }
}

