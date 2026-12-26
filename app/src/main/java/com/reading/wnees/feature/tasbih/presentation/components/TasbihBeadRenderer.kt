package com.reading.wnees.feature.tasbih.presentation.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a realistic 3D wooden/polished tasbih bead with spherical lighting,
 * natural wood grain striations, cord-hole contact shadows, and satin specular sheen.
 */
internal fun DrawScope.drawTasbihBead(
    center: Offset,
    radius: Float,
    seed: Int,
    palette: TasbihColorPalette,
    cordAngleDegrees: Float = 90f,
    showWoodGrain: Boolean = true
) {
    // 1. Soft drop shadow beneath the bead for depth separation
    val dropShadowCenter = Offset(center.x + radius * 0.14f, center.y + radius * 0.18f)
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color.Black.copy(alpha = 0.34f),
                0.65f to Color.Black.copy(alpha = 0.16f),
                1.0f to Color.Transparent
            ),
            center = dropShadowCenter,
            radius = radius * 1.18f
        ),
        radius = radius * 1.18f,
        center = dropShadowCenter
    )

    // Per-bead natural tone variation so adjacent beads look organic
    val toneVariation = ((seed * 37) % 10) / 10f
    val highlightBase = lerp(palette.beadHighlight, palette.bodyMid, toneVariation * 0.32f)
    val midBase = lerp(palette.bodyMid, palette.bodyDark, toneVariation * 0.25f)
    val shadowBase = lerp(palette.beadShadow, Color.Black, 0.36f)
    val lightCenter = Offset(center.x - radius * 0.28f, center.y - radius * 0.32f)

    // 2. Base 3D spherical shading
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to lerp(highlightBase, Color.White, 0.16f),
                0.34f to highlightBase,
                0.72f to midBase,
                1.00f to shadowBase
            ),
            center = lightCenter,
            radius = radius * 1.38f
        ),
        radius = radius,
        center = center
    )

    val beadClip = Path().apply {
        addOval(Rect(center = center, radius = radius))
    }

    clipPath(beadClip) {
        if (showWoodGrain) {
            val grainAngle = cordAngleDegrees + (((seed * 29) % 44) - 22)
            rotate(degrees = grainAngle, pivot = center) {
                drawWoodGrainTexture(center = center, radius = radius, seed = seed, palette = palette)
            }
        }

        // 3. Spherical limb darkening / ambient occlusion around the rim
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to Color.Transparent,
                    0.66f to Color.Transparent,
                    0.89f to Color.Black.copy(alpha = 0.20f),
                    1.00f to Color.Black.copy(alpha = 0.48f)
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // 4. Cord entry/exit contact shadows at both poles along the cord axis
        val rad = Math.toRadians(cordAngleDegrees.toDouble())
        val dx = cos(rad).toFloat() * radius * 0.92f
        val dy = sin(rad).toFloat() * radius * 0.92f
        val holeShadowRadius = radius * 0.36f
        for (sign in listOf(-1f, 1f)) {
            val pole = Offset(center.x + dx * sign, center.y + dy * sign)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent),
                    center = pole,
                    radius = holeShadowRadius
                ),
                radius = holeShadowRadius,
                center = pole
            )
        }

        // 5. Satin wood specular sheen on the upper-left light side
        val specularCenter = Offset(center.x - radius * 0.30f, center.y - radius * 0.34f)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = 0.26f),
                    0.45f to Color.White.copy(alpha = 0.08f),
                    1.00f to Color.Transparent
                ),
                center = specularCenter,
                radius = radius * 0.56f
            ),
            radius = radius * 0.56f,
            center = specularCenter
        )

        // 6. Subtle bounce rim light on the opposite lower-right edge
        val bounceCenter = Offset(center.x + radius * 0.48f, center.y + radius * 0.48f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    lerp(palette.beadHighlight, Color.White, 0.2f).copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = bounceCenter,
                radius = radius * 0.55f
            ),
            radius = radius * 0.55f,
            center = bounceCenter
        )
    }
}

private fun DrawScope.drawWoodGrainTexture(
    center: Offset,
    radius: Float,
    seed: Int,
    palette: TasbihColorPalette
) {
    val darkFiber = lerp(palette.bodyDark, Color.Black, 0.68f)
    val lightFiber = lerp(palette.beadHighlight, Color.White, 0.14f)

    // Occasional dark mottled wood figure (like natural figured hardwood beads)
    if (seed % 3 == 1) {
        val mottleOffset1 = Offset(center.x - radius * 0.22f, center.y + radius * 0.18f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(darkFiber.copy(alpha = 0.34f), Color.Transparent),
                center = mottleOffset1,
                radius = radius * 0.72f
            ),
            radius = radius * 0.72f,
            center = mottleOffset1
        )
        val mottleOffset2 = Offset(center.x + radius * 0.26f, center.y - radius * 0.24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(darkFiber.copy(alpha = 0.26f), Color.Transparent),
                center = mottleOffset2,
                radius = radius * 0.58f
            ),
            radius = radius * 0.58f,
            center = mottleOffset2
        )
    }

    // Fine spherical wood grain lines wrapping along the bead contour
    val fiberCount = 12
    val phase = (seed % 5) * 0.12f
    for (i in 0 until fiberCount) {
        val t = (i / (fiberCount - 1f)) * 2f - 1f // -1.0 .. 1.0
        val yOffset = t * radius * 0.86f
        val bow = t * radius * 0.36f + ((i % 3) - 1) * radius * (0.04f + phase * 0.2f)
        val isLightLine = (i + seed) % 4 == 0
        val alpha = if (isLightLine) 0.14f else (0.18f + (i % 3) * 0.06f)
        val strokeWidth = if (isLightLine) radius * 0.025f else radius * (0.028f + (i % 2) * 0.012f)

        val path = Path().apply {
            moveTo(center.x - radius * 1.05f, center.y + yOffset * 0.72f)
            quadraticTo(
                center.x,
                center.y + yOffset + bow,
                center.x + radius * 1.05f,
                center.y + yOffset * 0.72f
            )
        }
        drawPath(
            path = path,
            color = (if (isLightLine) lightFiber else darkFiber).copy(alpha = alpha),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }

    // Deeper dark wood crevices / pores for authentic organic detail
    val creviceCount = 4
    for (j in 0 until creviceCount) {
        val frac = ((j * 3 + seed) % 7) / 6f * 1.4f - 0.7f
        val yPos = frac * radius * 0.75f
        val startX = center.x - radius * (0.55f - (j % 2) * 0.2f)
        val endX = center.x + radius * (0.45f + ((j + seed) % 2) * 0.2f)
        val crevicePath = Path().apply {
            moveTo(startX, center.y + yPos * 0.85f)
            quadraticTo(
                (startX + endX) / 2f,
                center.y + yPos + frac * radius * 0.18f,
                endX,
                center.y + yPos * 0.85f
            )
        }
        drawPath(
            path = crevicePath,
            color = darkFiber.copy(alpha = 0.48f),
            style = Stroke(width = radius * 0.055f, cap = StrokeCap.Round)
        )
    }
}
