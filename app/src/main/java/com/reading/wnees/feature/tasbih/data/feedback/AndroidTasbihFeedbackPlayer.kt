package com.reading.wnees.feature.tasbih.data.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.reading.wnees.feature.tasbih.domain.feedback.TasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

@Singleton
class AndroidTasbihFeedbackPlayer @Inject constructor(
    @param:ApplicationContext private val context: Context
) : TasbihFeedbackPlayer {

    private val audioExecutor = Executors.newSingleThreadExecutor()
    private val pcmCache: Map<TasbihSound, ShortArray> by lazy {
        mapOf(
            TasbihSound.WOOD_BEAD to synthesizeWoodBead(),
            TasbihSound.DIGITAL_CLICK to synthesizeDigitalClick(),
            TasbihSound.SOFT_TICK to synthesizeSoftTick(),
            TasbihSound.CRYSTAL_TONE to synthesizeCrystalTone()
        )
    }

    override fun playCountFeedback(sound: TasbihSound, count: Int) {
        playSound(sound)
        vibrate(isMilestone = count > 0 && count % 33 == 0)
    }

    override fun playPreview(sound: TasbihSound) {
        playSound(sound)
    }

    private fun playSound(sound: TasbihSound) {
        val samples = pcmCache[sound] ?: return
        audioExecutor.execute {
            runCatching {
                val byteCount = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.notificationMarkerPosition = samples.size
                track.setPlaybackPositionUpdateListener(
                    object : AudioTrack.OnPlaybackPositionUpdateListener {
                        override fun onMarkerReached(t: AudioTrack?) {
                            t?.release()
                        }

                        override fun onPeriodicNotification(t: AudioTrack?) = Unit
                    }
                )
                track.play()
            }
        }
    }

    private fun vibrate(isMilestone: Boolean) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (isMilestone) {
                VibrationEffect.createWaveform(longArrayOf(0, 60, 40, 60), -1)
            } else {
                VibrationEffect.createOneShot(20L, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            if (isMilestone) {
                vibrator.vibrate(longArrayOf(0, 60, 40, 60), -1)
            } else {
                vibrator.vibrate(20L)
            }
        }
    }

    private fun synthesizeWoodBead(): ShortArray =
        synthesize(durationMs = 38) { t ->
            val env = exp(-t * 110.0)
            val body = 0.65 * sin(2.0 * PI * 620.0 * t) + 0.35 * sin(2.0 * PI * 1340.0 * t)
            env * body * 0.75
        }

    private fun synthesizeDigitalClick(): ShortArray =
        synthesize(durationMs = 18) { t ->
            val env = exp(-t * 240.0)
            val tone = 0.7 * sin(2.0 * PI * 1950.0 * t) + 0.3 * sin(2.0 * PI * 3200.0 * t)
            env * tone * 0.65
        }

    private fun synthesizeSoftTick(): ShortArray =
        synthesize(durationMs = 22) { t ->
            val env = exp(-t * 180.0)
            env * sin(2.0 * PI * 880.0 * t) * 0.45
        }

    private fun synthesizeCrystalTone(): ShortArray =
        synthesize(durationMs = 75) { t ->
            val env = exp(-t * 48.0)
            val harmonic = 0.7 * sin(2.0 * PI * 1480.0 * t) + 0.3 * sin(2.0 * PI * 2960.0 * t)
            env * harmonic * 0.55
        }

    private inline fun synthesize(durationMs: Int, sampleAt: (Double) -> Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val clamped = sampleAt(t).coerceIn(-1.0, 1.0)
            (clamped * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private companion object {
        const val SAMPLE_RATE = 44100
    }
}
