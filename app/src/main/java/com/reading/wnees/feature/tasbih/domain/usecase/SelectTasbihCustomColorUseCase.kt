package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import javax.inject.Inject

class SelectTasbihCustomColorUseCase @Inject constructor(
    private val repository: TasbihRepository
) {
    suspend operator fun invoke(argb: Long) {
        repository.selectCustomColor(argb)
    }
}
