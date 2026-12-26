package com.reading.wnees.feature.tasbih.domain.model

data class TasbihPreferences(
    val count: Int = 0,
    val selectedShape: TasbihShape = TasbihShape.BEADED_HANDLE,
    val selectedColor: TasbihColor = TasbihColor.DEFAULT,
    val customColorArgb: Long = DEFAULT_CUSTOM_COLOR_ARGB,
    val backgroundColorArgb: Long? = null,
    val selectedSound: TasbihSound = TasbihSound.WOOD_BEAD,
    val isLedOn: Boolean = false,
    val isReminderEnabled: Boolean = false,
    val reminderDateMillis: Long? = null,
    val reminderHour: Int = DEFAULT_REMINDER_HOUR,
    val reminderMinute: Int = DEFAULT_REMINDER_MINUTE,
    val reminderMessage: String = "",
    val reminderRepeatMode: ReminderRepeatMode = ReminderRepeatMode.ONCE
) {
    companion object {
        const val DEFAULT_CUSTOM_COLOR_ARGB = 0xFF00897BL
        const val DEFAULT_REMINDER_HOUR = 8
        const val DEFAULT_REMINDER_MINUTE = 0
    }
}
