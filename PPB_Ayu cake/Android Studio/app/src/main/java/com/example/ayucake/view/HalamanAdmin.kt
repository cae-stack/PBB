package com.example.ayucake.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HalamanAdmin(
    sedangKeluar: Boolean,
    onKeluar: () -> Unit,
    onKategori: () -> Unit,
    onProduk: () -> Unit,
    onPesanan: () -> Unit,
    onFaq: () -> Unit
) {
    BackHandler { if (!sedangKeluar) onKeluar() }
    Scaffold(topBar = { HeaderAyuCake(onKeluar, sedangKeluar) }) { paddingLayar ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingLayar)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Selamat datang, Admin!",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val ukuranTombol = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    Button(onClick = onKategori, enabled = !sedangKeluar, modifier = ukuranTombol) {
                        Text("Kelola Kategori")
                    }
                    Button(onClick = onProduk, enabled = !sedangKeluar, modifier = ukuranTombol) {
                        Text("Kelola Produk Kue")
                    }
                    Button(onClick = onPesanan, enabled = !sedangKeluar, modifier = ukuranTombol) {
                        Text("Pesanan Masuk")
                    }
                    Button(onClick = onFaq, enabled = !sedangKeluar, modifier = ukuranTombol) {
                        Text("Kelola FAQ")
                    }
                }
                if (sedangKeluar) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }
}
