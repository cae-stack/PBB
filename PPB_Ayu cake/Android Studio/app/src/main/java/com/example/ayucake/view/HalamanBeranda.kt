package com.example.ayucake.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ayucake.R
import com.example.ayucake.ui.theme.AyuCakeTheme
import com.example.ayucake.ui.theme.CokelatAyu
import com.example.ayucake.ui.theme.KremAyu

@Composable
fun HalamanBeranda(onMasuk: () -> Unit) {
    Scaffold(containerColor = CokelatAyu, contentColor = KremAyu) { paddingLayar ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingLayar)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(
                8.dp,
                Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo_ayu_cake),
                contentDescription = null,
                modifier = Modifier.size(112.dp)
            )

            Text(
                text = "Ayu Cake",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Pesan kue, lalu ambil dan bayar di toko."
            )

            Button(onClick = onMasuk) {
                Text("Masuk")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHalamanBeranda() {
    AyuCakeTheme {
        HalamanBeranda(onMasuk = {})
    }
}
