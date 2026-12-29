package com.arpit.habitstreak

import android.app.Application
import com.arpit.habitstreak.reminders.Reminders

class HabitStreakApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this)
        Reminders.createChannel(this)
    }
}
