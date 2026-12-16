package com.castellano.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.castellano.data.Card
import com.castellano.data.Plan
import com.castellano.data.Progress
import com.castellano.data.Today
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
        Column {
            Link("Share progress", onShare)
            BasicText("Send it to your Claude project to get new cards built around what you miss.", style = T.small)
        }
        BasicText(
            "Fonts: Jersey 10 and IBM Plex Sans, under the SIL Open Font License.",
            style = T.small.copy(color = C.dim),
        )
    }
}

@Composable
private fun DoneBody(onClip: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).background(C.accent), contentAlignment = Alignment.Center) {
            BasicText("✓", style = T.button.copy(color = C.pane))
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

/**
 * One card at a time. You answer in your head (or out loud), tap to check, then say how it went.
 * Only two choices, so there's nothing to weigh up.
 */
@Composable
fun CardScreen(
    card: Card,
    learn: Boolean = false,
    number: Int,
    total: Int,
    revealed: Boolean,
    onReveal: () -> Unit,
    onListen: (String) -> Unit,
    onGrade: (Boolean) -> Unit,
    onStop: () -> Unit,
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Pane(Modifier.fillMaxWidth().weight(1f), fill = true, bar = {
            BasicText(card.unit.title, Modifier.weight(1f), style = T.bar)
            BasicText("$number of $total", style = T.small.copy(color = C.headerDim))
            Spacer(Modifier.size(16.dp))
            BasicText("Stop", Modifier.clickable(role = Role.Button, onClick = onStop).padding(4.dp), style = T.bar.copy(fontSize = T.bar.fontSize * 0.85f))
        }) {
            if (learn) {
                // First meeting: the answer is right there. Nothing to get wrong yet.
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BasicText("New", style = T.small)
                    BasicText(card.spanish, style = T.big.copy(fontSize = T.big.fontSize * 0.85f))
                    BasicText(if (card.isClip) card.back else card.front, style = T.body)
                    Link("listen") { onListen(card.spanish) }
                    if (card.note.isNotEmpty()) BasicText(card.note, style = T.small)
                    Spacer(Modifier.height(4.dp))
                    BasicText("Say it out loud once. You'll get a quick quiz on it at the end.", style = T.small)
                }
                return@Pane
            }
            Column(
                Modifier.fillMaxWidth().weight(1f, fill = false)
                    .clickable(enabled = !revealed, role = Role.Button, onClickLabel = "Check the answer", onClick = onReveal),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (card.isClip) {
                    BasicText("Listen. What did they say?", style = T.cue)
                    Link("Play again") { onListen(card.front) }
                } else {
                    BasicText(card.front, style = T.cue)
                    if (!revealed) BasicText("Say it in Spanish, then tap to check.", style = T.small)
                }
                if (revealed) {
                    Spacer(Modifier.height(8.dp))
                    BasicText(card.spanish, style = T.big.copy(fontSize = T.big.fontSize * 0.85f))
                    if (card.isClip) BasicText(card.back, style = T.body)
                    else Link("listen") { onListen(card.spanish) }
                    if (card.note.isNotEmpty()) BasicText(card.note, style = T.small)
                } else if (card.isClip) {
                    BasicText("Tap to see the words.", style = T.small)
                }
            }
        }
        if (learn) {
            BigButton("Next", null) { onGrade(true) }
        } else if (revealed) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuietButton("Not yet", Modifier.weight(1f)) { onGrade(false) }
                BigButton("Got it", null, Modifier.weight(1f)) { onGrade(true) }
            }
        } else {
            BigButton("Check", null) { onReveal() }
        }
    }
}

@Composable
fun DoneScreen(cards: Int, onClip: () -> Unit, onClose: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Pane(Modifier.fillMaxWidth(), bar = { BasicText("Castellano", style = T.bar) }) {
            DoneBody(onClip)
            Spacer(Modifier.height(4.dp))
            BasicText("$cards card${if (cards == 1) "" else "s"} today. The app picks what comes back and when.", style = T.small)
        }
        BigButton("Close", null, onClick = onClose)
    }
}
