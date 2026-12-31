package com.example.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class NexoraWallpaperManager(private val context: Context) {

    private val customWallpaperFile: File
        get() = File(context.filesDir, "nexora_custom_wallpaper.jpg")

    suspend fun savePickedWallpaper(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                val bytes = input.readBytes()
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)

                // Downsample safely for budget Android 10 low-RAM memory usage
                val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, 1080, 2400)
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                    ?: return@withContext null

                FileOutputStream(customWallpaperFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                bitmap.recycle()
                customWallpaperFile.absolutePath
            }
        }.getOrNull()
    }

    suspend fun loadCustomWallpaperBitmap(path: String): Bitmap? = withContext(Dispatchers.IO) {
        val targetFile = if (path.isNotBlank()) File(path) else customWallpaperFile
        if (!targetFile.exists()) return@withContext null
        runCatching {
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.RGB_565 }
            BitmapFactory.decodeFile(targetFile.absolutePath, opts)
        }.getOrNull()
    }

    suspend fun applyCustomWallpaperToSystem(path: String): Boolean = withContext(Dispatchers.IO) {
        val bitmap = loadCustomWallpaperBitmap(path) ?: return@withContext false
        runCatching {
            val sysMgr = WallpaperManager.getInstance(context)
            sysMgr.setBitmap(bitmap)
            true
        }.getOrDefault(false)
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
