package com.reading.wnees.feature.tasbih.domain.reminder

import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode

interface TasbihReminderScheduler {
    fun schedule(
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode
    )
    fun cancel()
}
