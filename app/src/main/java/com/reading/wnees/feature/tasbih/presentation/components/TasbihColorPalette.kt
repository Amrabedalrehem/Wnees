package com.reading.wnees.feature.tasbih.presentation.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences

data class TasbihColorPalette(
    val bodyDark: Color,
    val bodyMid: Color,
    val loop: Color,
    val slotBg: Color,
    val beadHighlight: Color,
    val beadShadow: Color,
    val buttonFill: Color,
    val accent: Color,
    val swatch: Color
)

fun TasbihColor.toPalette(
    customColorArgb: Long = TasbihPreferences.DEFAULT_CUSTOM_COLOR_ARGB
): TasbihColorPalette = when (this) {
    TasbihColor.DEFAULT -> TasbihColorPalette(
        bodyDark = Color(0xFF2B120D),
        bodyMid = Color(0xFF6B3425),
        loop = Color(0xFF4A2318),
        slotBg = Color(0xFF1C0B07),
        beadHighlight = Color(0xFF8A4F3C),
        beadShadow = Color(0xFF2A120C),
        buttonFill = Color(0xFF7A4A3A),
        accent = Color(0xFFC21F1F),
        swatch = Color(0xFF6B3425)
    )

    TasbihColor.EMERALD -> TasbihColorPalette(
        bodyDark = Color(0xFF0A2E22),
        bodyMid = Color(0xFF1D6B50),
        loop = Color(0xFF124735),
        slotBg = Color(0xFF061B14),
        beadHighlight = Color(0xFF399E7A),
        beadShadow = Color(0xFF0B3023),
        buttonFill = Color(0xFF247A5C),
        accent = Color(0xFFD4AF37),
        swatch = Color(0xFF1D6B50)
    )

    TasbihColor.NAVY -> TasbihColorPalette(
        bodyDark = Color(0xFF0D1B36),
        bodyMid = Color(0xFF21427D),
        loop = Color(0xFF162C54),
        slotBg = Color(0xFF071021),
        beadHighlight = Color(0xFF426CB5),
        beadShadow = Color(0xFF0E1E3B),
        buttonFill = Color(0xFF2B5194),
        accent = Color(0xFFC8A44D),
        swatch = Color(0xFF21427D)
    )

    TasbihColor.GOLD -> TasbihColorPalette(
        bodyDark = Color(0xFF4F3409),
        bodyMid = Color(0xFFB37E1E),
        loop = Color(0xFF7A5210),
        slotBg = Color(0xFF2B1B04),
        beadHighlight = Color(0xFFE0AD46),
        beadShadow = Color(0xFF5C3D0B),
        buttonFill = Color(0xFF9C6D1A),
        accent = Color(0xFF8C1D18),
        swatch = Color(0xFFB37E1E)
    )

    TasbihColor.BURGUNDY -> TasbihColorPalette(
        bodyDark = Color(0xFF380B18),
        bodyMid = Color(0xFF801D38),
        loop = Color(0xFF571225),
        slotBg = Color(0xFF21060E),
        beadHighlight = Color(0xFFB3395B),
        beadShadow = Color(0xFF420D1C),
        buttonFill = Color(0xFF8F2441),
        accent = Color(0xFFD6A84F),
        swatch = Color(0xFF801D38)
    )

    TasbihColor.PLUM -> TasbihColorPalette(
        bodyDark = Color(0xFF281038),
        bodyMid = Color(0xFF632B87),
        loop = Color(0xFF401B59),
        slotBg = Color(0xFF160821),
        beadHighlight = Color(0xFF904EC2),
        beadShadow = Color(0xFF2E1242),
        buttonFill = Color(0xFF73359C),
        accent = Color(0xFFD9B25F),
        swatch = Color(0xFF632B87)
    )

    TasbihColor.ONYX -> TasbihColorPalette(
        bodyDark = Color(0xFF141619),
        bodyMid = Color(0xFF383E45),
        loop = Color(0xFF23272C),
        slotBg = Color(0xFF0A0B0D),
        beadHighlight = Color(0xFF5E6670),
        beadShadow = Color(0xFF181A1F),
        buttonFill = Color(0xFF454B54),
        accent = Color(0xFFB8943E),
        swatch = Color(0xFF383E45)
    )

    TasbihColor.CUSTOM -> buildCustomPalette(Color(customColorArgb))
}

private fun buildCustomPalette(base: Color): TasbihColorPalette = TasbihColorPalette(
    bodyDark = lerp(base, Color.Black, 0.58f),
    bodyMid = base,
    loop = lerp(base, Color.Black, 0.35f),
    slotBg = lerp(base, Color.Black, 0.74f),
    beadHighlight = lerp(base, Color.White, 0.28f),
    beadShadow = lerp(base, Color.Black, 0.52f),
    buttonFill = lerp(base, Color.White, 0.12f),
    accent = Color(0xFFD4AF37),
    swatch = base
)
