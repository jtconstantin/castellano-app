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
