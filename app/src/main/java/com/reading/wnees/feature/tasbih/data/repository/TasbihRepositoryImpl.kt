package com.reading.wnees.feature.tasbih.data.repository

import com.reading.wnees.feature.tasbih.data.local.TasbihPreferencesDataSource
import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TasbihRepositoryImpl @Inject constructor(
    private val dataSource: TasbihPreferencesDataSource
) : TasbihRepository {

    override fun observePreferences(): Flow<TasbihPreferences> = dataSource.observe()

    override suspend fun incrementCount(): Int = dataSource.incrementCount()

    override suspend fun resetCount() = dataSource.resetCount()

    override suspend fun selectShape(shape: TasbihShape) = dataSource.selectShape(shape)

    override suspend fun selectColor(color: TasbihColor) = dataSource.selectColor(color)

    override suspend fun selectCustomColor(argb: Long) = dataSource.selectCustomColor(argb)

    override suspend fun selectBackgroundColor(argb: Long?) =
        dataSource.selectBackgroundColor(argb)

    override suspend fun selectSound(sound: TasbihSound) = dataSource.selectSound(sound)

    override suspend fun toggleLed() = dataSource.toggleLed()

    override suspend fun updateReminder(
        enabled: Boolean,
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode
    ) = dataSource.updateReminder(
        enabled = enabled,
        dateMillis = dateMillis,
        hour = hour,
        minute = minute,
        message = message,
        repeatMode = repeatMode
    )
}
