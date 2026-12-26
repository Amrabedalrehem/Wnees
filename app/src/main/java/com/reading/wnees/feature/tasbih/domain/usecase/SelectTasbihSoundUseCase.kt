package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.feedback.TasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import com.reading.wnees.feature.tasbih.domain.repository.TasbihRepository
import javax.inject.Inject

class SelectTasbihSoundUseCase @Inject constructor(
    private val repository: TasbihRepository,
    private val feedbackPlayer: TasbihFeedbackPlayer
) {
    suspend operator fun invoke(sound: TasbihSound) {
        repository.selectSound(sound)
        feedbackPlayer.playPreview(sound)
    }
}
