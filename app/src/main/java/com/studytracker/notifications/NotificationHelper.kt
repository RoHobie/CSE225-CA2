package com.studytracker.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.studytracker.MainActivity
import com.studytracker.R

object NotificationHelper {

    const val CHANNEL_ID = "study_tracker_channel"
    const val CHANNEL_NAME = "Study Session Reminders"
    const val EXTRA_SESSION_ID = "session_id"
    const val EXTRA_SESSION_NAME = "session_name"
    const val ACTION_START_POMODORO = "com.studytracker.ACTION_START_POMODORO"

    fun createNotificationChannel(context: Context) {
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
            description = "Notifications for scheduled study sessions"
            enableVibration(true)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun showSessionNotification(context: Context, sessionId: Int, sessionName: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Pending intent: open Pomodoro screen for this session
        val intent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_START_POMODORO
            putExtra(EXTRA_SESSION_ID, sessionId)
            putExtra(EXTRA_SESSION_NAME, sessionName)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, sessionId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Study Session: $sessionName")
            .setContentText("Your study session is starting now. Tap to begin!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .build()

        manager.notify(sessionId, notification)
    }
}
