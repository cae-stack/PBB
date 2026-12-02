package com.example.ayucake.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.ayucake.model.Faq
import com.example.ayucake.viewmodel.ViewModelFaq

@Composable
fun HalamanFaq(vm: ViewModelFaq, onKembali: () -> Unit) {
    var edit by remember { mutableStateOf<Faq?>(null) }
    var hapus by remember { mutableStateOf<Faq?>(null) }
    LaunchedEffect(Unit) { vm.muatFaq() }

    BingkaiToko("Kelola FAQ", onKembali, vm.sedangMemuat, vm.pesan) {
        Button(onClick = {
            vm.hapusPesan()
            edit = Faq(0, "", "")
        }, enabled = !vm.sedangMemuat) { Text("Tambah FAQ") }

        if (vm.faq.isEmpty() && !vm.sedangMemuat) Text("Belum ada FAQ.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.faq, key = { it.id }) { faq ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(faq.pertanyaan, style = MaterialTheme.typography.titleMedium)
                        Text(faq.jawaban, style = MaterialTheme.typography.bodyMedium)
                        Row {
                            TextButton(onClick = {
                                vm.hapusPesan()
                                edit = faq
                            }, enabled = !vm.sedangMemuat) { Text("Edit") }
                            TextButton(onClick = {
                                vm.hapusPesan()
                                hapus = faq
                            }, enabled = !vm.sedangMemuat) { Text("Hapus") }
                        }
                    }
                }
            }
        }
    }

    edit?.let { faq ->
        var pertanyaan by remember(faq) { mutableStateOf(faq.pertanyaan) }
        var jawaban by remember(faq) { mutableStateOf(faq.jawaban) }
        val pertanyaanBersih = pertanyaan.trim()
        val jawabanBersih = jawaban.trim()
        val pertanyaanValid = pertanyaanBersih.codePointCount(0, pertanyaanBersih.length) in 1..150
        val jawabanValid = jawabanBersih.codePointCount(0, jawabanBersih.length) in 1..500

        AlertDialog(
            onDismissRequest = { if (!vm.sedangMemuat) edit = null },
            title = { Text(if (faq.id == 0) "Tambah FAQ" else "Edit FAQ") },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = pertanyaan,
                        onValueChange = { pertanyaan = it },
                        label = { Text("Pertanyaan") },
                        supportingText = { Text("Maksimal 150 karakter") },
                        isError = pertanyaanBersih.isNotEmpty() && !pertanyaanValid,
                        singleLine = true,
                        enabled = !vm.sedangMemuat,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jawaban,
                        onValueChange = { jawaban = it },
                        label = { Text("Jawaban") },
                        supportingText = { Text("Maksimal 500 karakter") },
                        isError = jawabanBersih.isNotEmpty() && !jawabanValid,
                        minLines = 2,
                        maxLines = 5,
                        enabled = !vm.sedangMemuat,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (vm.pesan.isNotEmpty()) Text(vm.pesan)
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.simpanFaq(faq.id, pertanyaanBersih, jawabanBersih) { edit = null } },
                    enabled = !vm.sedangMemuat && pertanyaanValid && jawabanValid
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { edit = null }, enabled = !vm.sedangMemuat) { Text("Batal") } }
        )
    }

    hapus?.let { faq ->
        DialogKonfirmasi("Hapus FAQ?", faq.pertanyaan, vm.sedangMemuat, vm.pesan, { hapus = null }) {
            vm.hapusFaq(faq.id) { hapus = null }
        }
    }
}
