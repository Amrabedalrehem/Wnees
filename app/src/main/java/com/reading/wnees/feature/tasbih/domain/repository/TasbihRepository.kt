package com.reading.wnees.feature.tasbih.domain.repository

import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import kotlinx.coroutines.flow.Flow

interface TasbihRepository {
    fun observePreferences(): Flow<TasbihPreferences>
    suspend fun incrementCount(): Int
    suspend fun resetCount()
    suspend fun selectShape(shape: TasbihShape)
    suspend fun selectColor(color: TasbihColor)
    suspend fun selectCustomColor(argb: Long)
    suspend fun selectBackgroundColor(argb: Long?)
    suspend fun selectSound(sound: TasbihSound)
    suspend fun toggleLed()
    suspend fun updateReminder(
        enabled: Boolean,
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode
    )
}
