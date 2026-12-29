package com.arpit.habitstreak.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StatsTest {
    private val today: LocalDate = LocalDate.of(2026, 12, 28)
    private val every = Weekdays.parse(Weekdays.EVERY_DAY)

    private fun d(day: Int): LocalDate = LocalDate.of(2026, 12, day)

    private fun record(
        id: Long = 1L,
        scheduled: Set<Int> = every,
        createdOn: LocalDate = LocalDate.of(2026, 1, 1),
        checks: Set<LocalDate> = emptySet(),
    ) = HabitRecord(id, scheduled, createdOn, checks)

    @Test
    fun dayState_futureDay() {
        assertEquals(DayState.FUTURE, dayState(record(), d(29), today))
    }

    @Test
    fun dayState_beforeStartDate() {
        assertEquals(DayState.BEFORE_START, dayState(record(createdOn = d(26)), d(25), today))
    }

    @Test
    fun dayState_doneMissedAndOpenToday() {
        val r = record(checks = setOf(d(26)))
        assertEquals(DayState.DONE, dayState(r, d(26), today))
        assertEquals(DayState.MISSED, dayState(r, d(27), today))
        assertEquals(DayState.OPEN_TODAY, dayState(r, today, today))
    }

    @Test
    fun dayState_notScheduled() {
        val r = record(scheduled = setOf(1))
        assertEquals(DayState.NOT_SCHEDULED, dayState(r, d(22), today))
    }

    @Test
    fun completionRate_sevenDayWindow_leavesOpenTodayOut() {
        // Window is 22..28. Checked 22..26 (5 days). 27 missed. 28 open and excluded.
        val r = record(checks = setOf(d(22), d(23), d(24), d(25), d(26)))
        val rate = completionRate(listOf(r), 7, today)
        assertEquals(Rate(done = 5, total = 6), rate)
        assertEquals(83, rate.percent)
    }

    @Test
    fun completionRate_ignoresUnscheduledDays() {
        // Only Mondays scheduled. In the 7-day window 22..28 the only Monday is today (open).
        val r = record(scheduled = setOf(1))
        val rate = completionRate(listOf(r), 7, today)
        assertEquals(Rate(0, 0), rate)
        assertNull(rate.percent)
    }

    @Test
    fun completionRate_countsOnlyFromCreatedDate() {
        val r = record(createdOn = d(26), checks = setOf(d(26), d(27)))
        val rate = completionRate(listOf(r), 30, today)
        assertEquals(Rate(2, 2), rate)
        assertEquals(100, rate.percent)
    }

    @Test
    fun completionRate_combinesHabits() {
        val a = record(id = 1L, checks = setOf(d(26), d(27), d(28)))
        val b = record(id = 2L, checks = setOf(d(27)))
        // Window 26..28 days (3 days) for each habit: a = 3 of 3 (today checked), b = 1 of 2 (26 missed, 28 open).
        val rate = completionRate(listOf(a, b), 3, today)
        assertEquals(Rate(done = 4, total = 5), rate)
    }

    @Test
    fun completionRate_noRecords_isNullPercent() {
        val rate = completionRate(emptyList(), 7, today)
        assertEquals(Rate(0, 0), rate)
        assertNull(rate.percent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun completionRate_rejectsZeroDays() {
        completionRate(emptyList(), 0, today)
    }

    @Test
    fun todayRate_countsOnlyScheduledHabitsStartedByToday() {
        val checked = record(id = 1L, checks = setOf(today))
        val open = record(id = 2L)
        val otherDay = record(id = 3L, scheduled = setOf(2))
        val notStarted = record(id = 4L, createdOn = d(29))
        assertEquals(Rate(done = 1, total = 2), todayRate(listOf(checked, open, otherDay, notStarted), today))
    }

    @Test
    fun checkInsOn_andTotalCheckIns() {
        val a = record(id = 1L, checks = setOf(d(27), d(28)))
        val b = record(id = 2L, checks = setOf(d(28)))
        assertEquals(2, checkInsOn(listOf(a, b), d(28)))
        assertEquals(0, checkInsOn(listOf(a, b), d(20)))
        assertEquals(3, totalCheckIns(listOf(a, b)))
    }
}
