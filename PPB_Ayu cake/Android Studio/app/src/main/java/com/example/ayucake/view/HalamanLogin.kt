package com.example.ayucake.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ayucake.R
import com.example.ayucake.model.SesiLogin
import com.example.ayucake.ui.theme.AyuCakeTheme
import com.example.ayucake.ui.theme.CokelatAyu
import com.example.ayucake.ui.theme.EmasAyu
import com.example.ayucake.ui.theme.GarisKremAyu
import com.example.ayucake.ui.theme.KakaoAyu
import com.example.ayucake.ui.theme.KremAyu
import com.example.ayucake.ui.theme.KremMudaAyu
import com.example.ayucake.viewmodel.ViewModelLogin

@Composable
fun HalamanLogin(
    vm: ViewModelLogin = viewModel(),
    onBerhasil: (SesiLogin) -> Unit = {},
    onDaftar: () -> Unit = {}
) {
    var sandiTerlihat by remember { mutableStateOf(false) }
    val bentukForm = RoundedCornerShape(24.dp)
    val bentukIsian = RoundedCornerShape(14.dp)
    val warnaIsian = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    )

    Scaffold { paddingLayar ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingLayar)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SambutanLogin()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest, bentukForm)
                        .border(1.dp, GarisKremAyu, bentukForm)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Masuk", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = vm.identitas,
                        onValueChange = vm::ubahIdentitas,
                        label = { Text("Gmail atau username") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        enabled = !vm.sedangMasuk,
                        colors = warnaIsian,
                        shape = bentukIsian,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = vm.kataSandi,
                        onValueChange = vm::ubahKataSandi,
                        label = { Text("Kata sandi") },
                        singleLine = true,
                        enabled = !vm.sedangMasuk,
                        colors = warnaIsian,
                        shape = bentukIsian,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (sandiTerlihat) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        trailingIcon = {
                            val ikon = if (sandiTerlihat) R.drawable.ic_sandi_sembunyi else R.drawable.ic_sandi_lihat
                            val deskripsi = if (sandiTerlihat) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                            IconButton(
                                onClick = { sandiTerlihat = !sandiTerlihat },
                                enabled = !vm.sedangMasuk
                            ) {
                                Icon(painter = painterResource(ikon), contentDescription = deskripsi)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (vm.pesanValidasi.isNotEmpty()) {
                        Text(vm.pesanValidasi, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = { vm.cekIsianLogin(onBerhasil) },
                        enabled = !vm.sedangMasuk,
                        shape = bentukIsian,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Text(if (vm.sedangMasuk) "Sedang masuk…" else "Masuk")
                    }
                    TextButton(
                        onClick = onDaftar,
                        enabled = !vm.sedangMasuk,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Daftar Akun Pelanggan", textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun SambutanLogin() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(CokelatAyu, KakaoAyu)))
            .drawBehind {
                val titik = Offset(size.width - 12.dp.toPx(), 12.dp.toPx())
                drawCircle(EmasAyu.copy(alpha = 0.16f), 82.dp.toPx(), titik, style = Stroke(1.dp.toPx()))
                drawCircle(EmasAyu.copy(alpha = 0.16f), 112.dp.toPx(), titik, style = Stroke(1.dp.toPx()))
            }
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_ayu_cake),
                contentDescription = null,
                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
            )
            Text(
                text = "Ayu Cake",
                color = KremAyu,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Text("Selamat datang kembali", color = KremAyu, style = MaterialTheme.typography.headlineMedium)
        Text("Masuk untuk memesan kue Ayu Cake.", color = KremMudaAyu, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHalamanLogin() {
    val vm = remember { ViewModelLogin() }

    AyuCakeTheme {
        HalamanLogin(vm = vm)
    }
}
