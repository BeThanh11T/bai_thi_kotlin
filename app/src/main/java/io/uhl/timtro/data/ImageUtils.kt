package io.uhl.timtro.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream

object ImageUtils {

    /**
     * Đọc ảnh từ thư viện máy, thu nhỏ tối đa 720px và nén JPEG để vừa lưu được lên
     * Firebase Storage vừa lưu trực tiếp được vào Cloud Firestore (miễn phí trên gói Spark).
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

    /**
     * Tạo ảnh thẻ sinh viên mẫu rõ nét để test nhanh luồng upload thẻ SV chờ Admin duyệt
     */
    fun generateSampleStudentCardBase64(
        studentName: String,
        studentCode: String,
        universityName: String
    ): String {
        val width = 640
        val height = 400
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Nền thẻ sinh viên
        paint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            Color.parseColor("#1A4D8C"),
            Color.parseColor("#0D2B52"),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 28f, 28f, paint)
        paint.shader = null

        // Dải tiêu đề trên
        paint.color = Color.parseColor("#F5B041")
        canvas.drawRect(0f, 108f, width.toFloat(), 116f, paint)

        paint.color = Color.WHITE
        paint.textSize = 23f
        paint.isFakeBoldText = true
        canvas.drawText(universityName.uppercase().take(34), 28f, 58f, paint)

        paint.textSize = 19f
        paint.color = Color.parseColor("#AED6F1")
        canvas.drawText("THẺ SINH VIÊN / STUDENT ID CARD", 28f, 90f, paint)

        // Khung ảnh chân dung SV
        paint.color = Color.parseColor("#D6EAF8")
        canvas.drawRoundRect(RectF(32f, 140f, 190f, 340f), 16f, 16f, paint)
        paint.color = Color.parseColor("#2E86C1")
        canvas.drawCircle(111f, 205f, 36f, paint)
        canvas.drawRoundRect(RectF(61f, 252f, 161f, 328f), 28f, 28f, paint)

        // Thông tin sinh viên
        paint.color = Color.WHITE
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("Họ tên: ${studentName.ifBlank { "Nguyễn Văn An" }}", 216f, 185f, paint)

        paint.textSize = 23f
        paint.color = Color.parseColor("#F9E79F")
        canvas.drawText("MSSV: ${studentCode.ifBlank { "UHL2024089" }}", 216f, 232f, paint)

        paint.textSize = 19f
        paint.isFakeBoldText = false
        paint.color = Color.parseColor("#EBF5FB")
        canvas.drawText("Khoa: Công nghệ thông tin", 216f, 276f, paint)
        canvas.drawText("Khóa: 2023 - 2027 • Chính quy", 216f, 314f, paint)

        return bitmapToBase64(bmp, quality = 80)
    }

    /**
     * Tạo ảnh minh họa phòng trọ trực quan khi người dùng bấm thêm nhanh ảnh phòng mẫu
     */
    fun generateSampleRoomPhotoBase64(roomTitle: String, paletteIndex: Int): String {
        val width = 640
        val height = 420
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val colors = listOf(
            Color.parseColor("#1B4F72") to Color.parseColor("#2E86C1"),
            Color.parseColor("#145A32") to Color.parseColor("#27AE60"),
            Color.parseColor("#6E2C00") to Color.parseColor("#D35400"),
            Color.parseColor("#4A235A") to Color.parseColor("#8E44AD")
        )
        val pair = colors[paletteIndex.mod(colors.size)]
        paint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            pair.first, pair.second, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        // Vẽ nội thất phòng trọ cách điệu (cửa sổ, giường, bàn học)
        paint.color = Color.parseColor("#33FFFFFF")
        canvas.drawRoundRect(RectF(50f, 50f, 240f, 200f), 12f, 12f, paint)
        canvas.drawRoundRect(RectF(280f, 180f, 590f, 310f), 16f, 16f, paint)

        paint.color = Color.WHITE
        paint.textSize = 28f
        paint.isFakeBoldText = true
        canvas.drawText(roomTitle.take(28), 40f, 365f, paint)

        return bitmapToBase64(bmp, quality = 78)
    }
}
