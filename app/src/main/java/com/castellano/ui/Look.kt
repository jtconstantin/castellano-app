package com.castellano.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Colours and fonts from the launcher's theme (data/Look.kt), Olive until it shares one.
 * Getters over snapshot state, so every screen recolours as soon as the theme arrives.
 */
object C {
    private val l get() = com.castellano.data.Look.current.value
    val header get() = Color(l.header)
    val headerText get() = Color(l.headerText)
    val headerDim get() = Color(l.headerDim)
    val pane get() = Color(l.pane)
    val desk get() = Color(l.desk)
    val ink get() = Color(l.ink)
    val dim get() = Color(l.dim)
    val outline get() = Color(l.outline)
    val accent get() = Color(l.accentText)
    val button get() = Color(l.buttonFill)
    val buttonText get() = Color(l.buttonText)
    val weekOn get() = headerText
}

object T {
    private val l get() = com.castellano.data.Look.current.value
    private val head get() = FontFamily(Font(l.headRes))
    private val text get() = FontFamily(Font(l.bodyRes, FontWeight.Normal), Font(l.bodyRes, FontWeight.SemiBold))
    val bar get() = TextStyle(fontFamily = head, fontSize = 24.sp, color = C.headerText)
    val big get() = TextStyle(fontFamily = head, fontSize = 48.sp, lineHeight = 46.sp, color = C.ink)
    val button get() = TextStyle(fontFamily = head, fontSize = 28.sp, color = C.buttonText)
    val body get() = TextStyle(fontFamily = text, fontSize = 18.sp, lineHeight = 25.sp, color = C.ink)
    val cue get() = TextStyle(fontFamily = text, fontSize = 24.sp, lineHeight = 31.sp, color = C.ink)
    val small get() = TextStyle(fontFamily = text, fontSize = 15.sp, lineHeight = 21.sp, color = C.dim)
    val link get() = TextStyle(fontFamily = text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = C.accent, textDecoration = TextDecoration.Underline)
}

/** A cream box with a dark bar on top and a hard shadow, like the launcher's panes. */
@Composable
fun Pane(modifier: Modifier = Modifier, fill: Boolean = false, bar: @Composable RowScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier) {
        Box(Modifier.matchParentSize().offset(4.dp, 4.dp).background(C.outline))
        Column(Modifier.fillMaxWidth().then(if (fill) Modifier.fillMaxHeight() else Modifier).background(C.pane).border(2.dp, C.outline)) {
            Row(
                Modifier.fillMaxWidth().background(C.header).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = bar,
            )
            Column(Modifier.padding(16.dp), content = content)
        }
    }
}

/** Mon to Sun. Filled = practised. A gap is just an empty square; nothing breaks. */
@Composable
fun WeekSquares(week: List<Boolean>, todayIndex: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        week.forEachIndexed { i, on ->
            Box(
                Modifier.size(14.dp).then(
                    if (on) Modifier.background(C.weekOn)
                    else Modifier.border(2.dp, if (i == todayIndex) C.headerText else C.headerDim),
                ),
            )
        }
    }
}

/** The one big green button. */
@Composable
fun BigButton(title: String, detail: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).background(C.button)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(title, Modifier.weight(1f), style = T.button)
        if (detail != null) BasicText(detail, style = T.small.copy(color = C.buttonText))
    }
}

/** A plain outlined button, for the quieter choice next to a [BigButton]. */
@Composable
fun QuietButton(title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.defaultMinSize(minHeight = 56.dp).border(2.dp, C.outline).background(C.pane)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) { BasicText(title, style = T.button.copy(color = C.ink)) }
}

@Composable
fun Link(text: String, onClick: () -> Unit) {
    BasicText(text, Modifier.clickable(role = Role.Button, onClick = onClick).padding(vertical = 8.dp), style = T.link)
}
