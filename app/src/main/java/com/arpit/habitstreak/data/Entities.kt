package com.arpit.habitstreak.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.arpit.habitstreak.domain.HabitRecord
import com.arpit.habitstreak.domain.Weekdays
import java.time.LocalDate

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val emoji: String = "",
    val color: Int,
    val weekdays: String = Weekdays.EVERY_DAY,
    val reminderMinutes: Int? = null,
    val createdDate: String,
)

/** One row per habit per day that was checked off. Date is stored as yyyy-MM-dd. */
@Entity(
    tableName = "checkins",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("date")],
)
data class CheckIn(val habitId: Long, val date: String)

fun Habit.scheduledDays(): Set<Int> = Weekdays.parse(weekdays)

fun Habit.createdOn(): LocalDate = LocalDate.parse(createdDate)

fun Habit.toRecord(checks: Set<LocalDate>): HabitRecord =
    HabitRecord(id, scheduledDays(), createdOn(), checks)
