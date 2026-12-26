package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import javax.inject.Inject

class SelectTasbihShapeUseCase @Inject constructor(
    private val repository: TasbihRepository
) {
    suspend operator fun invoke(shape: TasbihShape) {
        repository.selectShape(shape)
    }
}
