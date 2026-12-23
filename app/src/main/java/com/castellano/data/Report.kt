package com.castellano.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * The "Share progress" file: what you've learned, what you keep missing, and which days you
 * practised. You send it to your Claude project, which reads it and writes the next cards
 * around your weak spots. Nothing leaves the phone unless you share it.
 */
object Report {
    fun json(p: Progress, today: Long): String {
        val cards = JSONArray()
        (Deck.cards + Deck.checks).forEach { c ->
            val s = p.cards[c.id] ?: return@forEach
            cards.put(
                JSONObject()
                    .put("id", c.id).put("topic", c.unit.name)
                    .put("prompt", c.front).put("answer", c.back)
                    .put("box", s.box).put("seen", s.seen).put("misses", s.misses)
                    .put("due", LocalDate.ofEpochDay(s.due).toString()),
            )
        }
        val unseen = Deck.cards.count { it.id !in p.cards }
        return JSONObject()
            .put("app", "Castellano")
            .put("version", 1)
            .put("date", LocalDate.ofEpochDay(today).toString())
            .put("daysPractised", JSONArray(p.doneDays.sorted().map { LocalDate.ofEpochDay(it).toString() }))
            .put("listeningDays", JSONArray(p.outsideDays.sorted().map { LocalDate.ofEpochDay(it).toString() }))
            .put("cardsNotSeenYet", unseen)
            .put("stage", minOf(p.path.cleared + 1, Program.stages.size))
            .put("stagesCleared", p.path.cleared)
            .put("stageTitle", Program.stages.getOrNull(p.path.cleared)?.title ?: "Path complete")
            .put("cards", cards)
            .toString(2)
    }

    /** A plain-English summary to go with the file, so the message makes sense on its own. */
    fun summary(p: Progress, today: Long): String {
        val learned = p.cards.values.count { it.box >= 2 }
        val tricky = p.cards.entries.filter { it.value.misses >= 2 }
            .sortedByDescending { it.value.misses }.take(5)
            .mapNotNull { Deck.byId[it.key]?.spanish }
        val week = Plan.week(p, today).count { it }
        return buildString {
            append("Castellano progress, ${LocalDate.ofEpochDay(today)}: ")
            append(if (Program.finished(p)) "path complete, " else "stage ${p.path.cleared + 1} of ${Program.stages.size} (${Program.stages[p.path.cleared].title}), ")
            append("$learned cards learned, ${p.cards.size} seen, $week days this week.")
            if (tricky.isNotEmpty()) append(" Keeps missing: ${tricky.joinToString(", ")}.")
            append(" Please build my next cards around this.")
        }
    }
}
