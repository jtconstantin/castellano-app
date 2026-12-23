package com.castellano.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.edit
import com.castellano.R
import com.castellano.widget.SpanishWidget

/**
 * Colours and fonts, taken from the retro launcher's theme when it shares one (its
 * ThemeShare sends them whenever you change Settings > Look). Olive until then.
 */
data class Look(
    val header: Int = 0xFF353F27.toInt(),
    val headerText: Int = 0xFFF2EBD3.toInt(),
    val headerDim: Int = 0xFFC7CDB0.toInt(),
    val pane: Int = 0xFFF4EED3.toInt(),
    val desk: Int = 0xFFD2BE98.toInt(),
    val ink: Int = 0xFF2B2117.toInt(),
    val dim: Int = 0xFF4F4130.toInt(),
    val accent: Int = 0xFF4E6B2E.toInt(),
    val outline: Int = 0xFF353F27.toInt(),
    val headFont: String = "Jersey 10",
    val bodyFont: String = "IBM Plex Sans",
) {
    /** The big button: the accent, unless the theme's accent is too close to the box colour to read. */
    val buttonFill get() = if (contrast(accent, pane) >= 3.0) accent else header
    /** The theme's own colours first. Pinstripe's black and gray both fail on its green, so then white or black. */
    val buttonText get() = listOf(pane, headerText).firstOrNull { contrast(it, buttonFill) >= 4.5 }
        ?: listOf(Color.WHITE, Color.BLACK).maxBy { contrast(it, buttonFill) }

    /** Links like "listen": the accent where it reads well on the box, else the ink. */
    val accentText get() = if (contrast(accent, pane) >= 4.5) accent else ink

    val headRes get() = HeadFonts[headFont] ?: R.font.jersey10
    val bodyRes get() = BodyFonts[bodyFont] ?: R.font.plex_sans

    companion object {
        /** The launcher's font lists, by the names its Settings > Look uses. */
        val HeadFonts = mapOf(
            "Jersey 10" to R.font.jersey10, "VT323" to R.font.vt323, "Micro 5" to R.font.micro5,
            "Handjet" to R.font.handjet, "W95FA" to R.font.w95fa,
        )
        val BodyFonts = mapOf(
            "IBM Plex Sans" to R.font.plex_sans, "IBM Plex Mono" to R.font.plex_mono,
            "Atkinson Hyperlegible" to R.font.atkinson, "VT323" to R.font.vt323, "W95FA" to R.font.w95fa,
        )

        /** What's on screen now. Compose reads it, so the app recolours the moment it changes. */
        val current = mutableStateOf(Look())

        private fun sp(c: Context) = c.applicationContext.getSharedPreferences("look", Context.MODE_PRIVATE)

        fun load(c: Context): Look {
            val sp = sp(c)
            val d = Look()
            fun col(k: String, def: Int) = sp.getInt(k, def)
            return Look(
                col("header", d.header), col("headerText", d.headerText), col("headerDim", d.headerDim),
                col("pane", d.pane), col("desk", d.desk), col("ink", d.ink), col("dim", d.dim),
                col("accent", d.accent), col("outline", d.outline),
                sp.getString("headFont", d.headFont)!!, sp.getString("bodyFont", d.bodyFont)!!,
            ).also { current.value = it }
        }

        fun save(c: Context, l: Look) {
            sp(c).edit {
                putInt("header", l.header); putInt("headerText", l.headerText); putInt("headerDim", l.headerDim)
                putInt("pane", l.pane); putInt("desk", l.desk); putInt("ink", l.ink); putInt("dim", l.dim)
                putInt("accent", l.accent); putInt("outline", l.outline)
                putString("headFont", l.headFont); putString("bodyFont", l.bodyFont)
            }
            current.value = l
        }

        fun contrast(a: Int, b: Int): Double {
            fun lum(c: Int): Double {
                fun ch(v: Int): Double = (v / 255.0).let { if (it <= 0.03928) it / 12.92 else Math.pow((it + 0.055) / 1.055, 2.4) }
                return 0.2126 * ch(Color.red(c)) + 0.7152 * ch(Color.green(c)) + 0.0722 * ch(Color.blue(c))
            }
            val hi = maxOf(lum(a), lum(b)); val lo = minOf(lum(a), lum(b))
            return (hi + 0.05) / (lo + 0.05)
        }
    }
}

/** Receives the launcher's theme. Redraws the widget only when something actually changed. */
class ThemeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val old = Look.load(context)
        fun col(k: String, def: Int) = intent.getIntExtra(k, def)
        val new = Look(
            col("header", old.header), col("headerText", old.headerText), col("headerDim", old.headerDim),
            col("pane", old.pane), col("lower", old.desk), col("ink", old.ink), col("dim", old.dim),
            col("accent", old.accent), col("outline", old.outline),
            intent.getStringExtra("headFont") ?: old.headFont, intent.getStringExtra("bodyFont") ?: old.bodyFont,
        )
        if (new != old) {
            Look.save(context, new)
            SpanishWidget.updateAll(context)
        }
    }
}
