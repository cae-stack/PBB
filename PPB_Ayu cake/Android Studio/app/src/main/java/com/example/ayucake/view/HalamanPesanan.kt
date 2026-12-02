package com.example.ayucake.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.ayucake.viewmodel.ViewModelPesanan

@Composable
fun HalamanPesanan(vm: ViewModelPesanan, admin: Boolean, onKembali: () -> Unit) {
    var konfirmasi by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var pesananDihapus by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) { vm.muatPesanan() }

    BingkaiToko(if (admin) "Pesanan Masuk" else "Pesanan Saya", onKembali, vm.sedangMemuat, vm.pesan) {
        OutlinedButton(onClick = vm::muatPesanan, enabled = !vm.sedangMemuat) { Text("Muat Ulang") }
        if (vm.pesanan.isEmpty() && !vm.sedangMemuat) Text("Belum ada pesanan.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.pesanan, key = { it.id }) { pesanan ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("#" + pesanan.id + " · " + pesanan.namaProduk, style = MaterialTheme.typography.titleMedium)
                        if (admin) Text("Pelanggan: " + pesanan.pelanggan)
                        Text(pesanan.jumlah.toString() + " × " + rupiah(pesanan.hargaSatuan) + " = " + rupiah(pesanan.total))
                        Text("Dipesan: " + pesanan.dibuat + " WIB")
                        Text("Ambil paling lambat: " + pesanan.batas + " WIB")
                        val status = when (pesanan.status) {
                            "selesai" -> "Selesai"
                            "tidak_diambil" -> "Tidak Diambil"
                            else -> "Siap Diambil"
                        }
                        Text("Status: " + status, style = MaterialTheme.typography.titleSmall)
                        if (pesanan.status == "siap_diambil" && pesanan.lewatBatas == 1) {
                            Text("Batas pengambilan sudah lewat.")
                        }
                        if (admin && pesanan.status == "siap_diambil") {
                            TextButton(
                                onClick = {
                                    vm.hapusPesan()
                                    konfirmasi = pesanan.id to "selesai"
                                },
                                enabled = !vm.sedangMemuat
                            ) { Text("Tandai Selesai") }
                            if (pesanan.lewatBatas == 1) {
                                TextButton(
                                    onClick = {
                                        vm.hapusPesan()
                                        konfirmasi = pesanan.id to "tidak_diambil"
                                    },
                                    enabled = !vm.sedangMemuat
                                ) { Text("Tandai Tidak Diambil") }
                            }
                        }
                        if (admin && pesanan.status == "tidak_diambil") {
                            TextButton(
                                onClick = {
                                    vm.hapusPesan()
                                    pesananDihapus = pesanan.id
                                },
                                enabled = !vm.sedangMemuat
                            ) { Text("Hapus") }
                        }
                    }
                }
            }
        }
    }

    konfirmasi?.let { (id, status) ->
        val selesai = status == "selesai"
        val label = if (selesai) "Tandai Selesai" else "Tandai Tidak Diambil"
        val rincian = if (selesai) {
            "Pastikan pelanggan sudah membayar dan menerima kue."
        } else {
            "Gunakan status ini jika batas pengambilan sudah lewat dan pelanggan belum mengambil kue. Stok yang masih layak jual dapat ditambahkan kembali lewat Kelola Produk Kue."
        }
        DialogKonfirmasi(
            judul = "$label untuk pesanan #$id?",
            rincian = rincian,
            sedangMemuat = vm.sedangMemuat,
            pesan = vm.pesan,
            onBatal = { konfirmasi = null },
            labelKonfirmasi = label
        ) {
            vm.ubahStatus(id, status) { konfirmasi = null }
        }
    }

    pesananDihapus?.let { id ->
        DialogKonfirmasi(
            judul = "Hapus pesanan #$id?",
            rincian = "Pesanan ini akan dihapus permanen dari riwayat. Atur stok melalui Kelola Produk Kue.",
            sedangMemuat = vm.sedangMemuat,
            pesan = vm.pesan,
            onBatal = { pesananDihapus = null }
        ) {
            vm.hapusPesanan(id) { pesananDihapus = null }
        }
    }
}
