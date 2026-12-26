package com.reading.wnees.feature.tasbih.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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

private const val VIEW_WIDTH = 240f
private const val VIEW_HEIGHT = 310f

private val BezelTopColor = Color(0xFF1E1E1E)
private val BezelBottomColor = Color(0xFF0A0A0A)
private val LcdOffColor = Color(0xFFA7B1A6)
private val LcdOnColor = Color(0xFF8FF0C0)
private val LcdTextColor = Color(0xFF18201A)
private val ChromeLight = Color(0xFFF4F6F8)
private val ChromeMid = Color(0xFFB5BAC0)
private val ChromeDark = Color(0xFF5D6268)
private val InnerRecessBlack = Color(0xFF121417)

@Composable
fun DigitalRingTasbih(
    count: Int,
    isLedOn: Boolean,
    tasbihColor: TasbihColor,
    customColorArgb: Long,
    contentDescriptionText: String,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(tasbihColor, customColorArgb) { tasbihColor.toPalette(customColorArgb) }
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()
    val countButtonScale = remember { Animatable(1f) }
    val resetButtonScale = remember { Animatable(1f) }

    fun animateButtonBounce(anim: Animatable<Float, *>) {
        scope.launch {
            anim.animateTo(
                targetValue = 0.85f,
                animationSpec = tween(durationMillis = 65)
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
                            val offsetX = (size.width - VIEW_WIDTH * scale) / 2f
                            val offsetY = (size.height - VIEW_HEIGHT * scale) / 2f
                            val vx = (offset.x - offsetX) / scale
                            val vy = (offset.y - offsetY) / scale
                            when {
                                hypot(vx - 120f, vy - 218f) <= 50f -> {
                                    animateButtonBounce(countButtonScale)
                                    onIncrement()
                                }
                                hypot(vx - 178f, vy - 162f) <= 22f -> {
                                    animateButtonBounce(resetButtonScale)
                                    onReset()
                                }
                            }
                        }
                    }
            ) {
                val scale = minOf(size.width / VIEW_WIDTH, size.height / VIEW_HEIGHT)
                val offsetX = (size.width - VIEW_WIDTH * scale) / 2f
                val offsetY = (size.height - VIEW_HEIGHT * scale) / 2f
                withTransform({
                    translate(left = offsetX, top = offsetY)
                    scale(scale, scale, pivot = Offset.Zero)
                }) {
                    drawRingBody(palette)
                    drawTopBezelAndLcd(
                        count = count,
                        isLedOn = isLedOn,
                        textMeasurer = textMeasurer,
                        virtualToSp = { virtualSize -> with(density) { virtualSize.toSp() } }
                    )
                    drawMainCountButton(
                        center = Offset(120f, 218f),
                        buttonScale = countButtonScale.value
                    )
                    drawSmallResetButton(
                        center = Offset(178f, 162f),
                        buttonScale = resetButtonScale.value
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawRingBody(palette: TasbihColorPalette) {
    val bodyPath = Path().apply {
        moveTo(120f, 10f)
        cubicTo(188f, 10f, 228f, 44f, 228f, 94f)
        cubicTo(228f, 128f, 212f, 148f, 210f, 178f)
        cubicTo(212f, 250f, 176f, 300f, 120f, 300f)
        cubicTo(64f, 300f, 28f, 250f, 30f, 178f)
        cubicTo(28f, 148f, 12f, 128f, 12f, 94f)
        cubicTo(12f, 44f, 52f, 10f, 120f, 10f)
        close()
    }

    drawPath(
        path = bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(palette.bodyMid, palette.bodyDark),
            startY = 10f,
            endY = 300f
        )
    )
    drawPath(
        path = bodyPath,
        color = Color.White.copy(alpha = 0.14f),
        style = Stroke(width = 2.2f)
    )
}

private fun DrawScope.drawTopBezelAndLcd(
    count: Int,
    isLedOn: Boolean,
    textMeasurer: TextMeasurer,
    virtualToSp: (Float) -> androidx.compose.ui.unit.TextUnit
) {
    val bezelPath = Path().apply {
        moveTo(120f, 32f)
        cubicTo(176f, 32f, 206f, 48f, 204f, 86f)
        cubicTo(202f, 128f, 176f, 144f, 120f, 144f)
        cubicTo(64f, 144f, 38f, 128f, 36f, 86f)
        cubicTo(34f, 48f, 64f, 32f, 120f, 32f)
        close()
    }

    drawPath(
        path = bezelPath,
        brush = Brush.verticalGradient(
            colors = listOf(BezelTopColor, BezelBottomColor),
            startY = 32f,
            endY = 144f
        )
    )
    drawPath(
        path = bezelPath,
        color = Color.White.copy(alpha = 0.25f),
        style = Stroke(width = 1.5f)
    )

    drawRoundRect(
        color = if (isLedOn) LcdOnColor else LcdOffColor,
        topLeft = Offset(48f, 52f),
        size = Size(144f, 58f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.9f),
        topLeft = Offset(48f, 52f),
        size = Size(144f, 58f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 1.8f)
    )

    val countResult = textMeasurer.measure(
        text = count.toString(),
        style = TextStyle(
            color = LcdTextColor,
            fontSize = virtualToSp(34f),
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    )
    drawText(
        textLayoutResult = countResult,
        topLeft = Offset(
            x = (48f + 144f - 10f) - countResult.size.width,
            y = 52f + (58f - countResult.size.height) / 2f
        )
    )

    drawRingLabel(textMeasurer, "COUNT", Offset(82f, 126f), virtualToSp(10.5f))
    drawRingLabel(textMeasurer, "RESET", Offset(158f, 126f), virtualToSp(10.5f))
}

private fun DrawScope.drawRingLabel(
    textMeasurer: TextMeasurer,
    text: String,
    center: Offset,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            color = Color.White.copy(alpha = 0.92f),
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif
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

private fun DrawScope.drawMainCountButton(
    center: Offset,
    buttonScale: Float
) {
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(ChromeLight, ChromeDark, ChromeMid),
            start = Offset(center.x - 46f, center.y - 46f),
            end = Offset(center.x + 46f, center.y + 46f)
        ),
        radius = 47f,
        center = center
    )
    drawCircle(
        color = InnerRecessBlack,
        radius = 38f,
        center = center
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, ChromeLight, ChromeMid),
            center = Offset(center.x - 9f, center.y - 10f),
            radius = 44f * buttonScale
        ),
        radius = 32f * buttonScale,
        center = center
    )
}

private fun DrawScope.drawSmallResetButton(
    center: Offset,
    buttonScale: Float
) {
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(ChromeLight, ChromeDark),
            start = Offset(center.x - 15f, center.y - 15f),
            end = Offset(center.x + 15f, center.y + 15f)
        ),
        radius = 15.5f,
        center = center
    )
    drawCircle(
        color = InnerRecessBlack,
        radius = 12.8f,
        center = center
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, ChromeLight, ChromeMid),
            center = Offset(center.x - 3f, center.y - 3f),
            radius = 14f * buttonScale
        ),
        radius = 11f * buttonScale,
        center = center
    )
}
