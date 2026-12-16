package com.example.ui.util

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
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.AchievementShareCard
import com.example.ui.theme.AppStrings
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.NavySurfaceDark
import com.example.ui.theme.NavySurfaceRaised
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import java.io.File
import java.io.FileOutputStream

object AchievementCardRenderer {

  fun renderAndGetShareUri(context: Context, card: AchievementShareCard): Uri? {
    return try {
      val width = 1080
      val height = 1350
      val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)

      val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
          0f, 0f, 0f, height.toFloat(),
          intArrayOf(
            DeepNavy.toArgb(),
            NavySurfaceRaised.toArgb(),
            NavySurfaceDark.toArgb()
          ),
          null,
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

      val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = AntiqueGold.toArgb()
      }
      canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 44f, 44f, borderPaint)

      val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AntiqueGold.copy(alpha = 0.16f).toArgb()
      }
      canvas.drawRoundRect(RectF(240f, 110f, width - 240f, 185f), 40f, 40f, pillPaint)

      val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = GoldOnDark.toArgb()
        textSize = 36f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(AppStrings.get(context, R.string.card_renderer_brand), width / 2f, 160f, brandPaint)

      val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NavySurfaceRaised.toArgb() }
      canvas.drawCircle(width / 2f, 390f, 130f, badgeBgPaint)
      canvas.drawCircle(width / 2f, 390f, 130f, borderPaint)

      val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 110f
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(card.badgeIcon.ifBlank { "⚖️" }, width / 2f, 428f, emojiPaint)

      // Accessible Antique Gold chip behind Deep Navy text (5.67:1 contrast)
      val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AntiqueGold.toArgb() }
      canvas.drawRoundRect(RectF(270f, 560f, width - 270f, 636f), 38f, 38f, chipPaint)
      val chipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DeepNavy.toArgb()
        textSize = 38f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(card.scoreOrPoints, width / 2f, 612f, chipTextPaint)

      val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = WarmIvory.toArgb()
        textSize = 58f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
      }
      val titleLayout = StaticLayout.Builder
        .obtain(card.achievementTitle, 0, card.achievementTitle.length, titlePaint, width - 180)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setMaxLines(3)
        .build()
      canvas.save()
      canvas.translate(90f, 690f)
      titleLayout.draw(canvas)
      canvas.restore()

      val descPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = WarmIvoryMuted.toArgb()
        textSize = 36f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
      }
      val descLayout = StaticLayout.Builder
        .obtain(card.achievementDesc, 0, card.achievementDesc.length, descPaint, width - 200)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setMaxLines(4)
        .build()
      canvas.save()
      canvas.translate(100f, 890f)
      descLayout.draw(canvas)
      canvas.restore()

      val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NavySurfaceDark.toArgb() }
      canvas.drawRoundRect(RectF(96f, 1100f, width - 96f, 1250f), 28f, 28f, footerPaint)

      val playerNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = WarmIvory.toArgb()
        textSize = 40f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText("${card.playerDisplayName} (${card.playerGamerTag})", width / 2f, 1166f, playerNamePaint)

      val urlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = GoldOnDark.toArgb()
        textSize = 28f
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(card.shareUrl, width / 2f, 1218f, urlPaint)

      val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
      val file = File(dir, "ms_attorney_achievement.png")
      FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
      }
      bitmap.recycle()

      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (_: Exception) {
      null
    }
  }

  fun launchShareCardWithImage(context: Context, card: AchievementShareCard, caption: String): Boolean {
    val imageUri = renderAndGetShareUri(context, card)
    val intent = Intent(Intent.ACTION_SEND).apply {
      if (imageUri != null) {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, imageUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      } else {
        type = "text/plain"
      }
      putExtra(Intent.EXTRA_SUBJECT, AppStrings.get(context, R.string.card_renderer_subject, card.achievementTitle))
      putExtra(Intent.EXTRA_TEXT, "$caption\n\n${card.shareUrl}")
    }
    return runCatching {
      context.startActivity(Intent.createChooser(intent, AppStrings.get(context, R.string.card_renderer_chooser)))
      true
    }.getOrDefault(false)
  }
}
