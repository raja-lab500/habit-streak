package com.arpit.habitstreak.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.arpit.habitstreak.MainActivity
import com.arpit.habitstreak.R
import com.arpit.habitstreak.data.AppDatabase
import com.arpit.habitstreak.domain.ReminderTime
import com.arpit.habitstreak.domain.Weekdays
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId

object Reminders {
    const val CHANNEL_ID = "habit_reminders"
    const val EXTRA_HABIT_ID = "habit_id"
    private const val REQUEST_BASE = 10_000

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = context.getString(R.string.reminder_channel_desc) }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Schedules (or cancels) the next reminder for one habit. Safe to call repeatedly. */
    fun schedule(context: Context, habitId: Long, minutes: Int?, weekdays: String) {
        val am = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_HABIT_ID, habitId)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode(habitId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        am.cancel(pi)
        if (minutes == null) return
        val days = Weekdays.parse(weekdays)
        if (days.isEmpty()) return
        val next = nextFireTime(minutes, days, LocalDateTime.now())
        val millis = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        // Inexact on purpose: no exact-alarm permission needed.
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
    }

    /** Next time, strictly after [now], that falls on a scheduled weekday at [minutes]. */
    fun nextFireTime(minutes: Int, days: Set<Int>, now: LocalDateTime): LocalDateTime =
        ReminderTime.nextFireTime(minutes, days, now)

    fun cancel(context: Context, habitId: Long) {
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode(habitId),
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pi != null) am.cancel(pi)
    }

    /** Re-arms every habit that has a reminder. Used after boot. */
    fun rescheduleAll(context: Context, onDone: () -> Unit = {}) {
        val app = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                AppDatabase.get(app).habitDao().getAll().forEach { h ->
                    schedule(app, h.id, h.reminderMinutes, h.weekdays)
                }
            } finally {
                onDone()
            }
        }
    }

    fun requestCode(habitId: Long): Int = REQUEST_BASE + (habitId % 100_000).toInt()

    fun show(context: Context, habitId: Long, title: String, text: String) {
        if (!hasNotificationPermission(context)) return
        createChannel(context)
        val open = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val contentPi = PendingIntent.getActivity(
            context,
            requestCode(habitId),
            open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(contentPi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(requestCode(habitId), n)
        } catch (_: SecurityException) {
            // Permission was revoked between the check and the call.
        }
    }
}
