package com.reading.wnees.feature.tasbih.presentation.components

import androidx.annotation.StringRes
import com.reading.wnees.R
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound

@StringRes
fun TasbihShape.labelRes(): Int = when (this) {
    TasbihShape.BEADED_HANDLE -> R.string.shape_beaded_handle
    TasbihShape.WOODEN_BEADS -> R.string.shape_wooden_beads
    TasbihShape.DIGITAL_RING -> R.string.shape_digital_ring
    TasbihShape.FULL_SCREEN_TAP -> R.string.shape_full_screen_tap
}

@StringRes
fun TasbihColor.labelRes(): Int = when (this) {
    TasbihColor.DEFAULT -> R.string.color_default
    TasbihColor.EMERALD -> R.string.color_emerald
    TasbihColor.NAVY -> R.string.color_navy
    TasbihColor.GOLD -> R.string.color_gold
    TasbihColor.BURGUNDY -> R.string.color_burgundy
    TasbihColor.PLUM -> R.string.color_plum
    TasbihColor.ONYX -> R.string.color_onyx
    TasbihColor.CUSTOM -> R.string.color_custom
}

@StringRes
fun TasbihSound.labelRes(): Int = when (this) {
    TasbihSound.SILENT -> R.string.sound_silent
    TasbihSound.WOOD_BEAD -> R.string.sound_wood_bead
    TasbihSound.DIGITAL_CLICK -> R.string.sound_digital_click
    TasbihSound.SOFT_TICK -> R.string.sound_soft_tick
    TasbihSound.CRYSTAL_TONE -> R.string.sound_crystal_tone
}
