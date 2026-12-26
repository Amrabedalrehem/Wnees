package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.feedback.TasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import javax.inject.Inject

class IncrementTasbihUseCase @Inject constructor(
    private val repository: TasbihRepository,
    private val feedbackPlayer: TasbihFeedbackPlayer
) {
    suspend operator fun invoke(sound: TasbihSound): Int {
        val newCount = repository.incrementCount()
        feedbackPlayer.playCountFeedback(sound = sound, count = newCount)
        return newCount
    }
}
