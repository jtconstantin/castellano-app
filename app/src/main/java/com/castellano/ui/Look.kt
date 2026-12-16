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
import com.castellano.R

/** The retro launcher's Olive theme and fonts, so the app and its widget match the home screen. */
object C {
    val header = Color(0xFF353F27)
    val headerText = Color(0xFFF2EBD3)
    val headerDim = Color(0xFFC7CDB0)
    val pane = Color(0xFFF4EED3)
    val desk = Color(0xFFD2BE98)
    val ink = Color(0xFF2B2117)
    val dim = Color(0xFF4F4130)
    val accent = Color(0xFF4E6B2E)
    val weekOn = Color(0xFFB9D08A)
}

object T {
    private val jersey = FontFamily(Font(R.font.jersey10))
    private val plex = FontFamily(Font(R.font.plex_sans, FontWeight.Normal), Font(R.font.plex_sans, FontWeight.SemiBold))
    val bar = TextStyle(fontFamily = jersey, fontSize = 24.sp, color = C.headerText)
    val big = TextStyle(fontFamily = jersey, fontSize = 48.sp, lineHeight = 46.sp, color = C.ink)
    val button = TextStyle(fontFamily = jersey, fontSize = 28.sp, color = C.pane)
    val body = TextStyle(fontFamily = plex, fontSize = 18.sp, lineHeight = 25.sp, color = C.ink)
    val cue = TextStyle(fontFamily = plex, fontSize = 24.sp, lineHeight = 31.sp, color = C.ink)
    val small = TextStyle(fontFamily = plex, fontSize = 15.sp, lineHeight = 21.sp, color = C.dim)
    val link = TextStyle(fontFamily = plex, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = C.accent, textDecoration = TextDecoration.Underline)
}

/** A cream box with a dark bar on top and a hard shadow, like the launcher's panes. */
@Composable
fun Pane(modifier: Modifier = Modifier, fill: Boolean = false, bar: @Composable RowScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier) {
        Box(Modifier.matchParentSize().offset(4.dp, 4.dp).background(C.header))
        Column(Modifier.fillMaxWidth().then(if (fill) Modifier.fillMaxHeight() else Modifier).background(C.pane).border(2.dp, C.header)) {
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
        modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).background(C.accent)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(title, Modifier.weight(1f), style = T.button)
        if (detail != null) BasicText(detail, style = T.small.copy(color = C.pane))
    }
}

/** A plain outlined button, for the quieter choice next to a [BigButton]. */
@Composable
fun QuietButton(title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.defaultMinSize(minHeight = 56.dp).border(2.dp, C.header).background(C.pane)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) { BasicText(title, style = T.button.copy(color = C.ink)) }
}

@Composable
fun Link(text: String, onClick: () -> Unit) {
    BasicText(text, Modifier.clickable(role = Role.Button, onClick = onClick).padding(vertical = 8.dp), style = T.link)
}
