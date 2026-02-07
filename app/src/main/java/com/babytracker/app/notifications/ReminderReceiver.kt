package com.babytracker.app.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.babytracker.app.BabyTrackerApp
import com.babytracker.app.MainActivity
import com.babytracker.app.R

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_TITLE = "reminder_title"
        const val EXTRA_MESSAGE = "reminder_message"
        const val EXTRA_TYPE = "reminder_type"
        const val EXTRA_NOTIFICATION_ID = "notification_id"

        const val TYPE_FEEDING = "feeding"
        const val TYPE_DIAPER = "diaper"
        const val TYPE_SLEEP = "sleep"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Baby Tracker"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Time to check on your baby"
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, BabyTrackerApp.CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
}
