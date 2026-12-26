package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.reminder.TasbihReminderScheduler
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

sealed interface SetReminderResult {
    data object Success : SetReminderResult
    data object TimeInPast : SetReminderResult
}

class SetTasbihReminderUseCase @Inject constructor(
    private val repository: TasbihRepository,
    private val scheduler: TasbihReminderScheduler
) {
    suspend operator fun invoke(
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode,
        nowMillis: Long = System.currentTimeMillis()
    ): SetReminderResult {
        val validHour = hour.coerceIn(0, 23)
        val validMinute = minute.coerceIn(0, 59)

        if (repeatMode == ReminderRepeatMode.ONCE) {
            val targetMillis = computeTargetMillis(
                dateMillis = dateMillis,
                hour = validHour,
                minute = validMinute,
                nowMillis = nowMillis
            )
            if (targetMillis <= nowMillis) {
                return SetReminderResult.TimeInPast
            }
        }

        val trimmedMessage = message.trim()
        repository.updateReminder(
            enabled = true,
            dateMillis = dateMillis,
            hour = validHour,
            minute = validMinute,
            message = trimmedMessage,
            repeatMode = repeatMode
        )
        scheduler.schedule(
            dateMillis = dateMillis,
            hour = validHour,
            minute = validMinute,
            message = trimmedMessage,
            repeatMode = repeatMode
        )
        return SetReminderResult.Success
    }

    private fun computeTargetMillis(
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        nowMillis: Long
    ): Long {
        val target = Calendar.getInstance().apply {
            timeInMillis = nowMillis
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
