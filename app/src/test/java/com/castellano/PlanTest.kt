package com.castellano

import com.castellano.data.CardState
import com.castellano.data.Deck
import com.castellano.data.Plan
import com.castellano.data.Progress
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

    @Test fun deckIdsAreUnique() = assertEquals(Deck.cards.size, Deck.cards.map { it.id }.toSet().size)
}
