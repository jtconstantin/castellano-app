package com.castellano.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.castellano.data.Answer
import com.castellano.data.Ask
import com.castellano.data.Plan
import com.castellano.data.Program
import com.castellano.data.Progress
import com.castellano.data.Step
import com.castellano.data.Today
import com.castellano.data.Verdict
import java.time.LocalDate

/** The whole screen: tan desk, safe from the status and gesture bars. */
@Composable
fun Desk(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(C.desk).safeDrawingPadding().padding(16.dp)) { content() }
}

/** The app's front screen: the same three states as the widget, with more room. */
@Composable
fun HomeScreen(
    p: Progress,
    today: Long,
    onReveal: () -> Unit,
    onListen: (String) -> Unit,
    onStart: () -> Unit,
    onClip: () -> Unit,
    onShare: () -> Unit = {},
    nudge: NudgeUi? = null,
    onPath: () -> Unit = {},
) {
    val t = Today.of(p, today)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Pane(Modifier.fillMaxWidth(), bar = {
            BasicText("Castellano", Modifier.weight(1f), style = T.bar)
            WeekSquares(Plan.week(p, today), LocalDate.ofEpochDay(today).dayOfWeek.value - 1)
            Spacer(Modifier.size(8.dp))
            BasicText(Plan.weekText(p, today), style = T.small.copy(color = C.headerDim))
        }) {
            when (t) {
                is Today.Ready -> {
                    val w = t.word
                    Row(verticalAlignment = Alignment.Bottom) {
                        BasicText(w.word, Modifier.clickable(role = Role.Button, onClickLabel = "See what it means", onClick = onReveal), style = T.big)
                        Spacer(Modifier.size(14.dp))
                        Link("listen") { onListen("${w.word}. ${w.example}") }
                    }
                    Spacer(Modifier.height(6.dp))
                    if (t.revealed) {
                        BasicText(w.meaning, style = T.body)
                        BasicText("\"${w.example}\" ${w.exampleEn}", style = T.small)
                    } else BasicText("What does it mean? Think, then tap the word.", style = T.small)
                    Spacer(Modifier.height(16.dp))
                    BigButton("Empezar", t.session.summary, onClick = onStart)
                }
                is Today.Back -> {
                    BasicText("¡Volviste!", style = T.big)
                    Spacer(Modifier.height(6.dp))
                    BasicText("No catching up. Just a short warm-up with words you already know.", style = T.body)
                    Spacer(Modifier.height(16.dp))
                    BigButton("Arrancar", t.session.summary, onClick = onStart)
                }
                Today.Done -> DoneBody(onClip)
            }
        }
        PathCard(p, today, onPath)
        if (nudge != null) NudgeCard(nudge)
        Column {
            Link("Share progress", onShare)
            BasicText("Send it to your Claude project to get new cards built around what you miss.", style = T.small)
        }
        BasicText(
            "Fonts: Jersey 10, VT323, Micro 5, Handjet, W95FA, IBM Plex and Atkinson Hyperlegible, all under the SIL Open Font License.",
            style = T.small.copy(color = C.dim),
        )
    }
}

@Composable
private fun DoneBody(onClip: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).background(C.button), contentAlignment = Alignment.Center) {
            BasicText("✓", style = T.button)
        }
        Spacer(Modifier.size(14.dp))
        Column {
            BasicText("Listo por hoy", style = T.big.copy(fontSize = T.big.fontSize * 0.8f))
            BasicText("Nos vemos mañana.", style = T.small)
        }
    }
    Spacer(Modifier.height(10.dp))
    Link("Want one more clip? 1 min", onClip)
}

