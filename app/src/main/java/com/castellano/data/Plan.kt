package com.castellano.data

import java.time.DayOfWeek
import java.time.LocalDate

/** Where one card is in the spaced review: its box (0 to 5) and the day it's due again. */
data class CardState(val box: Int, val due: Long, val seen: Int = 0, val misses: Int = 0)

/** One screen in a session: meeting a new card for the first time, or being quizzed on it. */
data class Step(val card: Card, val learn: Boolean)

/** Everything the app remembers. Days are epoch days (LocalDate.toEpochDay). */
data class Progress(
    val cards: Map<String, CardState> = emptyMap(),
    val doneDays: Set<Long> = emptySet(),
    /** The day the widget's word was tapped open, so it stays open until midnight. */
    val revealedDay: Long = -1,
    /** Days you marked a podcast or an episode done. They fill the week squares too. */
    val outsideDays: Set<Long> = emptySet(),
) {
    val lastDone: Long? get() = doneDays.maxOrNull()
}

data class Session(val cards: List<Card>, val minutes: Int, val warmUp: Boolean) {
    val words get() = cards.count { !it.isClip }
    val clips get() = cards.count { it.isClip }
    /** "8 cards + 1 clip" on the widget's button. */
    val summary: String
        get() = buildString {
            append("$minutes min")
            if (warmUp) append(", easy start")
            else {
                append(", $words card${if (words == 1) "" else "s"}")
                if (clips > 0) append(" + $clips clip${if (clips == 1) "" else "s"}")
            }
        }
}

/**
 * The spaced review, kept small on purpose (ADHD-friendly research notes, 2026-12-16):
 * - A session is about 3 minutes: at most 8 cards and 1 clip.
 * - Overdue cards never pile up on screen. Past the 8, they wait for the next days.
 * - After 3 or more days away you get a 2 minute warm-up with cards you already know.
 * - A weekly goal (4 days) instead of a streak, so a missed day never resets anything.
 */
object Plan {
    const val MaxCards = 8
    const val MaxNew = 4
    const val WarmUpCards = 5
    const val WeekGoal = 4
    const val AwayDays = 3

    /** Days until the next review for each box. A wrong answer goes back to box 0 (today). */
    private val gaps = intArrayOf(0, 1, 3, 7, 14, 30)

    fun isWarmUp(p: Progress, today: Long): Boolean {
        val last = p.lastDone ?: return false
        return last < today && today - last >= AwayDays
    }

    fun session(p: Progress, today: Long): Session {
        val (clips, words) = Deck.cards.partition { it.isClip }
        if (isWarmUp(p, today)) {
            val known = words.filter { (p.cards[it.id]?.box ?: 0) >= 1 }
                .sortedBy { p.cards[it.id]!!.due }
                .take(WarmUpCards)
            val fill = words.filter { it.id !in p.cards }.take(WarmUpCards - known.size)
            return Session(known + fill, minutes = 2, warmUp = true)
        }
        val due = words.filter { c -> p.cards[c.id]?.let { it.due <= today } == true }
            .sortedWith(compareBy({ p.cards[it.id]!!.due }, { p.cards[it.id]!!.box }))
            .take(MaxCards)
        val fresh = words.filter { it.id !in p.cards }.take(minOf(MaxNew, MaxCards - due.size))
        // One clip: a due one first, else the next new one.
        val clip = clips.filter { c -> p.cards[c.id]?.let { it.due <= today } == true }.minByOrNull { p.cards[it.id]!!.due }
            ?: clips.firstOrNull { it.id !in p.cards }
        // New cards mixed in among the reviews rather than all at the end.
        val mixed = buildList {
            val d = ArrayDeque(due); val f = ArrayDeque(fresh)
            while (d.isNotEmpty() || f.isNotEmpty()) {
                d.removeFirstOrNull()?.let(::add)
                d.removeFirstOrNull()?.let(::add)
                f.removeFirstOrNull()?.let(::add)
            }
        }
        val cards = mixed + listOfNotNull(clip)
        return Session(cards, minutes = 3, warmUp = false)
    }

    /** One more clip after you're done for the day. */
    fun extraClip(p: Progress, today: Long): Session {
        val clips = Deck.cards.filter { it.isClip }
        val clip = clips.firstOrNull { it.id !in p.cards }
            ?: clips.minByOrNull { p.cards[it.id]?.due ?: Long.MAX_VALUE }
        return Session(listOfNotNull(clip), minutes = 1, warmUp = false)
    }

    fun grade(p: Progress, card: Card, gotIt: Boolean, today: Long): Progress {
        val old = p.cards[card.id]
        val box = if (gotIt) minOf((old?.box ?: 0) + 1, gaps.size - 1) else 0
        val state = CardState(box, today + gaps[box], (old?.seen ?: 0) + 1, (old?.misses ?: 0) + if (gotIt) 0 else 1)
        return p.copy(cards = p.cards + (card.id to state))
    }

    /**
     * The screens for a session. A card you've never seen is shown first with its answer
     * ("meet it"), and quizzed at the end of the session, after a few other cards, so the
     * quiz is a real recall and not a copy of what's still on screen. Clips need no intro:
     * hearing first and checking after is the exercise.
     */
    fun steps(p: Progress, cards: List<Card>): List<Step> {
        val fresh = cards.filter { !it.isClip && it.id !in p.cards }
        return cards.map { Step(it, learn = it in fresh) } + fresh.map { Step(it, learn = false) }
    }

    fun finish(p: Progress, today: Long): Progress =
        // Only the last few weeks matter for the week squares; old days are dropped.
        p.copy(doneDays = (p.doneDays + today).filter { it > today - 60 }.toSet())

    /** Monday to Sunday of this week: true for each day you practised. */
    fun week(p: Progress, today: Long): List<Boolean> {
        val monday = LocalDate.ofEpochDay(today).with(DayOfWeek.MONDAY).toEpochDay()
        return (0 until 7).map { (monday + it) in p.doneDays || (monday + it) in p.outsideDays }
    }

    fun weekText(p: Progress, today: Long): String {
        val n = week(p, today).count { it }
        return when {
            n >= WeekGoal -> "Week goal met"
            n == 0 -> "New week"
            else -> "$n of $WeekGoal days"
        }
    }
}

/** What the widget and the app's front screen show right now. */
sealed interface Today {
    data class Ready(val word: Word, val revealed: Boolean, val session: Session) : Today
    data class Back(val session: Session) : Today
    data object Done : Today

    companion object {
        fun of(p: Progress, today: Long): Today = when {
            today in p.doneDays -> Done
            Plan.isWarmUp(p, today) -> Back(Plan.session(p, today))
            else -> Ready(Deck.wordFor(today), p.revealedDay == today, Plan.session(p, today))
        }
    }
}
