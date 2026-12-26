package com.reading.wnees.feature.tasbih.fakes

import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeTasbihRepository(
    initial: TasbihPreferences = TasbihPreferences()
) : TasbihRepository {

    private val state = MutableStateFlow(initial)

    override fun observePreferences(): Flow<TasbihPreferences> = state.asStateFlow()

    override suspend fun incrementCount(): Int {
        var updated = 0
        state.update { current ->
            updated = current.count + 1
            current.copy(count = updated)
        }
        return updated
    }

    override suspend fun resetCount() {
        state.update { it.copy(count = 0) }
    }

    override suspend fun selectShape(shape: TasbihShape) {
        state.update { it.copy(selectedShape = shape) }
    }

    override suspend fun selectColor(color: TasbihColor) {
        state.update { it.copy(selectedColor = color) }
    }

    override suspend fun selectCustomColor(argb: Long) {
        state.update { it.copy(customColorArgb = argb, selectedColor = TasbihColor.CUSTOM) }
    }

    override suspend fun selectBackgroundColor(argb: Long?) {
        state.update { it.copy(backgroundColorArgb = argb) }
    }

    override suspend fun selectSound(sound: TasbihSound) {
        state.update { it.copy(selectedSound = sound) }
    }

    override suspend fun toggleLed() {
        state.update { it.copy(isLedOn = !it.isLedOn) }
    }

    override suspend fun updateReminder(
        enabled: Boolean,
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode
    ) {
        state.update {
            it.copy(
                isReminderEnabled = enabled,
                reminderDateMillis = dateMillis,
                reminderHour = hour,
                reminderMinute = minute,
                reminderMessage = message,
                reminderRepeatMode = repeatMode
            )
        }
    }
}
