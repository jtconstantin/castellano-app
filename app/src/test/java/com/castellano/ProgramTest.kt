package com.castellano

import com.castellano.data.Answer
import com.castellano.data.Ask
import com.castellano.data.CardState
import com.castellano.data.Deck
import com.castellano.data.PathState
import com.castellano.data.Plan
import com.castellano.data.Program
import com.castellano.data.Progress
import com.castellano.data.Topic
import com.castellano.data.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgramTest {
    private val today = 20_800L
    private fun stageAt(box: Int, stage: Int = 0) = Program.cards(stage).associate { it.id to CardState(box, today + 5, 3) }
    private fun ids(n: Int, of: List<com.castellano.data.Card>) = of.take(n).map { it.id }.toSet()

    @Test fun everyTopicButListeningIsOnThePathOnce() {
        val on = Program.stages.flatMap { it.topics.toList() }
        assertEquals(on.size, on.toSet().size)
        assertEquals(Topic.entries.toSet() - Topic.Listen, on.toSet())
    }

    @Test fun newCardsComeFromTheCurrentStage() {
        assertEquals(setOf(0), Program.fresh(Progress()).map { Program.stageOf(it) }.toSet())
    }

    @Test fun theNextStageOpensEarlyButTheOneAfterDoesNot() {
        val settling = Progress(stageAt(2))
        assertEquals(1, Program.lastOpen(settling))
        assertFalse(Program.checkIsReady(settling))
        assertEquals(1, Program.lastOpen(Progress(stageAt(3) + stageAt(3, 1))))
        // One card not met yet keeps it shut.
        assertEquals(0, Program.lastOpen(Progress(stageAt(2) - Program.cards(0).last().id)))
    }

    @Test fun aSolidStageStartsWithACheckpoint() {
        val p = Progress(stageAt(3), setOf(today - 1))
        val s = Plan.session(p, today)
        assertEquals("3 min, checkpoint", s.summary)
        val steps = Plan.steps(p, s)
        assertTrue(steps.take(5).all { it.ask == Ask.Check && it.card in Deck.checks })
        // Never on the day you come back after a break.
        assertTrue(Plan.session(Progress(stageAt(3), setOf(today - 5)), today).check.isEmpty())
    }

    @Test fun fourOfFiveClearsTheStage() {
        val p = Progress(stageAt(3))
        val asked = Program.checkItems(p)
        assertEquals(5, asked.toSet().size)
        val after = Program.afterCheck(p, asked, ids(1, asked), today, skip = false)
        assertEquals(PathState(cleared = 1), after.path)
        // The sentences join the reviews, and the other three of the eight are dealt next.
        assertTrue(asked.all { it.id in after.cards })
        assertEquals(3, Program.fresh(after).takeWhile { it in Deck.checks }.size)
    }

    @Test fun missingTwoBringsCardsBackAndTriesOnceMore() {
        val p = Progress(stageAt(3))
        val asked = Program.checkItems(p)
        var after = Program.afterCheck(p, asked, ids(2, asked), today, skip = false)
        assertEquals(PathState(cleared = 0, tries = 1, wait = 2), after.path)
        val back = after.cards.filter { it.value.due == today + 1 }
        assertTrue(back.size in 2..4 && back.values.all { it.box == 3 })
        assertFalse(Program.checkIsReady(after))
        after = Program.afterSession(Program.afterSession(after))
        assertTrue(Program.checkIsReady(after))
        val second = Program.checkItems(after)
        assertEquals("all eight get used", Program.checks(0).toSet(), (asked + second).toSet())
        assertEquals(1, Program.afterCheck(after, second, ids(5, second), today, skip = false).path.cleared)
    }

    @Test fun aStageThatDragsOnClearsByItself() {
        var p = Progress(stageAt(1))
        repeat(Program.Patience) { assertEquals(0, p.path.cleared); p = Program.afterSession(p) }
        assertEquals(PathState(cleared = 1), p.path)
        // Sessions don't count while there are cards you haven't met.
        var new = Progress()
        repeat(40) { new = Program.afterSession(new) }
        assertEquals(PathState(), new.path)
    }

    @Test fun knowingItAlreadySkipsTheStageButKeepsItsCards() {
        val p = Progress(path = PathState(cleared = 1))
        assertTrue(Program.canSkip(p))
        val asked = Plan.skipSession(p).check
        val passed = Program.afterCheck(p, asked, emptySet(), today, skip = true)
        assertEquals(2, passed.path.cleared)
        assertTrue(Program.cards(1).all { passed.cards[it.id]!!.let { s -> s.box == 3 && s.due in today + 7..today + 14 } })
        val not = Program.afterCheck(p, asked, ids(2, asked), today, skip = true)
        assertEquals(p.copy(path = PathState(cleared = 1, skipped = true)), not)
        assertFalse(Program.canSkip(not))
        // Putting off a real checkpoint doesn't bring the skip back with the same sentences.
        assertFalse(Program.canSkip(Progress(stageAt(3), path = PathState(wait = 1))))
    }

    @Test fun theLastStageEndsThePathWithoutBreakingSessions() {
        val p = Progress(Deck.cards.associate { it.id to CardState(3, today + 5) }, setOf(today - 1), path = PathState(cleared = 7))
        val asked = Program.checkItems(p)
        val end = Program.afterCheck(p, asked, emptySet(), today, skip = false)
        assertTrue(Program.finished(end))
        assertFalse(Program.checkIsReady(end) || Program.canSkip(end))
        assertTrue(Plan.session(end, today + 1).words >= 5)
        assertEquals(end, Program.afterSession(end))
    }

    @Test fun exercisesGetHarderAsACardSettles() {
        val c = Deck.byId["g-manana"]!!
        fun ask(box: Int, seen: Int) = Plan.steps(Progress(mapOf(c.id to CardState(box, today, seen))), com.castellano.data.Session(listOf(c), 3, false)).single().ask
        assertEquals(listOf(Ask.Build, Ask.Say, Ask.Type), listOf(ask(0, 1), ask(1, 2), ask(2, 3)))
        assertEquals(setOf(Ask.Say, Ask.Type), setOf(ask(4, 6), ask(4, 7)))
    }

    @Test fun aCardThatKeepsSlippingTakesABreak() {
        val c = Deck.cards.first()
        var p = Progress()
        repeat(4) { p = Plan.grade(p, c, false, today) }
        assertEquals(today + 14, p.cards[c.id]!!.due)
    }

    @Test fun marksTypedAnswersKindly() {
        val a = "¿Qué vas a hacer mañana?"
        assertEquals(Verdict.Right, Answer.mark("que vas a hacer mañana".replace("que", "Qué"), a))
        assertEquals(Verdict.Accent, Answer.mark("que vas a hacer mañana", a))
        assertEquals(Verdict.Close, Answer.mark("que vas a hacer manana", a))
        assertEquals(Verdict.Different, Answer.mark("quieres comer", "¿Qué querés comer?"))
        assertEquals(Verdict.Different, Answer.mark("", a))
        // The same letters written as separate accents, as some keyboards send them.
        assertEquals(Verdict.Right, Answer.mark(java.text.Normalizer.normalize(a, java.text.Normalizer.Form.NFD), a))
    }

    @Test fun tilesCanAlwaysBuildTheAnswer() {
        (Deck.cards.filter { !it.isClip } + Deck.checks).filter { Answer.canBuild(it) }.forEach { c ->
            val tiles = Answer.tiles(c, today)
            assertEquals(Answer.words(c.spanish).size + 2, tiles.size)
            assertEquals(Verdict.Right, Answer.mark(Answer.words(c.spanish).joinToString(" "), c.spanish))
            assertEquals(tiles, Answer.tiles(c, today))
            assertTrue(c.id, tiles.toMutableList().let { t -> Answer.words(c.spanish).all { t.remove(it) } })
        }
    }

    @Test fun otherRightAnswersCount() {
        fun mark(id: String, given: String) = Answer.mark(given, Deck.byId[id]!!)
        assertEquals(Verdict.Right, mark("d-banar", "me voy a duchar"))
        assertEquals(Verdict.Right, mark("vos-sos", "sos mi amigo"))
        assertEquals(Verdict.Right, mark("se-cansado", "yo estoy cansado"))
        assertEquals(Verdict.Right, mark("p-comi", "Comí pizza ayer"))
        assertEquals(Verdict.Right, mark("g-noPuedo", "No puedo hoy"))
        assertEquals(Verdict.Different, mark("w-queVos", "que vos iría"))
        assertEquals(Verdict.Different, mark("n-toques", "no toques la"))
        // Built from tiles, the order is the exercise.
        assertEquals(Verdict.Accent, mark("s-cancha", "fuímos a la cancha"))
        assertEquals(Verdict.Different, Answer.mark("cuanto cuesta", Deck.byId["f-sale"]!!, built = true))
    }

    @Test fun everyAlternativeBelongsToACardAndIsNotItsAnswer() {
        assertEquals(emptySet<String>(), com.castellano.data.alsoRight.keys - Deck.byId.keys)
        com.castellano.data.alsoRight.forEach { (id, list) ->
            list.forEach { assertTrue("$id: $it", Answer.mark(it, Deck.byId[id]!!.spanish) != Verdict.Right) }
        }
    }
}
