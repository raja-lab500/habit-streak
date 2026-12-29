package com.arpit.habitstreak.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class HabitRepository(private val db: AppDatabase) {
    private val habitDao = db.habitDao()
    private val checkDao = db.checkInDao()

    fun observeHabits(): Flow<List<Habit>> = habitDao.observeAll()
    fun observeHabit(id: Long): Flow<Habit?> = habitDao.observeById(id)
    fun observeCheckIns(): Flow<List<CheckIn>> = checkDao.observeAll()

    suspend fun getHabit(id: Long): Habit? = habitDao.getById(id)
    suspend fun getAllHabits(): List<Habit> = habitDao.getAll()
    suspend fun getAllCheckIns(): List<CheckIn> = checkDao.getAll()

    /** Inserts a new habit (id 0) or updates an existing one. Returns the habit id. */
    suspend fun saveHabit(habit: Habit): Long =
        if (habit.id == 0L) {
            habitDao.insert(habit)
        } else {
            habitDao.update(habit)
            habit.id
        }

    suspend fun deleteHabit(id: Long) {
        db.withTransaction {
            checkDao.deleteForHabit(id)
            habitDao.deleteById(id)
        }
    }

    /** Flips the check-in for one habit and day, in one transaction. */
    suspend fun toggle(habitId: Long, date: LocalDate) {
        db.withTransaction {
            val key = date.toString()
            if (checkDao.countFor(habitId, key) > 0) {
                checkDao.delete(habitId, key)
            } else {
                checkDao.insert(CheckIn(habitId, key))
            }
        }
    }

    suspend fun resetAll() {
        db.withTransaction {
            checkDao.deleteAll()
            habitDao.deleteAll()
        }
    }

    /** Replaces everything with the parsed backup. All or nothing. */
    suspend fun replaceAll(parsed: Backup.Parsed) {
        db.withTransaction {
            checkDao.deleteAll()
            habitDao.deleteAll()
            val newIds = HashMap<Long, Long>()
            for (h in parsed.habits) {
                newIds[h.id] = habitDao.insert(h.copy(id = 0L))
            }
            for ((oldId, date) in parsed.checkIns) {
                val newId = newIds[oldId]
                if (newId != null) checkDao.insert(CheckIn(newId, date))
            }
        }
    }
}
