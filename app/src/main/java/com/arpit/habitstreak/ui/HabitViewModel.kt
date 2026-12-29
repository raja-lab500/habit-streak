package com.arpit.habitstreak.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.arpit.habitstreak.data.AppDatabase
import com.arpit.habitstreak.data.Backup
import com.arpit.habitstreak.data.Habit
import com.arpit.habitstreak.data.HabitRepository
import com.arpit.habitstreak.data.toRecord
import com.arpit.habitstreak.domain.HabitRecord
import com.arpit.habitstreak.domain.Weekdays
import com.arpit.habitstreak.reminders.Reminders
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class Snapshot(val habits: List<Habit>, val records: List<HabitRecord>) {
    fun record(id: Long): HabitRecord? = records.firstOrNull { it.id == id }
    fun habit(id: Long): Habit? = habits.firstOrNull { it.id == id }
}

/** What the habit editor holds while the user types. */
data class HabitForm(
    val id: Long = 0L,
    val name: String = "",
    val emoji: String = "",
    val color: Int = HabitPalette.first(),
    val weekdays: Set<Int> = (1..7).toSet(),
    val reminderMinutes: Int? = null,
) {
    val canSave: Boolean get() = name.isNotBlank() && weekdays.isNotEmpty()
}

class HabitViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val repo = HabitRepository(db)

    val snapshot: StateFlow<Snapshot> = combine(
        db.habitDao().observeAll(),
        db.checkInDao().observeAll(),
    ) { habits, checks ->
        val byHabit = checks.groupBy({ it.habitId }, { LocalDate.parse(it.date) })
        Snapshot(
            habits = habits,
            records = habits.map { h -> h.toRecord((byHabit[h.id] ?: emptyList()).toSet()) },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Snapshot(emptyList(), emptyList()))

    fun toggle(habitId: Long, date: LocalDate) {
        viewModelScope.launch { repo.toggle(habitId, date) }
    }

    fun save(form: HabitForm, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val existing = if (form.id != 0L) repo.getHabit(form.id) else null
            val habit = Habit(
                id = form.id,
                name = form.name.trim(),
                emoji = form.emoji.trim(),
                color = form.color,
                weekdays = Weekdays.format(form.weekdays),
                reminderMinutes = form.reminderMinutes,
                createdDate = existing?.createdDate ?: LocalDate.now().toString(),
            )
            val id = repo.saveHabit(habit)
            Reminders.schedule(getApplication(), id, habit.reminderMinutes, habit.weekdays)
            onSaved(id)
        }
    }

    fun delete(habitId: Long) {
        viewModelScope.launch {
            Reminders.cancel(getApplication(), habitId)
            repo.deleteHabit(habitId)
        }
    }

    fun resetAll(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.getAllHabits().forEach { Reminders.cancel(getApplication(), it.id) }
            repo.resetAll()
            onDone()
        }
    }

    suspend fun exportJson(): String = Backup.toJson(repo.getAllHabits(), repo.getAllCheckIns())

    fun importJson(text: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val parsed = Backup.parse(text)
                repo.getAllHabits().forEach { Reminders.cancel(getApplication(), it.id) }
                repo.replaceAll(parsed)
                Reminders.rescheduleAll(getApplication())
                onResult("Imported ${parsed.habits.size} habits.")
            } catch (e: IllegalArgumentException) {
                onResult(e.message ?: "Import failed.")
            }
        }
    }
}
