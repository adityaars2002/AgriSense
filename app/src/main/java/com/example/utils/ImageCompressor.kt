package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import kotlin.math.max

object ImageCompressor {

    private const val MAX_WIDTH = 1280
    private const val MAX_HEIGHT = 1280
    private const val JPEG_QUALITY = 85

    suspend fun compressImage(context: Context, imageUri: Uri): File = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(imageUri) ?: "image/jpeg"

        if (BuildConfig.DEBUG) {
            Log.d("DiseaseUpload", "Selected Uri: $imageUri, MIME type: $mimeType")
        }

        // 1. Copy Uri stream safely into a temporary raw cache file
        val rawTempFile = File.createTempFile("raw_leaf_", ".tmp", context.cacheDir)
        try {
            val inputStream = openInputStreamSafely(context, imageUri)
                ?: throw IOException("Unable to access the selected image. Please choose another image.")

            inputStream.use { input ->
                FileOutputStream(rawTempFile).use { output ->
                    input.copyTo(output)
                }
            }

            if (rawTempFile.length() == 0L) {
                throw IOException("The selected image file is empty or corrupted.")
            }

            if (BuildConfig.DEBUG) {
                Log.d("DiseaseUpload", "Copied image stream to raw temp file: ${rawTempFile.length()} bytes")
            }

            // 2. Decode bounds to determine dimensions and sample size
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(rawTempFile.absolutePath, options)

            val rawWidth = options.outWidth
            val rawHeight = options.outHeight
            if (rawWidth <= 0 || rawHeight <= 0) {
                throw IOException("Unsupported or corrupted image format.")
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

            // 3. Read EXIF orientation from local temporary file
            val orientation = getExifOrientation(rawTempFile.absolutePath)

            // 4. Decode sampled bitmap
            val decodeOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val sampledBitmap = BitmapFactory.decodeFile(rawTempFile.absolutePath, decodeOptions)
                ?: throw IOException("Unable to decode the selected image.")

            val orientedBitmap = rotateBitmap(sampledBitmap, orientation)
            val finalBitmap = scaleDownIfNeeded(orientedBitmap, MAX_WIDTH, MAX_HEIGHT)

            // 5. Compress to output file
            val outputDir = File(context.cacheDir, "compressed_uploads").apply { mkdirs() }
            val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "jpg"
            val outputFile = File(outputDir, "plant_image_${System.currentTimeMillis()}.$extension")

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

            if (BuildConfig.DEBUG) {
                Log.d("DiseaseUpload", "Compressed image created: filename=${outputFile.name}, size=${outputFile.length()} bytes")
            }

            outputFile
        } finally {
            if (rawTempFile.exists()) {
                rawTempFile.delete()
            }
        }
    }

    private fun openInputStreamSafely(context: Context, uri: Uri): InputStream? {
        // 1. Try ContentResolver
        try {
            val stream = context.contentResolver.openInputStream(uri)
            if (stream != null) return stream
        } catch (_: Exception) {}

        // 2. Try file path fallback if scheme is "file" or if path exists on disk
        try {
            val path = uri.path
            if (!path.isNullOrBlank()) {
                val file = File(path)
                if (file.exists() && file.canRead()) {
                    return file.inputStream()
                }
            }
        } catch (_: Exception) {}

        // 3. Try checking cacheDir for FileProvider file name
        try {
            val lastSegment = uri.lastPathSegment
            if (!lastSegment.isNullOrBlank()) {
                val cacheFile = File(context.cacheDir, lastSegment)
                if (cacheFile.exists() && cacheFile.canRead()) {
                    return cacheFile.inputStream()
                }
            }
        } catch (_: Exception) {}

        return null
    }

    fun toMultipartPart(file: File, partName: String = "image"): MultipartBody.Part {
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }

    private fun getExifOrientation(filePath: String): Int {
        return try {
            val exif = ExifInterface(filePath)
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
