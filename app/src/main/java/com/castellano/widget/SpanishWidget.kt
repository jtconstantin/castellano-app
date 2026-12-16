package com.castellano.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import com.castellano.MainActivity
import com.castellano.R
import com.castellano.data.Plan
import com.castellano.data.Look
import com.castellano.data.Progress
import com.castellano.data.Speech
import com.castellano.data.Store
import com.castellano.data.Today
import java.time.LocalDate
import java.time.ZoneId

/**
 * The home screen widget (design draft 2026-12-16, states 1 to 5):
 * - Ready: the word of the day as a tiny quiz (tap the word to see it), and one big Empezar button.
 * - Back after 3+ days away: "¡Volviste!" and a 2 minute warm-up. Never a count of overdue cards.
 * - Done: "Listo por hoy", with one more clip offered but never pushed.
 * - 2 by 1: just the button, or a tick.
 */
class SpanishWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = updateAll(context)

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ActionReveal -> {
                val today = Store.today()
                val p = Store.load(context)
                // Tap again to hide it, in case you want to quiz yourself later.
                Store.save(context, p.copy(revealedDay = if (p.revealedDay == today) -1 else today))
                updateAll(context)
            }
            ActionListen -> {
                // The broadcast may only run ~10 seconds, plenty for one short sentence.
                val result = goAsync()
                val text = intent.getStringExtra(ExtraText).orEmpty()
                var speech: Speech? = null
                speech = Speech(context) { speech?.close(); runCatching { result.finish() } }
                speech.speak(text)
            }
            ActionMidnight -> updateAll(context)
            else -> super.onReceive(context, intent)
        }
    }

    companion object {
        private const val ActionReveal = "com.castellano.REVEAL"
        private const val ActionListen = "com.castellano.LISTEN"
        private const val ActionMidnight = "com.castellano.MIDNIGHT"
        private const val ExtraText = "text"
        const val ExtraStart = "start"
        const val ExtraClip = "clip"

        /** Redraws every Castellano widget. The app calls this when a session ends. */
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, SpanishWidget::class.java))
            if (ids.isNotEmpty()) {
                val views = views(context, Store.load(context), Store.today(), Look.load(context))
                ids.forEach { manager.updateAppWidget(it, views) }
            }
            scheduleMidnight(context)
        }

        /** Both sizes at once; Android shows the biggest one that fits the widget's space. */
        fun views(context: Context, p: Progress, today: Long, look: Look): RemoteViews =
            RemoteViews(mapOf(SizeF(100f, 40f) to small(context, p, today, look), SizeF(220f, 100f) to big(context, p, today, look)))

        fun big(context: Context, p: Progress, today: Long, look: Look = Look.load(context)): RemoteViews {
            val v = RemoteViews(context.packageName, R.layout.widget_big)
            frame(v, look, R.id.body)
            v.setInt(R.id.bar, "setBackgroundColor", look.header)
            v.setImageViewBitmap(R.id.title, Lettering.draw(context, "Castellano", look.headRes, 20f, look.headerText))
            v.setTextColor(R.id.week_text, look.headerDim)
            v.setTextColor(R.id.listen, look.accentText)
            v.setTextColor(R.id.hint, look.dim)
            v.setTextColor(R.id.done_sub, look.dim)
            v.setTextColor(R.id.more, look.accentText)
            v.setInt(R.id.go, "setBackgroundColor", look.buttonFill)
            v.setTextColor(R.id.go_sub, look.buttonText)
            v.setInt(R.id.tick, "setBackgroundColor", look.buttonFill)
            v.setInt(R.id.tick, "setColorFilter", look.buttonText)

            val week = Plan.week(p, today)
            val todayIndex = LocalDate.ofEpochDay(today).dayOfWeek.value - 1
            // Each square is a 2dp ring (outer colour) around a middle: the bar colour when empty,
            // filled in when you practised that day. Today's ring is brighter.
            squares.forEachIndexed { i, (ring, middle) ->
                val edge = if (week[i] || i == todayIndex) look.headerText else look.headerDim
                v.setInt(ring, "setBackgroundColor", edge)
                v.setInt(middle, "setBackgroundColor", if (week[i]) edge else look.header)
            }
            v.setTextViewText(R.id.week_text, Plan.weekText(p, today))
            v.setContentDescription(R.id.week_text, "${week.count { it }} days this week. ${Plan.weekText(p, today)}")

            fun word(text: String) = v.setImageViewBitmap(R.id.word, Lettering.draw(context, text, look.headRes, 34f, look.ink))
            fun button(text: String) = v.setImageViewBitmap(R.id.go_title, Lettering.draw(context, text, look.headRes, 24f, look.buttonText))

            when (val t = Today.of(p, today)) {
                is Today.Done -> {
                    v.setViewVisibility(R.id.ready_group, View.GONE)
                    v.setViewVisibility(R.id.done_group, View.VISIBLE)
                    v.setImageViewBitmap(R.id.done_title, Lettering.draw(context, "Listo por hoy", look.headRes, 28f, look.ink))
                    v.setOnClickPendingIntent(R.id.more, open(context, ExtraClip, 2))
                    v.setOnClickPendingIntent(R.id.done_group, open(context, null, 3))
                }
                is Today.Back -> {
                    word("¡Volviste!")
                    v.setContentDescription(R.id.word, "Volviste. Welcome back.")
                    v.setViewVisibility(R.id.listen, View.GONE)
                    v.setTextViewText(R.id.hint, "No catching up. A short warm-up with words you know.")
                    button("Arrancar")
                    v.setContentDescription(R.id.go, "Arrancar, ${t.session.summary}")
                    v.setTextViewText(R.id.go_sub, t.session.summary)
                    v.setOnClickPendingIntent(R.id.go, open(context, ExtraStart, 1))
                }
                is Today.Ready -> {
                    val w = t.word
                    word(w.word)
                    v.setTextViewText(R.id.listen, SpannableString("listen").apply { setSpan(UnderlineSpan(), 0, length, 0) })
                    v.setContentDescription(R.id.listen, "Listen to ${w.word}")
                    v.setTextViewText(
                        R.id.hint,
                        if (t.revealed) "${w.meaning}\n\"${w.example}\" ${w.exampleEn}"
                        else "What does it mean? Think, then tap the word.",
                    )
                    v.setContentDescription(R.id.word, if (t.revealed) "${w.word}. Tap to hide the meaning" else "${w.word}. Tap to see what it means")
                    v.setOnClickPendingIntent(R.id.word, broadcast(context, ActionReveal, 10))
                    v.setOnClickPendingIntent(R.id.hint, broadcast(context, ActionReveal, 11))
                    v.setOnClickPendingIntent(
                        R.id.listen,
                        broadcast(context, ActionListen, 12) { putExtra(ExtraText, "${w.word}. ${w.example}") },
                    )
                    button("Empezar")
                    v.setContentDescription(R.id.go, "Empezar, ${t.session.summary}")
                    v.setTextViewText(R.id.go_sub, t.session.summary)
                    v.setOnClickPendingIntent(R.id.go, open(context, ExtraStart, 1))
                }
            }
            return v
        }

        fun small(context: Context, p: Progress, today: Long, look: Look = Look.load(context)): RemoteViews {
            val v = RemoteViews(context.packageName, R.layout.widget_small)
            frame(v, look, R.id.done_group)
            v.setInt(R.id.go, "setBackgroundColor", look.buttonFill)
            v.setTextColor(R.id.go_sub, look.buttonText)
            v.setInt(R.id.tick, "setBackgroundColor", look.buttonFill)
            v.setInt(R.id.tick, "setColorFilter", look.buttonText)
            fun button(text: String) = v.setImageViewBitmap(R.id.go_title, Lettering.draw(context, text, look.headRes, 24f, look.buttonText))
            when (val t = Today.of(p, today)) {
                is Today.Done -> {
                    v.setViewVisibility(R.id.go, View.GONE)
                    v.setViewVisibility(R.id.done_group, View.VISIBLE)
                    v.setImageViewBitmap(R.id.done_title, Lettering.draw(context, "Listo", look.headRes, 26f, look.ink))
                    v.setOnClickPendingIntent(R.id.done_group, open(context, null, 3))
                }
                is Today.Back -> {
                    button("Arrancar")
                    v.setTextViewText(R.id.go_sub, "${t.session.minutes} min")
                    v.setContentDescription(R.id.go, "Arrancar, ${t.session.minutes} minutes")
                    v.setOnClickPendingIntent(R.id.go, open(context, ExtraStart, 1))
                }
                is Today.Ready -> {
                    button("Empezar")
                    v.setTextViewText(R.id.go_sub, "${t.session.minutes} min")
                    v.setContentDescription(R.id.go, "Empezar, ${t.session.minutes} minutes")
                    v.setOnClickPendingIntent(R.id.go, open(context, ExtraStart, 1))
                }
            }
            return v
        }

        /** The box, its 2dp outline and the hard shadow, in the theme's colours. */
        private fun frame(v: RemoteViews, look: Look, body: Int) {
            v.setInt(R.id.shadow, "setBackgroundColor", look.outline)
            v.setInt(R.id.outline, "setBackgroundColor", look.outline)
            v.setInt(body, "setBackgroundColor", look.pane)
        }

        private val squares = listOf(R.id.sq0 to R.id.sq0i, R.id.sq1 to R.id.sq1i, R.id.sq2 to R.id.sq2i, R.id.sq3 to R.id.sq3i, R.id.sq4 to R.id.sq4i, R.id.sq5 to R.id.sq5i, R.id.sq6 to R.id.sq6i)

        private fun open(context: Context, extra: String?, code: Int): PendingIntent {
            val i = Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            if (extra != null) i.putExtra(extra, true)
            return PendingIntent.getActivity(context, code, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }

        private fun broadcast(context: Context, action: String, code: Int, extras: Intent.() -> Unit = {}): PendingIntent {
            val i = Intent(context, SpanishWidget::class.java).setAction(action).apply(extras)
            return PendingIntent.getBroadcast(context, code, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }

        /** A new word and a fresh button just after midnight. Inexact is fine, so no alarm permission. */
        private fun scheduleMidnight(context: Context) {
            val at = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 60_000
            val alarms = context.getSystemService(AlarmManager::class.java) ?: return
            alarms.set(AlarmManager.RTC, at, broadcast(context, ActionMidnight, 13))
        }
    }
}
