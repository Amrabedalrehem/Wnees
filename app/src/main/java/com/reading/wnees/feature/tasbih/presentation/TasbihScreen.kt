package com.reading.wnees.feature.tasbih.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reading.wnees.R
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.presentation.components.BeadedHandleTasbih
import com.reading.wnees.feature.tasbih.presentation.components.DigitalRingTasbih
import com.reading.wnees.feature.tasbih.presentation.components.FullScreenTapTasbih
import com.reading.wnees.feature.tasbih.presentation.components.TasbihDrawerContent
import com.reading.wnees.feature.tasbih.presentation.components.WoodenBeadsTasbih
import com.reading.wnees.ui.theme.WneesTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TasbihRoute(
    modifier: Modifier = Modifier,
    viewModel: TasbihViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val resources = LocalResources.current
    var isMinSplashElapsed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(MIN_SPLASH_DURATION_MS)
        isMinSplashElapsed = true
    }

    LaunchedEffect(viewModel.effect, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is TasbihEffect.MilestoneReached -> {
                        snackbarHostState.showSnackbar(
                            resources.getString(R.string.milestone_reached, effect.count)
                        )
                    }

                    TasbihEffect.ReminderSaved -> {
                        snackbarHostState.showSnackbar(
                            resources.getString(R.string.reminder_saved_msg)
                        )
                    }

                    TasbihEffect.ReminderTimeInPast -> {
                        snackbarHostState.showSnackbar(
                            resources.getString(R.string.reminder_time_in_past)
                        )
                    }

                    TasbihEffect.NotificationPermissionRequired -> {
                        snackbarHostState.showSnackbar(
                            resources.getString(R.string.reminder_permission_required)
                        )
                    }
                }
            }
        }
    }

    TasbihScreen(
        state = state.copy(isLoading = state.isLoading || !isMinSplashElapsed),
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

private const val MIN_SPLASH_DURATION_MS = 1400L

@Composable
fun TasbihScreen(
    state: TasbihState,
    onIntent: (TasbihIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Crossfade(
        targetState = state.isLoading,
        modifier = modifier,
        label = "TasbihSplashCrossfade"
    ) { showSplash ->
        if (showSplash) {
            TasbihSplashScreen()
        } else {
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            val isDrawerOpen = drawerState.targetValue == DrawerValue.Open

            BackHandler(enabled = drawerState.isOpen || isDrawerOpen) {
                scope.launch { drawerState.close() }
            }

            val contentScale by animateFloatAsState(
                targetValue = if (isDrawerOpen) 0.95f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "DrawerContentScale"
            )

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    TasbihDrawerContent(
                        state = state,
                        onIntent = onIntent,
                        onCloseDrawer = { scope.launch { drawerState.close() } }
                    )
                }
            ) {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = contentScale
                            scaleY = contentScale
                        },
                    containerColor = state.backgroundColorArgb?.let { Color(it) }
                        ?: MaterialTheme.colorScheme.background,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            TasbihSnackbar(snackbarData = data)
                        }
                    }
                ) { innerPadding ->
                    val isFullScreenTap = state.selectedShape == TasbihShape.FULL_SCREEN_TAP
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .then(if (isFullScreenTap) Modifier else Modifier.padding(16.dp))
                    ) {
                        TasbihStage(
                            state = state,
                            onIntent = onIntent,
                            modifier = if (isFullScreenTap) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth()
                                    .widthIn(max = 460.dp)
                            }
                        )

                        DrawerMenuButton(
                            isDrawerOpen = isDrawerOpen,
                            onClick = { scope.launch { drawerState.open() } },
                            contentDescriptionText = stringResource(R.string.open_settings_drawer_cd),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .then(if (isFullScreenTap) Modifier.padding(16.dp) else Modifier)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbihSplashScreen(
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val infiniteTransition = rememberInfiniteTransition(label = "SplashRingsTransition")

    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SplashRingRotation"
    )
    val outerPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SplashOuterPulse"
    )
    val innerPulse by infiniteTransition.animateFloat(
        initialValue = 1.03f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SplashInnerPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.43f

            drawCircle(
                color = primaryColor.copy(alpha = 0.06f),
                radius = baseRadius * 0.56f,
                center = center
            )

            drawCircle(
                color = primaryColor.copy(alpha = 0.10f),
                radius = baseRadius * outerPulse,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )

            drawCircle(
                color = primaryColor.copy(alpha = 0.16f),
                radius = baseRadius * 0.74f * innerPulse,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )

            drawArc(
                color = primaryColor.copy(alpha = 0.30f),
                startAngle = ringRotation,
                sweepAngle = 75f,
                useCenter = false,
                topLeft = Offset(
                    x = center.x - baseRadius * outerPulse,
                    y = center.y - baseRadius * outerPulse
                ),
                size = androidx.compose.ui.geometry.Size(
                    width = baseRadius * 2f * outerPulse,
                    height = baseRadius * 2f * outerPulse
                ),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            drawArc(
                color = secondaryColor.copy(alpha = 0.28f),
                startAngle = -ringRotation * 1.3f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(
                    x = center.x - baseRadius * 0.74f * innerPulse,
                    y = center.y - baseRadius * 0.74f * innerPulse
                ),
                size = androidx.compose.ui.geometry.Size(
                    width = baseRadius * 1.48f * innerPulse,
                    height = baseRadius * 1.48f * innerPulse
                ),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Surface(
                modifier = Modifier.size(116.dp),
                shape = CircleShape,
                color = primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.5.dp, primaryColor.copy(alpha = 0.18f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = CircleShape,
                        color = primaryContainer
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val ringRadius = size.minDimension * 0.30f
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.25f),
                                radius = ringRadius,
                                center = center,
                                style = Stroke(width = 2.2.dp.toPx())
                            )
                            val beadCount = 12
                            val beadRadius = 3.8.dp.toPx()
                            val rotationOffsetRad = Math.toRadians(ringRotation.toDouble())
                            for (index in 0 until beadCount) {
                                val angleRad = (2.0 * Math.PI * index) / beadCount + rotationOffsetRad
                                val bx = center.x + (ringRadius * cos(angleRad)).toFloat()
                                val by = center.y + (ringRadius * sin(angleRad)).toFloat()
                                if (index == 0) {
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.9f),
                                        radius = beadRadius * 1.65f,
                                        center = Offset(bx, by)
                                    )
                                }
                                drawCircle(
                                    color = if (index == 0) secondaryColor else primaryColor,
                                    radius = if (index == 0) beadRadius * 1.15f else beadRadius,
                                    center = Offset(bx, by)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = CircleShape,
                color = surfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.14f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(primaryColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.splash_surah_ref),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TasbihSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = snackbarData.visuals.message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            val actionLabel = snackbarData.visuals.actionLabel
            if (actionLabel != null) {
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { snackbarData.performAction() }) {
                    Text(
                        text = actionLabel,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerMenuButton(
    isDrawerOpen: Boolean,
    onClick: () -> Unit,
    contentDescriptionText: String,
    modifier: Modifier = Modifier
) {
    val iconColor = MaterialTheme.colorScheme.onSecondaryContainer
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "DrawerButtonScale"
    )
    val rotation by animateFloatAsState(
        targetValue = if (isDrawerOpen) 90f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "DrawerButtonRotation"
    )

    FilledTonalIconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
            }
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val stroke = 2.4.dp.toPx()
            val ys = listOf(size.height * 0.25f, size.height * 0.5f, size.height * 0.75f)
            ys.forEach { y ->
                drawLine(
                    color = iconColor,
                    start = Offset(size.width * 0.15f, y),
                    end = Offset(size.width * 0.85f, y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun TasbihStage(
    state: TasbihState,
    onIntent: (TasbihIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val canvasCd = stringResource(R.string.tasbih_canvas_cd)
    when (state.selectedShape) {
        TasbihShape.BEADED_HANDLE -> {
            BeadedHandleTasbih(
                count = state.count,
                isLedOn = state.isLedOn,
                tasbihColor = state.selectedColor,
                customColorArgb = state.customColorArgb,
                contentDescriptionText = canvasCd,
                onIncrement = { onIntent(TasbihIntent.Increment) },
                onReset = { onIntent(TasbihIntent.Reset) },
                onToggleLed = { onIntent(TasbihIntent.ToggleLed) },
                modifier = modifier
            )
        }

        TasbihShape.WOODEN_BEADS -> {
            WoodenBeadsTasbih(
                count = state.count,
                tasbihColor = state.selectedColor,
                customColorArgb = state.customColorArgb,
                contentDescriptionText = canvasCd,
                onIncrement = { onIntent(TasbihIntent.Increment) },
                modifier = modifier
            )
        }

        TasbihShape.DIGITAL_RING -> {
            DigitalRingTasbih(
                count = state.count,
                isLedOn = state.isLedOn,
                tasbihColor = state.selectedColor,
                customColorArgb = state.customColorArgb,
                contentDescriptionText = canvasCd,
                onIncrement = { onIntent(TasbihIntent.Increment) },
                onReset = { onIntent(TasbihIntent.Reset) },
                modifier = modifier
            )
        }

        TasbihShape.FULL_SCREEN_TAP -> {
            FullScreenTapTasbih(
                count = state.count,
                tasbihColor = state.selectedColor,
                customColorArgb = state.customColorArgb,
                backgroundColorArgb = state.backgroundColorArgb,
                contentDescriptionText = canvasCd,
                onIncrement = { onIntent(TasbihIntent.Increment) },
                modifier = modifier
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TasbihScreenPreview() {
    WneesTheme {
        TasbihScreen(
            state = TasbihState(isLoading = false, count = 9, isLedOn = true),
            onIntent = {}
        )
    }
}
