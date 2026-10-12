package com.baris.musicdownloader.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.min

object ImageUtils {

    fun cropCenterSquareAndScale(source: Bitmap, targetSize: Int = 300): Bitmap {
        val width = source.width
        val height = source.height
        val minDim = min(width, height)

        val x = (width - minDim) / 2
        val y = (height - minDim) / 2

        val square = Bitmap.createBitmap(source, x, y, minDim, minDim)
        return if (minDim != targetSize) {
            Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
        } else {
            square
        }
    }

    fun downloadAndProcessThumbnail(videoId: String, outputFile: File): Boolean {
        // Try high quality first, fallback to standard hqdefault
        val candidateUrls = listOf(
            "https://i.ytimg.com/vi/$videoId/maxresdefault.jpg",
            "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
        )

        for (candidate in candidateUrls) {
            try {
                val url = URL(candidate)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                    requestMethod = "GET"
                }

                if (conn.responseCode == 200) {
                    val rawBitmap = conn.inputStream.use { BitmapFactory.decodeStream(it) }
                    if (rawBitmap != null) {
                        val processed = cropCenterSquareAndScale(rawBitmap, 300)
                        FileOutputStream(outputFile).use { out ->
                            processed.compress(Bitmap.CompressFormat.JPEG, 90, out)
                        }
                        return true
                    }
                }
            } catch (_: Exception) {
                // Try next candidate
            }
        }
        return false
    }

    fun processLocalImage(inputFile: File, outputFile: File): Boolean {
        return try {
            val bitmap = BitmapFactory.decodeFile(inputFile.absolutePath) ?: return false
            val processed = cropCenterSquareAndScale(bitmap, 300)
            FileOutputStream(outputFile).use { out ->
                processed.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
