package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WorkoutShareHelper {

    fun shareWorkoutCard(
        context: Context,
        workoutTitle: String,
        durationMinutes: Int,
        totalVolumeKg: Float,
        setsCount: Int,
        userName: String,
        accentColorArgb: Int,
        isDarkTheme: Boolean
    ) {
        val file = generateShareCardPng(
            context = context,
            workoutTitle = workoutTitle,
            durationMinutes = durationMinutes,
            totalVolumeKg = totalVolumeKg,
            setsCount = setsCount,
            userName = userName,
            accentColorArgb = accentColorArgb,
            isDarkTheme = isDarkTheme
        ) ?: return

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareText = "Concluí o treino \"$workoutTitle\" no Kukina Gym: ${durationMinutes} min • ${totalVolumeKg.toInt()} kg levantados • $setsCount séries!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Partilhar treino concluído"))
        }
    }

    fun generateShareCardPng(
        context: Context,
        workoutTitle: String,
        durationMinutes: Int,
        totalVolumeKg: Float,
        setsCount: Int,
        userName: String,
        accentColorArgb: Int,
        isDarkTheme: Boolean
    ): File? = runCatching {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgTop = if (isDarkTheme) 0xFF0E1412.toInt() else 0xFFF7F8F5.toInt()
        val bgBottom = if (isDarkTheme) 0xFF192722.toInt() else 0xFFE6ECE7.toInt()
        val surfaceColor = if (isDarkTheme) 0xFF1D2B26.toInt() else 0xFFFFFFFF.toInt()
        val textPrimary = if (isDarkTheme) 0xFFF2F7F4.toInt() else 0xFF15201B.toInt()
        val textSecondary = if (isDarkTheme) 0xFFA4B8AF.toInt() else 0xFF5A6861.toInt()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), bgTop, bgBottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle accent glow circle at top right
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (accentColorArgb and 0x00FFFFFF) or 0x33000000
        }
        canvas.drawCircle(width - 140f, 180f, 340f, glowPaint)

        // Top badge
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColorArgb }
        canvas.drawRoundRect(RectF(80f, 100f, 440f, 168f), 34f, 34f, badgePaint)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isColorLight(accentColorArgb)) 0xFF142000.toInt() else 0xFFFFFFFF.toInt()
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("TREINO CONCLUÍDO", 260f, 146f, badgeTextPaint)

        // Date
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 34f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(dateStr, width - 80f, 146f, datePaint)

        // Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 76f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(workoutTitle.take(22), 80f, 340f, titlePaint)

        val userPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 40f
        }
        canvas.drawText(userName.ifBlank { "Atleta Kukina Gym" }, 80f, 410f, userPaint)

        // Stats Card
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceColor }
        canvas.drawRoundRect(RectF(80f, 520f, width - 80f, 1040f), 48f, 48f, cardPaint)

        // Accent bar
        canvas.drawRoundRect(RectF(80f, 520f, 104f, 1040f), 12f, 12f, badgePaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColorArgb
            textSize = 78f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Stat 1: Time
        canvas.drawText("TEMPO DE TREINO", 150f, 620f, labelPaint)
        canvas.drawText("$durationMinutes min", 150f, 705f, valuePaint)

        // Stat 2: Total volume
        canvas.drawText("CARGA TOTAL LEVANTADA", 150f, 800f, labelPaint)
        canvas.drawText("${totalVolumeKg.toInt()} kg", 150f, 885f, valuePaint)

        // Stat 3: Sets
        canvas.drawText("SÉRIES CONCLUÍDAS", 150f, 960f, labelPaint)
        canvas.drawText("$setsCount séries", 560f, 960f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })

        // Watermark
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Kukina Gym", 80f, height - 110f, brandPaint)

        val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 30f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("Consistência diária • Evolução real", width - 80f, height - 114f, taglinePaint)

        val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        val file = File(dir, "workout_share_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 95, out) }
        bitmap.recycle()
        file
    }.getOrNull()

    private fun isColorLight(color: Int): Boolean {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        val luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
        return luminance > 0.65
    }
}
