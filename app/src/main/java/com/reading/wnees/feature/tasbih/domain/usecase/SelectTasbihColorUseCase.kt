package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import javax.inject.Inject

class SelectTasbihColorUseCase @Inject constructor(
    private val repository: TasbihRepository
) {
    suspend operator fun invoke(color: TasbihColor) {
        repository.selectColor(color)
    }
}
