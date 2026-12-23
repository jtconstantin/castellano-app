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
                CardState(v.getInt("b"), v.getLong("d"), v.optInt("s"), v.optInt("m"), v.optLong("l", -1))
            }
        }.getOrDefault(emptyMap())
        val days = sp.getString("done", "")!!.split(',').mapNotNull { it.toLongOrNull() }.toSet()
        val outside = sp.getString("outside", "")!!.split(',').mapNotNull { it.toLongOrNull() }.toSet()
        return Progress(cards, days, sp.getLong("revealed", -1), outside, path(sp.getString("path", "")!!))
    }

    /** Missing or damaged means the start of the path. The cards you know still count towards it. */
    private fun path(s: String): PathState {
        val n = s.split(',').mapNotNull { it.toIntOrNull() }
        return if (n.size == 5) PathState(n[0].coerceIn(0, Program.stages.size), n[1], n[2], n[3], n[4] == 1) else PathState()
    }

    fun save(c: Context, p: Progress) {
        val o = JSONObject()
        p.cards.forEach { (k, v) -> o.put(k, JSONObject().put("b", v.box).put("d", v.due).put("s", v.seen).put("m", v.misses).put("l", v.last)) }
        sp(c).edit {
            putString("cards", o.toString())
            putString("path", p.path.run { "$cleared,$tries,$sessions,$wait,${if (skipped) 1 else 0}" })
            putString("done", p.doneDays.joinToString(","))
            putLong("revealed", p.revealedDay)
            putString("outside", p.outsideDays.filter { it > p.lastDoneOrToday() - 60 }.joinToString(","))
        }
    }
}
