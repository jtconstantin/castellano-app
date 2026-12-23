package com.castellano

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.castellano.data.Card
import com.castellano.data.Report
import com.castellano.data.Step
import com.castellano.data.Plan
import com.castellano.data.Speech
import com.castellano.data.Store
import com.castellano.ui.CardScreen
import com.castellano.ui.Desk
import com.castellano.ui.DoneScreen
import com.castellano.ui.HomeScreen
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
                    finished -> DoneScreen(seen, onClip = ::startClip, onClose = ::finish)
                    q != null && index < q.size -> {
                        val step = q[index]
                        val card = step.card
                        // A clip, or a new word, plays as soon as it shows.
                        LaunchedEffect(card.id, index) { if (card.isClip || step.learn) speech.speak(card.spanish) }
                        CardScreen(
                            card, step.learn, index + 1, q.size, revealed,
                            onReveal = { revealed = true },
                            onListen = speech::speak,
                            onGrade = ::grade,
                            onStop = ::stop,
                        )
                    }
                    else -> HomeScreen(
                        progress, Store.today(),
                        onReveal = { progress = progress.copy(revealedDay = if (progress.revealedDay == Store.today()) -1 else Store.today()); save() },
                        onListen = speech::speak,
                        onStart = ::start,
                        onClip = ::startClip,
                        onShare = ::share,
                        nudge = nudgeUi(),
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
    }

    private fun restore(state: Bundle) {
        // Android can keep this for days. Yesterday's session or "Listo por hoy" shouldn't come back.
        if (state.getLong("day") != Store.today()) return
        day = state.getLong("day")
        queue = Plan.read(state.getStringArrayList("queue"))
        index = state.getInt("index")
        revealed = state.getBoolean("revealed")
        finished = state.getBoolean("finished")
        seen = state.getInt("seen")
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
        }
        intent?.removeExtra(SpanishWidget.ExtraStart)
        intent?.removeExtra(SpanishWidget.ExtraClip)
    }

    private fun start() = begin(Plan.session(progress, Store.today()).cards)
    private fun startClip() = begin(Plan.extraClip(progress, Store.today()).cards)

    private fun begin(cards: List<Card>) {
        queue = Plan.steps(progress, cards); index = 0; revealed = false; finished = false; seen = 0; day = Store.today()
    }

    private fun grade(gotIt: Boolean) {
        val q = queue ?: return
        val step = q[index]
        val card = step.card
        if (!step.learn) {
            progress = Plan.grade(progress, card, gotIt, Store.today())
            seen++
            // A missed card comes back once at the end of this session, then the schedule takes over.
            if (!gotIt && q.count { it.card.id == card.id && !it.learn } == 1) queue = q + Step(card, learn = false)
        }
        index++
        revealed = false
        if (index >= (queue?.size ?: 0)) {
            progress = Plan.finish(progress, Store.today())
            finished = true
            queue = null
        }
        save()
    }

    /** Stop any time. Answers so far are kept; it just doesn't count as today's session. */
    private fun stop() {
        queue = null; revealed = false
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
