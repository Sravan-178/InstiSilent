package com.example.instisilent

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import java.util.*

class ClassScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarmsForSlots(activeSlots: List<String>) {
        for (dayEntry in SlotConstants.SLOT_MAP) {
            val dayName = dayEntry.key
            val daySlots = dayEntry.value
            val dayOfWeekInt = getDayOfWeek(dayName)

            for (slotId in activeSlots) {
                if (daySlots.containsKey(slotId)) {
                    val timeParts = daySlots[slotId]!!.split(":")
                    val hr = timeParts[0].toInt()
                    val min = timeParts[1].toInt()

                    // 50m for morning, 75m for afternoon
                    val duration = if (hr < 12) 50 else 75

                    setAlarm(dayOfWeekInt, hr, min, slotId, true)
                    setAlarm(dayOfWeekInt, hr, min + duration, slotId, false)
                }
            }
        }
    }

    private fun setAlarm(day: Int, h: Int, m: Int, slotId: String, isStart: Boolean) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, day)
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.WEEK_OF_YEAR, 1)
        }

        // Using SharedPreferences to get the custom names you typed in the UI
        val prefs = context.getSharedPreferences("InstiPrefs", Context.MODE_PRIVATE)
        val courseName = prefs.getString("course_$slotId", "Class $slotId") ?: "Class $slotId"
        val venueName = prefs.getString("venue_$slotId", "Insti") ?: "Insti"

        val intent = Intent(context, SilentModeReceiver::class.java).apply {
            putExtra("COURSE_NAME", courseName)
            putExtra("VENUE", venueName)
            putExtra("SHOULD_SILENT", isStart)
            action = "ACTION_${slotId}_${day}_${h}_${m}_$isStart"
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (calendar.timeInMillis % Int.MAX_VALUE).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // The "Security Fix": Checking if we are allowed to set exact alarms
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            } else {
                // If not allowed, send user to settings
                val settingsIntent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                settingsIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(settingsIntent)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }

    private fun getDayOfWeek(day: String) = when (day) {
        "Monday" -> Calendar.MONDAY
        "Tuesday" -> Calendar.TUESDAY
        "Wednesday" -> Calendar.WEDNESDAY
        "Thursday" -> Calendar.THURSDAY
        "Friday" -> Calendar.FRIDAY
        else -> Calendar.MONDAY
    }
}