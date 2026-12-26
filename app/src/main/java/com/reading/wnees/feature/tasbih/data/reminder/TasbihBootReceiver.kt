package com.reading.wnees.feature.tasbih.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.reading.wnees.core.common.DispatcherProvider
import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.reminder.TasbihReminderScheduler
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

/**
 * Reschedules the saved Tasbih reminder after device reboot or app update.
 */
@AndroidEntryPoint
class TasbihBootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: TasbihRepository

    @Inject
    lateinit var scheduler: TasbihReminderScheduler

    @Inject
    lateinit var dispatchers: DispatcherProvider

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + dispatchers.io).launch {
            try {
                val prefs = repository.observePreferences().first()
                if (!prefs.isReminderEnabled) return@launch

                when (prefs.reminderRepeatMode) {
                    ReminderRepeatMode.DAILY -> {
                        scheduler.schedule(
                            dateMillis = null,
                            hour = prefs.reminderHour,
                            minute = prefs.reminderMinute,
                            message = prefs.reminderMessage,
                            repeatMode = ReminderRepeatMode.DAILY
                        )
                    }
                    ReminderRepeatMode.ONCE -> {
                        val targetMillis = computeTargetMillis(
                            dateMillis = prefs.reminderDateMillis,
                            hour = prefs.reminderHour,
                            minute = prefs.reminderMinute
                        )
                        if (targetMillis > System.currentTimeMillis()) {
                            scheduler.schedule(
                                dateMillis = prefs.reminderDateMillis,
                                hour = prefs.reminderHour,
                                minute = prefs.reminderMinute,
                                message = prefs.reminderMessage,
                                repeatMode = ReminderRepeatMode.ONCE
                            )
                        } else {
                            repository.updateReminder(
                                enabled = false,
                                dateMillis = prefs.reminderDateMillis,
                                hour = prefs.reminderHour,
                                minute = prefs.reminderMinute,
                                message = prefs.reminderMessage,
                                repeatMode = prefs.reminderRepeatMode
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun computeTargetMillis(
        dateMillis: Long?,
        hour: Int,
        minute: Int
    ): Long {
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
        return target.timeInMillis
    }
}
