package com.castellano

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.castellano.data.Answer
import com.castellano.data.Ask
import com.castellano.data.CardState
import com.castellano.data.Deck
import com.castellano.data.Progress
import com.castellano.data.Step
import com.castellano.ui.CardScreen
import com.castellano.ui.Desk
import com.castellano.ui.DoneScreen
import com.castellano.ui.HomeScreen
import com.castellano.ui.PathScreen
import com.castellano.widget.SpanishWidget
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/** Renders the app screens and the widget states to app/build/screenshots/ (cover screen size). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h640dp-xhdpi")
class ScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 18).toEpochDay() // a Friday
    private val monday = today - 4
    private val ready = Progress(doneDays = setOf(monday, monday + 1, monday + 3))
    private val done = Progress(doneDays = setOf(monday, monday + 1, monday + 3, today))
    private val back = Progress(
        cards = Deck.cards.take(6).associate { it.id to CardState(2, today + 2) },
        doneDays = setOf(today - 9),
    )

    private fun save(name: String) {
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun home() { compose.setContent { Desk { HomeScreen(ready, today, {}, {}, {}, {}) } }; save("app-home") }
    private fun nudge(done: Boolean = false) = com.castellano.ui.NudgeUi(
        com.castellano.nudge.Nudge.Activities[0].title, com.castellano.nudge.Nudge.Activities[0].detail,
        com.castellano.nudge.Nudge.Activities[0].doneWhen, "Open podcasts", done, "6:00 PM", true, true,
        {}, {}, {}, {}, {}, {},
    )
    @Test @Config(qualifiers = "w400dp-h900dp-xhdpi")
    fun homeNudge() { compose.setContent { Desk { HomeScreen(ready, today, {}, {}, {}, {}, nudge = nudge()) } }; save("app-home-nudge") }
    @Test fun homeRevealed() { compose.setContent { Desk { HomeScreen(ready.copy(revealedDay = today), today, {}, {}, {}, {}) } }; save("app-home-revealed") }
    @Test fun homeBack() { compose.setContent { Desk { HomeScreen(back, today, {}, {}, {}, {}) } }; save("app-home-back") }
    private fun card(name: String, step: Step, revealed: Boolean = false) {
        compose.setContent { Desk { CardScreen(step, 2, 9, revealed, today, {}, {}, {}, {}) } }; save(name)
    }
    @Test fun learnCard() = card("app-learn", Step(Deck.cards[1], Ask.Meet))
    @Test fun sayCard() = card("app-card", Step(Deck.cards[1], Ask.Say))
    @Test fun sayAnswer() = card("app-card-answer", Step(Deck.cards[10], Ask.Say), true)
    @Test fun typeCard() = card("app-type", Step(Deck.byId["g-salir"]!!, Ask.Type))
    @Test fun clip() = card("app-clip", Step(Deck.cards.first { it.isClip }, Ask.Hear), true)
    @Test fun doneScreen() { compose.setContent { Desk { DoneScreen(5, {}, {}, "4 of 5 right. On to stage 2: Keep it going.") } }; save("app-done") }
    @Test @Config(qualifiers = "w400dp-h2400dp-xhdpi")
    fun path() { compose.setContent { Desk { PathScreen(ready.copy(cards = Deck.cards.take(20).associate { it.id to CardState(3, today + 2) }), {}, {}) } }; save("app-path") }

    /** Taps the words of an answer in order, checks it, and sees it marked right. */
    @Test fun buildingAnAnswerIsMarked() {
        val c = Deck.byId["vos-deDonde"]!!
        var revealed by mutableStateOf(false); var got: Boolean? = null
        compose.setContent { Desk { CardScreen(Step(c, Ask.Build), 1, 1, revealed, today, { revealed = true }, {}, { got = it }, {}) } }
        save("app-build")
        Answer.words(c.spanish).forEach { compose.onNodeWithText(it).performClick() }
        compose.onNodeWithText("Check").performClick()
        compose.onNodeWithText("Right.").assertExists()
        save("app-build-right")
        compose.onNodeWithText("Next").performClick()
        assertEquals(true, got)
    }

    /** One letter off gets a second look; a wrong answer can still be overruled. */
    @Test fun typingIsForgivingOnce() {
        val c = Deck.byId["g-salir"]!!
        var revealed by mutableStateOf(false); var got: Boolean? = null
        compose.setContent { Desk { CardScreen(Step(c, Ask.Check), 1, 1, revealed, today, { revealed = true }, {}, { got = it }, {}) } }
        compose.onNode(hasSetTextAction()).performTextInput("vas a salir esta nocha")
        compose.onNodeWithText("Check").performClick()
        compose.onNodeWithText("Nearly. One letter is off.").assertExists()
        compose.onNodeWithText("Check").performClick()
        compose.onNodeWithText("Mine's fine").performClick()
        assertEquals(true, got)
    }

    /** The widget's RemoteViews, inflated and drawn the way a launcher would. */
    @Test fun widgetStates() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val d = ctx.resources.displayMetrics.density
        fun shot(name: String, w: Int, h: Int, views: android.widget.RemoteViews) {
            val parent = FrameLayout(ctx)
            val v = views.apply(ctx, parent)
            parent.addView(v, FrameLayout.LayoutParams((w * d).toInt(), (h * d).toInt()))
            parent.measure(View.MeasureSpec.makeMeasureSpec((w * d).toInt(), View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec((h * d).toInt(), View.MeasureSpec.EXACTLY))
            parent.layout(0, 0, (w * d).toInt(), (h * d).toInt())
            val bmp = Bitmap.createBitmap((w * d).toInt(), (h * d).toInt(), Bitmap.Config.ARGB_8888)
            Canvas(bmp).apply { drawColor(0xFFC4AE86.toInt()); parent.draw(this) }
            File("build/screenshots").mkdirs()
            File("build/screenshots/$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        shot("widget-1-ready", 360, 175, SpanishWidget.big(ctx, ready, today))
        shot("widget-2-revealed", 360, 175, SpanishWidget.big(ctx, ready.copy(revealedDay = today), today))
        shot("widget-3-done", 360, 175, SpanishWidget.big(ctx, done, today))
        shot("widget-4-back", 360, 175, SpanishWidget.big(ctx, back, today))
        shot("widget-5-small-ready", 170, 80, SpanishWidget.small(ctx, ready, today))
        shot("widget-5-small-done", 170, 80, SpanishWidget.small(ctx, done, today))
        // The launcher's Pinstripe theme (gray boxes, sage desk) with VT323 headings.
        val pin = com.castellano.data.Look(
            header = 0xFFD8D8D8.toInt(), headerText = 0xFF1E1E1E.toInt(), headerDim = 0xFF505050.toInt(),
            pane = 0xFFD8D8D8.toInt(), desk = 0xFF78BAAC.toInt(), ink = 0xFF1E1E1E.toInt(), dim = 0xFF404040.toInt(),
            accent = 0xFF1E1E1E.toInt(), outline = 0xFF1E1E1E.toInt(), headFont = "VT323", bodyFont = "IBM Plex Mono",
        )
        shot("widget-6-pinstripe", 360, 175, SpanishWidget.big(ctx, ready, today, pin))
        val dracula = com.castellano.data.Look(
            header = 0xFF44475A.toInt(), headerText = 0xFFF8F8F2.toInt(), headerDim = 0xFFFFA8DA.toInt(),
            pane = 0xFF282A36.toInt(), desk = 0xFF1E1F29.toInt(), ink = 0xFFF8F8F2.toInt(), dim = 0xFFBD93F9.toInt(),
            accent = 0xFFFF79C6.toInt(), outline = 0xFF44475A.toInt(), headFont = "W95FA",
        )
        shot("widget-7-dracula", 360, 175, SpanishWidget.big(ctx, done, today, dracula))
        // The tall layout in Jared's own look: the launcher's real Pinstripe colours with Micro 5-style headings.
        val his = pin.copy(headerText = 0xFF111111.toInt(), headerDim = 0xFF3C3C3C.toInt(), ink = 0xFF111111.toInt(), dim = 0xFF3C3C3C.toInt(), accent = 0xFF2F6F62.toInt(), headFont = "W95FA")
        assertEquals(true, com.castellano.data.Look.contrast(his.buttonText, his.buttonFill) >= 4.5)
        val some = ready.copy(cards = com.castellano.data.Program.cards(0).take(20).mapIndexed { i, c -> c.id to CardState(if (i < 12) 3 else 1, today + 2) }.toMap())
        shot("widget-8-tall-ready", 370, 540, SpanishWidget.tall(ctx, some, today, his))
        shot("widget-8-tall-revealed", 370, 540, SpanishWidget.tall(ctx, some.copy(revealedDay = today), today, his))
        shot("widget-8-tall-done", 370, 540, SpanishWidget.tall(ctx, some.copy(doneDays = done.doneDays), today, his))
        shot("widget-8-tall-olive", 370, 540, SpanishWidget.tall(ctx, some, today))
        val least = SpanishWidget.TallFrom
        shot("widget-8-tall-least", least.width.toInt(), least.height.toInt(), SpanishWidget.tall(ctx, some.copy(revealedDay = today), today, dracula))
    }
}
