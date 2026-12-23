package com.castellano.data

import java.text.Normalizer
import kotlin.random.Random

enum class Verdict {
    Right,
    /** Right, but an accent is missing. It counts, and the app shows it. */
    Accent,
    /** One letter off: worth a second look before it counts as a miss. */
    Close,
    Different,
}

/** Marks typed and built answers. Plain text only, so it can be tested. */
object Answer {
    private fun plain(s: String) = Regex("[\\p{L}\\p{N}]+").findAll(s.lowercase()).joinToString(" ") { it.value }

    /** Drops á é í ó ú ü, but keeps ñ, which is its own letter. */
    private fun bare(s: String) = Normalizer.normalize(
        Normalizer.normalize(plain(Normalizer.normalize(s, Normalizer.Form.NFC)), Normalizer.Form.NFD).replace(Regex("[\u0301\u0308]"), ""),
        Normalizer.Form.NFC,
    )

    /**
     * Marks against the card's answer and the others that are as good. When you build it from tiles
     * only the card's own words are there, so only that one counts.
     */
    fun mark(given: String, card: Card, built: Boolean = false): Verdict =
        (listOf(card.spanish) + if (built) emptyList() else alsoRight[card.id].orEmpty()).map { mark(loose(given), loose(it)) }.minBy { it.ordinal }

    /**
     * Two things Spanish leaves open: saying yo or vos at the start or not, and whether ayer or hoy
     * comes first or last.
     */
    private fun loose(s: String): String {
        val w = words(Normalizer.normalize(s, Normalizer.Form.NFC)).toMutableList()
        val day = w.firstOrNull { it in setOf("ayer", "anoche", "hoy") }
        if (day != null && (w.first() == day || w.last() == day)) { w.remove(day); w.add(0, day) }
        val at = if (day != null && w.firstOrNull() == day) 1 else 0
        if (w.size > at + 1 && w[at] in setOf("yo", "vos", "ella", "nosotros", "ellos") && w[at + 1] !in setOf("que", "también")) w.removeAt(at)
        return w.joinToString(" ")
    }

    fun mark(given: String, answer: String): Verdict {
        val g = bare(given); val a = bare(answer)
        return when {
            g == a -> if (plain(Normalizer.normalize(given, Normalizer.Form.NFC)) == plain(answer)) Verdict.Right else Verdict.Accent
            a.length > 5 && distance(g, a) == 1 -> Verdict.Close
            else -> Verdict.Different
        }
    }

    private fun distance(a: String, b: String): Int {
        var row = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val next = IntArray(b.length + 1); next[0] = i
            for (j in 1..b.length) next[j] = minOf(row[j] + 1, next[j - 1] + 1, row[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
            row = next
        }
        return row[b.length]
    }

    fun words(s: String): List<String> = plain(s).split(' ').filter { it.isNotEmpty() }

    /** Too short to be worth building from tiles. */
    fun canBuild(c: Card) = words(c.spanish).size >= 3

    /** The answer's words plus two from the same topic that don't belong, in the same muddle every time you look. */
    fun tiles(c: Card, today: Long): List<String> {
        val own = words(c.spanish)
        val rnd = Random(c.id.hashCode() * 31L + today)
        val others = Deck.cards.filter { it.unit == c.unit && it.id != c.id }.flatMap { words(it.spanish) }.distinct() - own.toSet()
        return (own + others.shuffled(rnd).take(2)).shuffled(rnd)
    }
}
