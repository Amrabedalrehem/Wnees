package com.reading.wnees.feature.tasbih.domain.feedback

import com.reading.wnees.feature.tasbih.domain.model.TasbihSound

interface TasbihFeedbackPlayer {
    fun playCountFeedback(sound: TasbihSound, count: Int)
    fun playPreview(sound: TasbihSound)
}
