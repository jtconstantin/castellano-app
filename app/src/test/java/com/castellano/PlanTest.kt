package com.castellano

import com.castellano.data.CardState
import com.castellano.data.Deck
import com.castellano.data.Plan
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

    @Test fun gradingMovesBoxesAndAMissGoesBackToToday() {
        val c = Deck.cards.first()
        val once = Plan.grade(Progress(), c, true, today)
        assertEquals(CardState(1, today + 1, 1, 0), once.cards[c.id])
        val twice = Plan.grade(once, c, true, today + 1)
        assertEquals(CardState(2, today + 4, 2, 0), twice.cards[c.id])
        val miss = Plan.grade(twice, c, false, today + 4)
        assertEquals(CardState(0, today + 4, 3, 1), miss.cards[c.id])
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
        val steps = Plan.steps(p, Plan.session(p, today).cards)
        val fresh = steps.filter { it.learn }.map { it.card }
        assertEquals(Plan.MaxNew, fresh.size)
        fresh.forEach { c ->
            val learnAt = steps.indexOfFirst { it.card == c && it.learn }
            val quizAt = steps.indexOfFirst { it.card == c && !it.learn }
            assertTrue("${c.id} quizzed after meeting it", quizAt > learnAt + 1)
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

    /** Plays every session for a year, answering with [knows]. */
    private fun play(days: IntRange, knows: (Int) -> Boolean, each: (Progress, Long, List<Step>) -> Unit = { _, _, _ -> }): Progress {
        var p = Progress(); var n = 0
        for (d in days) {
            val day = today + d
            val steps = Plan.steps(p, Plan.session(p, day).cards)
            each(p, day, steps)
            steps.filter { !it.learn }.forEach { p = Plan.grade(p, it.card, knows(n++), day) }
            p = Plan.finish(p, day)
        }
        return p
    }

    /** With the 44-card deck this ran dry within weeks: Empezar opened an empty session and did nothing. */
    @Test fun thereIsAlwaysASessionForAWholeYear() {
        listOf<(Int) -> Boolean>({ true }, { it % 4 != 0 }, { false }).forEach { knows ->
            play(0..365, knows) { _, day, steps ->
                val quizzed = steps.filter { !it.learn }
                assertTrue("day ${day - today}: ${quizzed.size}", quizzed.size in Plan.MinCards..Plan.MaxCards + 1)
                assertEquals(quizzed.size, quizzed.map { it.card.id }.toSet().size)
            }
        }
    }

    @Test fun everyCardIsMetWithinAYear() {
        val p = play(0..365, { true })
        assertEquals(emptyList<String>(), Deck.cards.map { it.id }.filter { it !in p.cards })
    }

    @Test fun aQuietDayBringsForwardTheCardsDueSoonest() {
        val words = Deck.cards.filter { !it.isClip }
        val all = Deck.cards.associate { it.id to CardState(5, today + 20) } +
            words.take(6).mapIndexed { i, c -> c.id to CardState(4, today + 1 + i) }
        val s = Plan.session(Progress(all, setOf(today - 1)), today)
        assertEquals(words.take(5).map { it.id }, s.cards.filter { !it.isClip }.map { it.id })
        assertEquals("3 min, 5 cards + 1 clip", s.summary)
    }

    @Test fun earlyReviewsDontRaceThroughTheBoxes() {
        val c = Deck.cards.first()
        val p = Progress(mapOf(c.id to CardState(3, today + 4, 3, 0)))
        assertEquals(CardState(3, today + 7, 4, 0), Plan.grade(p, c, true, today).cards[c.id])
        assertEquals(CardState(0, today, 4, 1), Plan.grade(p, c, false, today).cards[c.id])
    }

    @Test fun stoppingHalfwayDoesntRepeatWhatYouJustDid() {
        var p = play(0..20, { true })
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
        val steps = Plan.steps(Progress(), Plan.session(Progress(), today).cards)
        assertEquals(steps, Plan.read(Plan.write(steps)))
        assertEquals(null, Plan.read(null))
        assertEquals(null, Plan.read(listOf("quiz:a-card-that-was-removed")))
    }
}
