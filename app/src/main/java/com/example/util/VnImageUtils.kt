package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

/**
 * Zero-permission image compression & data-URL decoding utilities for Firestore profile media.
 * Enforces compact JPEG sizes well inside Firestore rules limits:
 *  - avatarDataUrl <= 120,000 chars (target 160x160 <= 115,000 chars)
 *  - bannerDataUrl <= 250,000 chars (target 640x260 <= 240,000 chars)
 */
object VnImageUtils {
    private const val MAX_AVATAR_CHARS = 115_000
    private const val MAX_BANNER_CHARS = 240_000

    private val bitmapCache = object : LruCache<String, ImageBitmap>(40) {}

    suspend fun compressUriToAvatarDataUrl(context: Context, uri: Uri): String? =
        compressUriToDataUrl(
            context = context,
            uri = uri,
            targetW = 160,
            targetH = 160,
            maxChars = MAX_AVATAR_CHARS
        )

    suspend fun compressUriToBannerDataUrl(context: Context, uri: Uri): String? =
        compressUriToDataUrl(
            context = context,
            uri = uri,
            targetW = 640,
            targetH = 260,
            maxChars = MAX_BANNER_CHARS
        )

    private suspend fun compressUriToDataUrl(
        context: Context,
        uri: Uri,
        targetW: Int,
        targetH: Int,
        maxChars: Int
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            val maxReq = max(targetW, targetH) * 2
            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > maxReq || (bounds.outHeight / sampleSize) > maxReq) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@runCatching null

            val oriented = applyExifOrientation(context, uri, raw)
            val cropped = centerCropScale(oriented, targetW, targetH)
            if (oriented !== raw && !raw.isRecycled) raw.recycle()
            if (cropped !== oriented && !oriented.isRecycled) oriented.recycle()

            val qualities = listOf(82, 72, 62, 50, 38)
            var result: String? = null
            for (q in qualities) {
                val out = ByteArrayOutputStream()
                cropped.compress(Bitmap.CompressFormat.JPEG, q, out)
                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                val dataUrl = "data:image/jpeg;base64,$b64"
                if (dataUrl.length <= maxChars) {
                    result = dataUrl
                    break
                }
            }
            if (!cropped.isRecycled) cropped.recycle()
            result
        }.getOrNull()
    }

    private fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    private fun centerCropScale(src: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val srcRatio = src.width.toFloat() / src.height.toFloat()
        val dstRatio = targetW.toFloat() / targetH.toFloat()
        val srcRect = if (srcRatio > dstRatio) {
            val cropW = (src.height * dstRatio).toInt()
            val left = (src.width - cropW) / 2
            Rect(left, 0, left + cropW, src.height)
        } else {
            val cropH = (src.width / dstRatio).toInt()
            val top = (src.height - cropH) / 2
            Rect(0, top, src.width, top + cropH)
        }
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        canvas.drawBitmap(src, srcRect, Rect(0, 0, targetW, targetH), paint)
        return out
    }

    fun decodeDataUrlBitmap(dataUrl: String?): Bitmap? {
        if (dataUrl.isNullOrBlank() || !dataUrl.startsWith("data:image/")) return null
        val commaIndex = dataUrl.indexOf(',')
        if (commaIndex <= 0 || commaIndex >= dataUrl.length - 1) return null
        return runCatching {
            val bytes = Base64.decode(dataUrl.substring(commaIndex + 1), Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    fun getOrDecodeImageBitmap(dataUrl: String?): ImageBitmap? {
        if (dataUrl.isNullOrBlank() || !dataUrl.startsWith("data:image/")) return null
        val key = "${dataUrl.length}_${dataUrl.hashCode()}"
        bitmapCache.get(key)?.let { return it }
        val bmp = decodeDataUrlBitmap(dataUrl) ?: return null
        val img = bmp.asImageBitmap()
        bitmapCache.put(key, img)
        return img
    }
}

@Composable
fun rememberDataUrlImageBitmap(dataUrl: String?): ImageBitmap? {
    return remember(dataUrl) {
        VnImageUtils.getOrDecodeImageBitmap(dataUrl)
    }
}
