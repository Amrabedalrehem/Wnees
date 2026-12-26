package com.reading.wnees.feature.tasbih.fakes

import com.reading.wnees.feature.tasbih.domain.feedback.TasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound

class FakeTasbihFeedbackPlayer : TasbihFeedbackPlayer {
    val playedCountFeedbacks = mutableListOf<Pair<TasbihSound, Int>>()
    val playedPreviews = mutableListOf<TasbihSound>()

    override fun playCountFeedback(sound: TasbihSound, count: Int) {
        playedCountFeedbacks.add(sound to count)
    }

    override fun playPreview(sound: TasbihSound) {
        playedPreviews.add(sound)
    }
}
