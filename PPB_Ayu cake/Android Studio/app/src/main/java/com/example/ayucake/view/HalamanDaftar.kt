package com.example.ayucake.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ayucake.R
import com.example.ayucake.viewmodel.ViewModelDaftar

@Composable
fun HalamanDaftar(
    onKembaliKeLogin: () -> Unit,
    vm: ViewModelDaftar = viewModel()
) {
    Scaffold { paddingLayar ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingLayar)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Daftar Akun Pelanggan",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = vm.nama,
                onValueChange = { vm.nama = it },
                label = { Text("Nama") },
                singleLine = true,
                enabled = !vm.sedangDaftar,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = vm.gmail,
                onValueChange = { vm.gmail = it },
                label = { Text("Gmail") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !vm.sedangDaftar,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = vm.nomorHp,
                onValueChange = { vm.nomorHp = it },
                label = { Text("Nomor HP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                enabled = !vm.sedangDaftar,
                modifier = Modifier.fillMaxWidth()
            )

            IsianSandiDaftar(
                label = "Kata sandi",
                nilai = vm.kataSandi,
                onUbah = { vm.kataSandi = it },
                aktif = !vm.sedangDaftar
            )

            IsianSandiDaftar(
                label = "Konfirmasi kata sandi",
                nilai = vm.konfirmasiKataSandi,
                onUbah = { vm.konfirmasiKataSandi = it },
                aktif = !vm.sedangDaftar
            )

            Button(
                onClick = { vm.daftar() },
                enabled = !vm.sedangDaftar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (vm.sedangDaftar) "Sedang mendaftar…" else "Buat Akun")
            }

            if (vm.pesan.isNotEmpty()) {
                Text(vm.pesan)
            }

            TextButton(onClick = onKembaliKeLogin) {
                Text("Kembali ke Login")
            }
        }
    }
}

@Composable
private fun IsianSandiDaftar(
    label: String,
    nilai: String,
    onUbah: (String) -> Unit,
    aktif: Boolean
) {
    var terlihat by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        enabled = aktif,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (terlihat) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { terlihat = !terlihat }, enabled = aktif) {
                Icon(
                    painter = painterResource(
                        if (terlihat) R.drawable.ic_sandi_sembunyi else R.drawable.ic_sandi_lihat
                    ),
                    contentDescription = if (terlihat) "Sembunyikan ${label.lowercase()}"
                        else "Tampilkan ${label.lowercase()}"
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}
