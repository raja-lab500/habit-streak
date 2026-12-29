package com.arpit.habitstreak.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class DateLogicTest {
    private val monday = LocalDate.of(2026, 12, 28)

    @Test
    fun parse_keepsOnlyValidDaysSortedAndUnique() {
        assertEquals(setOf(1, 3, 5), Weekdays.parse("5,1,3,x,9,3"))
    }

    @Test
    fun parse_emptyStringGivesEmptySet() {
        assertEquals(emptySet<Int>(), Weekdays.parse(""))
    }

    @Test
    fun format_sortsAndJoins() {
        assertEquals("1,3,7", Weekdays.format(setOf(7, 1, 3)))
    }

    @Test
    fun format_thenParse_roundTrips() {
        val days = setOf(2, 4, 6)
        assertEquals(days, Weekdays.parse(Weekdays.format(days)))
    }

    @Test
    fun everyDayConstant_isEveryDay() {
        assertTrue(Weekdays.isEveryDay(Weekdays.parse(Weekdays.EVERY_DAY)))
    }

    @Test
    fun sixDays_isNotEveryDay() {
        assertFalse(Weekdays.isEveryDay(setOf(1, 2, 3, 4, 5, 6)))
    }

    @Test
    fun summary_coversCommonPatterns() {
        assertEquals("Every day", Weekdays.summary(Weekdays.parse(Weekdays.EVERY_DAY)))
        assertEquals("Weekdays", Weekdays.summary(setOf(1, 2, 3, 4, 5)))
        assertEquals("Weekends", Weekdays.summary(setOf(6, 7)))
        assertEquals("Mon, Wed", Weekdays.summary(setOf(3, 1)))
        assertEquals("No days", Weekdays.summary(emptySet()))
    }

    @Test
    fun isScheduled_matchesIsoWeekday() {
        assertTrue(Weekdays.isScheduled(setOf(1), monday))
        assertFalse(Weekdays.isScheduled(setOf(2), monday))
    }

    @Test
    fun shortName_mondayFirst() {
        assertEquals("Mon", Weekdays.shortName(1))
        assertEquals("Sun", Weekdays.shortName(7))
    }

    @Test
    fun reminderLabel_midnightAndNoon() {
        assertEquals("12:00 AM", ReminderTime.label(0))
        assertEquals("12:30 PM", ReminderTime.label(750))
    }

    @Test
    fun reminderLabel_morningAndLateEvening() {
        assertEquals("8:00 AM", ReminderTime.label(480))
        assertEquals("11:59 PM", ReminderTime.label(1439))
        assertEquals("12:05 AM", ReminderTime.label(5))
    }

    @Test
    fun nextOccurrence_laterTodayWhenTimeNotPassed() {
        val now = LocalDateTime.of(2026, 12, 28, 7, 0)
        assertEquals(LocalDateTime.of(2026, 12, 28, 8, 0), ReminderTime.nextOccurrence(480, now))
    }

    @Test
    fun nextOccurrence_tomorrowWhenTimeAlreadyPassed() {
        val now = LocalDateTime.of(2026, 12, 28, 9, 0)
        assertEquals(LocalDateTime.of(2026, 12, 29, 8, 0), ReminderTime.nextOccurrence(480, now))
    }

    @Test
    fun nextOccurrence_exactlyNowMovesToTomorrow() {
        val now = LocalDateTime.of(2026, 12, 28, 8, 0)
        assertEquals(LocalDateTime.of(2026, 12, 29, 8, 0), ReminderTime.nextOccurrence(480, now))
    }

    @Test
    fun nextFireTime_skipsToNextScheduledWeekday() {
        // Monday 09:00, only Wednesdays scheduled, reminder at 08:00.
        val now = LocalDateTime.of(2026, 12, 28, 9, 0)
        assertEquals(LocalDateTime.of(2026, 12, 30, 8, 0), ReminderTime.nextFireTime(480, setOf(3), now))
    }

    @Test
    fun nextFireTime_sameWeekdayNextWeekWhenTodayPassed() {
        // Monday 09:00 with only Mondays: next Monday is 4 January 2027.
        val now = LocalDateTime.of(2026, 12, 28, 9, 0)
        assertEquals(LocalDateTime.of(2027, 1, 4, 8, 0), ReminderTime.nextFireTime(480, setOf(1), now))
    }

    @Test
    fun nextFireTime_usesTodayWhenStillAhead() {
        val now = LocalDateTime.of(2026, 12, 28, 7, 30)
        assertEquals(LocalDateTime.of(2026, 12, 28, 8, 0), ReminderTime.nextFireTime(480, setOf(1, 5), now))
    }

    @Test
    fun reminders_nextFireTimeDelegatesToSameRule() {
        val now = LocalDateTime.of(2026, 12, 28, 9, 0)
        assertEquals(
            ReminderTime.nextFireTime(480, setOf(3), now),
            com.arpit.habitstreak.reminders.Reminders.nextFireTime(480, setOf(3), now),
        )
    }
}
