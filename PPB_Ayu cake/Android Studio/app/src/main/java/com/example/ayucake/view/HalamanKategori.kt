package com.example.ayucake.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ayucake.model.Kategori
import com.example.ayucake.viewmodel.ViewModelKategori

@Composable
fun HalamanKategori(vm: ViewModelKategori, onKembali: () -> Unit) {
    var edit by remember { mutableStateOf<Kategori?>(null) }
    var hapus by remember { mutableStateOf<Kategori?>(null) }
    LaunchedEffect(Unit) { vm.muatKategori() }

    BingkaiToko("Kelola Kategori", onKembali, vm.sedangMemuat, vm.pesan) {
        Button(
            onClick = {
                vm.hapusPesan()
                edit = Kategori(0, "")
            },
            enabled = !vm.sedangMemuat
        ) {
            Text("Tambah Kategori")
        }
        if (vm.kategori.isEmpty() && !vm.sedangMemuat) Text("Belum ada kategori.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.kategori, key = { it.id }) { kategori ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(kategori.nama, style = MaterialTheme.typography.titleMedium)
                        Row {
                            TextButton(onClick = {
                                vm.hapusPesan()
                                edit = kategori
                            }, enabled = !vm.sedangMemuat) {
                                Text("Edit")
                            }
                            TextButton(onClick = {
                                vm.hapusPesan()
                                hapus = kategori
                            }, enabled = !vm.sedangMemuat) {
                                Text("Hapus")
                            }
                        }
                    }
                }
            }
        }
    }

    edit?.let { kategori ->
        var nama by remember(kategori) { mutableStateOf(kategori.nama) }
        AlertDialog(
            onDismissRequest = { if (!vm.sedangMemuat) edit = null },
            title = { Text(if (kategori.id == 0) "Tambah Kategori" else "Edit Kategori") },
            text = {
                Column {
                    OutlinedTextField(nama, { nama = it }, label = { Text("Nama kategori") },
                        singleLine = true, enabled = !vm.sedangMemuat)
                    if (vm.pesan.isNotEmpty()) Text(vm.pesan)
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.simpanKategori(kategori.id, nama) { edit = null } },
                    enabled = !vm.sedangMemuat && nama.trim().length in 1..80
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { edit = null }, enabled = !vm.sedangMemuat) { Text("Batal") } }
        )
    }

    hapus?.let { kategori ->
        DialogKonfirmasi("Hapus kategori?", kategori.nama, vm.sedangMemuat, vm.pesan, { hapus = null }) {
            vm.hapusKategori(kategori.id) { hapus = null }
        }
    }
}
