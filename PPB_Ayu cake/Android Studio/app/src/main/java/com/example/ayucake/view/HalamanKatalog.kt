package com.example.ayucake.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ayucake.model.Produk
import com.example.ayucake.ui.theme.CokelatAyu
import com.example.ayucake.ui.theme.EmasHargaAyu
import com.example.ayucake.ui.theme.KremAyu
import com.example.ayucake.ui.theme.KremRedupAyu
import com.example.ayucake.viewmodel.ViewModelKatalog

@Composable
fun HalamanKatalog(
    vm: ViewModelKatalog,
    sedangKeluar: Boolean,
    onKeluar: () -> Unit,
    onPesanan: () -> Unit
) {
    var dipilih by remember { mutableStateOf<Produk?>(null) }
    var faqTerbuka by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { vm.muatKatalog() }

    BackHandler {
        if (!vm.sedangMemuat && !sedangKeluar) onKeluar()
    }
    BingkaiToko(
        judul = "Katalog Kue",
        onKembali = onKeluar,
        sedangMemuat = vm.sedangMemuat || sedangKeluar,
        pesan = vm.pesan,
        topBar = { HeaderAyuCake(onKeluar, vm.sedangMemuat || sedangKeluar) },
        sapaan = "Selamat datang!"
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onPesanan, enabled = !vm.sedangMemuat && !sedangKeluar) { Text("Pesanan Saya") }
            OutlinedButton(onClick = vm::muatKatalog, enabled = !vm.sedangMemuat && !sedangKeluar) {
                Text("Muat Ulang")
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Cara memesan", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Pilih satu kue, isi jumlah, lalu tekan Buat Pesanan. "
                            + "Cek batas pengambilan di Pesanan Saya. Ambil dan bayar di toko dalam 2 jam.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (vm.faq.isNotEmpty()) {
                        TextButton(onClick = { faqTerbuka = !faqTerbuka }, enabled = !sedangKeluar) {
                            Text(if (faqTerbuka) "Tutup FAQ" else "Pertanyaan Umum (FAQ)")
                        }
                    }
                }
            }
            if (faqTerbuka) {
                items(vm.faq, key = { "faq-${it.id}" }) { faq ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(faq.pertanyaan, style = MaterialTheme.typography.titleMedium)
                            Text(faq.jawaban, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            if (vm.kategori.isNotEmpty()) {
                item {
                    Column {
                        Text("Kategori", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = vm.kategoriTerpilihId == null,
                                    onClick = { vm.pilihKategori(null) },
                                    label = { Text("Semua") },
                                    enabled = !sedangKeluar
                                )
                            }
                            items(vm.kategori, key = { it.id }) { kategori ->
                                FilterChip(
                                    selected = vm.kategoriTerpilihId == kategori.id,
                                    onClick = { vm.pilihKategori(kategori.id) },
                                    label = { Text(kategori.nama) },
                                    enabled = !sedangKeluar
                                )
                            }
                        }
                    }
                }
            }
            val produkTampil = vm.produkTampil
            if (produkTampil.isEmpty() && !vm.sedangMemuat) {
                item {
                    Text(
                        if (vm.kategoriTerpilihId == null) "Belum ada produk di katalog."
                        else "Belum ada produk di kategori ini."
                    )
                }
            }
            items(produkTampil, key = { it.id }) { produk ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CokelatAyu, contentColor = KremAyu)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FotoProduk(produk, Modifier.fillMaxWidth().height(156.dp))
                        Text(produk.nama, style = MaterialTheme.typography.titleLarge)
                        Text(produk.kategori, color = KremRedupAyu)
                        Text(
                            rupiah(produk.harga) + " per loyang",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmasHargaAyu
                        )
                        Text(if (produk.stok > 0) "Stok tersedia: " + produk.stok else "Stok habis")
                        if (!produk.deskripsi.isNullOrBlank()) {
                            Text(
                                text = produk.deskripsi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = KremRedupAyu
                            )
                        }
                        Button(
                            onClick = {
                                vm.hapusPesan()
                                dipilih = produk
                            },
                            enabled = !vm.sedangMemuat && !sedangKeluar && produk.stok > 0,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Pilih Kue") }
                    }
                }
            }
        }
    }

    dipilih?.let { awal ->
        val produk = vm.produk.firstOrNull { it.id == awal.id } ?: awal.copy(stok = 0)
        var jumlah by remember(produk.id) { mutableStateOf("1") }
        val kuantitas = jumlah.toIntOrNull() ?: 0
        AlertDialog(
            onDismissRequest = { if (!vm.sedangMemuat) dipilih = null },
            title = { Text(produk.nama) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Stok tersedia: " + produk.stok)
                    OutlinedTextField(
                        value = jumlah,
                        onValueChange = { if (it.length <= 7) jumlah = it.filter(Char::isDigit) },
                        label = { Text("Jumlah") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = !vm.sedangMemuat
                    )
                    Text("Total: " + rupiah(produk.harga * kuantitas))
                    Text("Ambil dan bayar di toko dalam 2 jam setelah pesanan berhasil.")
                    if (vm.pesan.isNotEmpty()) Text(vm.pesan)
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.buatPesanan(produk.id, kuantitas) { dipilih = null } },
                    enabled = !vm.sedangMemuat && kuantitas in 1..produk.stok
                ) { Text("Buat Pesanan") }
            },
            dismissButton = {
                TextButton(onClick = { dipilih = null }, enabled = !vm.sedangMemuat) { Text("Batal") }
            }
        )
    }
}
