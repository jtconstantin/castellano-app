package com.castellano

import com.castellano.nudge.nextReminder
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderTest {
    private val zone = ZoneId.of("America/New_York")
    private fun at(month: Int, day: Int, h: Int, m: Int = 0) = ZonedDateTime.of(2027, month, day, h, m, 0, 0, zone).toInstant().toEpochMilli()
    private val six = LocalTime.of(18, 0)

    @Test fun todayIfStillAheadElseTomorrow() {
        assertEquals(at(1, 5, 18), nextReminder(at(1, 5, 9), six, 0, zone))
        assertEquals(at(1, 6, 18), nextReminder(at(1, 5, 18), six, 0, zone))
        assertEquals(at(2, 1, 18), nextReminder(at(1, 31, 20), six, 0, zone))
    }

    /** Opening the app sets the alarm again. A snooze still waiting has to win over tomorrow's reminder. */
    @Test fun aSnoozeSurvivesOpeningTheApp() {
        val snoozed = at(1, 5, 19)
        assertEquals(snoozed, nextReminder(at(1, 5, 18, 20), six, snoozed, zone))
        assertEquals(at(1, 6, 18), nextReminder(snoozed, six, snoozed, zone))
    }

    @Test fun staysAtSixWhenTheClocksChange() =
        assertEquals(at(3, 14, 18), nextReminder(at(3, 13, 19), six, 0, zone))
}
