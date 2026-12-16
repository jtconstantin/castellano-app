package com.castellano.nudge

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.content.edit
import com.castellano.MainActivity
import com.castellano.R
import com.castellano.data.Store
import com.castellano.widget.SpanishWidget
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Practice away from the app (Jared's picks 1 and 2, 2026-12-16): one gentle reminder a day,
 * at a time you choose, taking turns between a podcast and an Argentine episode. Snooze it or
 * swap it; there's no streak and no list of missed days. Done fills that day's week square.
 */
data class Activity(
    val key: String,
    val title: String,
    val detail: String,
    val doneWhen: String,
    val openLabel: String,
    /** Opens in whatever app handles the link (Spotify, YouTube, the browser). */
    val link: String,
)

object Nudge {
    val Activities = listOf(
        Activity(
            "podcast", "Press play on a Spanish podcast",
            "During your commute or chores. Try Argentine Spanish from Scratch or Argento Podcast (Spanish with Nico).",
            "One episode or 5 minutes", "Open podcasts",
            "https://open.spotify.com/search/Argentine%20Spanish%20from%20Scratch",
        ),
        Activity(
            "episode", "Watch one Argentine episode",
            "With Spanish subtitles. Try Dreaming Spanish beginner videos, Soy Luna, or the film Un cuento chino.",
            "One episode or 10 minutes", "Open videos",
            "https://www.youtube.com/results?search_query=dreaming+spanish+superbeginner",
        ),
    )

    private const val Channel = "nudge"
    private const val NotificationId = 1
    const val ActionFire = "com.castellano.NUDGE"
    const val ActionDone = "com.castellano.NUDGE_DONE"
    const val ActionSwap = "com.castellano.NUDGE_SWAP"
    const val ActionSnooze = "com.castellano.NUDGE_SNOOZE"

    private fun sp(c: Context) = c.applicationContext.getSharedPreferences("nudge", Context.MODE_PRIVATE)

    fun enabled(c: Context) = sp(c).getBoolean("on", true)
    fun time(c: Context): LocalTime = LocalTime.of(sp(c).getInt("h", 18), sp(c).getInt("m", 0))

    /** Takes turns day by day. A swap today shows the other one until midnight. */
    fun today(c: Context, day: Long = Store.today()): Activity {
        val swapped = sp(c).getLong("swapDay", -1) == day
        val i = Math.floorMod(day + if (swapped) 1 else 0, Activities.size.toLong()).toInt()
        return Activities[i]
    }

    fun setTime(c: Context, h: Int, m: Int) {
        sp(c).edit { putInt("h", h); putInt("m", m); putBoolean("on", true) }
        schedule(c)
    }

    fun setEnabled(c: Context, on: Boolean) {
        sp(c).edit { putBoolean("on", on) }
        if (on) schedule(c) else cancel(c)
    }

    fun swap(c: Context) {
        val day = Store.today()
        val now = sp(c).getLong("swapDay", -1) == day
        sp(c).edit { putLong("swapDay", if (now) -1 else day) }
    }

    fun markDone(c: Context) {
        val p = Store.load(c)
        Store.save(c, p.copy(outsideDays = p.outsideDays + Store.today()))
        c.getSystemService(NotificationManager::class.java)?.cancel(NotificationId)
        SpanishWidget.updateAll(c)
    }

    fun doneToday(c: Context) = Store.today() in Store.load(c).outsideDays

    /** The next reminder at your time: today if it's still ahead, else tomorrow. Inexact, so no special permission. */
    fun schedule(c: Context, at: Long? = null) {
        if (!enabled(c)) return
        val zone = ZoneId.systemDefault()
        val next = at ?: run {
            val todayAt = LocalDate.now().atTime(time(c)).atZone(zone).toInstant().toEpochMilli()
            if (todayAt > System.currentTimeMillis()) todayAt
            else LocalDate.now().plusDays(1).atTime(time(c)).atZone(zone).toInstant().toEpochMilli()
        }
        val alarms = c.getSystemService(AlarmManager::class.java) ?: return
        alarms.setWindow(AlarmManager.RTC_WAKEUP, next, 10 * 60_000L, pending(c, ActionFire, 20))
    }

    private fun cancel(c: Context) {
        c.getSystemService(AlarmManager::class.java)?.cancel(pending(c, ActionFire, 20))
        c.getSystemService(NotificationManager::class.java)?.cancel(NotificationId)
    }

    fun show(c: Context) {
        if (doneToday(c)) return
        if (c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val nm = c.getSystemService(NotificationManager::class.java) ?: return
        // Low importance: it sits in the shade quietly, with no sound or pop-up.
        nm.createNotificationChannel(NotificationChannel(Channel, "Daily practice idea", NotificationManager.IMPORTANCE_LOW))
        val a = today(c)
        val open = PendingIntent.getActivity(
            c, 21, Intent(Intent.ACTION_VIEW, Uri.parse(a.link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(c, Channel)
            .setSmallIcon(R.drawable.ic_note)
            .setContentTitle(a.title)
            .setContentText("${a.doneWhen} counts.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("${a.detail} ${a.doneWhen} counts."))
            .setContentIntent(open)
            .setAutoCancel(true)
            .addAction(0, "Done", pending(c, ActionDone, 22))
            .addAction(0, "Swap", pending(c, ActionSwap, 23))
            .addAction(0, "In 1 hour", pending(c, ActionSnooze, 24))
            .build()
        nm.notify(NotificationId, n)
    }

    private fun pending(c: Context, action: String, code: Int): PendingIntent =
        PendingIntent.getBroadcast(
            c, code, Intent(c, NudgeReceiver::class.java).setAction(action),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    /** Where the in-app card's Open button goes. */
    fun openIntent(a: Activity) = Intent(Intent.ACTION_VIEW, Uri.parse(a.link))
}

class NudgeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Nudge.ActionFire -> { Nudge.show(context); Nudge.schedule(context) }
            Nudge.ActionDone -> Nudge.markDone(context)
            Nudge.ActionSwap -> { Nudge.swap(context); Nudge.show(context) }
            Nudge.ActionSnooze -> {
                context.getSystemService(NotificationManager::class.java)?.cancelAll()
                Nudge.schedule(context, System.currentTimeMillis() + 60 * 60_000L)
            }
            // After a restart or an update, alarms are gone: set the next one again.
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> Nudge.schedule(context)
        }
    }
}
