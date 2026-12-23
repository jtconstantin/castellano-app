package com.castellano

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.castellano.data.Ask
import com.castellano.data.Card
import com.castellano.data.Deck
import com.castellano.data.Program
import com.castellano.data.Session
import com.castellano.data.Report
import com.castellano.data.Step
import com.castellano.data.Plan
import com.castellano.data.Speech
import com.castellano.data.Store
import com.castellano.ui.CardScreen
import com.castellano.ui.Desk
import com.castellano.ui.DoneScreen
import com.castellano.ui.HomeScreen
import com.castellano.ui.NewsScreen
import com.castellano.ui.PathScreen
import com.castellano.widget.SpanishWidget
import com.castellano.nudge.Nudge
import com.castellano.ui.NudgeUi

class MainActivity : ComponentActivity() {
    private lateinit var speech: Speech
    private var progress by mutableStateOf(com.castellano.data.Progress())
    private var queue by mutableStateOf<List<Step>?>(null)
    private var index by mutableIntStateOf(0)
    private var revealed by mutableStateOf(false)
    private var finished by mutableStateOf(false)
    private var seen by mutableIntStateOf(0)
    private var showPath by mutableStateOf(false)
    /** What the checkpoint that just ended did, for the finish screen. */
    private var news by mutableStateOf<String?>(null)
    /** The checkpoint's sentences and the ones missed so far. Empty in a normal session. */
    private var check: List<Card> = emptyList()
    private var missed: Set<String> = emptySet()
    /** This checkpoint is "I know this already", so missing it changes nothing. */
    private var skipping = false
    /** One more clip after the session: it isn't a session of its own, so it doesn't move the path. */
    private var extra = false
    /** The day the current session started, so yesterday's "Listo por hoy" doesn't greet you today. */
    private var day = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        speech = Speech(this)
        progress = Store.load(this)
        com.castellano.data.Look.load(this)
        Nudge.schedule(this)
        // Folding or rotating rebuilds this screen: pick the session up where it was.
        if (savedInstanceState != null) restore(savedInstanceState) else handle(intent)
        setContent {
            val q = queue
            Desk {
                when {
                    finished && skipping && Store.today() !in progress.doneDays -> {
                        // "I know this already" didn't clear the stage: back to the day's normal session.
                        BackHandler { finished = false }
                        NewsScreen(news.orEmpty()) { finished = false }
                    }
                    finished -> DoneScreen(seen, onClip = ::startClip, onClose = ::finish, news = news)
                    q != null && index < q.size -> {
                        val step = q[index]
                        val card = step.card
                        // A clip, or a new word, plays as soon as it shows.
                        LaunchedEffect(card.id, index) { if (card.isClip || step.learn) speech.speak(card.spanish) }
                        CardScreen(
                            step, index + 1, q.size, revealed, day,
                            onReveal = { revealed = true },
                            onListen = speech::speak,
                            onGrade = ::grade,
                            onStop = ::stop,
                        )
                    }
                    showPath -> {
                        BackHandler { showPath = false }
                        PathScreen(progress, onSkip = ::startSkip, onClose = { showPath = false })
                    }
                    else -> HomeScreen(
                        progress, Store.today(),
                        onReveal = { progress = progress.copy(revealedDay = if (progress.revealedDay == Store.today()) -1 else Store.today()); save() },
                        onListen = speech::speak,
                        onStart = ::start,
                        onClip = ::startClip,
                        onShare = ::share,
                        nudge = nudgeUi(),
                        onPath = { showPath = true },
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        queue?.let { outState.putStringArrayList("queue", Plan.write(it)) }
        outState.putInt("index", index)
        outState.putBoolean("revealed", revealed)
        outState.putBoolean("finished", finished)
        outState.putInt("seen", seen)
        outState.putLong("day", day)
        outState.putBoolean("showPath", showPath)
        outState.putString("news", news)
        outState.putStringArrayList("check", ArrayList(check.map { it.id }))
        outState.putStringArrayList("missed", ArrayList(missed))
        outState.putBoolean("skipping", skipping)
        outState.putBoolean("extra", extra)
    }

    private fun restore(state: Bundle) {
        showPath = state.getBoolean("showPath")
        // Android can keep this for days. Yesterday's session or "Listo por hoy" shouldn't come back.
        if (state.getLong("day") != Store.today()) return
        day = state.getLong("day")
        queue = Plan.read(state.getStringArrayList("queue"))
        index = state.getInt("index")
        revealed = state.getBoolean("revealed")
        finished = state.getBoolean("finished")
        seen = state.getInt("seen")
        news = state.getString("news")
        check = state.getStringArrayList("check").orEmpty().mapNotNull { Deck.byId[it] }
        missed = state.getStringArrayList("missed").orEmpty().toSet()
        skipping = state.getBoolean("skipping")
        extra = state.getBoolean("extra")
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        progress = Store.load(this)
        handle(intent)
    }

    /** The widget's buttons open straight into a session, with no screen in between. */
    private fun handle(intent: Intent?) {
        when {
            intent?.getBooleanExtra(SpanishWidget.ExtraClip, false) == true -> startClip()
            intent?.getBooleanExtra(SpanishWidget.ExtraStart, false) == true && Store.today() !in progress.doneDays -> start()
            intent?.getBooleanExtra(SpanishWidget.ExtraPath, false) == true -> { finished = false; showPath = true }
        }
        intent?.removeExtra(SpanishWidget.ExtraStart)
        intent?.removeExtra(SpanishWidget.ExtraClip)
        intent?.removeExtra(SpanishWidget.ExtraPath)
    }

    private fun start() = begin(Plan.session(progress, Store.today()))
    private fun startClip() = begin(Plan.extraClip(progress, Store.today()), isExtra = true)
    private fun startSkip() = begin(Plan.skipSession(progress), isSkip = true)

    private fun begin(session: Session, isSkip: Boolean = false, isExtra: Boolean = false) {
        queue = Plan.steps(progress, session)
        check = session.check; missed = emptySet(); skipping = isSkip; extra = isExtra
        index = 0; revealed = false; finished = false; seen = 0; news = null; showPath = false
        day = Store.today()
    }

    private fun grade(gotIt: Boolean) {
        val q = queue ?: return
        val step = q[index]
        when {
            step.learn || step.again -> {}
            step.ask == Ask.Check -> { seen++; if (!gotIt) missed = missed + step.card.id }
            else -> {
                progress = Plan.grade(progress, step.card, gotIt, Store.today())
                seen++
                // At most two missed cards get a second look at the end. It's practice, so it isn't marked.
                if (!gotIt && q.count { it.again } < 2) queue = q + Step(step.card, if (step.card.isClip) Ask.Hear else Ask.Say, again = true)
            }
        }
        index++
        revealed = false
        if (index >= (queue?.size ?: 0)) end()
        save()
    }

    private fun end() {
        val before = progress.path.cleared
        progress = when {
            extra -> progress
            check.isNotEmpty() -> Program.afterCheck(progress, check, missed, Store.today(), skipping)
            else -> Program.afterSession(progress)
        }
        val right = "${check.size - missed.size} of ${check.size}"
        news = when {
            Program.finished(progress) && before < progress.path.cleared -> "That was the last stage. You've practised every pattern up to B1."
            before < progress.path.cleared -> (if (check.isEmpty()) "" else "$right right. ") +
                "On to stage ${progress.path.cleared + 1}: ${Program.stages[progress.path.cleared].title}."
            check.isEmpty() -> null
            skipping -> "$right right. Worth going through this stage, then. Nothing else changes."
            else -> "$right right. A few cards to look at again, and another go in a couple of sessions."
        }
        // A skip that didn't work out isn't today's session, so the normal one is still there.
        if (!skipping || before < progress.path.cleared) progress = Plan.finish(progress, Store.today())
        finished = true
        queue = null
    }

    /**
     * Stop any time. Answers so far are kept; it just doesn't count as today's session.
     * Leaving a checkpoint puts it off by one session, so Empezar gives you a normal one. Once its
     * five sentences are all answered, the result stands and the day counts, whatever you leave after them.
     */
    private fun stop() {
        when {
            check.isEmpty() -> {}
            index >= check.size -> { end(); save(); return }
            // You've seen some of the answers, so "I know this already" is used up.
            skipping -> if (index > 0 || revealed) progress = progress.copy(path = progress.path.copy(skipped = true))
            else -> progress = progress.copy(path = progress.path.copy(wait = 1))
        }
        queue = null; revealed = false; check = emptyList()
        save()
    }

    /** Bumped to redraw the reminder card after a change made outside Compose state. */
    private var nudgeTick by mutableIntStateOf(0)

    private fun nudgeUi(): NudgeUi {
        nudgeTick // read, so a change redraws the card
        val a = Nudge.today(this)
        return NudgeUi(
            a.title, a.detail, a.doneWhen, a.openLabel,
            done = Store.today() in progress.outsideDays,
            time = Nudge.time(this).format(java.time.format.DateTimeFormatter.ofPattern("h:mm a")),
            on = Nudge.enabled(this),
            canNotify = checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED,
            onOpen = { runCatching { startActivity(Nudge.openIntent(a)) } },
            onDone = { Nudge.markDone(this); progress = Store.load(this) },
            onSwap = { Nudge.swap(this); nudgeTick++ },
            onTime = {
                val t = Nudge.time(this)
                android.app.TimePickerDialog(this, { _, h, m -> Nudge.setTime(this, h, m); nudgeTick++ }, t.hour, t.minute, false).show()
            },
            onToggle = {
                Nudge.setEnabled(this, !Nudge.enabled(this)); nudgeTick++
                if (Nudge.enabled(this)) askNotify()
            },
            onAllow = ::askNotify,
        )
    }

    private fun askNotify() {
        if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        // A Done tapped in the notification while away, or the notification permission just answered.
        progress = Store.load(this)
        if (finished && day != Store.today()) finished = false
        nudgeTick++
    }

    /** Writes the progress file and opens Android's share sheet (pick the Claude app). */
    private fun share() {
        val today = Store.today()
        val file = java.io.File(cacheDir, "shared").apply { mkdirs() }.resolve("castellano-progress.json")
        file.writeText(Report.json(progress, today))
        val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.files", file)
        val send = Intent(Intent.ACTION_SEND)
            .setType("application/json")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_TEXT, Report.summary(progress, today))
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(Intent.createChooser(send, "Share progress"))
    }

    private fun save() {
        Store.save(this, progress)
        SpanishWidget.updateAll(this)
    }

    override fun onDestroy() {
        speech.close()
        super.onDestroy()
    }
}
