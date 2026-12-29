package com.arpit.habitstreak.data

import com.arpit.habitstreak.domain.Weekdays
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime

object Backup {
    private const val FORMAT = 1
    private const val APP_NAME = "Habit Streak"

    class Parsed(val habits: List<Habit>, val checkIns: List<Pair<Long, String>>)

    fun toJson(habits: List<Habit>, checkIns: List<CheckIn>): String {
        val habitArr = JSONArray()
        for (h in habits) {
            habitArr.put(
                JSONObject()
                    .put("id", h.id)
                    .put("name", h.name)
                    .put("emoji", h.emoji)
                    .put("color", h.color)
                    .put("weekdays", h.weekdays)
                    .put("reminderMinutes", h.reminderMinutes ?: JSONObject.NULL)
                    .put("createdDate", h.createdDate)
            )
        }
        val checkArr = JSONArray()
        for (c in checkIns) {
            checkArr.put(JSONObject().put("habitId", c.habitId).put("date", c.date))
        }
        return JSONObject()
            .put("app", APP_NAME)
            .put("format", FORMAT)
            .put("exportedAt", LocalDateTime.now().toString())
            .put("habits", habitArr)
            .put("checkIns", checkArr)
            .toString(2)
    }

    /** Throws IllegalArgumentException with a friendly message if the text is not a backup. */
    fun parse(text: String): Parsed {
        try {
            val root = JSONObject(text)
            if (!root.has("habits")) throw IllegalArgumentException("This is not a Habit Streak backup.")
            val habitArr = root.getJSONArray("habits")
            val habits = ArrayList<Habit>()
            for (i in 0 until habitArr.length()) {
                val o = habitArr.getJSONObject(i)
                val parsedDays = Weekdays.parse(o.optString("weekdays", Weekdays.EVERY_DAY))
                val days = if (parsedDays.isEmpty()) Weekdays.parse(Weekdays.EVERY_DAY) else parsedDays
                habits.add(
                    Habit(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        emoji = o.optString("emoji", ""),
                        color = o.getInt("color"),
                        weekdays = Weekdays.format(days),
                        reminderMinutes = if (o.isNull("reminderMinutes")) null else o.getInt("reminderMinutes"),
                        createdDate = LocalDate.parse(o.getString("createdDate")).toString(),
                    )
                )
            }
            val checks = ArrayList<Pair<Long, String>>()
            val checkArr = root.optJSONArray("checkIns")
            if (checkArr != null) {
                for (i in 0 until checkArr.length()) {
                    val o = checkArr.getJSONObject(i)
                    checks.add(o.getLong("habitId") to LocalDate.parse(o.getString("date")).toString())
                }
            }
            return Parsed(habits, checks)
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: Exception) {
            throw IllegalArgumentException("This file could not be read as a Habit Streak backup.")
        }
    }
}
