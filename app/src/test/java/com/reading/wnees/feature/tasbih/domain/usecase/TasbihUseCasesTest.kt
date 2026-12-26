package com.reading.wnees.feature.tasbih.domain.usecase

import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import com.reading.wnees.feature.tasbih.fakes.FakeTasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.fakes.FakeTasbihReminderScheduler
import com.reading.wnees.feature.tasbih.fakes.FakeTasbihRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihUseCasesTest {

    @Test
    fun `increment use case updates count and plays feedback`() = runTest {
        val repository = FakeTasbihRepository()
        val feedbackPlayer = FakeTasbihFeedbackPlayer()
        val increment = IncrementTasbihUseCase(repository, feedbackPlayer)

        val newCount = increment(TasbihSound.DIGITAL_CLICK)

        assertEquals(1, newCount)
        assertEquals(1, repository.observePreferences().first().count)
        assertEquals(listOf(TasbihSound.DIGITAL_CLICK to 1), feedbackPlayer.playedCountFeedbacks)
    }

    @Test
    fun `reset use case sets count to zero`() = runTest {
        val repository = FakeTasbihRepository(TasbihPreferences(count = 15))
        val reset = ResetTasbihUseCase(repository)

        reset()

        assertEquals(0, repository.observePreferences().first().count)
    }

    @Test
    fun `select shape use case updates selected shape`() = runTest {
        val repository = FakeTasbihRepository()
        val selectShape = SelectTasbihShapeUseCase(repository)

        selectShape(TasbihShape.WOODEN_BEADS)

        assertEquals(TasbihShape.WOODEN_BEADS, repository.observePreferences().first().selectedShape)
    }

    @Test
    fun `select color use case updates selected color`() = runTest {
        val repository = FakeTasbihRepository()
        val selectColor = SelectTasbihColorUseCase(repository)

        selectColor(TasbihColor.EMERALD)

        assertEquals(TasbihColor.EMERALD, repository.observePreferences().first().selectedColor)
    }

    @Test
    fun `select custom color use case updates custom argb and selects custom`() = runTest {
        val repository = FakeTasbihRepository()
        val selectCustomColor = SelectTasbihCustomColorUseCase(repository)

        selectCustomColor(0xFF123456L)

        val prefs = repository.observePreferences().first()
        assertEquals(TasbihColor.CUSTOM, prefs.selectedColor)
        assertEquals(0xFF123456L, prefs.customColorArgb)
    }

    @Test
    fun `select background color use case updates background argb`() = runTest {
        val repository = FakeTasbihRepository()
        val selectBackground = SelectTasbihBackgroundColorUseCase(repository)

        selectBackground(0xFF13201CL)
        assertEquals(0xFF13201CL, repository.observePreferences().first().backgroundColorArgb)

        selectBackground(null)
        assertEquals(null, repository.observePreferences().first().backgroundColorArgb)
    }

    @Test
    fun `select sound use case updates sound and plays preview`() = runTest {
        val repository = FakeTasbihRepository()
        val feedbackPlayer = FakeTasbihFeedbackPlayer()
        val selectSound = SelectTasbihSoundUseCase(repository, feedbackPlayer)

        selectSound(TasbihSound.CRYSTAL_TONE)

        assertEquals(TasbihSound.CRYSTAL_TONE, repository.observePreferences().first().selectedSound)
        assertEquals(listOf(TasbihSound.CRYSTAL_TONE), feedbackPlayer.playedPreviews)
    }

    @Test
    fun `set and disable reminder use cases update prefs and scheduler`() = runTest {
        val repository = FakeTasbihRepository()
        val scheduler = FakeTasbihReminderScheduler()
        val setReminder = SetTasbihReminderUseCase(repository, scheduler)
        val disableReminder = DisableTasbihReminderUseCase(repository, scheduler)
        val targetDateMillis = 1798329600000L
        val earlierNowMillis = targetDateMillis - 60_000L

        val result = setReminder(
            dateMillis = targetDateMillis,
            hour = 14,
            minute = 30,
            message = "  سبحان الله  ",
            repeatMode = ReminderRepeatMode.ONCE,
            nowMillis = earlierNowMillis
        )

        assertEquals(SetReminderResult.Success, result)
        val enabledPrefs = repository.observePreferences().first()
        assertTrue(enabledPrefs.isReminderEnabled)
        assertEquals(targetDateMillis, enabledPrefs.reminderDateMillis)
        assertEquals(14, enabledPrefs.reminderHour)
        assertEquals(30, enabledPrefs.reminderMinute)
        assertEquals("سبحان الله", enabledPrefs.reminderMessage)
        assertEquals(ReminderRepeatMode.ONCE, enabledPrefs.reminderRepeatMode)
        assertEquals(targetDateMillis, scheduler.scheduledDateMillis)
        assertEquals(14, scheduler.scheduledHour)
        assertEquals(30, scheduler.scheduledMinute)
        assertEquals("سبحان الله", scheduler.scheduledMessage)
        assertEquals(ReminderRepeatMode.ONCE, scheduler.scheduledRepeatMode)

        val pastResult = setReminder(
            dateMillis = targetDateMillis,
            hour = 14,
            minute = 30,
            message = "سبحان الله",
            repeatMode = ReminderRepeatMode.ONCE,
            nowMillis = targetDateMillis + 20 * 60 * 60 * 1000L
        )
        assertEquals(SetReminderResult.TimeInPast, pastResult)

        setReminder(
            dateMillis = targetDateMillis,
            hour = 8,
            minute = 15,
            message = "الحمد لله",
            repeatMode = ReminderRepeatMode.DAILY,
            nowMillis = targetDateMillis + 20 * 60 * 60 * 1000L
        )

        assertEquals(ReminderRepeatMode.DAILY, repository.observePreferences().first().reminderRepeatMode)
        assertEquals(ReminderRepeatMode.DAILY, scheduler.scheduledRepeatMode)

        disableReminder(
            dateMillis = targetDateMillis,
            hour = 8,
            minute = 15,
            message = "الحمد لله",
            repeatMode = ReminderRepeatMode.DAILY
        )

        val disabledPrefs = repository.observePreferences().first()
        assertEquals(false, disabledPrefs.isReminderEnabled)
        assertEquals(1, scheduler.cancelCount)
    }

    @Test
    fun `toggle led use case flips led state`() = runTest {
        val repository = FakeTasbihRepository(TasbihPreferences(isLedOn = false))
        val toggleLed = ToggleTasbihLedUseCase(repository)

        toggleLed()

        assertTrue(repository.observePreferences().first().isLedOn)
    }
}
