package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream

/**
 * Stores user-picked explanatory images inside private app storage (filesDir/habit_images)
 * so Photo Picker URIs never expire and zero external storage permissions are required.
 */
object HabitImageStorage {
    private const val DIR_NAME = "habit_images"
    private const val MAX_SAVED_DIMENSION = 1440

    fun copyPickedImageToInternal(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, MAX_SAVED_DIMENSION)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return null

            val dir = File(context.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "habit_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }
            decoded.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun loadImageBitmap(path: String, maxDimension: Int = 1080): ImageBitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
        }.getOrNull()
    }

    fun deleteImageFile(context: Context, path: String) {
        if (path.isBlank()) return
        runCatching {
            val dir = File(context.filesDir, DIR_NAME).canonicalFile
            val target = File(path).canonicalFile
            if (target.path.startsWith(dir.path) && target.exists()) {
                target.delete()
            }
        }
    }

    fun deleteAllImages(context: Context) {
        runCatching {
            val dir = File(context.filesDir, DIR_NAME)
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        var w = width
        var h = height
        while (w > maxDim * 2 || h > maxDim * 2) {
            w /= 2
            h /= 2
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
