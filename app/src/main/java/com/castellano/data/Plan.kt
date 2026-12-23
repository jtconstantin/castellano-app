package com.castellano.data

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Where one card is in the spaced review: its box (0 to 7), the day it's due again, how often it
 * was asked and missed, and the day it was last asked.
 */
data class CardState(val box: Int, val due: Long, val seen: Int = 0, val misses: Int = 0, val last: Long = -1)

/** How a card is asked. It gets harder as the card moves up the boxes. */
enum class Ask {
    /** First meeting: the answer is right there. */
    Meet,
    /** Put the answer's words in order. */
    Build,
    /** Say it, then check yourself. */
    Say,
    /** Write it, and the app marks it. */
    Type,
    /** A clip: hear it and say what it means. */
    Hear,
    /** A checkpoint sentence: written, and never seen before. */
    Check,
}

/** One screen in a session. [again] is a second look at a miss: it doesn't count either way. */
data class Step(val card: Card, val ask: Ask, val again: Boolean = false) {
    val learn get() = ask == Ask.Meet
}

/** Everything the app remembers. Days are epoch days (LocalDate.toEpochDay). */
data class Progress(
    val cards: Map<String, CardState> = emptyMap(),
    val doneDays: Set<Long> = emptySet(),
    /** The day the widget's word was tapped open, so it stays open until midnight. */
    val revealedDay: Long = -1,
    /** Days you marked a podcast or an episode done. They fill the week squares too. */
    val outsideDays: Set<Long> = emptySet(),
    val path: PathState = PathState(),
) {
    val lastDone: Long? get() = doneDays.maxOrNull()
}

/** [check] holds the checkpoint sentences that open this session, if there are any. */
data class Session(val cards: List<Card>, val minutes: Int, val warmUp: Boolean, val check: List<Card> = emptyList()) {
    val words get() = cards.count { !it.isClip }
    val clips get() = cards.count { it.isClip }
    /** "8 cards + 1 clip" on the widget's button. */
    val summary: String
        get() = buildString {
            append("$minutes min")
            if (warmUp) append(", easy start")
            else if (check.isNotEmpty()) append(", checkpoint")
            else {
                append(", $words card${if (words == 1) "" else "s"}")
                if (clips > 0) append(" + $clips clip${if (clips == 1) "" else "s"}")
            }
        }
}

/**
 * The spaced review, kept small on purpose (ADHD-friendly research notes, 2026-12-16 and 12-23):
 * - A session is about 3 minutes: at most 8 cards and 1 clip, and at most 3 of them typed.
 * - Overdue cards never pile up on screen. Past the 8, they wait for the next days.
 * - Two places are kept for new cards and three for cleared stages, so reviews can't crowd out
 *   what's next and old stages don't fade.
 * - After 3 or more days away you get a 2 minute warm-up with cards you already know.
 * - A weekly goal (4 days) instead of a streak, so a missed day never resets anything.
 * - A quiet day is filled up to 5 cards with the ones due soonest, so the day can always count.
 */
object Plan {
    const val MaxCards = 8
    const val MaxNew = 4
    const val KeptForNew = 2
    const val KeptForOld = 3
    const val MaxTyped = 3
    /** This many of the stage's own cards due means no new ones until they've thinned out. */
    const val BusyDay = 12
    const val WarmUpCards = 5
    const val MinCards = 5
    const val WeekGoal = 4
    const val AwayDays = 3
    /** A card missed this many times takes a two week break instead of nagging. */
    const val BreakAfter = 4

    /** Days until the next review for each box. The long ones make room for new cards: capped at 30
     *  days, a four-day week spent nearly every session on reviews and stalled halfway (simulated). */
    private val gaps = intArrayOf(0, 1, 3, 7, 21, 60, 120, 180)

    /** Seen cards that aren't due yet, soonest first. Ones already done today only if nothing else is left. */
    private fun early(p: Progress, cards: List<Card>, today: Long): List<Card> =
        cards.filter { c -> p.cards[c.id]?.let { it.due > today } == true }
            .sortedWith(compareBy({ p.cards[it.id]!!.last == today }, { p.cards[it.id]!!.due }))

    fun isWarmUp(p: Progress, today: Long): Boolean {
        val last = p.lastDone ?: return false
        return last < today && today - last >= AwayDays
    }

    /** Every word card there is, with the checkpoint sentences that have joined the reviews. */
    private fun words(p: Progress) = Deck.cards.filter { !it.isClip } + Deck.checks.filter { it.id in p.cards }

    fun session(p: Progress, today: Long): Session {
        val words = words(p)
        if (isWarmUp(p, today)) {
            val known = words.filter { (p.cards[it.id]?.box ?: 0) >= 1 }
                .sortedBy { p.cards[it.id]!!.due }
                .take(WarmUpCards)
            val fill = Program.fresh(p).take(WarmUpCards - known.size)
            return Session(known + fill, minutes = 2, warmUp = true)
        }
        val due = words.filter { c -> p.cards[c.id]?.let { it.due <= today } == true }
            .sortedWith(compareBy({ p.cards[it.id]!!.due }, { p.cards[it.id]!!.box }))
        if (Program.checkIsReady(p)) {
            val check = Program.checkItems(p)
            return Session(check + due.take(3), minutes = 3, warmUp = false, check = check)
        }
        val fresh = Program.fresh(p)
        // A few from cleared stages, then the stage you're on, then whatever else is due.
        val (old, now) = due.partition { Program.stageOf(it) < p.path.cleared }
        // New cards pause only while this stage's own cards are piling up, not because old ones are late.
        val kept = if (now.size <= BusyDay) minOf(KeptForNew, fresh.size) else 0
        val review = (old.take(KeptForOld) + now + old.drop(KeptForOld)).take(MaxCards - kept)
        val new = fresh.take(minOf(MaxNew, MaxCards - review.size))
        val spare = early(p, words, today)
        val topUp = spare.filterNot { p.cards[it.id]!!.last == today }
            .take((MinCards - review.size - new.size).coerceAtLeast(0))
            .ifEmpty { if (review.isEmpty() && new.isEmpty()) spare.take(MinCards) else emptyList() }
        return Session(mix(review, new) + topUp + listOfNotNull(clip(p, today)), minutes = 3, warmUp = false)
    }

