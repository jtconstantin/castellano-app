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
                val views = views(context, Store.load(context), Store.today())
                ids.forEach { manager.updateAppWidget(it, views) }
            }
            scheduleMidnight(context)
        }

        /** Both sizes at once; Android shows the biggest one that fits the widget's space. */
        fun views(context: Context, p: Progress, today: Long): RemoteViews =
            RemoteViews(mapOf(SizeF(100f, 40f) to small(context, p, today), SizeF(220f, 100f) to big(context, p, today)))

        fun big(context: Context, p: Progress, today: Long): RemoteViews {
            val v = RemoteViews(context.packageName, R.layout.widget_big)
            val week = Plan.week(p, today)
            val todayIndex = LocalDate.ofEpochDay(today).dayOfWeek.value - 1
            squares.forEachIndexed { i, id ->
                v.setImageViewResource(id, when {
                    week[i] -> R.drawable.sq_on
                    i == todayIndex -> R.drawable.sq_today
                    else -> R.drawable.sq_off
                })
            }
            v.setTextViewText(R.id.week_text, Plan.weekText(p, today))
            v.setContentDescription(R.id.week_text, "${week.count { it }} days this week. ${Plan.weekText(p, today)}")

            when (val t = Today.of(p, today)) {
                is Today.Done -> {
                    v.setViewVisibility(R.id.ready_group, View.GONE)
                    v.setViewVisibility(R.id.done_group, View.VISIBLE)
                    v.setOnClickPendingIntent(R.id.more, open(context, ExtraClip, 2))
                    v.setOnClickPendingIntent(R.id.done_group, open(context, null, 3))
                }
                is Today.Back -> {
                    v.setTextViewText(R.id.word, "¡Volviste!")
                    v.setViewVisibility(R.id.listen, View.GONE)
                    v.setTextViewText(R.id.hint, "No catching up. A short warm-up with words you know.")
                    v.setTextViewText(R.id.go_title, "Arrancar")
                    v.setTextViewText(R.id.go_sub, t.session.summary)
                    v.setOnClickPendingIntent(R.id.go, open(context, ExtraStart, 1))
                }
                is Today.Ready -> {
                    val w = t.word
                    v.setTextViewText(R.id.word, w.word)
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
                    v.setTextViewText(R.id.go_title, "Empezar")
                    v.setTextViewText(R.id.go_sub, t.session.summary)
                    v.setOnClickPendingIntent(R.id.go, open(context, ExtraStart, 1))
                }
            }
            return v
        }

        fun small(context: Context, p: Progress, today: Long): RemoteViews {
            val v = RemoteViews(context.packageName, R.layout.widget_small)
            when (val t = Today.of(p, today)) {
                is Today.Done -> {
                    v.setViewVisibility(R.id.go, View.GONE)
                    v.setViewVisibility(R.id.done_group, View.VISIBLE)
                    v.setOnClickPendingIntent(R.id.done_group, open(context, null, 3))
                }
                is Today.Back -> {
                    v.setTextViewText(R.id.go_title, "Arrancar")
                    v.setTextViewText(R.id.go_sub, "${t.session.minutes} min")
                    v.setOnClickPendingIntent(R.id.go, open(context, ExtraStart, 1))
                }
                is Today.Ready -> {
                    v.setTextViewText(R.id.go_title, "Empezar")
                    v.setTextViewText(R.id.go_sub, "${t.session.minutes} min")
                    v.setOnClickPendingIntent(R.id.go, open(context, ExtraStart, 1))
                }
            }
            return v
        }

        private val squares = intArrayOf(R.id.sq0, R.id.sq1, R.id.sq2, R.id.sq3, R.id.sq4, R.id.sq5, R.id.sq6)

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
