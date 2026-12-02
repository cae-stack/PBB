package com.example.ayucake.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.LruCache
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val SISI_FOTO = 1200

private val cacheFoto = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
}

suspend fun muatFotoProduk(id: Int, referensi: String): Bitmap? = withContext(Dispatchers.IO) {
    val kunci = "$id:$referensi"
    cacheFoto.get(kunci)?.let { return@withContext it }
    RetrofitClient.api.fotoProduk(id, referensi).use { body ->
        val data = body.bytes()
        bacaBitmapFoto(data)?.also { cacheFoto.put(kunci, it) }
    }
}

internal fun bacaBitmapFoto(data: ByteArray): Bitmap? {
    val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(data, 0, data.size, ukuran)
    val opsi = BitmapFactory.Options().apply {
        inSampleSize = rasioSampel(maxOf(ukuran.outWidth, ukuran.outHeight), 800)
    }
    return BitmapFactory.decodeByteArray(data, 0, data.size, opsi)
}

suspend fun siapkanFotoProduk(resolver: ContentResolver, uri: Uri): ByteArray = withContext(Dispatchers.IO) {
    val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
            val sisi = maxOf(info.size.width, info.size.height)
            if (sisi > SISI_FOTO) {
                val skala = SISI_FOTO.toFloat() / sisi
                decoder.setTargetSize(
                    (info.size.width * skala).roundToInt().coerceAtLeast(1),
                    (info.size.height * skala).roundToInt().coerceAtLeast(1)
                )
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        bacaFotoLama(resolver, uri)
    }

    try {
        ByteArrayOutputStream().use { hasil ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 87, hasil)) {
                throw IOException("Foto tidak dapat disiapkan.")
            }
            val data = hasil.toByteArray()
            if (data.size > 2 * 1024 * 1024) throw IOException("Ukuran foto terlalu besar.")
            data
        }
    } finally {
        bitmap.recycle()
    }
}

private fun bacaFotoLama(resolver: ContentResolver, uri: Uri): Bitmap {
    val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, ukuran) }
    val sisi = maxOf(ukuran.outWidth, ukuran.outHeight)
    if (sisi < 1) throw IOException("Foto tidak valid.")

    val orientasi = resolver.openInputStream(uri)?.use {
        ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    }
    val opsi = BitmapFactory.Options().apply { inSampleSize = rasioSampel(sisi, SISI_FOTO) }
    val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opsi) }
        ?: throw IOException("Foto tidak dapat dibaca.")

    val putaran = when (orientasi) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    if (putaran == 0f) return bitmap
    val matriks = Matrix().apply { postRotate(putaran) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriks, true).also {
        if (it !== bitmap) bitmap.recycle()
    }
}

private fun rasioSampel(sisi: Int, batas: Int): Int {
    var sampel = 1
    while (sisi / sampel > batas * 2) sampel *= 2
    return sampel
}

