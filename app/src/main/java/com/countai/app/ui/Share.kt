package com.countai.app.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import com.countai.app.count.CountSession
import java.io.File

/** The counted photo with its final marks drawn on, as a picture to save or send. */
object Marked {
    private const val AMBER = 0xFFFFB020.toInt()
    private const val INK = 0xFF16181C.toInt()

    /** Draws the current session's marks on a copy of [photo], scaled so the long side is at most [maxSide]. */
    fun render(photo: ImageBitmap, maxSide: Int, square: Boolean = false): Bitmap {
        val src = photo.asAndroidBitmap()
        val side = minOf(src.width, src.height)
        val crop = if (square) Bitmap.createBitmap(src, (src.width - side) / 2, (src.height - side) / 2, side, side) else src
        val ox = if (square) (src.width - side) / 2f else 0f
        val oy = if (square) (src.height - side) / 2f else 0f
        val scale = minOf(1f, maxSide.toFloat() / maxOf(crop.width, crop.height))
        val out = Bitmap.createScaledBitmap(crop, (crop.width * scale).toInt().coerceAtLeast(1), (crop.height * scale).toInt().coerceAtLeast(1), true)
            .copy(Bitmap.Config.ARGB_8888, true)
        val cv = Canvas(out)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AMBER }
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK }
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE }
        val minR = maxOf(2f, out.width / 160f)
        val maxR = maxOf(3f, out.width / 45f)
        fun dot(x: Float, y: Float, r: Float, sure: Boolean) {
            val px = (x - ox) * scale
            val py = (y - oy) * scale
            if (px < 0 || py < 0 || px > out.width || py > out.height) return
            if (sure) {
                cv.drawCircle(px, py, r + r * 0.18f, edge)
                cv.drawCircle(px, py, r, fill)
            } else {
                ring.strokeWidth = r * 0.3f
                cv.drawCircle(px, py, r, ring)
            }
        }
        CountSession.dets.forEachIndexed { i, d ->
            if (i in CountSession.removed) return@forEachIndexed
            dot(d.x, d.y, (minOf(d.w, d.h) * scale * 0.28f).coerceIn(minR, maxR), !CountSession.unsure(i))
        }
        CountSession.added.forEach { dot(it.x, it.y, (maxR + minR) / 2f, true) }
        return out
    }

    /** Sends the marked photo and [text] to another app: WhatsApp, Telegram, SMS. */
    fun shareCount(context: Context, text: String) {
        val photo = CountSession.photo
        if (photo == null) {
            shareText(context, text)
            return
        }
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File(dir, "countai-share.jpg")
        file.outputStream().use { render(photo, 1600).compress(Bitmap.CompressFormat.JPEG, 90, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.photos", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, null))
    }

    fun shareText(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
        context.startActivity(Intent.createChooser(send, null))
    }
}
