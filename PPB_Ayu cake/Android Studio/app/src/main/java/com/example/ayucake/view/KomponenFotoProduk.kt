package com.example.ayucake.view

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ayucake.data.bacaBitmapFoto
import com.example.ayucake.data.muatFotoProduk
import com.example.ayucake.model.Produk
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

@Composable
internal fun FotoProduk(produk: Produk, modifier: Modifier, fotoPilihan: ByteArray? = null) {
    val referensi = produk.fotoRef
    val bitmap by produceState<Bitmap?>(null, produk.id, referensi, fotoPilihan) {
        value = null
        value = try {
            when {
                fotoPilihan != null -> withContext(Dispatchers.IO) { bacaBitmapFoto(fotoPilihan) }
                referensi != null -> muatFotoProduk(produk.id, referensi)
                else -> null
            }
        } catch (_: HttpException) {
            null
        } catch (_: IOException) {
            null
        }
    }
    val foto = bitmap

    Box(
        modifier.clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (foto == null) {
            Text(
                if (referensi == null && fotoPilihan == null) "Belum ada foto" else "Foto produk",
                modifier = Modifier.padding(4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        } else {
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = "Foto " + produk.nama,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

