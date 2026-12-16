package com.castellano.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.core.content.res.ResourcesCompat
import kotlin.math.ceil

/**
 * Draws a word in the theme's heading font as a picture. A widget's text is drawn by the
 * launcher, which can't load this app's fonts, so the pixel lettering travels as an image.
 */
object Lettering {
    /** [heightDp] is the line height; the text is sized so its letters fill it. */
    fun draw(context: Context, text: String, font: Int, heightDp: Float, color: Int): Bitmap {
        val density = context.resources.displayMetrics.density
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = runCatching { ResourcesCompat.getFont(context, font) }.getOrNull()
            this.color = color
            textSize = 100f
        }
        // Size to the letters themselves (cap top to descender), not the font's padded line.
        val bounds = android.graphics.Rect().also { paint.getTextBounds("ÁÉgjy¡¿", 0, 7, it) }
        val target = heightDp * density
        paint.textSize = 100f * target / bounds.height().coerceAtLeast(1)
        val b2 = android.graphics.Rect().also { paint.getTextBounds("ÁÉgjy¡¿", 0, 7, it) }
        val w = ceil(paint.measureText(text)).toInt().coerceAtLeast(1)
        val h = ceil(target).toInt().coerceAtLeast(1)
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
            Canvas(it).drawText(text, 0f, -b2.top.toFloat(), paint)
        }
    }
}
