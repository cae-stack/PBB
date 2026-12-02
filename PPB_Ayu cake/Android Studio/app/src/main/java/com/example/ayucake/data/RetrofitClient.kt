package com.example.ayucake.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Untuk HP via USB: adb reverse tcp:8080 tcp:80.
    private const val ALAMAT_API = "http://127.0.0.1:8080/ayu_cake_ppb/"

    val api: ApiAyuCake = Retrofit.Builder()
        .baseUrl(ALAMAT_API)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiAyuCake::class.java)
}
