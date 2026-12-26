package com.reading.wnees.feature.tasbih.presentation

import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound

data class TasbihState(
    val isLoading: Boolean = true,
    val count: Int = 0,
    val selectedShape: TasbihShape = TasbihShape.BEADED_HANDLE,
    val selectedColor: TasbihColor = TasbihColor.DEFAULT,
    val customColorArgb: Long = TasbihPreferences.DEFAULT_CUSTOM_COLOR_ARGB,
    val backgroundColorArgb: Long? = null,
    val selectedSound: TasbihSound = TasbihSound.WOOD_BEAD,
    val isLedOn: Boolean = false,
    val isReminderEnabled: Boolean = false,
    val reminderDateMillis: Long? = null,
    val reminderHour: Int = TasbihPreferences.DEFAULT_REMINDER_HOUR,
    val reminderMinute: Int = TasbihPreferences.DEFAULT_REMINDER_MINUTE,
    val reminderMessage: String = "",
    val reminderRepeatMode: ReminderRepeatMode = ReminderRepeatMode.ONCE,
    val availableShapes: List<TasbihShape> = TasbihShape.entries,
    val availableColors: List<TasbihColor> = TasbihColor.entries,
    val availableSounds: List<TasbihSound> = TasbihSound.entries
)

sealed interface TasbihIntent {
    data object Increment : TasbihIntent
    data object Reset : TasbihIntent
    data object ToggleLed : TasbihIntent
    data class SelectShape(val shape: TasbihShape) : TasbihIntent
    data class SelectColor(val color: TasbihColor) : TasbihIntent
    data class SelectCustomColor(val argb: Long) : TasbihIntent
    data class SelectBackgroundColor(val argb: Long?) : TasbihIntent
    data class SelectSound(val sound: TasbihSound) : TasbihIntent
    data class SetReminder(
        val dateMillis: Long?,
        val hour: Int,
        val minute: Int,
        val message: String,
        val repeatMode: ReminderRepeatMode
    ) : TasbihIntent
    data object DisableReminder : TasbihIntent
    data object NotificationPermissionDenied : TasbihIntent
}

sealed interface TasbihEffect {
    data class MilestoneReached(val count: Int) : TasbihEffect
    data object ReminderSaved : TasbihEffect
    data object ReminderTimeInPast : TasbihEffect
    data object NotificationPermissionRequired : TasbihEffect
}