    /** "I know this already": the checkpoint's five sentences, before the stage's cards. */
    fun skipSession(p: Progress): Session = Program.checkItems(p).let { Session(it, minutes = 2, warmUp = false, check = it) }

    /** New cards among the reviews rather than all at the end, and no topic twice in a row if it can be helped. */
    private fun mix(review: List<Card>, new: List<Card>): List<Card> = buildList {
        val r = review.toMutableList(); val n = new.toMutableList()
        while (r.isNotEmpty() || n.isNotEmpty()) {
            repeat(2) {
                if (r.isNotEmpty()) add(r.removeAt(r.indexOfFirst { it.unit != lastOrNull()?.unit }.coerceAtLeast(0)))
            }
            if (n.isNotEmpty()) add(n.removeAt(0))
        }
    }

    /** The harder clips wait for stage 5, or until you've heard all the others. */
    private fun openClips(p: Progress): List<Card> {
        val clips = Deck.cards.filter { it.isClip }
        val later = laterClips.toSet()
        return if (p.path.cleared >= 4 || clips.all { it in later || it.id in p.cards }) clips else clips - later
    }

    /** One clip. New ones go ahead of clips you already know well, or the slang would take over a year to meet. */
    private fun clip(p: Progress, today: Long): Card? {
        val clips = openClips(p)
        val due = clips.filter { c -> p.cards[c.id]?.let { it.due <= today } == true }.sortedBy { p.cards[it.id]!!.due }
        return due.firstOrNull { p.cards[it.id]!!.box <= 2 }
            ?: clips.firstOrNull { it.id !in p.cards }
            ?: due.firstOrNull()
            ?: early(p, clips, today).firstOrNull()
    }

    /** One more clip after you're done for the day. */
    fun extraClip(p: Progress, today: Long): Session {
        val clips = openClips(p)
        val clip = clips.firstOrNull { it.id !in p.cards } ?: early(p, clips, today).firstOrNull() ?: clips.first()
        return Session(listOf(clip), minutes = 1, warmUp = false)
    }

    fun grade(p: Progress, card: Card, gotIt: Boolean, today: Long): Progress {
        val old = p.cards[card.id]
        val misses = (old?.misses ?: 0) + if (gotIt) 0 else 1
        val box = when {
            // Two boxes down, not all the way: one slip doesn't undo weeks.
            !gotIt -> ((old?.box ?: 0) - 2).coerceAtLeast(0)
            // Right before it was due doesn't prove much yet: it stays in its box and its wait starts over.
            old != null && old.due > today -> old.box
            else -> minOf((old?.box ?: 0) + 1, gaps.size - 1)
        }
        val due = when {
            gotIt -> today + gaps[box]
            misses % BreakAfter == 0 -> today + 14
            else -> today + 1
        }
        return p.copy(cards = p.cards + (card.id to CardState(box, due, (old?.seen ?: 0) + 1, misses, today)))
    }

    /** Easier exercises for new cards, harder ones as a card settles. After that, saying and typing take turns. */
    private fun ask(p: Progress, c: Card, typedSoFar: Int): Ask {
        val s = p.cards[c.id]
        return when {
            c.isClip -> Ask.Hear
            s == null || s.box == 0 -> if (Answer.canBuild(c)) Ask.Build else Ask.Say
            typedSoFar >= MaxTyped || s.box == 1 -> Ask.Say
            s.box == 2 || s.seen % 2 == 1 -> Ask.Type
            else -> Ask.Say
        }
    }

    /**
     * The screens for a session. A card you've never seen is shown first with its answer
     * ("meet it"), and quizzed at the end of the session, after a few other cards, so the
     * quiz is a real recall and not a copy of what's still on screen. Clips need no intro:
     * hearing first and checking after is the exercise.
     */
    fun steps(p: Progress, session: Session): List<Step> {
        val check = session.check.toSet()
        // Five sentences are typed already in a checkpoint, and a warm-up should be easy.
        var typed = if (check.isNotEmpty() || session.warmUp) MaxTyped else 0
        val first = session.cards.map { c ->
            when {
                c in check -> Step(c, Ask.Check)
                !c.isClip && c.id !in p.cards -> Step(c, Ask.Meet)
                session.warmUp -> Step(c, if (c.isClip) Ask.Hear else Ask.Say)
                else -> Step(c, ask(p, c, typed)).also { if (it.ask == Ask.Type) typed++ }
            }
        }
        return first + first.filter { it.learn }.map { Step(it.card, ask(p, it.card, MaxTyped)) }
    }

    /** A session as plain text and back, so it survives folding, unfolding and rotating the phone. */
    fun write(steps: List<Step>): ArrayList<String> = ArrayList(steps.map { "${it.ask.name}${if (it.again) "+" else ""}:${it.card.id}" })

    /** Null if any card is gone (an app update changed the deck): better a fresh start than a wrong place. */
    fun read(saved: List<String>?): List<Step>? = saved?.map { s ->
        val how = s.substringBefore(':')
        val ask = Ask.entries.firstOrNull { it.name == how.removeSuffix("+") } ?: return null
        Step(Deck.byId[s.substringAfter(':')] ?: return null, ask, again = how.endsWith("+"))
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
