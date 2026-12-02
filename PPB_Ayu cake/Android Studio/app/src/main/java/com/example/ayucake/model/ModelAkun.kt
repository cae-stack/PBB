package com.example.ayucake.model

data class ResponsLogin(
    val berhasil: Boolean,
    val pesan: String,
    val peran: String? = null,
    val token: String? = null
)

data class SesiLogin(val token: String, val peran: String) {
    val otorisasi: String get() = "Bearer " + token
}
