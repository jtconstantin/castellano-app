package com.castellano

import com.castellano.data.Deck
import com.castellano.data.Topic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Proofreads the deck, so a card written later can't quietly break its rules. */
class DeckTest {
    private fun words(s: String) = Regex("[\\p{L}]+").findAll(s.lowercase()).map { it.value }.toList()
    private val all = Deck.cards + Deck.checks
    private val spanish = all.map { it.id to it.spanish } + Deck.words.map { it.word to it.example }

    @Test fun everythingIsArgentinian() {
        // Tú forms, and words that Argentina says differently.
        val wrong = setOf(
            "tú", "ti", "contigo", "vosotros", "eres", "tienes", "quieres", "puedes", "vienes", "dices", "haces",
            "hablas", "vives", "sabes", "entiendes", "prefieres", "escuchas", "traes", "mandas", "levantas",
            "aquí", "allí", "coche", "autobús", "nevera", "piscina", "camiseta", "chaqueta", "fresa", "bolígrafo", "móvil", "zumo",
        )
        // Camiseta is right for a team's jersey, which is what that card is about.
        val bad = spanish.filter { (id, s) -> id != "s-camiseta" && words(s).any { it in wrong } }
        assertEquals(emptyList<Any>(), bad)
    }

    @Test fun cuesSayVosWhenTheAnswerNeedsIt() {
        val notVos = setOf("más", "además", "después", "inglés", "atrás")
        val vosEnding = Regex(".*(ás|és|ís|aste|iste)$")
        val missing = all.filter { !it.isClip && "vos" !in it.front }
            .filter { c -> words(c.back).any { it == "sos" || it == "vos" || (it !in notVos && vosEnding.matches(it)) } }
        assertEquals(emptyList<Any>(), missing.map { it.id to it.back })
    }

    @Test fun questionsAndShoutsOpenAndClose() {
        val bad = spanish.filter { (_, s) -> s.count { it == '¿' } != s.count { it == '?' } || s.count { it == '¡' } != s.count { it == '!' } }
        assertEquals(emptyList<Any>(), bad)
        // An English question has a Spanish question as its answer, and the other way round.
        val odd = all.filter { !it.isClip && it.front.contains('?') != it.back.contains('?') }
        assertEquals(emptyList<Any>(), odd.map { it.id })
    }

    @Test fun cardsStayShort() {
        assertEquals(emptyList<Any>(), all.filter { it.spanish.length > 48 || it.note.length > 85 }.map { it.id })
        assertEquals(emptyList<Any>(), Deck.words.filter { it.word.length > 10 || it.meaning.length + it.example.length + it.exampleEn.length > 125 }.map { it.word })
    }

    @Test fun nothingRepeats() {
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals(all.size, all.map { it.spanish.lowercase() }.toSet().size)
        assertEquals(all.size, all.map { it.front }.toSet().size)
        assertEquals(Deck.words.size, Deck.words.map { it.word }.toSet().size)
    }

    @Test fun everyTopicHasAProperSetOfCards() {
        Topic.entries.forEach { t -> assertTrue("$t", Deck.cards.count { it.unit == t } >= 8) }
    }

    /** Progress is saved by id. Renaming a starter card would silently forget what you learned. */
    @Test fun starterCardsKeepTheirPlace() {
        assertEquals("vos-sos", Deck.cards.first().id)
        assertEquals("t-haceAnios", all.filter { !it.isClip }[33].id)
        assertEquals("l-mango", Deck.cards.filter { it.isClip }[9].id)
    }

    /** A right answer is marked by comparing letters, so a cue has to point to one sentence. */
    @Test fun checkpointSentencesAreNewAndInTheirStage() {
        com.castellano.data.Program.stages.forEachIndexed { i, stage ->
            val checks = com.castellano.data.Program.checks(i)
            assertEquals(8, checks.size)
            assertEquals(stage.topics.toSet(), checks.map { it.unit }.toSet())
        }
        assertEquals(64, Deck.checks.size)
    }
}
