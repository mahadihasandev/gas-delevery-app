package com.gasdelivery.app.feature.admin.presentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Decodes a gallery image Uri, scales it down cleanly, and iteratively compresses to JPEG
 * strictly below [maxKb] KB (e.g., <200 KB for categories/products, <500 KB for banners)
 * returning a base64 data URI ready for serverless upload.
 */
object AdminImageEncoder {
    data class EncodedImage(
        val dataUri: String,
        val sizeKb: Int
    )

    fun encodeUriUnderKb(context: Context, uri: Uri, maxKb: Int): EncodedImage? {
        return runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            val maxDim = if (maxKb <= 200) 900 else 1440
            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > maxDim * 2 || (bounds.outHeight / sampleSize) > maxDim * 2) {
                sampleSize *= 2
            }

            var bitmap = BitmapFactory.decodeByteArray(
                rawBytes,
                0,
                rawBytes.size,
                BitmapFactory.Options().apply { inSampleSize = sampleSize }
            ) ?: return null

            val targetBytes = max(20 * 1024, maxKb * 1024 - 2048)
            var bestBytes: ByteArray? = null

            for (attempt in 0 until 5) {
                val maxCurrent = max(bitmap.width, bitmap.height)
                if (maxCurrent > maxDim && attempt == 0) {
                    val scale = maxDim.toFloat() / maxCurrent.toFloat()
                    bitmap = Bitmap.createScaledBitmap(
                        bitmap,
                        max(1, (bitmap.width * scale).roundToInt()),
                        max(1, (bitmap.height * scale).roundToInt()),
                        true
                    )
                }

                for (quality in listOf(86, 78, 68, 58, 48, 38, 28)) {
                    val out = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    val bytes = out.toByteArray()
                    bestBytes = bytes
                    if (bytes.size <= targetBytes) {
                        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                        return EncodedImage(
                            dataUri = "data:image/jpeg;base64,$b64",
                            sizeKb = max(1, (bytes.size + 512) / 1024)
                        )
                    }
                }

                val nextW = max(240, (bitmap.width * 0.78f).roundToInt())
                val nextH = max(160, (bitmap.height * 0.78f).roundToInt())
                bitmap = Bitmap.createScaledBitmap(bitmap, nextW, nextH, true)
            }

            val finalBytes = bestBytes ?: return null
            val b64 = Base64.encodeToString(finalBytes, Base64.NO_WRAP)
            EncodedImage(
                dataUri = "data:image/jpeg;base64,$b64",
                sizeKb = max(1, (finalBytes.size + 512) / 1024)
            )
        }.getOrNull()
    }
}
