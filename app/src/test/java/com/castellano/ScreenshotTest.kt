package com.castellano

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.castellano.data.CardState
import com.castellano.data.Deck
import com.castellano.data.Progress
import com.castellano.ui.CardScreen
import com.castellano.ui.Desk
import com.castellano.ui.DoneScreen
import com.castellano.ui.HomeScreen
import com.castellano.widget.SpanishWidget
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
    @Test fun learnCard() { compose.setContent { Desk { CardScreen(Deck.cards[1], true, 1, 9, false, {}, {}, {}, {}) } }; save("app-learn") }
    @Test fun cardFront() { compose.setContent { Desk { CardScreen(Deck.cards[1], false, 2, 5, false, {}, {}, {}, {}) } }; save("app-card") }
    @Test fun cardBack() { compose.setContent { Desk { CardScreen(Deck.cards[10], false, 3, 5, true, {}, {}, {}, {}) } }; save("app-card-answer") }
    @Test fun clip() { compose.setContent { Desk { CardScreen(Deck.cards.first { it.isClip }, false, 5, 5, true, {}, {}, {}, {}) } }; save("app-clip") }
    @Test fun doneScreen() { compose.setContent { Desk { DoneScreen(5, {}, {}) } }; save("app-done") }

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
    }
}
