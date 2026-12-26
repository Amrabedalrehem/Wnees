package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTasbihPreferencesUseCase @Inject constructor(
    private val repository: TasbihRepository
) {
    operator fun invoke(): Flow<TasbihPreferences> = repository.observePreferences()
}