/** Where you are on the path, in three lines. */
@Composable
private fun PathCard(p: Progress, today: Long, onPath: () -> Unit) {
    val now = p.path.cleared
    Pane(Modifier.fillMaxWidth(), bar = {
        BasicText("Your path", Modifier.weight(1f), style = T.bar)
        BasicText(if (Program.finished(p)) "complete" else "${now + 1} of ${Program.stages.size}", style = T.small.copy(color = C.headerDim))
    }) {
        if (Program.finished(p)) {
            BasicText("You've practised every pattern up to B1.", style = T.body)
            BasicText("The reviews keep them alive. Talking to people does the rest.", style = T.small)
        } else {
            BasicText(Program.stages[now].title, style = T.cue)
            Spacer(Modifier.height(8.dp))
            StageBar(p, now)
            Spacer(Modifier.height(6.dp))
            BasicText(
                when {
                    Program.checkIsReady(p) && !Plan.isWarmUp(p, today) -> "Your next session starts with a short checkpoint."
                    else -> "${Program.solid(p, now)} of ${Program.cards(now).size} cards solid."
                },
                style = T.small,
            )
        }
        Link("See the whole path", onPath)
    }
}

/** Solid cards filled in, met ones lighter behind them. */
@Composable
private fun StageBar(p: Progress, stage: Int) {
    val all = Program.cards(stage).size.toFloat()
    Box(Modifier.fillMaxWidth().height(14.dp).border(2.dp, C.outline)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(Program.met(p, stage) / all).background(C.desk))
        Box(Modifier.fillMaxHeight().fillMaxWidth(Program.solid(p, stage) / all).background(C.button))
    }
}

/** All eight stages with what each one lets you do. */
@Composable
fun PathScreen(p: Progress, onSkip: () -> Unit, onClose: () -> Unit) {
    val now = p.path.cleared
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Program.stages.forEachIndexed { i, stage ->
            Pane(Modifier.fillMaxWidth(), bar = {
                BasicText("${i + 1}  ${stage.title}", Modifier.weight(1f), style = T.bar)
                BasicText(if (i < now) "✓ ${stage.level}" else stage.level, style = T.small.copy(color = C.headerDim))
            }) {
                stage.canDo.forEach { BasicText(it, style = if (i <= now) T.body else T.small) }
                if (i == now) {
                    Spacer(Modifier.height(10.dp))
                    StageBar(p, i)
                    BasicText("${Program.met(p, i)} of ${Program.cards(i).size} cards met, ${Program.solid(p, i)} solid.", style = T.small)
                    if (Program.canSkip(p)) {
                        Link("I know this already", onSkip)
                        BasicText("Five sentences to write. Get four and the stage is done. If not, nothing changes.", style = T.small)
                    }
                }
            }
        }
        BasicText("This path practises patterns up to B1. Reaching B1 also takes many hours of listening and talking.", style = T.small)
        BigButton("Back", null, onClick = onClose)
    }
}

/**
 * One card at a time. New cards are shown, then built from words, then said, then written.
 * You either mark yourself (two choices, nothing to weigh up) or the app compares the letters,
 * and you can always overrule it.
 */
