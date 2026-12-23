package com.castellano.data

/** One step of the path: what you'll be able to do, and the topics that get you there. */
class Stage(val title: String, val level: String, val canDo: List<String>, vararg val topics: Topic)

/**
 * Where you are on the path. [cleared] stages are behind you and never lock again.
 * [sessions] counts sessions since every card of the current stage was met, [wait] the ones left
 * before the next checkpoint, and [skipped] that "I know this already" was used for this stage.
 */
data class PathState(val cleared: Int = 0, val tries: Int = 0, val sessions: Int = 0, val wait: Int = 0, val skipped: Boolean = false)

/**
 * The program: eight stages from A1 to B1 patterns (research notes, 2026-12-23).
 * - New cards come from the current stage. The next one opens early, once every card here has been
 *   met and 80% are settling in, so there's always something new.
 * - When 80% of a stage is solid, five sentences you've never seen check whether its patterns
 *   carry over. Four right clears it. Fewer: a few cards come back sooner, and there's one more try.
 * - Nobody gets stuck: a second try clears the stage whatever the score, and so do 20 sessions.
 */
object Program {
    const val CheckSize = 5
    const val PassMark = 4
    const val MaxTries = 2
    const val Solid = 3
    const val Patience = 20

    val stages = listOf(
        Stage("Solid basics", "A1", listOf("Say who I am and how I'm feeling", "Ask a friend simple questions with vos", "Say what I did yesterday"),
            Topic.Vos, Topic.SerEstar, Topic.Past, Topic.Time),
        Stage("Keep it going", "A1", listOf("Ask someone to slow down or repeat", "Make a simple plan with a friend", "Say what I like and don't like"),
            Topic.Unstuck, Topic.Plans, Topic.Likes),
        Stage("Out and about", "A2", listOf("Order food and pay", "Describe my daily routine", "Ask for and follow directions"),
            Topic.Food, Topic.Daily, Topic.Orders, Topic.Around),
        Stage("What happened", "A2", listOf("Say what I did last weekend", "Talk about a game I watched", "Talk about my hobbies"),
            Topic.ItThem, Topic.MorePast, Topic.Football, Topic.Free),
        Stage("Then and now", "A2", listOf("Describe how things used to be", "Compare two things", "Say what was going on when something happened"),
            Topic.BackThen, Topic.Compare, Topic.TwoPasts),
        Stage("Advice and what-ifs", "B1", listOf("Say what had already happened", "Say what I'll do if plans change", "Give a friend advice"),
            Topic.HadDone, Topic.IfThen, Topic.Would),
        Stage("Wishes and requests", "B1", listOf("Tell someone not to do something", "Say what I want someone else to do", "Say what I'll do when something happens"),
            Topic.Donts, Topic.Wanting, Topic.WhenThen),
        Stage("Stories and opinions", "B1", listOf("Give my opinion and a reason for it", "Tell a short story from start to finish", "Say what someone told me"),
            Topic.Opinions, Topic.TellStory),
    )

    private val stageOfTopic: Map<Topic, Int> = stages.flatMapIndexed { i, s -> s.topics.map { it to i } }.toMap()
    private val cardsOf: List<List<Card>> = stages.map { s -> s.topics.flatMap { t -> Deck.cards.filter { it.unit == t } } }
    private val checksOf: List<List<Card>> = stages.indices.map { i -> Deck.checks.filter { it.id.startsWith("ck-${i + 1}") } }

    /** The stage a card belongs to, or -1 for a clip. */
    fun stageOf(c: Card): Int = stageOfTopic[c.unit] ?: -1
    fun cards(stage: Int): List<Card> = cardsOf[stage]
    fun checks(stage: Int): List<Card> = checksOf[stage]

