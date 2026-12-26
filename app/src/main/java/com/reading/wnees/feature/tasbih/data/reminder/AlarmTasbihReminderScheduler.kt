package com.reading.wnees.feature.tasbih.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.reading.wnees.MainActivity
import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.reminder.TasbihReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmTasbihReminderScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context
) : TasbihReminderScheduler {

    override fun schedule(
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val triggerAtMillis = nextTriggerMillis(
            dateMillis = dateMillis,
            hour = hour,
            minute = minute,
            repeatMode = repeatMode
        )
        val pendingIntent = createPendingIntent(
            hour = hour,
            minute = minute,
            message = message,
            repeatMode = repeatMode,
            flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        ) ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            // setAlarmClock wakes the device reliably from Doze and survives aggressive OEM task killers.
            val showIntent = createShowActivityPendingIntent()
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                pendingIntent
            )
        }
    }

    override fun cancel() {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = createPendingIntent(
            hour = 0,
            minute = 0,
            message = "",
            repeatMode = ReminderRepeatMode.ONCE,
            flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun createShowActivityPendingIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            SHOW_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createPendingIntent(
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, TasbihReminderReceiver::class.java).apply {
            putExtra(EXTRA_HOUR, hour)
            putExtra(EXTRA_MINUTE, minute)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_REPEAT_MODE, repeatMode.name)
        }
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }

    private fun nextTriggerMillis(
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        repeatMode: ReminderRepeatMode
    ): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            if (dateMillis != null) {
                val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                    timeInMillis = dateMillis
                }
                set(Calendar.YEAR, utcCalendar.get(Calendar.YEAR))
                set(Calendar.MONTH, utcCalendar.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, utcCalendar.get(Calendar.DAY_OF_MONTH))
            }
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (repeatMode == ReminderRepeatMode.DAILY) {
            while (!target.after(now)) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
        } else if (dateMillis == null && !target.after(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }

    companion object {
        const val EXTRA_HOUR = "extra_reminder_hour"
        const val EXTRA_MINUTE = "extra_reminder_minute"
        const val EXTRA_MESSAGE = "extra_reminder_message"
        const val EXTRA_REPEAT_MODE = "extra_reminder_repeat_mode"
        private const val REQUEST_CODE = 1001
        private const val SHOW_REQUEST_CODE = 1002
    }
}