@Composable
fun CardScreen(
    step: Step,
    number: Int,
    total: Int,
    revealed: Boolean,
    today: Long,
    onReveal: () -> Unit,
    onListen: (String) -> Unit,
    onGrade: (Boolean) -> Unit,
    onStop: () -> Unit,
) {
    val card = step.card
    val writes = step.ask == Ask.Type || step.ask == Ask.Check
    val builds = step.ask == Ask.Build
    // Kept through folding and rotating. The number makes a second look at the same card start empty.
    // Each is saved with the card it belongs to, so nothing old turns up in another card's answer.
    val mine = "$today/$number/${card.id}:"
    var typedFor by rememberSaveable { mutableStateOf(mine) }
    var pickedFor by rememberSaveable { mutableStateOf(mine) }
    var hintedFor by rememberSaveable { mutableStateOf("") }
    val typed = if (typedFor.startsWith(mine)) typedFor.removePrefix(mine) else ""
    val picked = if (pickedFor.startsWith(mine)) pickedFor.removePrefix(mine) else ""
    val hinted = hintedFor == mine
    val tiles = if (builds) Answer.tiles(card, today) else emptyList()
    val chosen = picked.split(',').mapNotNull { it.toIntOrNull() }.filter { it in tiles.indices }
    val given = if (builds) chosen.joinToString(" ") { tiles[it] } else typed
    val marked = writes || builds
    val verdict = if (marked) Answer.mark(given, card, builds) else null

    fun check() {
        // One letter off gets one more look before it counts.
        if (writes && verdict == Verdict.Close && !hinted) hintedFor = mine else onReveal()
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Pane(Modifier.fillMaxWidth().weight(1f), fill = true, bar = {
            BasicText(if (step.ask == Ask.Check) "Checkpoint" else card.unit.title, Modifier.weight(1f), style = T.bar)
            BasicText("$number of $total", style = T.small.copy(color = C.headerDim))
            Spacer(Modifier.size(16.dp))
            BasicText(if (step.ask == Ask.Check) "Later" else "Stop", Modifier.clickable(role = Role.Button, onClick = onStop).padding(4.dp), style = T.bar.copy(fontSize = T.bar.fontSize * 0.85f))
        }) {
            Column(
                Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState())
                    .clickable(enabled = !revealed && !marked && !step.learn, role = Role.Button, onClickLabel = "Check the answer", onClick = onReveal),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when {
                    // First meeting: the answer is right there. Nothing to get wrong yet.
                    step.learn -> {
                        BasicText("New", style = T.small)
                        BasicText(card.spanish, style = T.big.copy(fontSize = T.big.fontSize * 0.85f))
                        BasicText(card.front, style = T.body)
                        Link("listen") { onListen(card.spanish) }
                        if (card.note.isNotEmpty()) BasicText(card.note, style = T.small)
                        BasicText("Say it out loud once. You'll put it together yourself at the end.", style = T.small)
                    }
                    card.isClip -> {
                        BasicText("Listen. What did they say?", style = T.cue)
                        Link("Play again") { onListen(card.front) }
                        if (!revealed) BasicText("Tap to see the words.", style = T.small)
                    }
                    else -> {
                        if (step.again) BasicText("One more look", style = T.small)
                        BasicText(card.front, style = T.cue)
                        if (!revealed) when {
                            builds -> BuildAnswer(tiles, chosen) { pickedFor = mine + it.joinToString(",") }
                            writes -> {
                                WriteAnswer(typed) { typedFor = mine + it }
                                BasicText(if (hinted) "Nearly. One letter is off." else "Write it in Spanish. Accents are nice but not needed.", style = T.small)
                            }
                            else -> BasicText("Say it in Spanish, then tap to check.", style = T.small)
                        }
                    }
                }
                if (revealed && !step.learn) {
                    val note = when (verdict) {
                        Verdict.Right -> "Right."
                        Verdict.Accent -> "Right. Mind the accents:"
                        Verdict.Close, Verdict.Different -> if (given.isBlank()) "Here it is:" else "You put: $given"
                        null -> null
                    }
                    if (note != null) BasicText(note, style = T.body)
                    BasicText(card.spanish, style = T.big.copy(fontSize = T.big.fontSize * 0.85f))
                    if (card.isClip) BasicText(card.back, style = T.body) else Link("listen") { onListen(card.spanish) }
                    if (card.note.isNotEmpty()) BasicText(card.note, style = T.small)
                    if (verdict == null) BasicText(if (card.isClip) "Did you get it?" else "Was every word right?", style = T.small)
                }
            }
        }
        when {
            step.learn -> BigButton("Next", null) { onGrade(true) }
            !revealed -> BigButton("Check", null) { check() }
            verdict == Verdict.Right || verdict == Verdict.Accent -> BigButton("Next", null) { onGrade(true) }
            verdict != null -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuietButton("Mine's fine", Modifier.weight(1f)) { onGrade(true) }
                BigButton("Next", null, Modifier.weight(1f)) { onGrade(false) }
            }
            else -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuietButton("Not yet", Modifier.weight(1f)) { onGrade(false) }
                BigButton("Got it", null, Modifier.weight(1f)) { onGrade(true) }
            }
        }
    }
}

