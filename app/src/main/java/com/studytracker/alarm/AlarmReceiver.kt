package com.studytracker.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.studytracker.data.model.Session
import com.studytracker.notifications.NotificationHelper
import java.util.Calendar

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SESSION_ALARM = "com.studytracker.ACTION_SESSION_ALARM"
        const val EXTRA_SESSION_ID = "session_id"
        const val EXTRA_SESSION_NAME = "session_name"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_SESSION_ALARM -> {
                val sessionId = intent.getIntExtra(EXTRA_SESSION_ID, -1)
                val sessionName = intent.getStringExtra(EXTRA_SESSION_NAME) ?: "Study Session"
                if (sessionId != -1) {
                    NotificationHelper.showSessionNotification(context, sessionId, sessionName)
                }
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                // Re-schedule alarms after reboot (handled by MainActivity on next launch)
            }
        }
    }
}

object AlarmScheduler {

    fun scheduleSession(context: Context, session: Session) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val timeParts = session.notificationTime.split(":")
        val hour = timeParts[0].toIntOrNull() ?: 0
        val minute = timeParts[1].toIntOrNull() ?: 0

        val days = session.repeatDays.split(",").mapNotNull { dayName ->
            when (dayName.trim()) {
                "SUN" -> Calendar.SUNDAY
                "MON" -> Calendar.MONDAY
                "TUE" -> Calendar.TUESDAY
                "WED" -> Calendar.WEDNESDAY
                "THU" -> Calendar.THURSDAY
                "FRI" -> Calendar.FRIDAY
                "SAT" -> Calendar.SATURDAY
                else -> null
            }
        }

        for (day in days) {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, day)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.WEEK_OF_YEAR, 1)
                }
            }

            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = AlarmReceiver.ACTION_SESSION_ALARM
                putExtra(AlarmReceiver.EXTRA_SESSION_ID, session.id)
                putExtra(AlarmReceiver.EXTRA_SESSION_NAME, session.name)
            }

            // Use session.id * 10 + day offset as unique request code
            val requestCode = session.id * 10 + day
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        }
    }

    fun cancelSession(context: Context, session: Session) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val days = session.repeatDays.split(",")

        days.forEachIndexed { _, dayName ->
            val day = when (dayName.trim()) {
                "SUN" -> Calendar.SUNDAY
                "MON" -> Calendar.MONDAY
                "TUE" -> Calendar.TUESDAY
                "WED" -> Calendar.WEDNESDAY
                "THU" -> Calendar.THURSDAY
                "FRI" -> Calendar.FRIDAY
                "SAT" -> Calendar.SATURDAY
                else -> return@forEachIndexed
            }
            val requestCode = session.id * 10 + day
            val intent = Intent(context, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent?.let { alarmManager.cancel(it) }
        }
    }
}
