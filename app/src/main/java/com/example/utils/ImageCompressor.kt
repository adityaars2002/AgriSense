package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.max

object ImageCompressor {

    private const val MAX_WIDTH = 1024
    private const val MAX_HEIGHT = 1024
    private const val JPEG_QUALITY = 85

    suspend fun compressImage(context: Context, imageUri: Uri): File = withContext(Dispatchers.IO) {
        val contentResolver = context.contentResolver

        // 1. Decode bounds only to calculate sample size
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        contentResolver.openInputStream(imageUri)?.use { inputStream ->
            BitmapFactory.decodeStream(inputStream, null, options)
        } ?: throw IllegalArgumentException("Failed to open image stream")

        val rawWidth = options.outWidth
        val rawHeight = options.outHeight
        if (rawWidth <= 0 || rawHeight <= 0) {
            throw IllegalArgumentException("Invalid image dimensions")
        }

        // Calculate sample size
        var inSampleSize = 1
        val maxDimension = max(rawWidth, rawHeight)
        val targetMaxDimension = max(MAX_WIDTH, MAX_HEIGHT)
        if (maxDimension > targetMaxDimension) {
            while (maxDimension / (inSampleSize * 2) >= targetMaxDimension) {
                inSampleSize *= 2
            }
        }

        // 2. Decode bitmap with inSampleSize
        val decodeOptions = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val sampledBitmap = contentResolver.openInputStream(imageUri)?.use { inputStream ->
            BitmapFactory.decodeStream(inputStream, null, decodeOptions)
        } ?: throw IllegalArgumentException("Failed to decode sampled image")

        // 3. Read EXIF orientation & rotate
        val orientation = contentResolver.openInputStream(imageUri)?.use { inputStream ->
            getExifOrientation(inputStream)
        } ?: ExifInterface.ORIENTATION_NORMAL

        val orientedBitmap = rotateBitmap(sampledBitmap, orientation)

        // 4. Downscale precisely if still larger than target
        val finalBitmap = scaleDownIfNeeded(orientedBitmap, MAX_WIDTH, MAX_HEIGHT)

        // 5. Compress to temporary cache file
        val outputDir = File(context.cacheDir, "compressed_uploads").apply { mkdirs() }
        val outputFile = File(outputDir, "leaf_${System.currentTimeMillis()}.jpg")

        FileOutputStream(outputFile).use { outputStream ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
            outputStream.flush()
        }

        if (finalBitmap != sampledBitmap && !sampledBitmap.isRecycled) {
            sampledBitmap.recycle()
        }
        if (finalBitmap != orientedBitmap && !orientedBitmap.isRecycled) {
            orientedBitmap.recycle()
        }

        outputFile
    }

    fun toMultipartPart(file: File, partName: String = "image"): MultipartBody.Part {
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }

    private fun getExifOrientation(inputStream: InputStream): Int {
        return try {
            val exif = ExifInterface(inputStream)
            exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    private fun rotateBitmap(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return try {
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated != bitmap) bitmap.recycle()
            rotated
        } catch (_: Throwable) {
            bitmap
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxWidth && height <= maxHeight) return bitmap

        val ratio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int
        if (ratio > 1) {
            targetWidth = maxWidth
            targetHeight = (maxWidth / ratio).toInt()
        } else {
            targetHeight = maxHeight
            targetWidth = (maxHeight * ratio).toInt()
        }

        return try {
            val scaled = Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
            if (scaled != bitmap) bitmap.recycle()
            scaled
        } catch (_: Throwable) {
            bitmap
        }
    }
}
