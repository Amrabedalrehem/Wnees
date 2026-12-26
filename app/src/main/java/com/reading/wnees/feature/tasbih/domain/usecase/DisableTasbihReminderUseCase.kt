package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.reminder.TasbihReminderScheduler
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import javax.inject.Inject

class DisableTasbihReminderUseCase @Inject constructor(
    private val repository: TasbihRepository,
    private val scheduler: TasbihReminderScheduler
) {
    suspend operator fun invoke(
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode
    ) {
        repository.updateReminder(
            enabled = false,
            dateMillis = dateMillis,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            message = message.trim(),
            repeatMode = repeatMode
        )
        scheduler.cancel()
    }
}