/** Tap words to put them in the answer, tap them there to take them back. Two of them don't belong. */
@Composable
private fun BuildAnswer(tiles: List<String>, chosen: List<Int>, onChange: (List<Int>) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(
            Modifier.fillMaxWidth().defaultMinSize(minHeight = 60.dp).border(2.dp, C.outline).padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { chosen.forEach { i -> Tile(tiles[i], "Take back ${tiles[i]}") { onChange(chosen - i) } } }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tiles.indices.filter { it !in chosen }.forEach { i -> Tile(tiles[i], "Add ${tiles[i]}") { onChange(chosen + i) } }
        }
        BasicText("Tap the words in order. Two don't belong.", style = T.small)
    }
}

@Composable
private fun Tile(text: String, label: String, onClick: () -> Unit) {
    Box(
        Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).border(2.dp, C.outline).background(C.pane)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { BasicText(text, style = T.body) }
}

@Composable
private fun WriteAnswer(text: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = text,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().border(2.dp, C.outline).padding(12.dp)
            .semantics { contentDescription = "Your answer in Spanish" },
        textStyle = T.cue,
        // An English keyboard's autocorrect would turn half of this into other words.
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
        cursorBrush = SolidColor(C.ink),
    )
}

/** What came of "I know this already" when it didn't clear the stage. The day's session is still to come. */
@Composable
fun NewsScreen(news: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Pane(Modifier.fillMaxWidth(), bar = { BasicText("Your path", style = T.bar) }) { BasicText(news, style = T.body) }
        BigButton("Back", null, onClick = onBack)
    }
}

/** [news] is what a checkpoint did, in a sentence or two. */
@Composable
fun DoneScreen(cards: Int, onClip: () -> Unit, onClose: () -> Unit, news: String? = null) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Pane(Modifier.fillMaxWidth(), bar = { BasicText("Castellano", style = T.bar) }) {
            DoneBody(onClip)
            Spacer(Modifier.height(4.dp))
            BasicText("$cards card${if (cards == 1) "" else "s"} today. The app picks what comes back and when.", style = T.small)
        }
        if (news != null) Pane(Modifier.fillMaxWidth(), bar = { BasicText("Your path", style = T.bar) }) { BasicText(news, style = T.body) }
        BigButton("Close", null, onClick = onClose)
    }
}

/** What the "away from the app" card needs. Kept apart from Android so screenshots can fake it. */
class NudgeUi(
    val title: String,
    val detail: String,
    val doneWhen: String,
    val openLabel: String,
    val done: Boolean,
    val time: String,
    val on: Boolean,
    val canNotify: Boolean,
    val onOpen: () -> Unit,
    val onDone: () -> Unit,
    val onSwap: () -> Unit,
    val onTime: () -> Unit,
    val onToggle: () -> Unit,
    val onAllow: () -> Unit,
)

/** Today's practice idea away from the app: a podcast or an Argentine episode, taking turns. */
@Composable
private fun NudgeCard(n: NudgeUi) {
    Pane(Modifier.fillMaxWidth(), bar = { BasicText("Away from the app", Modifier.weight(1f), style = T.bar) }) {
        if (n.done) {
            BasicText("Done for today. It fills today's square.", style = T.body)
            Spacer(Modifier.height(6.dp))
        } else {
            BasicText(n.title, style = T.cue)
            Spacer(Modifier.height(4.dp))
            BasicText(n.detail, style = T.small)
            BasicText("${n.doneWhen} counts.", style = T.small)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuietButton("Done", Modifier.weight(1f), n.onDone)
                BigButton("Open", null, Modifier.weight(1f), n.onOpen)
            }
            Link("Swap for the other one", n.onSwap)
        }
        when {
            !n.on -> Link("Turn on the daily reminder", n.onToggle)
            !n.canNotify -> Link("Allow notifications for the reminder", n.onAllow)
            else -> Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText("Reminder at ${n.time}.", Modifier.weight(1f), style = T.small)
                Link("Change", n.onTime)
                Spacer(Modifier.size(16.dp))
                Link("Off", n.onToggle)
            }
        }
    }
}
