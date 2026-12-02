package com.example.ayucake.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

internal fun rupiah(nilai: Long): String =
    "Rp" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(nilai)

@Composable
internal fun BingkaiToko(
    judul: String,
    onKembali: () -> Unit,
    sedangMemuat: Boolean = false,
    pesan: String = "",
    labelKembali: String = "Kembali",
    topBar: (@Composable () -> Unit)? = null,
    sapaan: String? = null,
    isi: @Composable () -> Unit
) {
    Scaffold(topBar = { topBar?.invoke() }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (topBar == null) {
                TextButton(onClick = onKembali, enabled = !sedangMemuat) { Text(labelKembali) }
            }
            if (sapaan == null) {
                Text(judul, style = MaterialTheme.typography.headlineMedium)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(sapaan, style = MaterialTheme.typography.headlineMedium)
                    Text(judul, style = MaterialTheme.typography.titleMedium)
                }
            }
            if (sedangMemuat) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (pesan.isNotEmpty()) Text(pesan, color = MaterialTheme.colorScheme.primary)
            isi()
        }
    }
}

@Composable
internal fun DialogKonfirmasi(
    judul: String,
    rincian: String,
    sedangMemuat: Boolean,
    pesan: String,
    onBatal: () -> Unit,
    labelKonfirmasi: String = "Konfirmasi",
    onLanjut: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!sedangMemuat) onBatal() },
        title = { Text(judul) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(rincian)
                if (pesan.isNotEmpty()) Text(pesan)
            }
        },
        confirmButton = {
            Button(onClick = onLanjut, enabled = !sedangMemuat) { Text(labelKonfirmasi) }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !sedangMemuat) { Text("Batal") }
        }
    )
}
