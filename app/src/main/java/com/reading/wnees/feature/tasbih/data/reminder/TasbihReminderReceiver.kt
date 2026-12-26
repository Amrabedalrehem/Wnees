package com.reading.wnees.feature.tasbih.data.reminder

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.reading.wnees.MainActivity
import com.reading.wnees.R
import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.reminder.TasbihReminderScheduler
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TasbihReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var scheduler: TasbihReminderScheduler

    @Inject
    lateinit var repository: TasbihRepository

    override fun onReceive(context: Context, intent: Intent) {
        val hour = intent.getIntExtra(AlarmTasbihReminderScheduler.EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(AlarmTasbihReminderScheduler.EXTRA_MINUTE, -1)
        val customMessage = intent.getStringExtra(AlarmTasbihReminderScheduler.EXTRA_MESSAGE).orEmpty()
        val repeatModeName = intent.getStringExtra(AlarmTasbihReminderScheduler.EXTRA_REPEAT_MODE)
        val repeatMode = ReminderRepeatMode.entries.firstOrNull { it.name == repeatModeName }
            ?: ReminderRepeatMode.ONCE

        val bodyText = customMessage.ifBlank {
            context.getString(R.string.reminder_default_message)
        }

        showNotification(context, bodyText)

        when (repeatMode) {
            ReminderRepeatMode.DAILY -> {
                if (hour in 0..23 && minute in 0..59) {
                    scheduler.schedule(
                        dateMillis = null,
                        hour = hour,
                        minute = minute,
                        message = customMessage,
                        repeatMode = ReminderRepeatMode.DAILY
                    )
                }
            }
            ReminderRepeatMode.ONCE -> {
                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).launch {
                    try {
                        val prefs = repository.observePreferences().first()
                        repository.updateReminder(
                            enabled = false,
                            dateMillis = prefs.reminderDateMillis,
                            hour = prefs.reminderHour,
                            minute = prefs.reminderMinute,
                            message = prefs.reminderMessage,
                            repeatMode = prefs.reminderRepeatMode
                        )
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    private fun showNotification(context: Context, bodyText: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.reminder_notification_title))
            .setContentText(bodyText)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private companion object {
        const val CHANNEL_ID = "tasbih_reminder_channel_v2"
        const val NOTIFICATION_ID = 2001
    }
}
