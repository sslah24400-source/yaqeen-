package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

fun isAllowedBrandImageInput(value: String): Boolean {
    val clean = value.trim()
    if (clean.isEmpty()) return true
    val lower = clean.lowercase()
    return lower.startsWith("https://") ||
        lower.startsWith("http://") ||
        lower.startsWith("data:image/jpeg;base64,") ||
        lower.startsWith("data:image/png;base64,") ||
        lower.startsWith("data:image/webp;base64,")
}

suspend fun encodePickedImageToDataUrl(
    context: Context,
    uri: Uri,
    maxDimensionPx: Int,
    maxBase64Length: Int
): String? = withContext(Dispatchers.IO) {
    try {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) return@withContext null

        var sampleSize = 1
        while (rawW / sampleSize > maxDimensionPx * 2 || rawH / sampleSize > maxDimensionPx * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@withContext null

        val maxSide = maxOf(decoded.width, decoded.height)
        val scaled = if (maxSide > maxDimensionPx) {
            val scale = maxDimensionPx.toFloat() / maxSide.toFloat()
            val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val baos = ByteArrayOutputStream()
        var quality = 82
        var result: String? = null
        while (quality >= 40) {
            baos.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            val candidate = "data:image/jpeg;base64,$encoded"
            if (candidate.length <= maxBase64Length) {
                result = candidate
                break
            }
            quality -= 12
        }
        scaled.recycle()
        result
    } catch (_: Exception) {
        null
    }
}

private fun decodeDataUrlToImageBitmap(dataUrl: String): ImageBitmap? {
    return try {
        val commaIdx = dataUrl.indexOf("base64,")
        if (commaIdx == -1) return null
        val base64Part = dataUrl.substring(commaIdx + 7)
        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@Composable
fun DynamicBrandImage(
    imageSource: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable () -> Unit
) {
    val clean = imageSource.trim()
    when {
        clean.isBlank() -> fallback()
        clean.startsWith("data:image/", ignoreCase = true) -> {
            val bitmap = remember(clean) { decodeDataUrlToImageBitmap(clean) }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = modifier
                )
            } else {
                fallback()
            }
        }
        clean.startsWith("http://", ignoreCase = true) ||
            clean.startsWith("https://", ignoreCase = true) -> {
            AsyncImage(
                model = clean,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        else -> fallback()
    }
}
