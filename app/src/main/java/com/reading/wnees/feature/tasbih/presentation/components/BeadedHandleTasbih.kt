package com.reading.wnees.feature.tasbih.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import kotlinx.coroutines.launch
import kotlin.math.hypot

private const val VIEW_LEFT = 48f
private const val VIEW_TOP = 4f
private const val VIEW_WIDTH = 204f
private const val VIEW_HEIGHT = 394f
private const val BEAD_STEP = 60f

private val BezelBlack = Color(0xFF0D0D0D)
private val LcdOffColor = Color(0xFFA3ADA2)
private val LcdOnColor = Color(0xFF8FF0C0)
private val LcdTextColor = Color(0xFF18201A)
private val ButtonRingColor = Color(0xFF777777)
private val TasselGold = Color(0xFFE6B325)

@Composable
fun BeadedHandleTasbih(
    count: Int,
    isLedOn: Boolean,
    tasbihColor: TasbihColor,
    customColorArgb: Long,
    contentDescriptionText: String,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onToggleLed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(tasbihColor, customColorArgb) { tasbihColor.toPalette(customColorArgb) }
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()
    val progressAnim = remember { Animatable(0f) }
    val resetButtonScale = remember { Animatable(1f) }
    val ledButtonScale = remember { Animatable(1f) }
    var isAnimating by remember { mutableStateOf(false) }
    var dragDistancePx by remember { mutableFloatStateOf(0f) }

    fun animateButtonBounce(anim: Animatable<Float, *>) {
        scope.launch {
            anim.animateTo(
                targetValue = 0.80f,
                animationSpec = tween(durationMillis = 70)
            )
            anim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    fun triggerAdvance(fromProgress: Float) {
        if (isAnimating) return
        isAnimating = true
        scope.launch {
            try {
                progressAnim.snapTo(fromProgress)
                progressAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                )
                progressAnim.snapTo(0f)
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
                progressAnim.snapTo(fromProgress)
                progressAnim.animateTo(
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
                        detectTapGestures { offset ->
                            val scale = minOf(size.width / VIEW_WIDTH, size.height / VIEW_HEIGHT)
                            val offsetX = (size.width - VIEW_WIDTH * scale) / 2f - VIEW_LEFT * scale
                            val offsetY = (size.height - VIEW_HEIGHT * scale) / 2f - VIEW_TOP * scale
                            val vx = (offset.x - offsetX) / scale
                            val vy = (offset.y - offsetY) / scale
                            when {
                                hypot(vx - 130f, vy - 130f) <= 20f -> {
                                    animateButtonBounce(resetButtonScale)
                                    onReset()
                                }
                                hypot(vx - 172f, vy - 130f) <= 20f -> {
                                    animateButtonBounce(ledButtonScale)
                                    onToggleLed()
                                }
                                vx in 110f..190f && vy in 168f..316f -> triggerAdvance(0f)
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                val scale = minOf(size.width / VIEW_WIDTH, size.height / VIEW_HEIGHT)
                                val offsetX = (size.width - VIEW_WIDTH * scale) / 2f - VIEW_LEFT * scale
                                val offsetY = (size.height - VIEW_HEIGHT * scale) / 2f - VIEW_TOP * scale
                                val vx = (offset.x - offsetX) / scale
                                val vy = (offset.y - offsetY) / scale
                                dragDistancePx = if (!isAnimating && vx in 110f..190f && vy in 155f..330f) {
                                    0f
                                } else {
                                    -1f
                                }
                            },
                            onVerticalDrag = { _, dragAmount ->
                                if (dragDistancePx < 0f || isAnimating) return@detectVerticalDragGestures
                                dragDistancePx = (dragDistancePx + dragAmount).coerceAtLeast(0f)
                                val scale = minOf(size.width / VIEW_WIDTH, size.height / VIEW_HEIGHT)
                                val nextProgress = (dragDistancePx / (BEAD_STEP * scale)).coerceIn(0f, 1f)
                                scope.launch {
                                    if (!isAnimating) progressAnim.snapTo(nextProgress)
                                }
                            },
                            onDragEnd = {
                                if (dragDistancePx < 0f) return@detectVerticalDragGestures
                                val scale = minOf(size.width / VIEW_WIDTH, size.height / VIEW_HEIGHT)
                                val currentProgress = (dragDistancePx / (BEAD_STEP * scale)).coerceIn(0f, 1f)
                                if (dragDistancePx < 6f || currentProgress > 0.4f) {
                                    triggerAdvance(currentProgress)
                                } else {
                                    snapBack(currentProgress)
                                }
                                dragDistancePx = -1f
                            },
                            onDragCancel = {
                                if (dragDistancePx >= 0f) {
                                    snapBack(progressAnim.value)
                                    dragDistancePx = -1f
                                }
                            }
                        )
                    }
            ) {
                val scale = minOf(size.width / VIEW_WIDTH, size.height / VIEW_HEIGHT)
                val offsetX = (size.width - VIEW_WIDTH * scale) / 2f - VIEW_LEFT * scale
                val offsetY = (size.height - VIEW_HEIGHT * scale) / 2f - VIEW_TOP * scale
                withTransform({
                    translate(left = offsetX, top = offsetY)
                    scale(scale, scale, pivot = Offset.Zero)
                }) {
                    drawHandleBody(palette)
                    drawDigitalDisplay(
                        count = count,
                        isLedOn = isLedOn,
                        buttonFill = palette.buttonFill,
                        resetScale = resetButtonScale.value,
                        ledScale = ledButtonScale.value,
                        textMeasurer = textMeasurer,
                        virtualToSp = { virtualSize -> with(density) { virtualSize.toSp() } }
                    )
                    drawBeadSlot(
                        progress = progressAnim.value,
                        palette = palette
                    )
                    drawTassel(accentColor = palette.accent)
                }
            }
        }
    }
}

private fun DrawScope.drawHandleBody(palette: TasbihColorPalette) {
    drawRoundRect(
        color = palette.loop,
        topLeft = Offset(144f, 8f),
        size = Size(12f, 24f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    val handlePath = Path().apply {
        moveTo(95f, 42f)
        quadraticTo(150f, 12f, 205f, 42f)
        quadraticTo(216f, 100f, 190f, 180f)
        lineTo(192f, 345f)
        quadraticTo(185f, 388f, 150f, 386f)
        quadraticTo(112f, 384f, 108f, 345f)
        lineTo(110f, 180f)
        quadraticTo(84f, 100f, 95f, 42f)
        close()
    }

    drawPath(
        path = handlePath,
        brush = Brush.horizontalGradient(
            colorStops = arrayOf(
                0f to palette.bodyDark,
                0.4f to palette.bodyMid,
                1f to palette.bodyDark
            ),
            startX = 84f,
            endX = 216f
        )
    )
}

private fun DrawScope.drawDigitalDisplay(
    count: Int,
    isLedOn: Boolean,
    buttonFill: Color,
    resetScale: Float,
    ledScale: Float,
    textMeasurer: TextMeasurer,
    virtualToSp: (Float) -> androidx.compose.ui.unit.TextUnit
) {
    drawRoundRect(
        color = BezelBlack,
        topLeft = Offset(104f, 48f),
        size = Size(92f, 96f),
        cornerRadius = CornerRadius(20f, 20f)
    )

    drawCenteredText(textMeasurer, "DIGITAL", Offset(150f, 62f), virtualToSp(10f), Color.White)

    drawRoundRect(
        color = if (isLedOn) LcdOnColor else LcdOffColor,
        topLeft = Offset(116f, 72f),
        size = Size(68f, 34f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    val countResult = textMeasurer.measure(
        text = count.toString(),
        style = TextStyle(
            color = LcdTextColor,
            fontSize = virtualToSp(26f),
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    )
    drawText(
        textLayoutResult = countResult,
        topLeft = Offset(
            x = (116f + 68f - 6f) - countResult.size.width,
            y = 72f + (34f - countResult.size.height) / 2f
        )
    )

    drawCenteredText(textMeasurer, "RESET", Offset(130f, 115f), virtualToSp(8.5f), Color.White)
    drawCenteredText(textMeasurer, "LED", Offset(172f, 115f), virtualToSp(8.5f), Color.White)

    drawBezelButton(center = Offset(130f, 130f), radius = 6f, scale = resetScale, fill = buttonFill)
    drawBezelButton(center = Offset(172f, 130f), radius = 6f, scale = ledScale, fill = buttonFill)
}

private fun DrawScope.drawBezelButton(center: Offset, radius: Float, scale: Float, fill: Color) {
    drawCircle(color = ButtonRingColor, radius = (radius + 4f) * scale, center = center)
    drawCircle(color = fill, radius = radius * scale, center = center)
}

private fun DrawScope.drawBeadSlot(progress: Float, palette: TasbihColorPalette) {
    drawRoundRect(
        color = palette.slotBg,
        topLeft = Offset(120f, 168f),
        size = Size(60f, 148f),
        cornerRadius = CornerRadius(26f, 26f)
    )

    val clipRect = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(124f, 172f, 176f, 312f),
                cornerRadius = CornerRadius(22f, 22f)
            )
        )
    }

    val yOffset = progress * BEAD_STEP
    clipPath(clipRect) {
        val baseYs = listOf(140f, 200f, 260f, 320f)
        for (baseY in baseYs) {
            val center = Offset(150f, baseY + yOffset)
            val radius = 23f
            val focalCenter = Offset(center.x - radius * 0.3f, center.y - radius * 0.4f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.beadHighlight, palette.beadShadow),
                    center = focalCenter,
                    radius = radius * 1.45f
                ),
                radius = radius,
                center = center
            )
        }
    }
}

private fun DrawScope.drawTassel(accentColor: Color) {
    val cordPath = Path().apply {
        moveTo(188f, 345f)
        quadraticTo(203f, 370f, 212f, 345f)
    }
    drawPath(
        path = cordPath,
        color = accentColor,
        style = Stroke(width = 4.5f)
    )

    drawCircle(color = accentColor, radius = 6.5f, center = Offset(212f, 343f))

    val strands = listOf(
        Offset(209f, 339f) to Offset(231f, 292f),
        Offset(212f, 340f) to Offset(240f, 298f),
        Offset(215f, 343f) to Offset(245f, 310f),
        Offset(211f, 338f) to Offset(223f, 290f),
        Offset(216f, 346f) to Offset(248f, 321f)
    )
    for ((start, end) in strands) {
        drawLine(
            color = accentColor,
            start = start,
            end = end,
            strokeWidth = 4.2f,
            cap = StrokeCap.Round
        )
    }

    drawLine(
        color = TasselGold,
        start = Offset(208f, 335f),
        end = Offset(218f, 343f),
        strokeWidth = 4.2f
    )
}

private fun DrawScope.drawCenteredText(
    textMeasurer: TextMeasurer,
    text: String,
    center: Offset,
    fontSize: androidx.compose.ui.unit.TextUnit,
    color: Color
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontFamily = FontFamily.Monospace
        )
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(
            x = center.x - result.size.width / 2f,
            y = center.y - result.size.height / 2f
        )
    )
}
