package com.babytracker.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BabyTrackerApp : Application() {

    companion object {
        const val CHANNEL_REMINDERS = "baby_tracker_reminders"
        const val CHANNEL_TIMERS = "baby_tracker_timers"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Feeding, diaper, and sleep reminders"
            }

            val timerChannel = NotificationChannel(
                CHANNEL_TIMERS,
                "Active Timers",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Active feeding and sleep timers"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(reminderChannel)
            notificationManager.createNotificationChannel(timerChannel)
        }
    }
}
