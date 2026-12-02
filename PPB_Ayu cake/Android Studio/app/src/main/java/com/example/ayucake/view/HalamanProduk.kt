package com.example.ayucake.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ayucake.model.Produk
import com.example.ayucake.viewmodel.ViewModelProduk

@Composable
fun HalamanProduk(vm: ViewModelProduk, onKembali: () -> Unit) {
    var edit by remember { mutableStateOf<Produk?>(null) }
    var hapus by remember { mutableStateOf<Produk?>(null) }
    LaunchedEffect(Unit) { vm.muatProduk() }

    BingkaiToko("Kelola Produk Kue", onKembali, vm.sedangMemuat, vm.pesan) {
        Button(
            onClick = {
                vm.hapusPesan()
                vm.bersihkanFotoPilihan()
                edit = Produk(0, 0, "", "", 0, 0, 1)
            },
            enabled = !vm.sedangMemuat && vm.kategori.isNotEmpty()
        ) { Text("Tambah Produk") }
        if (vm.kategori.isEmpty() && !vm.sedangMemuat) Text("Buat kategori terlebih dahulu.")
        if (vm.produk.isEmpty() && vm.kategori.isNotEmpty() && !vm.sedangMemuat) Text("Belum ada produk.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.produk, key = { it.id }) { produk ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FotoProduk(produk, Modifier.size(76.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(produk.nama, style = MaterialTheme.typography.titleMedium)
                                Text(produk.kategori + " · " + rupiah(produk.harga))
                                Text("Stok " + produk.stok + if (produk.aktif == 1) " · Aktif" else " · Nonaktif")
                                if (!produk.deskripsi.isNullOrBlank()) {
                                    Text(
                                        text = produk.deskripsi,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Row {
                            TextButton(onClick = {
                                vm.hapusPesan()
                                vm.bersihkanFotoPilihan()
                                edit = produk
                            }, enabled = !vm.sedangMemuat) {
                                Text("Edit")
                            }
                            TextButton(onClick = {
                                vm.hapusPesan()
                                hapus = produk
                            }, enabled = !vm.sedangMemuat) {
                                Text("Hapus")
                            }
                        }
                    }
                }
            }
        }
    }

    edit?.let { produk ->
        FormProduk(produk, vm) {
            vm.bersihkanFotoPilihan()
            edit = null
        }
    }
    hapus?.let { produk ->
        DialogKonfirmasi("Hapus produk?", produk.nama, vm.sedangMemuat, vm.pesan, { hapus = null }) {
            vm.hapusProduk(produk.id) { hapus = null }
        }
    }
}

@Composable
private fun FormProduk(produk: Produk, vm: ViewModelProduk, onTutup: () -> Unit) {
    var nama by remember(produk) { mutableStateOf(produk.nama) }
    var deskripsi by remember(produk) { mutableStateOf(produk.deskripsi.orEmpty()) }
    var harga by remember(produk) { mutableStateOf(if (produk.id == 0) "" else produk.harga.toString()) }
    var stok by remember(produk) { mutableStateOf("0") }
    var aktif by remember(produk) { mutableStateOf(produk.aktif == 1) }
    var kategoriId by remember(produk) { mutableStateOf(produk.kategoriId) }
    var bukaKategori by remember { mutableStateOf(false) }
    val resolver = LocalContext.current.contentResolver
    val galeri = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.pilihFoto(resolver, uri)
    }
    val sedangSibuk = vm.sedangMemuat || vm.sedangMenyiapkanFoto
    val deskripsiRapi = deskripsi.trim()
    val deskripsiTerlaluPanjang = deskripsiRapi.codePointCount(0, deskripsiRapi.length) > 300
    val hargaAngka = harga.toLongOrNull()
    val stokAngka = stok.toIntOrNull()
    val jumlahMinimum = if (produk.id == 0) 0 else -1000000

    AlertDialog(
        onDismissRequest = { if (!sedangSibuk) onTutup() },
        title = { Text(if (produk.id == 0) "Tambah Produk" else "Edit Produk") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FotoProduk(
                    produk,
                    Modifier.fillMaxWidth().height(112.dp),
                    fotoPilihan = vm.fotoPilihan
                )
                OutlinedButton(onClick = { galeri.launch(arrayOf("image/*")) }, enabled = !sedangSibuk) {
                    val label = if (produk.fotoRef != null || vm.fotoPilihan != null) {
                        "Ganti Foto"
                    } else {
                        "Pilih Foto"
                    }
                    Text(label)
                }
                if (vm.sedangMenyiapkanFoto) Text("Menyiapkan foto…")
                OutlinedTextField(nama, { nama = it }, label = { Text("Nama kue") },
                    singleLine = true, enabled = !vm.sedangMemuat)
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (opsional)") },
                    maxLines = 3,
                    enabled = !vm.sedangMemuat,
                    isError = deskripsiTerlaluPanjang,
                    supportingText = if (deskripsiTerlaluPanjang) {
                        { Text("Maksimal 300 karakter.") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                Box {
                    OutlinedButton(onClick = { bukaKategori = true }, enabled = !vm.sedangMemuat) {
                        Text(vm.kategori.firstOrNull { it.id == kategoriId }?.nama ?: "Pilih Kategori")
                    }
                    DropdownMenu(expanded = bukaKategori, onDismissRequest = { bukaKategori = false }) {
                        vm.kategori.forEach { kategori ->
                            DropdownMenuItem(text = { Text(kategori.nama) }, onClick = {
                                kategoriId = kategori.id
                                bukaKategori = false
                            })
                        }
                    }
                }
                OutlinedTextField(harga, { harga = it.filter(Char::isDigit) }, singleLine = true,
                    label = { Text("Harga satuan (Rp)") }, enabled = !vm.sedangMemuat,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                if (produk.id != 0) Text("Stok saat ini: " + produk.stok + ". Isi 5 untuk tambah 5 atau -2 untuk kurangi 2.")
                OutlinedTextField(stok, { stok = it }, singleLine = true, enabled = !vm.sedangMemuat,
                    label = { Text(if (produk.id == 0) "Stok awal" else "Penyesuaian stok") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (produk.id == 0) KeyboardType.Number else KeyboardType.Text
                    ))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Switch(checked = aktif, onCheckedChange = { aktif = it }, enabled = !vm.sedangMemuat)
                    Text("Tampilkan di katalog")
                }
                if (vm.pesan.isNotEmpty()) Text(vm.pesan)
            }
        },
        confirmButton = {
            Button(
                enabled = !sedangSibuk && !deskripsiTerlaluPanjang && nama.trim().length in 1..100 && kategoriId > 0 &&
                    hargaAngka != null && hargaAngka in 1L..1000000000L &&
                    stokAngka != null && stokAngka in jumlahMinimum..1000000,
                onClick = {
                    if (hargaAngka != null && stokAngka != null) {
                        vm.simpanProduk(
                            id = produk.id,
                            kategoriId = kategoriId,
                            nama = nama,
                            deskripsi = deskripsiRapi,
                            harga = hargaAngka,
                            stok = stokAngka,
                            aktif = aktif,
                            selesai = onTutup
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onTutup, enabled = !sedangSibuk) { Text("Batal") } }
    )
}
