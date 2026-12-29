package com.arpit.habitstreak.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Weekdays use ISO numbering: 1 = Monday ... 7 = Sunday. Stored as "1,3,5". */
object Weekdays {
    const val EVERY_DAY = "1,2,3,4,5,6,7"
    private val SHORT = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    fun parse(text: String): Set<Int> =
        text.split(',').mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.toSortedSet()

    fun format(days: Set<Int>): String = days.filter { it in 1..7 }.sorted().joinToString(",")

    fun isEveryDay(days: Set<Int>): Boolean = (1..7).all { it in days }

    fun isScheduled(days: Set<Int>, date: LocalDate): Boolean = date.dayOfWeek.value in days

    fun shortName(day: Int): String = SHORT[day - 1]

    fun summary(days: Set<Int>): String = when {
        days.isEmpty() -> "No days"
        isEveryDay(days) -> "Every day"
        days == setOf(1, 2, 3, 4, 5) -> "Weekdays"
        days == setOf(6, 7) -> "Weekends"
        else -> days.sorted().joinToString(", ") { shortName(it) }
    }
}

object ReminderTime {
    /** Minutes since midnight to a label such as "7:30 AM". */
    fun label(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        val h12 = if (h % 12 == 0) 12 else h % 12
        val suffix = if (h < 12) "AM" else "PM"
        return "%d:%02d %s".format(h12, m, suffix)
    }

    /** The first moment strictly after [now] at which the reminder time occurs. */
    fun nextOccurrence(minutes: Int, now: LocalDateTime): LocalDateTime {
        val candidate = now.toLocalDate().atTime(LocalTime.of(minutes / 60, minutes % 60))
        return if (candidate.isAfter(now)) candidate else candidate.plusDays(1)
    }

    /** Next time, strictly after [now], that falls on one of [days] (ISO numbers) at [minutes]. */
    fun nextFireTime(minutes: Int, days: Set<Int>, now: LocalDateTime): LocalDateTime {
        var candidate = nextOccurrence(minutes, now)
        var guard = 0
        while (candidate.dayOfWeek.value !in days && guard < 8) {
            candidate = candidate.plusDays(1)
            guard++
        }
        return candidate
    }
}
