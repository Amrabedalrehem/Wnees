package com.reading.wnees.feature.tasbih.presentation.components

import android.graphics.PathMeasure
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import kotlinx.coroutines.launch

private const val VIEW_WIDTH = 300f
private const val VIEW_HEIGHT = 460f
private const val DRAG_DISTANCE = 110f
private const val BEAD_RADIUS = 32f

@Composable
fun WoodenBeadsTasbih(
    count: Int,
    tasbihColor: TasbihColor,
    customColorArgb: Long,
    contentDescriptionText: String,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(tasbihColor, customColorArgb) { tasbihColor.toPalette(customColorArgb) }
    val cordPath = remember { buildCordPath() }
    val pathMeasure = remember(cordPath) { PathMeasure(cordPath.asAndroidPath(), false) }
    val posBuffer = remember { FloatArray(2) }
    val order = remember { mutableStateListOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9) }

    val activeProgress = remember { Animatable(0f) }
    val othersProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var isAnimating by remember { mutableStateOf(false) }
    var dragDistancePx by remember { mutableFloatStateOf(0f) }

    fun triggerAdvance(fromProgress: Float) {
        if (isAnimating) return
        isAnimating = true
        scope.launch {
            try {
                activeProgress.snapTo(fromProgress)
                othersProgress.snapTo(0f)
                val job1 = launch {
                    activeProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                    )
                }
                val job2 = launch {
                    othersProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                    )
                }
                job1.join()
                job2.join()
                val last = order.removeAt(order.lastIndex)
                order.add(0, last)
                activeProgress.snapTo(0f)
                othersProgress.snapTo(0f)
                onIncrement()
            } finally {
                isAnimating = false
            }
        }
    }

    fun snapBack(fromProgress: Float) {
        if (isAnimating) return
        isAnimating = true
        scope.launch {
            try {
                activeProgress.snapTo(fromProgress)
                activeProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                )
            } finally {
                isAnimating = false
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .aspectRatio(VIEW_WIDTH / VIEW_HEIGHT)
                .semantics { contentDescription = contentDescriptionText }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures {
                            triggerAdvance(0f)
                        }
                    }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                dragDistancePx = if (!isAnimating) 0f else -1f
                            },
                            onVerticalDrag = { _, dragAmount ->
                                if (dragDistancePx < 0f || isAnimating) return@detectVerticalDragGestures
                                dragDistancePx = (dragDistancePx + dragAmount).coerceAtLeast(0f)
                                val scale = size.width / VIEW_WIDTH
                                val nextProgress = (dragDistancePx / (DRAG_DISTANCE * scale)).coerceIn(0f, 1f)
                                scope.launch {
                                    if (!isAnimating) activeProgress.snapTo(nextProgress)
                                }
                            },
                            onDragEnd = {
                                if (dragDistancePx < 0f) return@detectVerticalDragGestures
                                val scale = size.width / VIEW_WIDTH
                                val currentProgress = (dragDistancePx / (DRAG_DISTANCE * scale)).coerceIn(0f, 1f)
                                if (dragDistancePx < 6f || currentProgress > 0.4f) {
                                    triggerAdvance(currentProgress)
                                } else {
                                    snapBack(currentProgress)
                                }
                                dragDistancePx = -1f
                            },
                            onDragCancel = {
                                if (dragDistancePx >= 0f) {
                                    snapBack(activeProgress.value)
                                    dragDistancePx = -1f
                                }
                            }
                        )
                    }
            ) {
                val scale = size.width / VIEW_WIDTH
                withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
                    drawPath(
                        path = cordPath,
                        color = palette.slotBg,
                        style = Stroke(width = 5f)
                    )

                    val p = activeProgress.value
                    val q = othersProgress.value
                    for (i in order.indices) {
                        val k = order[i]
                        val t = if (i == 3) p else q
                        val startDist = beadDistanceAt(i)
                        val endDist = beadDistanceAt(i + 1)
                        val dist = (startDist + t * (endDist - startDist))
                            .coerceIn(0f, pathMeasure.length)
                        pathMeasure.getPosTan(dist, posBuffer, null)

                        drawWoodenBead(
                            center = Offset(posBuffer[0], posBuffer[1]),
                            seed = k,
                            palette = palette
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
            ) {
                Text(
                    text = count.toString(),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun buildCordPath(): Path = Path().apply {
    // Matches SVG: M305 -90 C190 60 100 230 112 420 S130 620 140 660
    moveTo(305f, -90f)
    cubicTo(190f, 60f, 100f, 230f, 112f, 420f)
    cubicTo(124f, 610f, 130f, 620f, 140f, 660f)
}

private fun beadDistanceAt(index: Int): Float =
    40f + index * 63f + (if (index > 3) 60f else 0f)

private fun DrawScope.drawWoodenBead(
    center: Offset,
    seed: Int,
    palette: TasbihColorPalette
) {
    val isLight = seed % 2 == 0
    val highlight = if (isLight) palette.beadHighlight else palette.bodyMid
    val shadow = if (isLight) palette.beadShadow else palette.bodyDark
    val focalCenter = Offset(center.x - BEAD_RADIUS * 0.3f, center.y - BEAD_RADIUS * 0.4f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlight, shadow),
            center = focalCenter,
            radius = BEAD_RADIUS * 1.45f
        ),
        radius = BEAD_RADIUS,
        center = center
    )

    val grainColor = Color(0xFF1A0A03).copy(alpha = 0.35f)
    val grainPath = Path().apply {
        val c1 = ((seed % 3) * 6 - 8).toFloat()
        val c2 = (14 - (seed % 4) * 4).toFloat()
        moveTo(center.x - 22f, center.y - 12f)
        quadraticTo(center.x, center.y + c1, center.x + 24f, center.y - 8f)
        moveTo(center.x - 26f, center.y + 6f)
        quadraticTo(center.x - 4f, center.y + c2, center.x + 22f, center.y + 12f)
        moveTo(center.x - 15f, center.y + 20f)
        quadraticTo(center.x + 2f, center.y + 14f, center.x + 16f, center.y + 22f)
    }
    drawPath(
        path = grainPath,
        color = grainColor,
        style = Stroke(width = 2f)
    )
}
