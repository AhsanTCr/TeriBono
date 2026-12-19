package com.teribono.ahsantcr.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import java.io.ByteArrayOutputStream
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates a crisp 432x432 transparent adaptive launcher foreground PNG
 * from either a 1-2 character monogram or a geometric symbol.
 */
object LauncherIconGenerator {

    private const val SIZE_PX = 432

    fun deriveMonogram(appName: String): String {
        val words = appName.trim()
            .split(Regex("[\\s_-]+"))
            .filter { it.isNotEmpty() }
        return when {
            words.isEmpty() -> "AP"
            words.size >= 2 -> "${words[0].first()}${words[1].first()}".uppercase()
            words[0].length >= 2 -> {
                val upper = words[0].filter { it.isUpperCase() }
                if (upper.length >= 2) upper.take(2)
                else words[0].take(2).uppercase()
            }
            else -> words[0].first().uppercase()
        }
    }

    fun generateForegroundPng(
        iconType: IconType,
        monogram: String,
        symbol: IconSymbol,
        foregroundHex: String
    ): ByteArray {
        val bitmap = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val fgColor = parseColorSafe(foregroundHex, Color.parseColor("#4F46E5"))

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fgColor
            style = Paint.Style.FILL
        }

        val cx = SIZE_PX / 2f
        val cy = SIZE_PX / 2f

