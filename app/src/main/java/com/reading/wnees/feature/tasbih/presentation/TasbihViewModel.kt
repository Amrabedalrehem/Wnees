package com.reading.wnees.feature.tasbih.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reading.wnees.feature.tasbih.domain.usecase.DisableTasbihReminderUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.IncrementTasbihUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.ObserveTasbihPreferencesUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.ResetTasbihUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihBackgroundColorUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihColorUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihCustomColorUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihShapeUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihSoundUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SetReminderResult
import com.reading.wnees.feature.tasbih.domain.usecase.SetTasbihReminderUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.ToggleTasbihLedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TasbihViewModel @Inject constructor(
    observePreferences: ObserveTasbihPreferencesUseCase,
    private val incrementTasbih: IncrementTasbihUseCase,
    private val resetTasbih: ResetTasbihUseCase,
    private val selectShape: SelectTasbihShapeUseCase,
    private val selectColor: SelectTasbihColorUseCase,
    private val selectCustomColor: SelectTasbihCustomColorUseCase,
    private val selectBackgroundColor: SelectTasbihBackgroundColorUseCase,
    private val selectSound: SelectTasbihSoundUseCase,
    private val toggleLed: ToggleTasbihLedUseCase,
    private val setReminder: SetTasbihReminderUseCase,
    private val disableReminder: DisableTasbihReminderUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TasbihState())
    val state: StateFlow<TasbihState> = _state.asStateFlow()

    private val _effect = Channel<TasbihEffect>(Channel.BUFFERED)
    val effect: Flow<TasbihEffect> = _effect.receiveAsFlow()

    init {
        observePreferences()
            .onEach { prefs ->
                _state.update { current ->
                    current.copy(
                        isLoading = false,
                        count = prefs.count,
                        selectedShape = prefs.selectedShape,
                        selectedColor = prefs.selectedColor,
                        customColorArgb = prefs.customColorArgb,
                        backgroundColorArgb = prefs.backgroundColorArgb,
                        selectedSound = prefs.selectedSound,
                        isLedOn = prefs.isLedOn,
                        isReminderEnabled = prefs.isReminderEnabled,
                        reminderDateMillis = prefs.reminderDateMillis,
                        reminderHour = prefs.reminderHour,
                        reminderMinute = prefs.reminderMinute,
                        reminderMessage = prefs.reminderMessage,
                        reminderRepeatMode = prefs.reminderRepeatMode
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onIntent(intent: TasbihIntent) {
        when (intent) {
            TasbihIntent.Increment -> handleIncrement()
            TasbihIntent.Reset -> handleReset()
            TasbihIntent.ToggleLed -> handleToggleLed()
            is TasbihIntent.SelectShape -> handleSelectShape(intent)
            is TasbihIntent.SelectColor -> handleSelectColor(intent)
            is TasbihIntent.SelectCustomColor -> handleSelectCustomColor(intent)
            is TasbihIntent.SelectBackgroundColor -> handleSelectBackgroundColor(intent)
            is TasbihIntent.SelectSound -> handleSelectSound(intent)
            is TasbihIntent.SetReminder -> handleSetReminder(intent)
            TasbihIntent.DisableReminder -> handleDisableReminder()
            TasbihIntent.NotificationPermissionDenied -> handlePermissionDenied()
        }
    }

    private fun handleIncrement() {
        viewModelScope.launch {
            val newCount = incrementTasbih(_state.value.selectedSound)
            if (newCount > 0 && newCount % MILESTONE_STEP == 0) {
                _effect.send(TasbihEffect.MilestoneReached(newCount))
            }
        }
    }

    private fun handleReset() {
        viewModelScope.launch {
            resetTasbih()
        }
    }

    private fun handleToggleLed() {
        viewModelScope.launch {
            toggleLed()
        }
    }

    private fun handleSelectShape(intent: TasbihIntent.SelectShape) {
        viewModelScope.launch {
            selectShape(intent.shape)
        }
    }

    private fun handleSelectColor(intent: TasbihIntent.SelectColor) {
        viewModelScope.launch {
            selectColor(intent.color)
        }
    }

    private fun handleSelectCustomColor(intent: TasbihIntent.SelectCustomColor) {
        viewModelScope.launch {
            selectCustomColor(intent.argb)
        }
    }

    private fun handleSelectBackgroundColor(intent: TasbihIntent.SelectBackgroundColor) {
        viewModelScope.launch {
            selectBackgroundColor(intent.argb)
        }
    }

    private fun handleSelectSound(intent: TasbihIntent.SelectSound) {
        viewModelScope.launch {
            selectSound(intent.sound)
        }
    }

    private fun handleSetReminder(intent: TasbihIntent.SetReminder) {
        viewModelScope.launch {
            val result = setReminder(
                dateMillis = intent.dateMillis,
                hour = intent.hour,
                minute = intent.minute,
                message = intent.message,
                repeatMode = intent.repeatMode
            )
            when (result) {
                SetReminderResult.Success -> _effect.send(TasbihEffect.ReminderSaved)
                SetReminderResult.TimeInPast -> _effect.send(TasbihEffect.ReminderTimeInPast)
            }
        }
    }

    private fun handleDisableReminder() {
        viewModelScope.launch {
            val current = _state.value
            disableReminder(
                dateMillis = current.reminderDateMillis,
                hour = current.reminderHour,
                minute = current.reminderMinute,
                message = current.reminderMessage,
                repeatMode = current.reminderRepeatMode
            )
        }
    }

    private fun handlePermissionDenied() {
        viewModelScope.launch {
            _effect.send(TasbihEffect.NotificationPermissionRequired)
        }
    }

    private companion object {
        const val MILESTONE_STEP = 33
    }
}
