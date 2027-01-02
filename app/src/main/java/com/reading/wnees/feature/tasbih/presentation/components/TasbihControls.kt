package com.reading.wnees.feature.tasbih.presentation.components

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.reading.wnees.R
import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import com.reading.wnees.feature.tasbih.presentation.TasbihIntent
import com.reading.wnees.feature.tasbih.presentation.TasbihState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

private const val PRIVACY_POLICY_URL = "https://sites.google.com/view/wnees-privacy/home"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbihDrawerContent(
    state: TasbihState,
    onIntent: (TasbihIntent) -> Unit,
    onCloseDrawer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    var showShapeColorPicker by remember { mutableStateOf(false) }
    var showBackgroundColorPicker by remember { mutableStateOf(false) }

    if (showShapeColorPicker) {
        CustomColorPickerDialog(
            initialColorArgb = state.customColorArgb,
            onDismiss = { showShapeColorPicker = false },
            onConfirm = { argb ->
                showShapeColorPicker = false
                onIntent(TasbihIntent.SelectCustomColor(argb))
            }
        )
    }

    if (showBackgroundColorPicker) {
        CustomColorPickerDialog(
            initialColorArgb = state.backgroundColorArgb ?: 0xFFF3F5F4L,
            onDismiss = { showBackgroundColorPicker = false },
            onConfirm = { argb ->
                showBackgroundColorPicker = false
                onIntent(TasbihIntent.SelectBackgroundColor(argb))
            }
        )
    }

    ModalDrawerSheet(
        modifier = modifier,
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DrawerHeaderRow(onCloseDrawer = onCloseDrawer)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderText(text = stringResource(R.string.shape_section_title))
                ShapeSelectorGrid(
                    shapes = state.availableShapes,
                    selectedShape = state.selectedShape,
                    onSelectShape = { onIntent(TasbihIntent.SelectShape(it)) }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderText(text = stringResource(R.string.color_section_title))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        state.availableColors.chunked(4).forEach { rowColors ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                rowColors.forEach { colorOption ->
                                    ColorSwatchItem(
                                        colorOption = colorOption,
                                        customColorArgb = state.customColorArgb,
                                        isSelected = colorOption == state.selectedColor,
                                        onSelect = {
                                            if (colorOption == TasbihColor.CUSTOM) {
                                                showShapeColorPicker = true
                                            } else {
                                                onIntent(TasbihIntent.SelectColor(colorOption))
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderText(text = stringResource(R.string.background_section_title))
                BackgroundColorSelectorRow(
                    selectedBackgroundArgb = state.backgroundColorArgb,
                    onSelectBackground = { argb ->
                        onIntent(TasbihIntent.SelectBackgroundColor(argb))
                    },
                    onOpenCustomPicker = { showBackgroundColorPicker = true }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderText(text = stringResource(R.string.sound_section_title))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.availableSounds.forEach { sound ->
                        SoundPillChip(
                            sound = sound,
                            isSelected = sound == state.selectedSound,
                            onClick = { onIntent(TasbihIntent.SelectSound(sound)) }
                        )
                    }
                }
            }

            ReminderSection(
                isEnabled = state.isReminderEnabled,
                dateMillis = state.reminderDateMillis,
                hour = state.reminderHour,
                minute = state.reminderMinute,
                message = state.reminderMessage,
                repeatMode = state.reminderRepeatMode,
                onSaveReminder = { dateMillis, hour, minute, msg, repeatMode ->
                    onIntent(
                        TasbihIntent.SetReminder(
                            dateMillis = dateMillis,
                            hour = hour,
                            minute = minute,
                            message = msg,
                            repeatMode = repeatMode
                        )
                    )
                },
                onDisableReminder = { onIntent(TasbihIntent.DisableReminder) },
                onPermissionDenied = { onIntent(TasbihIntent.NotificationPermissionDenied) }
            )

            OutlinedButton(
                onClick = { onIntent(TasbihIntent.Reset) },
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                ResetIcon(
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.reset_counter),
                    fontWeight = FontWeight.Medium
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            TextButton(
                onClick = {
                    try {
                        uriHandler.openUri(PRIVACY_POLICY_URL)
                    } catch (_: ActivityNotFoundException) {
                        // Device has no browser available to handle the privacy policy URL
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(R.string.privacy_policy),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DrawerHeaderRow(
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            ) {
                val iconTint = MaterialTheme.colorScheme.primary
                Canvas(modifier = Modifier.padding(8.dp)) {
                    val y1 = size.height * 0.25f
                    val y2 = size.height * 0.55f
                    val y3 = size.height * 0.82f
                    val stroke = 1.6.dp.toPx()
                    drawLine(iconTint, Offset(0f, y1), Offset(size.width, y1), stroke, StrokeCap.Round)
                    drawLine(iconTint, Offset(0f, y2), Offset(size.width, y2), stroke, StrokeCap.Round)
                    drawLine(iconTint, Offset(0f, y3), Offset(size.width, y3), stroke, StrokeCap.Round)
                    drawCircle(iconTint, radius = 2.3.dp.toPx(), center = Offset(size.width * 0.7f, y1))
                    drawCircle(iconTint, radius = 2.3.dp.toPx(), center = Offset(size.width * 0.3f, y2))
                    drawCircle(iconTint, radius = 2.3.dp.toPx(), center = Offset(size.width * 0.6f, y3))
                }
            }
            Text(
                text = stringResource(R.string.drawer_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            onClick = onCloseDrawer,
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ) {
            val closeTint = MaterialTheme.colorScheme.onSurfaceVariant
            Canvas(modifier = Modifier.padding(11.dp)) {
                val stroke = 1.6.dp.toPx()
                drawLine(closeTint, Offset(0f, 0f), Offset(size.width, size.height), stroke, StrokeCap.Round)
                drawLine(closeTint, Offset(size.width, 0f), Offset(0f, size.height), stroke, StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun SectionHeaderText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
private fun ShapeSelectorGrid(
    shapes: List<TasbihShape>,
    selectedShape: TasbihShape,
    onSelectShape: (TasbihShape) -> Unit,
    modifier: Modifier = Modifier
) {
    val orderedShapes = remember(shapes) {
        val preferredOrder = listOf(
            TasbihShape.WOODEN_BEADS,
            TasbihShape.BEADED_HANDLE,
            TasbihShape.DIGITAL_RING,
            TasbihShape.FULL_SCREEN_TAP
        )
        preferredOrder.filter { it in shapes } + shapes.filterNot { it in preferredOrder }
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        orderedShapes.chunked(2).forEach { rowShapes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowShapes.forEach { shape ->
                    val isSelected = shape == selectedShape
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val scale by animateFloatAsState(
                        targetValue = when {
                            isPressed -> 0.94f
                            isSelected -> 1.02f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "ShapeCardScale"
                    )
                    Surface(
                        onClick = { onSelectShape(shape) },
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShapePreviewIcon(
                                shape = shape,
                                isSelected = isSelected,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = stringResource(shape.labelRes()),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (rowShapes.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ShapePreviewIcon(
    shape: TasbihShape,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.secondary
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (shape) {
            TasbihShape.WOODEN_BEADS -> {
                val xs = listOf(0.16f, 0.33f, 0.50f, 0.67f, 0.84f)
                val ys = listOf(0.65f, 0.50f, 0.43f, 0.50f, 0.65f)
                xs.indices.forEach { i ->
                    drawCircle(
                        color = if (i == 2) primary else primary.copy(alpha = 0.8f),
                        radius = if (i == 2) 3.4.dp.toPx() else 2.5.dp.toPx(),
                        center = Offset(size.width * xs[i], size.height * ys[i])
                    )
                }
            }
            TasbihShape.BEADED_HANDLE -> {
                val r = size.minDimension * 0.33f
                for (i in 0 until 8) {
                    val angle = (2.0 * Math.PI * i) / 8
                    drawCircle(
                        color = if (i == 0) accent else primary,
                        radius = if (i == 0) 2.5.dp.toPx() else 2.0.dp.toPx(),
                        center = Offset(cx + (r * cos(angle)).toFloat(), cy + (r * sin(angle)).toFloat())
                    )
                }
            }
            TasbihShape.DIGITAL_RING -> {
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(size.width * 0.24f, size.height * 0.14f),
                    size = Size(size.width * 0.52f, size.height * 0.72f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    style = Stroke(width = 1.8.dp.toPx())
                )
                drawRoundRect(
                    color = primary.copy(alpha = 0.3f),
                    topLeft = Offset(size.width * 0.33f, size.height * 0.25f),
                    size = Size(size.width * 0.34f, size.height * 0.18f),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawCircle(
                    color = primary,
                    radius = 3.2.dp.toPx(),
                    center = Offset(cx, size.height * 0.64f)
                )
            }
            TasbihShape.FULL_SCREEN_TAP -> {
                drawCircle(
                    color = primary.copy(alpha = 0.35f),
                    radius = size.minDimension * 0.42f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = primary.copy(alpha = 0.65f),
                    radius = size.minDimension * 0.26f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawCircle(
                    color = accent,
                    radius = 3.2.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

@Composable
private fun ColorSwatchItem(
    colorOption: TasbihColor,
    customColorArgb: Long,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = stringResource(colorOption.labelRes())
    val palette = colorOption.toPalette(customColorArgb)
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ColorSwatchScale"
    )
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onSelect)
            .padding(vertical = 4.dp)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .border(1.8.dp, MaterialTheme.colorScheme.primary, CircleShape)
                )
            }
            Canvas(modifier = Modifier.size(34.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.beadHighlight,
                            palette.swatch,
                            palette.bodyDark
                        ),
                        center = Offset(size.width * 0.35f, size.height * 0.30f),
                        radius = size.minDimension * 0.75f
                    )
                )
                if (colorOption == TasbihColor.CUSTOM) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 4.5.dp.toPx(),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 1.6.dp.toPx()
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class BackgroundPreset(
    val labelRes: Int,
    val argb: Long?
)

private val backgroundPresets = listOf(
    BackgroundPreset(R.string.bg_default, null),
    BackgroundPreset(R.string.bg_warm_cream, 0xFFF6F4EEL),
    BackgroundPreset(R.string.bg_sage, 0xFFE8F1ECL),
    BackgroundPreset(R.string.bg_forest_dark, 0xFF13201CL),
    BackgroundPreset(R.string.bg_night, 0xFF0E1113L)
)

@Composable
private fun BackgroundColorSelectorRow(
    selectedBackgroundArgb: Long?,
    onSelectBackground: (Long?) -> Unit,
    onOpenCustomPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCustomSelected = selectedBackgroundArgb != null &&
        backgroundPresets.none { it.argb == selectedBackgroundArgb }

    val items = buildList {
        backgroundPresets.forEach { preset ->
            add(
                Triple(
                    stringResource(preset.labelRes),
                    preset.argb?.let { Color(it) } ?: MaterialTheme.colorScheme.background,
                    selectedBackgroundArgb == preset.argb
                ) to { onSelectBackground(preset.argb) }
            )
        }
        add(
            Triple(
                stringResource(R.string.color_custom),
                if (isCustomSelected) Color(selectedBackgroundArgb) else MaterialTheme.colorScheme.primaryContainer,
                isCustomSelected
            ) to onOpenCustomPicker
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEachIndexed { index, (info, onClick) ->
                    val (label, swatchColor, isSelected) = info
                    val isCustomTile = rowItems.size == 3 && index == 2 && label == stringResource(R.string.color_custom)
                    BackgroundSwatchItem(
                        label = label,
                        swatchColor = swatchColor,
                        isSelected = isSelected,
                        isCustom = isCustomTile,
                        onClick = onClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BackgroundSwatchItem(
    label: String,
    swatchColor: Color,
    isSelected: Boolean,
    isCustom: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = label },
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(swatchColor)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = RoundedCornerShape(7.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCustom) {
                    val tint = MaterialTheme.colorScheme.primary
                    Canvas(modifier = Modifier.size(12.dp)) {
                        drawCircle(tint, radius = size.minDimension * 0.4f, style = Stroke(1.3.dp.toPx()))
                        drawCircle(tint, radius = 1.5.dp.toPx())
                    }
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SoundPillChip(
    sound: TasbihSound,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val iconTint = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Canvas(modifier = Modifier.size(13.dp)) {
                val stroke = 1.3.dp.toPx()
                when (sound) {
                    TasbihSound.SILENT -> {
                        drawLine(iconTint, Offset(1f, 1f), Offset(size.width - 1f, size.height - 1f), stroke, StrokeCap.Round)
                        drawCircle(iconTint, radius = size.minDimension * 0.25f, style = Stroke(stroke))
                    }
                    else -> {
                        drawCircle(iconTint, radius = size.minDimension * 0.16f, center = Offset(size.width * 0.28f, size.height * 0.5f))
                        drawArc(
                            color = iconTint,
                            startAngle = -50f,
                            sweepAngle = 100f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.2f, size.height * 0.2f),
                            size = Size(size.width * 0.55f, size.height * 0.6f),
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                }
            }
            Text(
                text = stringResource(sound.labelRes()),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ResetIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        drawArc(
            color = tint,
            startAngle = 35f,
            sweepAngle = 290f,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderSection(
    isEnabled: Boolean,
    dateMillis: Long?,
    hour: Int,
    minute: Int,
    message: String,
    repeatMode: ReminderRepeatMode,
    onSaveReminder: (Long?, Int, Int, String, ReminderRepeatMode) -> Unit,
    onDisableReminder: () -> Unit,
    onPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember(dateMillis) { mutableStateOf(dateMillis) }
    var selectedRepeatMode by remember(repeatMode) { mutableStateOf(repeatMode) }
    var messageInput by remember(message) { mutableStateOf(message) }
    var pendingSave by remember { mutableStateOf<Triple<Long?, Pair<Int, Int>, ReminderRepeatMode>?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingSave
        pendingSave = null
        if (granted) {
            onSaveReminder(
                pending?.first ?: selectedDateMillis,
                pending?.second?.first ?: hour,
                pending?.second?.second ?: minute,
                messageInput,
                pending?.third ?: selectedRepeatMode
            )
        } else {
            onPermissionDenied()
        }
    }

    fun requestAndSave(
        targetDateMillis: Long?,
        targetHour: Int,
        targetMinute: Int,
        targetRepeatMode: ReminderRepeatMode
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingSave = Triple(targetDateMillis, targetHour to targetMinute, targetRepeatMode)
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onSaveReminder(targetDateMillis, targetHour, targetMinute, messageInput, targetRepeatMode)
        }
    }

    if (showDatePicker) {
        val todayUtcMillis = remember {
            val local = Calendar.getInstance()
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis ?: todayUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        val pickedDate = datePickerState.selectedDateMillis
                        selectedDateMillis = pickedDate
                        requestAndSave(pickedDate, hour, minute, selectedRepeatMode)
                    }
                ) {
                    Text(text = stringResource(R.string.apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = false
        )
        val isPastOneTime = selectedRepeatMode == ReminderRepeatMode.ONCE &&
            isReminderTimeInPast(
                dateMillis = selectedDateMillis,
                hour = timePickerState.hour,
                minute = timePickerState.minute
            )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = {
                Text(
                    text = stringResource(R.string.reminder_pick_time_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimePicker(state = timePickerState)
                    if (isPastOneTime) {
                        Text(
                            text = stringResource(R.string.reminder_time_in_past_short),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isPastOneTime,
                    onClick = {
                        showTimePicker = false
                        requestAndSave(
                            selectedDateMillis,
                            timePickerState.hour,
                            timePickerState.minute,
                            selectedRepeatMode
                        )
                    }
                ) {
                    Text(text = stringResource(R.string.apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionHeaderText(text = stringResource(R.string.reminder_section_title))
            Switch(
                checked = isEnabled,
                onCheckedChange = { checked ->
                    if (checked) {
                        requestAndSave(selectedDateMillis, hour, minute, selectedRepeatMode)
                    } else {
                        onDisableReminder()
                    }
                }
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.reminder_date_label),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = formatReminderDate(selectedDateMillis)
                                ?: stringResource(R.string.reminder_date_today),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.reminder_time_label),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        onClick = { showTimePicker = true },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.reminder_repeat_label),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ReminderRepeatMode.ONCE to R.string.reminder_repeat_once,
                            ReminderRepeatMode.DAILY to R.string.reminder_repeat_daily
                        ).forEach { (mode, labelRes) ->
                            val isSelected = selectedRepeatMode == mode
                            Surface(
                                onClick = {
                                    selectedRepeatMode = mode
                                    if (isEnabled) {
                                        requestAndSave(selectedDateMillis, hour, minute, mode)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                    }
                                )
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.reminder_message_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringIntoViewRequester)
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    coroutineScope.launch {
                                        bringIntoViewRequester.bringIntoView()
                                    }
                                }
                            },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        ),
                        placeholder = { Text(text = stringResource(R.string.reminder_message_hint)) },
                        trailingIcon = {
                            if (messageInput != message) {
                                TextButton(
                                    onClick = {
                                        requestAndSave(selectedDateMillis, hour, minute, selectedRepeatMode)
                                    }
                                ) {
                                    Text(text = stringResource(R.string.reminder_save))
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun isReminderTimeInPast(dateMillis: Long?, hour: Int, minute: Int): Boolean {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        if (dateMillis != null) {
            val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = dateMillis
            }
            set(Calendar.YEAR, utcCalendar.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCalendar.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCalendar.get(Calendar.DAY_OF_MONTH))
        }
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return target.timeInMillis <= now.timeInMillis
}

private fun formatReminderDate(dateMillis: Long?): String? {
    if (dateMillis == null) return null
    val formatter = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(dateMillis))
}
