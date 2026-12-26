package com.reading.wnees.feature.tasbih.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reading.wnees.R
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.ui.theme.WneesTheme
import kotlinx.coroutines.launch

private class TapRipple(
    val id: Long,
    val origin: Offset,
    val progress: Animatable<Float, AnimationVector1D> = Animatable(0f)
)

@Composable
fun FullScreenTapTasbih(
    count: Int,
    tasbihColor: TasbihColor,
    customColorArgb: Long,
    backgroundColorArgb: Long?,
    contentDescriptionText: String,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(tasbihColor, customColorArgb) { tasbihColor.toPalette(customColorArgb) }
    val scope = rememberCoroutineScope()
    val ripples = remember { mutableStateListOf<TapRipple>() }
    var nextRippleId by remember { mutableLongStateOf(0L) }
    val screenPulse = remember { Animatable(0f) }
    val countScale = remember { Animatable(1f) }

    val contentColor = if (backgroundColorArgb != null) {
        if (Color(backgroundColorArgb).luminance() < 0.45f) Color.White else Color(0xFF1A1C1B)
    } else {
        MaterialTheme.colorScheme.onBackground
    }

    val hintAlpha by animateFloatAsState(
        targetValue = if (count == 0) 0.65f else 0.28f,
        animationSpec = tween(durationMillis = 350),
        label = "FullScreenTapHintAlpha"
    )

    fun triggerTapEffect(origin: Offset) {
        val ripple = TapRipple(id = nextRippleId++, origin = origin)
        ripples.add(ripple)

        scope.launch {
            try {
                ripple.progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
                )
            } finally {
                ripples.remove(ripple)
            }
        }

        scope.launch {
            screenPulse.snapTo(1f)
            screenPulse.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
            )
        }

        scope.launch {
            countScale.animateTo(
                targetValue = 1.09f,
                animationSpec = tween(durationMillis = 70)
            )
            countScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = contentDescriptionText }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    triggerTapEffect(offset)
                    onIncrement()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pulseAlpha = screenPulse.value
            if (pulseAlpha > 0.001f) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val glowRadius = size.maxDimension * 0.72f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.beadHighlight.copy(alpha = 0.16f * pulseAlpha),
                            palette.bodyMid.copy(alpha = 0.07f * pulseAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
            }

            val maxRippleRadius = size.maxDimension * 0.42f
            ripples.forEach { ripple ->
                val p = ripple.progress.value
                val fade = (1f - p).coerceIn(0f, 1f)

                val outerRadius = 18.dp.toPx() + maxRippleRadius * p
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.beadHighlight.copy(alpha = 0.22f * fade),
                            palette.bodyMid.copy(alpha = 0.08f * fade),
                            Color.Transparent
                        ),
                        center = ripple.origin,
                        radius = outerRadius
                    ),
                    radius = outerRadius,
                    center = ripple.origin
                )

                drawCircle(
                    color = palette.beadHighlight.copy(alpha = 0.55f * fade),
                    radius = outerRadius,
                    center = ripple.origin,
                    style = Stroke(width = (2.6.dp.toPx() * (1f - 0.5f * p)).coerceAtLeast(1f))
                )

                val innerProgress = (p * 1.25f).coerceIn(0f, 1f)
                val innerFade = (1f - innerProgress).coerceIn(0f, 1f)
                if (innerFade > 0.01f) {
                    val innerRadius = 10.dp.toPx() + (maxRippleRadius * 0.55f) * innerProgress
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.40f * innerFade),
                        radius = innerRadius,
                        center = ripple.origin,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = count.toString(),
                fontSize = 72.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    scaleX = countScale.value
                    scaleY = countScale.value
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.full_screen_tap_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = hintAlpha),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FullScreenTapTasbihPreview() {
    WneesTheme {
        FullScreenTapTasbih(
            count = 33,
            tasbihColor = TasbihColor.EMERALD,
            customColorArgb = 0xFF1D6B50L,
            backgroundColorArgb = null,
            contentDescriptionText = "السبحة",
            onIncrement = {}
        )
    }
}