    fun finished(p: Progress) = p.path.cleared >= stages.size
    fun met(p: Progress, stage: Int) = cards(stage).count { it.id in p.cards }
    fun solid(p: Progress, stage: Int) = atLeast(p, stage, Solid)
    private fun atLeast(p: Progress, stage: Int, box: Int) = cards(stage).count { (p.cards[it.id]?.box ?: -1) >= box }
    private fun mostlyAt(p: Progress, stage: Int, box: Int) =
        met(p, stage) == cards(stage).size && atLeast(p, stage, box) * 5 >= cards(stage).size * 4

    /** The last stage that new cards may come from. */
    fun lastOpen(p: Progress): Int {
        val now = p.path.cleared
        return if (now < stages.lastIndex && mostlyAt(p, now, 2)) now + 1 else minOf(now, stages.lastIndex)
    }

    /** Cards you haven't met yet, in order. A cleared stage's checkpoint sentences come first. */
    fun fresh(p: Progress): List<Card> =
        ((0 until p.path.cleared).flatMap { checks(it) } + (0..lastOpen(p)).flatMap { cards(it) }).filter { it.id !in p.cards }

    private fun isSolid(p: Progress) = !finished(p) && mostlyAt(p, p.path.cleared, Solid)

    fun checkIsReady(p: Progress) = isSolid(p) && p.path.wait == 0

    /** "I know this already" is offered once per stage, and only before its own checkpoint is due. */
    fun canSkip(p: Progress) = !finished(p) && !p.path.skipped && p.path.tries == 0 && !isSolid(p)

    /** Five sentences, a different five each time as far as the eight allow, and never two topics' worth of one. */
    fun checkItems(p: Progress): List<Card> {
        val all = checks(p.path.cleared)
        val turn = p.path.tries + if (p.path.skipped) 1 else 0
        // Stepping by 3 through 8 visits every sentence once and spreads the topics.
        return (0 until CheckSize).map { all[(turn * CheckSize + it) * 3 % all.size] }
    }

    /** Called when a session ends. Counts towards the next checkpoint, and clears a stage that has dragged on. */
    fun afterSession(p: Progress): Progress {
        if (finished(p)) return p
        val now = p.path
        val counted = if (met(p, now.cleared) == cards(now.cleared).size) now.sessions + 1 else now.sessions
        if (counted >= Patience) return p.copy(path = PathState(now.cleared + 1))
        return p.copy(path = now.copy(sessions = counted, wait = (now.wait - 1).coerceAtLeast(0)))
    }

    /** What a checkpoint did. [missed] are the ids that weren't right. */
    fun afterCheck(p: Progress, asked: List<Card>, missed: Set<String>, today: Long, skip: Boolean): Progress {
        val now = p.path
        val passed = asked.size - missed.size >= PassMark
        if (skip && !passed) return p.copy(path = now.copy(skipped = true))
        if (!passed && now.tries + 1 < MaxTries) {
            // The two shakiest cards of each missed topic come back tomorrow, in the box they're in.
            val again = asked.filter { it.id in missed }.map { it.unit }.distinct().flatMap { t ->
                cards(now.cleared).filter { it.unit == t && it.id in p.cards }.sortedBy { p.cards[it.id]!!.box }.take(2)
            }
            return p.copy(
                cards = p.cards + again.associate { it.id to p.cards[it.id]!!.let { s -> s.copy(due = minOf(s.due, today + 1)) } },
                path = now.copy(tries = now.tries + 1, wait = 2),
            )
        }
        val learned = asked.associate {
            it.id to if (it.id in missed) CardState(0, today + 1, 1, 1, today) else CardState(2, today + 3, 1, 0, today)
        }
        // Skipped cards still come round, spread over a week, in case one of them was a guess.
        val known = if (!skip) emptyMap() else cards(now.cleared).filter { it.id !in p.cards }
            .mapIndexed { i, c -> c.id to CardState(Solid, today + 7 + i % 8) }.toMap()
        return p.copy(cards = p.cards + learned + known, path = PathState(now.cleared + 1))
    }
}
