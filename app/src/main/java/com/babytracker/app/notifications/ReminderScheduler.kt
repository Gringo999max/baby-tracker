package com.babytracker.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object ReminderScheduler {

    private const val FEEDING_REMINDER_ID = 1001
    private const val DIAPER_REMINDER_ID = 1002

    fun scheduleFeedingReminder(context: Context, intervalHours: Float) {
        val intervalMillis = (intervalHours * 3600000).toLong()
        scheduleRepeating(
            context = context,
            requestCode = FEEDING_REMINDER_ID,
            title = "Feeding Time",
            message = "It might be time to feed your baby",
            type = ReminderReceiver.TYPE_FEEDING,
            intervalMillis = intervalMillis
        )
    }

    fun scheduleDiaperReminder(context: Context, intervalHours: Float) {
        val intervalMillis = (intervalHours * 3600000).toLong()
        scheduleRepeating(
            context = context,
            requestCode = DIAPER_REMINDER_ID,
            title = "Diaper Check",
            message = "Time to check your baby's diaper",
            type = ReminderReceiver.TYPE_DIAPER,
            intervalMillis = intervalMillis
        )
    }

    fun cancelFeedingReminder(context: Context) {
        cancel(context, FEEDING_REMINDER_ID)
    }

    fun cancelDiaperReminder(context: Context) {
        cancel(context, DIAPER_REMINDER_ID)
    }

    fun rescheduleAll(context: Context) {
        // In production, read preferences and reschedule
        // For now, use defaults
        scheduleFeedingReminder(context, 3f)
        scheduleDiaperReminder(context, 2f)
    }

    private fun scheduleRepeating(
        context: Context,
        requestCode: Int,
        title: String,
        message: String,
        type: String,
        intervalMillis: Long
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_MESSAGE, message)
            putExtra(ReminderReceiver.EXTRA_TYPE, type)
            putExtra(ReminderReceiver.EXTRA_NOTIFICATION_ID, requestCode)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerTime = System.currentTimeMillis() + intervalMillis

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            intervalMillis,
            pendingIntent
        )
    }

    private fun cancel(context: Context, requestCode: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }
}
