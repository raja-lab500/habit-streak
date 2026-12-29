package com.arpit.habitstreak.domain

import java.time.LocalDate
import kotlin.math.roundToInt

data class HabitRecord(
    val id: Long,
    val scheduled: Set<Int>,
    val createdOn: LocalDate,
    val checkIns: Set<LocalDate>,
)

data class Rate(val done: Int, val total: Int) {
    val percent: Int? get() = if (total == 0) null else (done * 100.0 / total).roundToInt()
}

enum class DayState { FUTURE, BEFORE_START, DONE, NOT_SCHEDULED, OPEN_TODAY, MISSED }

fun dayState(record: HabitRecord, date: LocalDate, today: LocalDate): DayState = when {
    date.isAfter(today) -> DayState.FUTURE
    date.isBefore(record.createdOn) -> DayState.BEFORE_START
    date in record.checkIns -> DayState.DONE
    !Weekdays.isScheduled(record.scheduled, date) -> DayState.NOT_SCHEDULED
    date == today -> DayState.OPEN_TODAY
    else -> DayState.MISSED
}

/**
 * Completion over the last [days] days including today, across all habits.
 * Only scheduled days from each habit's start date count. Today is left out
 * while it is still unchecked, so the rate is not penalised mid-day.
 */
fun completionRate(records: List<HabitRecord>, days: Int, today: LocalDate): Rate {
    require(days >= 1) { "days must be at least 1" }
    val from = today.minusDays((days - 1).toLong())
    var done = 0
    var total = 0
    for (r in records) {
        var d = if (from.isAfter(r.createdOn)) from else r.createdOn
        while (!d.isAfter(today)) {
            if (Weekdays.isScheduled(r.scheduled, d)) {
                if (d in r.checkIns) {
                    done++
                    total++
                } else if (d != today) {
                    total++
                }
            }
            d = d.plusDays(1)
        }
    }
    return Rate(done, total)
}

/** Today's scheduled habits and how many are checked. */
fun todayRate(records: List<HabitRecord>, today: LocalDate): Rate {
    var done = 0
    var total = 0
    for (r in records) {
        if (!today.isBefore(r.createdOn) && Weekdays.isScheduled(r.scheduled, today)) {
            total++
            if (today in r.checkIns) done++
        }
    }
    return Rate(done, total)
}

fun checkInsOn(records: List<HabitRecord>, date: LocalDate): Int = records.count { date in it.checkIns }

fun totalCheckIns(records: List<HabitRecord>): Int = records.sumOf { it.checkIns.size }
