package com.reading.wnees.feature.tasbih.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.reading.wnees.feature.tasbih.domain.model.ReminderRepeatMode
import com.reading.wnees.feature.tasbih.domain.model.TasbihColor
import com.reading.wnees.feature.tasbih.domain.model.TasbihPreferences
import com.reading.wnees.feature.tasbih.domain.model.TasbihShape
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.tasbihDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tasbih_prefs"
)

@Singleton
class TasbihPreferencesDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val dataStore: DataStore<Preferences>
        get() = context.tasbihDataStore

    fun observe(): Flow<TasbihPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs.toDomain() }

    suspend fun incrementCount(): Int {
        var nextCount = 0
        dataStore.edit { prefs ->
            nextCount = (prefs[KEY_COUNT] ?: 0).coerceAtLeast(0) + 1
            prefs[KEY_COUNT] = nextCount
        }
        return nextCount
    }

    suspend fun resetCount() {
        dataStore.edit { prefs ->
            prefs[KEY_COUNT] = 0
        }
    }

    suspend fun selectShape(shape: TasbihShape) {
        dataStore.edit { prefs ->
            prefs[KEY_SHAPE] = shape.name
        }
    }

    suspend fun selectColor(color: TasbihColor) {
        dataStore.edit { prefs ->
            prefs[KEY_COLOR] = color.name
        }
    }

    suspend fun selectCustomColor(argb: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_CUSTOM_COLOR] = argb
            prefs[KEY_COLOR] = TasbihColor.CUSTOM.name
        }
    }

    suspend fun selectBackgroundColor(argb: Long?) {
        dataStore.edit { prefs ->
            if (argb == null) {
                prefs.remove(KEY_BACKGROUND_COLOR)
            } else {
                prefs[KEY_BACKGROUND_COLOR] = argb
            }
        }
    }

    suspend fun selectSound(sound: TasbihSound) {
        dataStore.edit { prefs ->
            prefs[KEY_SOUND] = sound.name
        }
    }

    suspend fun toggleLed() {
        dataStore.edit { prefs ->
            val current = prefs[KEY_LED] ?: false
            prefs[KEY_LED] = !current
        }
    }

    suspend fun updateReminder(
        enabled: Boolean,
        dateMillis: Long?,
        hour: Int,
        minute: Int,
        message: String,
        repeatMode: ReminderRepeatMode
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_REMINDER_ENABLED] = enabled
            if (dateMillis == null) {
                prefs.remove(KEY_REMINDER_DATE_MILLIS)
            } else {
                prefs[KEY_REMINDER_DATE_MILLIS] = dateMillis
            }
            prefs[KEY_REMINDER_HOUR] = hour
            prefs[KEY_REMINDER_MINUTE] = minute
            prefs[KEY_REMINDER_MESSAGE] = message
            prefs[KEY_REMINDER_REPEAT_MODE] = repeatMode.name
        }
    }

    private fun Preferences.toDomain(): TasbihPreferences {
        val count = (this[KEY_COUNT] ?: 0).coerceAtLeast(0)
        val shape = this[KEY_SHAPE]
            ?.let { name -> TasbihShape.entries.firstOrNull { it.name == name } }
            ?: TasbihShape.BEADED_HANDLE
        val color = this[KEY_COLOR]
            ?.let { name -> TasbihColor.entries.firstOrNull { it.name == name } }
            ?: TasbihColor.DEFAULT
        val customColorArgb = this[KEY_CUSTOM_COLOR]
            ?: TasbihPreferences.DEFAULT_CUSTOM_COLOR_ARGB
        val backgroundColorArgb = this[KEY_BACKGROUND_COLOR]
        val sound = this[KEY_SOUND]
            ?.let { name -> TasbihSound.entries.firstOrNull { it.name == name } }
            ?: TasbihSound.WOOD_BEAD
        val isLedOn = this[KEY_LED] ?: false
        val isReminderEnabled = this[KEY_REMINDER_ENABLED] ?: false
        val reminderDateMillis = this[KEY_REMINDER_DATE_MILLIS]
        val reminderHour = (this[KEY_REMINDER_HOUR] ?: TasbihPreferences.DEFAULT_REMINDER_HOUR)
            .coerceIn(0, 23)
        val reminderMinute = (this[KEY_REMINDER_MINUTE] ?: TasbihPreferences.DEFAULT_REMINDER_MINUTE)
            .coerceIn(0, 59)
        val reminderMessage = this[KEY_REMINDER_MESSAGE].orEmpty()
        val reminderRepeatMode = this[KEY_REMINDER_REPEAT_MODE]
            ?.let { name -> ReminderRepeatMode.entries.firstOrNull { it.name == name } }
            ?: ReminderRepeatMode.ONCE
        return TasbihPreferences(
            count = count,
            selectedShape = shape,
            selectedColor = color,
            customColorArgb = customColorArgb,
            backgroundColorArgb = backgroundColorArgb,
            selectedSound = sound,
            isLedOn = isLedOn,
            isReminderEnabled = isReminderEnabled,
            reminderDateMillis = reminderDateMillis,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute,
            reminderMessage = reminderMessage,
            reminderRepeatMode = reminderRepeatMode
        )
    }

    private companion object {
        val KEY_COUNT = intPreferencesKey("count")
        val KEY_SHAPE = stringPreferencesKey("selected_shape")
        val KEY_COLOR = stringPreferencesKey("selected_color")
        val KEY_CUSTOM_COLOR = longPreferencesKey("custom_color_argb")
        val KEY_BACKGROUND_COLOR = longPreferencesKey("background_color_argb")
        val KEY_SOUND = stringPreferencesKey("selected_sound")
        val KEY_LED = booleanPreferencesKey("is_led_on")
        val KEY_REMINDER_ENABLED = booleanPreferencesKey("is_reminder_enabled")
        val KEY_REMINDER_DATE_MILLIS = longPreferencesKey("reminder_date_millis")
        val KEY_REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val KEY_REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val KEY_REMINDER_MESSAGE = stringPreferencesKey("reminder_message")
        val KEY_REMINDER_REPEAT_MODE = stringPreferencesKey("reminder_repeat_mode")
    }
}
