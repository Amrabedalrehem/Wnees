package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import javax.inject.Inject

class SelectTasbihBackgroundColorUseCase @Inject constructor(
    private val repository: TasbihRepository
) {
    suspend operator fun invoke(argb: Long?) {
        repository.selectBackgroundColor(argb)
    }
}
