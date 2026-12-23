package com.castellano

import com.castellano.data.Answer
import com.castellano.data.Ask
import com.castellano.data.CardState
import com.castellano.data.Deck
import com.castellano.data.PathState
import com.castellano.data.Plan
import com.castellano.data.Program
import com.castellano.data.Progress
import com.castellano.data.Step
import com.castellano.data.Today
import com.castellano.data.Topic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PlanTest {
    private val today = LocalDate.of(2026, 12, 16).toEpochDay() // a Wednesday

    @Test fun firstSessionStartsWithVosAndOneClip() {
        val s = Plan.session(Progress(), today)
        assertEquals(Plan.MaxNew, s.words)
        assertEquals(1, s.clips)
        assertTrue(s.cards.filter { !it.isClip }.all { it.unit == Topic.Vos })
        assertEquals("3 min, 4 cards + 1 clip", s.summary)
    }

    @Test fun overduePileIsCappedAndNeverShown() {
        // Every word card overdue by a week: the session still holds at most 8.
        val all = Deck.cards.filter { !it.isClip }.associate { it.id to CardState(2, today - 7) }
        val s = Plan.session(Progress(all, setOf(today - 1)), today)
        assertEquals(Plan.MaxCards, s.words)
    }

    @Test fun threeDaysAwayGivesAWarmUpWithKnownCards() {
        val known = Deck.cards.filter { !it.isClip }.take(6).associate { it.id to CardState(2, today + 3) }
        val p = Progress(known, setOf(today - 3))
        assertTrue(Plan.isWarmUp(p, today))
        val s = Plan.session(p, today)
        assertTrue(s.warmUp)
        assertEquals(2, s.minutes)
        assertTrue(s.cards.all { it.id in known })
        assertTrue(Today.of(p, today) is Today.Back)
    }

    @Test fun twoDaysAwayIsNotAWarmUp() = assertFalse(Plan.isWarmUp(Progress(doneDays = setOf(today - 2)), today))

    @Test fun gradingMovesBoxesAndAMissIsSoft() {
        val c = Deck.cards.first()
        val once = Plan.grade(Progress(), c, true, today)
        assertEquals(CardState(1, today + 1, 1, 0, today), once.cards[c.id])
        val twice = Plan.grade(once, c, true, today + 1)
        assertEquals(CardState(2, today + 4, 2, 0, today + 1), twice.cards[c.id])
        // A miss drops two boxes, not all of them, and comes back the next day.
        val miss = Plan.grade(twice, c, false, today + 4)
        assertEquals(CardState(0, today + 5, 3, 1, today + 4), miss.cards[c.id])
        val solid = Progress(mapOf(c.id to CardState(5, today, 6, 0)))
        assertEquals(CardState(3, today + 1, 7, 1, today), Plan.grade(solid, c, false, today).cards[c.id])
    }

    @Test fun weekGoalNotStreak() {
        val mon = today - 2
        val p = Progress(doneDays = setOf(mon, mon + 1))
        assertEquals(listOf(true, true, false, false, false, false, false), Plan.week(p, today))
        assertEquals("2 of 4 days", Plan.weekText(p, today))
        assertEquals("New week", Plan.weekText(Progress(), today))
        assertEquals("Week goal met", Plan.weekText(Progress(doneDays = (mon..mon + 3).toSet()), today + 2))
    }

    @Test fun doneTodayAndWordOfTheDay() {
        assertTrue(Today.of(Progress(doneDays = setOf(today)), today) is Today.Done)
        val ready = Today.of(Progress(), today) as Today.Ready
        assertEquals(Deck.wordFor(today), ready.word)
        assertFalse(ready.revealed)
        assertTrue((Today.of(Progress(revealedDay = today), today) as Today.Ready).revealed)
    }

    @Test fun newCardsAreShownBeforeTheyAreQuizzed() {
        val p = Progress()
        val steps = Plan.steps(p, Plan.session(p, today))
        val fresh = steps.filter { it.learn }.map { it.card }
        assertEquals(Plan.MaxNew, fresh.size)
        fresh.forEach { c ->
            val learnAt = steps.indexOfFirst { it.card == c && it.learn }
            val quizAt = steps.indexOfFirst { it.card == c && !it.learn }
            assertTrue("${c.id} quizzed after meeting it", quizAt > learnAt + 1)
            assertEquals(if (Answer.canBuild(c)) Ask.Build else Ask.Say, steps[quizAt].ask)
        }
        assertTrue(steps.none { it.learn && it.card.isClip })
    }

    @Test fun missesAreCounted() {
        val c = Deck.cards.first()
        val p = Plan.grade(Plan.grade(Progress(), c, false, today), c, true, today)
        assertEquals(2, p.cards[c.id]!!.seen)
        assertEquals(1, p.cards[c.id]!!.misses)
    }

    @Test fun outsidePracticeFillsTheWeekButNotTheSession() {
        val p = Progress(outsideDays = setOf(today))
        assertEquals(true, Plan.week(p, today)[2])
        assertTrue(Today.of(p, today) is Today.Ready)
    }

    /** Plays every session the way the app does, answering with [knows]. */
    private fun play(days: Iterable<Int>, knows: (Int) -> Boolean, from: Progress = Progress(), each: (Progress, Long, List<Step>) -> Unit = { _, _, _ -> }): Progress {
        var p = from; var n = 0
        for (d in days) {
            val day = today + d
            val s = Plan.session(p, day)
            val steps = Plan.steps(p, s)
            each(p, day, steps)
            val missed = mutableSetOf<String>()
            steps.filter { !it.learn }.forEach {
                val ok = knows(n++)
                if (it.ask != Ask.Check) p = Plan.grade(p, it.card, ok, day) else if (!ok) missed += it.card.id
            }
            p = if (s.check.isNotEmpty()) Program.afterCheck(p, s.check, missed, day, skip = false) else Program.afterSession(p)
            p = Plan.finish(p, day)
        }
        return p
    }
    private val fourAWeek = (0..1500).filter { it % 7 in setOf(0, 1, 3, 5) }
    private fun some(rate: Int) = java.util.Random(7).let { r -> { _: Int -> r.nextInt(100) < rate } }

    /** With the 44-card deck this ran dry within weeks: Empezar opened an empty session and did nothing. */
    @Test fun thereIsAlwaysAShortSessionForThreeYears() {
        listOf(some(100), some(80), some(50), some(0)).forEach { knows ->
            play(0..1095, knows) { _, day, steps ->
                val asked = steps.filter { !it.learn }
                assertTrue("day ${day - today}: ${asked.size}", asked.size in Plan.MinCards..Plan.MaxCards + 1)
                assertTrue("day ${day - today}: ${steps.size} screens", steps.size <= 13)
                assertEquals(asked.size, asked.map { it.card.id }.toSet().size)
                assertTrue(steps.count { it.ask == Ask.Type } <= Plan.MaxTyped)
            }
        }
    }

    @Test fun thePathCanBeFinished() {
        val p = play(fourAWeek.takeWhile { it < 730 }, some(85))
        assertTrue("cleared ${p.path.cleared}", Program.finished(p))
        assertEquals(emptyList<String>(), Deck.cards.filter { !it.isClip }.map { it.id }.filter { it !in p.cards })
    }

    @Test fun evenALotOfMissesNeverLeaveYouStuck() {
        var stage = 0; var since = 0; var longest = 0; var quiet = 0
        play(fourAWeek, some(50)) { p, _, steps ->
            if (p.path.cleared != stage) { stage = p.path.cleared; since = 0 }
            quiet = if (steps.any { it.learn } || Program.fresh(p).isEmpty()) 0 else quiet + 1
            assertTrue("$quiet sessions with new cards waiting", quiet <= 1)
            if (!Program.finished(p)) longest = maxOf(longest, ++since)
        }
        assertTrue("still on stage $stage", stage >= Program.stages.size)
        assertTrue("$longest sessions on one stage", longest <= 130)
    }

    @Test fun aQuietDayBringsForwardTheCardsDueSoonest() {
        val words = Deck.cards.filter { !it.isClip }
        val all = Deck.cards.associate { it.id to CardState(5, today + 20) } +
            words.take(6).mapIndexed { i, c -> c.id to CardState(4, today + 1 + i) }
        val s = Plan.session(Progress(all + Deck.checks.associate { it.id to CardState(5, today + 20) }, setOf(today - 1), path = PathState(Program.stages.size)), today)
        assertEquals(words.take(5).map { it.id }, s.cards.filter { !it.isClip }.map { it.id })
        assertEquals("3 min, 5 cards + 1 clip", s.summary)
    }

    @Test fun earlyReviewsDontRaceThroughTheBoxes() {
        val c = Deck.cards.first()
        val p = Progress(mapOf(c.id to CardState(3, today + 4, 3, 0)))
        assertEquals(CardState(3, today + 7, 4, 0, today), Plan.grade(p, c, true, today).cards[c.id])
        assertEquals(CardState(1, today + 1, 4, 1, today), Plan.grade(p, c, false, today).cards[c.id])
    }

    @Test fun stoppingHalfwayDoesntRepeatWhatYouJustDid() {
        var p = play(0..20, some(100))
        val day = today + 21
        val first = Plan.session(p, day).cards.filter { !it.isClip }.take(3)
        first.forEach { p = Plan.grade(p, it, true, day) }
        val again = Plan.session(p, day).cards
        assertTrue(again.isNotEmpty() && first.none { it in again })
    }

    @Test fun oneMoreClipIsADifferentOneEachTime() {
        var p = Progress(Deck.cards.associate { it.id to CardState(3, today + 5) })
        val heard = (1..4).map {
            val c = Plan.extraClip(p, today).cards.single()
            p = Plan.grade(p, c, true, today); c.id
        }
        assertEquals(4, heard.toSet().size)
    }

    @Test fun aSessionSurvivesFoldingThePhone() {
        val steps = Plan.steps(Progress(), Plan.session(Progress(), today))
        assertEquals(steps, Plan.read(Plan.write(steps)))
        assertEquals(null, Plan.read(null))
        assertEquals(null, Plan.read(listOf("Say:a-card-that-was-removed")))
    }
}
