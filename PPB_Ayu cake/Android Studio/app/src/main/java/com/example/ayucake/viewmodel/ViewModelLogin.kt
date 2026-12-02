package com.example.ayucake.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ayucake.data.RetrofitClient
import com.example.ayucake.model.SesiLogin
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ViewModelLogin : ViewModel() {
    var identitas by mutableStateOf("")
        private set

    var kataSandi by mutableStateOf("")
        private set

    var pesanValidasi by mutableStateOf("")
        private set

    var sedangMasuk by mutableStateOf(false)
        private set

    fun ubahIdentitas(teksBaru: String) {
        identitas = teksBaru
        pesanValidasi = ""
    }

    fun ubahKataSandi(teksBaru: String) {
        kataSandi = teksBaru
        pesanValidasi = ""
    }

    fun cekIsianLogin(onBerhasil: (SesiLogin) -> Unit) {
        if (sedangMasuk) return

        if (identitas.isBlank() || kataSandi.isBlank()) {
            pesanValidasi = "Isi Gmail atau username dan kata sandi."
            return
        }

        val identitasDikirim = identitas.trim()
        val kataSandiDikirim = kataSandi
        sedangMasuk = true
        pesanValidasi = ""

        viewModelScope.launch {
            try {
                val hasil = RetrofitClient.api.login(identitasDikirim, kataSandiDikirim)
                pesanValidasi = hasil.pesan

                if (hasil.berhasil) {
                    val peran = hasil.peran.orEmpty()

                    val token = hasil.token.orEmpty()
                    if (token.isNotEmpty() && (peran == "pelanggan" || peran == "admin")) {
                        kataSandi = ""
                        onBerhasil(SesiLogin(token, peran))
                    } else {
                        pesanValidasi = "Peran akun tidak dikenali."
                    }
                }
            } catch (error: IOException) {
                pesanValidasi = "Gagal terhubung ke server. Cek Apache dan alamat API."
            } catch (error: HttpException) {
                pesanValidasi = "Server mengembalikan error HTTP ${error.code()}."
            } finally {
                sedangMasuk = false
            }
        }
    }
}