        when (iconType) {
            IconType.MONOGRAM -> {
                val text = monogram.trim().uppercase().take(2).ifBlank { "AP" }
                paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = if (text.length == 1) 186f else 148f
                val fontMetrics = paint.fontMetrics
                val baseline = cy - (fontMetrics.ascent + fontMetrics.descent) / 2f
                canvas.drawText(text, cx, baseline, paint)
            }
            IconType.SYMBOL -> drawSymbol(canvas, symbol, cx, cy, 92f, paint)
        }

        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        bitmap.recycle()
        return out.toByteArray()
    }

    private fun drawSymbol(
        canvas: Canvas,
        symbol: IconSymbol,
        cx: Float,
        cy: Float,
        r: Float,
        paint: Paint
    ) {
        when (symbol) {
            IconSymbol.BOLT -> {
                val p = Path().apply {
                    moveTo(cx + r * 0.14f, cy - r * 0.95f)
                    lineTo(cx - r * 0.62f, cy + r * 0.08f)
                    lineTo(cx - r * 0.05f, cy + r * 0.08f)
                    lineTo(cx - r * 0.18f, cy + r * 0.95f)
                    lineTo(cx + r * 0.62f, cy - r * 0.12f)
                    lineTo(cx + r * 0.06f, cy - r * 0.12f)
                    close()
                }
                canvas.drawPath(p, paint)
            }
            IconSymbol.STAR -> {
                val p = Path()
                for (i in 0 until 10) {
                    val radius = if (i % 2 == 0) r * 0.96f else r * 0.42f
                    val angle = Math.toRadians((i * 36 - 90).toDouble())
                    val x = cx + (radius * cos(angle)).toFloat()
                    val y = cy + (radius * sin(angle)).toFloat()
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                canvas.drawPath(p, paint)
            }
            IconSymbol.HEART -> {
                val p = Path().apply {
                    moveTo(cx, cy + r * 0.85f)
                    cubicTo(cx - r * 1.15f, cy + r * 0.15f, cx - r * 0.95f, cy - r * 0.85f, cx, cy - r * 0.28f)
                    cubicTo(cx + r * 0.95f, cy - r * 0.85f, cx + r * 1.15f, cy + r * 0.15f, cx, cy + r * 0.85f)
                    close()
                }
                canvas.drawPath(p, paint)
            }
            IconSymbol.WALLET -> {
                val rect = RectF(cx - r * 0.88f, cy - r * 0.62f, cx + r * 0.88f, cy + r * 0.62f)
                canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, paint)
                val cutout = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.TRANSPARENT
                    xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
                }
                canvas.drawCircle(cx + r * 0.44f, cy, r * 0.15f, cutout)
            }
            IconSymbol.COMPASS -> {
                val stroke = Paint(paint).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = r * 0.16f
                }
                canvas.drawCircle(cx, cy, r * 0.82f, stroke)
                val needle = Path().apply {
                    moveTo(cx + r * 0.40f, cy - r * 0.40f)
                    lineTo(cx + r * 0.12f, cy + r * 0.12f)
                    lineTo(cx - r * 0.40f, cy + r * 0.40f)
                    lineTo(cx - r * 0.12f, cy - r * 0.12f)
                    close()
                }
                canvas.drawPath(needle, paint)
            }
            IconSymbol.NOTES -> {
                val rect = RectF(cx - r * 0.68f, cy - r * 0.86f, cx + r * 0.68f, cy + r * 0.86f)
                canvas.drawRoundRect(rect, r * 0.2f, r * 0.2f, paint)
                val cutout = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.TRANSPARENT
                    xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
                    style = Paint.Style.STROKE
                    strokeWidth = r * 0.12f
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(cx - r * 0.36f, cy - r * 0.34f, cx + r * 0.36f, cy - r * 0.34f, cutout)
                canvas.drawLine(cx - r * 0.36f, cy, cx + r * 0.36f, cy, cutout)
                canvas.drawLine(cx - r * 0.36f, cy + r * 0.34f, cx + r * 0.14f, cy + r * 0.34f, cutout)
            }
            IconSymbol.SHIELD -> {
                val p = Path().apply {
                    moveTo(cx, cy - r * 0.92f)
                    lineTo(cx + r * 0.78f, cy - r * 0.56f)
                    quadTo(cx + r * 0.78f, cy + r * 0.36f, cx, cy + r * 0.92f)
                    quadTo(cx - r * 0.78f, cy + r * 0.36f, cx - r * 0.78f, cy - r * 0.56f)
                    close()
                }
                canvas.drawPath(p, paint)
            }
            IconSymbol.CODE -> {
                val stroke = Paint(paint).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = r * 0.19f
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                }
                val left = Path().apply {
                    moveTo(cx - r * 0.32f, cy - r * 0.44f)
                    lineTo(cx - r * 0.78f, cy)
                    lineTo(cx - r * 0.32f, cy + r * 0.44f)
                }
                val right = Path().apply {
                    moveTo(cx + r * 0.32f, cy - r * 0.44f)
                    lineTo(cx + r * 0.78f, cy)
                    lineTo(cx + r * 0.32f, cy + r * 0.44f)
                }
                canvas.drawPath(left, stroke)
                canvas.drawPath(right, stroke)
                canvas.drawLine(cx + r * 0.12f, cy - r * 0.58f, cx - r * 0.12f, cy + r * 0.58f, stroke)
            }
            IconSymbol.ROCKET -> {
                val body = Path().apply {
                    moveTo(cx, cy - r * 0.96f)
                    quadTo(cx + r * 0.56f, cy - r * 0.36f, cx + r * 0.38f, cy + r * 0.44f)
                    lineTo(cx - r * 0.38f, cy + r * 0.44f)
                    quadTo(cx - r * 0.56f, cy - r * 0.36f, cx, cy - r * 0.96f)
                    close()
                }
                val leftFin = Path().apply {
                    moveTo(cx - r * 0.34f, cy + r * 0.08f)
                    lineTo(cx - r * 0.72f, cy + r * 0.58f)
                    lineTo(cx - r * 0.32f, cy + r * 0.44f)
                    close()
                }
                val rightFin = Path().apply {
                    moveTo(cx + r * 0.34f, cy + r * 0.08f)
                    lineTo(cx + r * 0.72f, cy + r * 0.58f)
                    lineTo(cx + r * 0.32f, cy + r * 0.44f)
                    close()
                }
                val exhaust = Path().apply {
                    moveTo(cx - r * 0.18f, cy + r * 0.52f)
                    lineTo(cx, cy + r * 0.94f)
                    lineTo(cx + r * 0.18f, cy + r * 0.52f)
                    close()
                }
                canvas.drawPath(body, paint)
                canvas.drawPath(leftFin, paint)
                canvas.drawPath(rightFin, paint)
                canvas.drawPath(exhaust, paint)
                val cutout = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.TRANSPARENT
                    xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
                }
                canvas.drawCircle(cx, cy - r * 0.18f, r * 0.18f, cutout)
            }
            IconSymbol.FLAME -> {
                val outer = Path().apply {
                    moveTo(cx, cy - r * 0.96f)
                    cubicTo(cx + r * 0.25f, cy - r * 0.46f, cx + r * 0.88f, cy - r * 0.12f, cx + r * 0.72f, cy + r * 0.42f)
                    cubicTo(cx + r * 0.58f, cy + r * 0.88f, cx - r * 0.58f, cy + r * 0.88f, cx - r * 0.72f, cy + r * 0.42f)
                    cubicTo(cx - r * 0.88f, cy - r * 0.12f, cx - r * 0.26f, cy - r * 0.42f, cx, cy - r * 0.96f)
                    close()
                }
                canvas.drawPath(outer, paint)
                val cutout = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.TRANSPARENT
                    xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
                }
                val inner = Path().apply {
                    moveTo(cx, cy + r * 0.04f)
                    cubicTo(cx + r * 0.34f, cy + r * 0.28f, cx + r * 0.30f, cy + r * 0.70f, cx, cy + r * 0.72f)
                    cubicTo(cx - r * 0.30f, cy + r * 0.70f, cx - r * 0.34f, cy + r * 0.28f, cx, cy + r * 0.04f)
                    close()
                }
                canvas.drawPath(inner, cutout)
            }
        }
    }

    private fun parseColorSafe(hex: String, fallback: Int): Int {
        val cleaned = hex.trim().uppercase().removePrefix("#").removePrefix("0XFF")
        if (!cleaned.matches(Regex("^[0-9A-F]{6}$"))) return fallback
        return runCatching { Color.parseColor("#$cleaned") }.getOrDefault(fallback)
    }
}
