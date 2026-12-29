package com.arpit.habitstreak.domain

import java.time.LocalDate

data class StreakResult(val current: Int, val best: Int)

/**
 * Walks day by day from [startDate] to [today].
 * - Only scheduled days count. Unscheduled days neither add to nor break a streak.
 * - A scheduled day that is not checked breaks the streak, except today, which is
 *   still open, so it does not break anything yet.
 * - Check-ins outside the start..today range are ignored.
 */
fun computeStreaks(
    scheduled: Set<Int>,
    startDate: LocalDate,
    checkIns: Set<LocalDate>,
    today: LocalDate,
): StreakResult {
    var run = 0
    var best = 0
    var day = startDate
    while (!day.isAfter(today)) {
        if (Weekdays.isScheduled(scheduled, day)) {
            if (day in checkIns) {
                run++
                if (run > best) best = run
            } else if (day != today) {
                run = 0
            }
        }
        day = day.plusDays(1)
    }
    return StreakResult(current = run, best = best)
}

fun HabitRecord.streaks(today: LocalDate): StreakResult =
    computeStreaks(scheduled, createdOn, checkIns, today)
