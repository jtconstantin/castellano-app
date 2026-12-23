package com.castellano.nudge

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/**
 * When the next reminder goes off: a snooze that's still ahead, else your time today, else your
 * time tomorrow. Kept apart from Android so it can be tested.
 */
fun nextReminder(now: Long, time: LocalTime, snoozedUntil: Long, zone: ZoneId): Long {
    if (snoozedUntil > now) return snoozedUntil
    val day = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val today = day.atTime(time).atZone(zone).toInstant().toEpochMilli()
    return if (today > now) today else day.plusDays(1).atTime(time).atZone(zone).toInstant().toEpochMilli()
}
