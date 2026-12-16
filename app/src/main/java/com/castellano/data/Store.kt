package com.castellano.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONObject
import java.time.LocalDate

/** Saves [Progress] in one small prefs file. The app and the widget both read it. */
private fun Progress.lastDoneOrToday() = maxOf(lastDone ?: 0L, outsideDays.maxOrNull() ?: 0L)

object Store {
    private fun sp(c: Context) = c.applicationContext.getSharedPreferences("progress", Context.MODE_PRIVATE)

    fun today(): Long = LocalDate.now().toEpochDay()

    fun load(c: Context): Progress {
        val sp = sp(c)
        val cards = runCatching {
            val o = JSONObject(sp.getString("cards", "{}")!!)
            o.keys().asSequence().associateWith { k ->
                val v = o.getJSONObject(k)
                CardState(v.getInt("b"), v.getLong("d"), v.optInt("s"), v.optInt("m"))
            }
        }.getOrDefault(emptyMap())
        val days = sp.getString("done", "")!!.split(',').mapNotNull { it.toLongOrNull() }.toSet()
        val outside = sp.getString("outside", "")!!.split(',').mapNotNull { it.toLongOrNull() }.toSet()
        return Progress(cards, days, sp.getLong("revealed", -1), outside)
    }

    fun save(c: Context, p: Progress) {
        val o = JSONObject()
        p.cards.forEach { (k, v) -> o.put(k, JSONObject().put("b", v.box).put("d", v.due).put("s", v.seen).put("m", v.misses)) }
        sp(c).edit {
            putString("cards", o.toString())
            putString("done", p.doneDays.joinToString(","))
            putLong("revealed", p.revealedDay)
            putString("outside", p.outsideDays.filter { it > p.lastDoneOrToday() - 60 }.joinToString(","))
        }
    }
}
