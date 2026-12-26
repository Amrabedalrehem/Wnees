package com.reading.wnees.feature.tasbih.fakes

import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.reminder.TasbihReminderScheduler

class FakeTasbihReminderScheduler : TasbihReminderScheduler {
    var scheduledDateMillis: Long? = null
    var scheduledHour: Int? = null
    var scheduledMinute: Int? = null
    var scheduledMessage: String? = null
    var scheduledRepeatMode: ReminderRepeatMode? = null
    var cancelCount: Int = 0

    override fun schedule(
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode
    ) {
        scheduledDateMillis = dateMillis
        scheduledHour = hour
        scheduledMinute = minute
        scheduledMessage = message
        scheduledRepeatMode = repeatMode
    }

    override fun cancel() {
        cancelCount++
    }
}
