package com.reading.wnees.feature.tasbih.presentation

import app.cash.turbine.test
import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import com.reading.wnees.feature.tasbih.domain.usecase.DisableTasbihReminderUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.IncrementTasbihUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.ObserveTasbihPreferencesUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.ResetTasbihUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihBackgroundColorUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihColorUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihCustomColorUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihShapeUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SelectTasbihSoundUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.SetTasbihReminderUseCase
import com.reading.wnees.feature.tasbih.domain.usecase.ToggleTasbihLedUseCase
import com.reading.wnees.feature.tasbih.fakes.FakeTasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.fakes.FakeTasbihReminderScheduler
import com.reading.wnees.feature.tasbih.fakes.FakeTasbihRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasbihViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        initialPrefs: TasbihPreferences = TasbihPreferences()
    ): Pair<TasbihViewModel, FakeTasbihFeedbackPlayer> {
        val repository = FakeTasbihRepository(initialPrefs)
        val feedbackPlayer = FakeTasbihFeedbackPlayer()
        val reminderScheduler = FakeTasbihReminderScheduler()
        val viewModel = TasbihViewModel(
            observePreferences = ObserveTasbihPreferencesUseCase(repository),
            incrementTasbih = IncrementTasbihUseCase(repository, feedbackPlayer),
            resetTasbih = ResetTasbihUseCase(repository),
            selectShape = SelectTasbihShapeUseCase(repository),
            selectColor = SelectTasbihColorUseCase(repository),
            selectCustomColor = SelectTasbihCustomColorUseCase(repository),
            selectBackgroundColor = SelectTasbihBackgroundColorUseCase(repository),
            selectSound = SelectTasbihSoundUseCase(repository, feedbackPlayer),
            toggleLed = ToggleTasbihLedUseCase(repository),
            setReminder = SetTasbihReminderUseCase(repository, reminderScheduler),
            disableReminder = DisableTasbihReminderUseCase(repository, reminderScheduler)
        )
        return viewModel to feedbackPlayer
    }

    @Test
    fun `initial state starts loading and becomes ready after preferences emit`() = runTest {
        val (viewModel, _) = createViewModel(TasbihPreferences(selectedShape = TasbihShape.WOODEN_BEADS))

        assertTrue(viewModel.state.value.isLoading)

        advanceUntilIdle()

        assertEquals(false, viewModel.state.value.isLoading)
        assertEquals(TasbihShape.WOODEN_BEADS, viewModel.state.value.selectedShape)
    }

    @Test
    fun `increment intent updates count and emits milestone effect at 33`() = runTest {
        val (viewModel, feedbackPlayer) = createViewModel(TasbihPreferences(count = 32))
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.onIntent(TasbihIntent.Increment)
            advanceUntilIdle()

            assertEquals(33, viewModel.state.value.count)
            assertEquals(TasbihEffect.MilestoneReached(33), awaitItem())
            assertEquals(listOf(TasbihSound.WOOD_BEAD to 33), feedbackPlayer.playedCountFeedbacks)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `select shape, color, and sound intents update state`() = runTest {
        val (viewModel, feedbackPlayer) = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(TasbihIntent.SelectShape(TasbihShape.WOODEN_BEADS))
        viewModel.onIntent(TasbihIntent.SelectColor(TasbihColor.NAVY))
        viewModel.onIntent(TasbihIntent.SelectSound(TasbihSound.SOFT_TICK))
        advanceUntilIdle()

        assertEquals(TasbihShape.WOODEN_BEADS, viewModel.state.value.selectedShape)
        assertEquals(TasbihColor.NAVY, viewModel.state.value.selectedColor)
        assertEquals(TasbihSound.SOFT_TICK, viewModel.state.value.selectedSound)
        assertEquals(listOf(TasbihSound.SOFT_TICK), feedbackPlayer.playedPreviews)
    }

    @Test
    fun `select custom color intent updates customColorArgb and selectedColor`() = runTest {
        val (viewModel, _) = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(TasbihIntent.SelectCustomColor(0xFFE91E63L))
        advanceUntilIdle()

        assertEquals(TasbihColor.CUSTOM, viewModel.state.value.selectedColor)
        assertEquals(0xFFE91E63L, viewModel.state.value.customColorArgb)
    }

    @Test
    fun `select background color intent updates backgroundColorArgb`() = runTest {
        val (viewModel, _) = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(TasbihIntent.SelectBackgroundColor(0xFFF6F4EEL))
        advanceUntilIdle()

        assertEquals(0xFFF6F4EEL, viewModel.state.value.backgroundColorArgb)
    }

    @Test
    fun `set and disable reminder intents update state and emit ReminderSaved`() = runTest {
        val (viewModel, _) = createViewModel()
        advanceUntilIdle()

        viewModel.effect.test {
            val targetDateMillis = System.currentTimeMillis() + 86_400_000L
            viewModel.onIntent(
                TasbihIntent.SetReminder(
                    dateMillis = targetDateMillis,
                    hour = 19,
                    minute = 45,
                    message = "اذكر الله",
                    repeatMode = ReminderRepeatMode.ONCE
                )
            )
            advanceUntilIdle()

            assertTrue(viewModel.state.value.isReminderEnabled)
            assertEquals(targetDateMillis, viewModel.state.value.reminderDateMillis)
            assertEquals(19, viewModel.state.value.reminderHour)
            assertEquals(45, viewModel.state.value.reminderMinute)
            assertEquals("اذكر الله", viewModel.state.value.reminderMessage)
            assertEquals(ReminderRepeatMode.ONCE, viewModel.state.value.reminderRepeatMode)
            assertEquals(TasbihEffect.ReminderSaved, awaitItem())

            viewModel.onIntent(
                TasbihIntent.SetReminder(
                    dateMillis = System.currentTimeMillis() - 86_400_000L,
                    hour = 8,
                    minute = 0,
                    message = "اذكر الله",
                    repeatMode = ReminderRepeatMode.ONCE
                )
            )
            advanceUntilIdle()
            assertEquals(TasbihEffect.ReminderTimeInPast, awaitItem())

            viewModel.onIntent(TasbihIntent.DisableReminder)
            advanceUntilIdle()

            assertEquals(false, viewModel.state.value.isReminderEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggle led and reset intents update state`() = runTest {
        val (viewModel, _) = createViewModel(TasbihPreferences(count = 10, isLedOn = false))
        advanceUntilIdle()

        viewModel.onIntent(TasbihIntent.ToggleLed)
        viewModel.onIntent(TasbihIntent.Reset)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isLedOn)
        assertEquals(0, viewModel.state.value.count)
    }

    @Test
    fun `select full screen tap shape updates selectedShape and is listed in availableShapes`() = runTest {
        val (viewModel, _) = createViewModel()
        advanceUntilIdle()

        assertTrue(TasbihShape.FULL_SCREEN_TAP in viewModel.state.value.availableShapes)

        viewModel.onIntent(TasbihIntent.SelectShape(TasbihShape.FULL_SCREEN_TAP))
        advanceUntilIdle()

        assertEquals(TasbihShape.FULL_SCREEN_TAP, viewModel.state.value.selectedShape)
    }
}
