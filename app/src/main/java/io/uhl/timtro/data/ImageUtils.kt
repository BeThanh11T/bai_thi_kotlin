package io.uhl.timtro.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream

object ImageUtils {

    /**
     * Đọc ảnh thật từ thư viện điện thoại, thu nhỏ tối đa 720px và nén JPEG để đồng bộ
     * trực tiếp qua Cloud Firestore & Firebase Storage giữa các thiết bị.
     */
    fun uriToCompressedBase64(context: Context, uri: Uri, maxDimension: Int = 720): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            if (original == null) return null

            val ratio = minOf(
                maxDimension.toFloat() / original.width.toFloat(),
                maxDimension.toFloat() / original.height.toFloat(),
                1.0f
            )
            val width = (original.width * ratio).toInt().coerceAtLeast(1)
            val height = (original.height * ratio).toInt().coerceAtLeast(1)
            val resized = Bitmap.createScaledBitmap(original, width, height, true)
            bitmapToBase64(resized, quality = 72)
        } catch (e: Exception) {
            null
        }
    }

    fun bitmapToBase64(bitmap: Bitmap, quality: Int = 75): String {
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
        return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
    }

    fun base64ToImageBitmap(base64Str: String): ImageBitmap? {
        if (base64Str.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64Str, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            bmp?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
}
