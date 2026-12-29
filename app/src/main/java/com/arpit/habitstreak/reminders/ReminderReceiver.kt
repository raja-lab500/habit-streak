package com.arpit.habitstreak.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.arpit.habitstreak.data.AppDatabase
import com.arpit.habitstreak.data.scheduledDays
import com.arpit.habitstreak.domain.Weekdays
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(Reminders.EXTRA_HABIT_ID, 0L)
        if (habitId == 0L) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val db = AppDatabase.get(context)
                val habit = db.habitDao().getById(habitId)
                if (habit != null) {
                    val today = LocalDate.now()
                    val scheduled = Weekdays.isScheduled(habit.scheduledDays(), today)
                    val done = db.checkInDao().countFor(habitId, today.toString()) > 0
                    if (scheduled && !done) {
                        val title = listOf(habit.emoji, habit.name).filter { it.isNotBlank() }.joinToString(" ")
                        Reminders.show(context, habitId, title, "Time to check in. Keep the streak going.")
                    }
                    // Arm tomorrow's (or next scheduled day's) reminder.
                    Reminders.schedule(context, habitId, habit.reminderMinutes, habit.weekdays)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
