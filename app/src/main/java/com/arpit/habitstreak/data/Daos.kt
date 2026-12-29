package com.arpit.habitstreak.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY id")
    fun observeAll(): Flow<List<Habit>>

    @Query("SELECT * FROM habits ORDER BY id")
    suspend fun getAll(): List<Habit>

    @Query("SELECT * FROM habits WHERE id = :id")
    fun observeById(id: Long): Flow<Habit?>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: Long): Habit?

    @Insert
    suspend fun insert(habit: Habit): Long

    @Update
    suspend fun update(habit: Habit)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM habits")
    suspend fun deleteAll()
}

@Dao
interface CheckInDao {
    @Query("SELECT * FROM checkins")
    fun observeAll(): Flow<List<CheckIn>>

    @Query("SELECT * FROM checkins")
    suspend fun getAll(): List<CheckIn>

    @Query("SELECT COUNT(*) FROM checkins WHERE habitId = :habitId AND date = :date")
    suspend fun countFor(habitId: Long, date: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(checkIn: CheckIn)

    @Query("DELETE FROM checkins WHERE habitId = :habitId AND date = :date")
    suspend fun delete(habitId: Long, date: String)

    @Query("DELETE FROM checkins WHERE habitId = :habitId")
    suspend fun deleteForHabit(habitId: Long)

    @Query("DELETE FROM checkins")
    suspend fun deleteAll()
}
