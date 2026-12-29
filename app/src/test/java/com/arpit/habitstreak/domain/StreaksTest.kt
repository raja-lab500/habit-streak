package com.arpit.habitstreak.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreaksTest {
    // 2026-12-28 is a Monday.
    private val today: LocalDate = LocalDate.of(2026, 12, 28)
    private val every = Weekdays.parse(Weekdays.EVERY_DAY)

    private fun d(day: Int): LocalDate = LocalDate.of(2026, 12, day)

    @Test
    fun everyDayRun_includingToday_countsCurrentAndBest() {
        val checks = setOf(d(24), d(25), d(26), d(27), d(28))
        val r = computeStreaks(every, d(24), checks, today)
        assertEquals(StreakResult(current = 5, best = 5), r)
    }

    @Test
    fun uncheckedToday_doesNotBreakCurrentStreak() {
        val checks = setOf(d(24), d(25), d(26), d(27))
        val r = computeStreaks(every, d(24), checks, today)
        assertEquals(StreakResult(current = 4, best = 4), r)
    }

    @Test
    fun missedPastDay_breaksTheStreak() {
        val checks = setOf(d(24), d(25), d(26), d(28))
        val r = computeStreaks(every, d(24), checks, today)
        assertEquals(StreakResult(current = 1, best = 3), r)
    }

    @Test
    fun unscheduledDays_neitherAddNorBreak() {
        // Mon and Wed only. Tue 22 is unscheduled and unchecked, so it must not break.
        val monWed = setOf(1, 3)
        val checks = setOf(d(21), d(23), d(28))
        val r = computeStreaks(monWed, d(21), checks, today)
        assertEquals(StreakResult(current = 3, best = 3), r)
    }

    @Test
    fun checkOnUnscheduledDay_doesNotExtendStreak() {
        // Only Mondays are scheduled. The Tuesday check-in must not count as a step.
        val monOnly = setOf(1)
        val checks = setOf(d(21), d(22), d(28))
        val r = computeStreaks(monOnly, d(21), checks, today)
        assertEquals(StreakResult(current = 2, best = 2), r)
    }

    @Test
    fun noCheckIns_givesZeroAndZero() {
        val r = computeStreaks(every, d(26), emptySet(), today)
        assertEquals(StreakResult(current = 0, best = 0), r)
    }

    @Test
    fun bestSurvivesALaterBreak() {
        val checks = setOf(d(20), d(21), d(22), d(23), d(25), d(26))
        val r = computeStreaks(every, d(20), checks, today)
        assertEquals(StreakResult(current = 0, best = 4), r)
    }

    @Test
    fun checkInsBeforeStartDate_areIgnored() {
        // Check-ins 20..25 are before the start date and must not extend the run.
        val checks = setOf(d(20), d(21), d(22), d(23), d(24), d(25), d(26), d(27), d(28))
        val r = computeStreaks(every, d(26), checks, today)
        assertEquals(StreakResult(current = 3, best = 3), r)
    }

    @Test
    fun checkInsAfterToday_areIgnored() {
        val checks = setOf(d(26), d(27), d(28), d(29), d(30))
        val r = computeStreaks(every, d(26), checks, today)
        assertEquals(StreakResult(current = 3, best = 3), r)
    }

    @Test
    fun emptySchedule_neverCounts() {
        val r = computeStreaks(emptySet(), d(20), setOf(d(21), d(22)), today)
        assertEquals(StreakResult(current = 0, best = 0), r)
    }

    @Test
    fun startToday_checkedGivesOne() {
        val r = computeStreaks(every, today, setOf(today), today)
        assertEquals(StreakResult(current = 1, best = 1), r)
    }

    @Test
    fun habitRecordExtension_usesCreatedDateAsStart() {
        val record = HabitRecord(
            id = 1L,
            scheduled = every,
            createdOn = d(26),
            checkIns = setOf(d(26), d(27)),
        )
        assertEquals(StreakResult(current = 2, best = 2), record.streaks(today))
    }

    @Test
    fun weekdaysOnlySchedule_weekendMissesDoNotBreak() {
        // Fri 25 and Mon 28 checked, Sat/Sun unchecked but unscheduled.
        val weekdays = Weekdays.parse("1,2,3,4,5")
        val checks = setOf(d(23), d(24), d(25), d(28))
        val r = computeStreaks(weekdays, d(23), checks, today)
        assertEquals(StreakResult(current = 4, best = 4), r)
    }
}
