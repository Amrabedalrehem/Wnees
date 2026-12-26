package com.reading.wnees.feature.tasbih.data.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.reading.wnees.feature.tasbih.domain.feedback.TasbihFeedbackPlayer
import com.reading.wnees.feature.tasbih.domain.model.TasbihSound
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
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
    private val initLock = Any()
    private val soundIds = ConcurrentHashMap<TasbihSound, Int>()
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    private var soundPool: SoundPool? = null

    @Volatile
    private var isInitializing = false

    @Volatile
    private var isReleased = false

    @Volatile
    private var pendingSound: TasbihSound? = null

    init {
        preloadSounds()
    }

    override fun playCountFeedback(sound: TasbihSound, count: Int) {
        playSound(sound)
        vibrate(isMilestone = count > 0 && count % MILESTONE_STEP == 0)
    }

    override fun playPreview(sound: TasbihSound) {
        playSound(sound)
    }

    fun release() {
        synchronized(initLock) {
            if (isReleased) return
            isReleased = true
            pendingSound = null
            loadedSoundIds.clear()
            soundIds.clear()
            soundPool?.release()
            soundPool = null
            audioExecutor.shutdown()
        }
    }

    private fun preloadSounds() {
        if (isReleased || isInitializing) return
        isInitializing = true
        audioExecutor.execute {
            initializeSoundPool()
        }
    }

    private fun initializeSoundPool() {
        synchronized(initLock) {
            if (isReleased || soundPool != null) {
                isInitializing = false
                return
            }

            try {
                val attributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

                val pool = SoundPool.Builder()
                    .setMaxStreams(MAX_STREAMS)
                    .setAudioAttributes(attributes)
                    .build()

                pool.setOnLoadCompleteListener { loadedPool, sampleId, status ->
                    if (status == 0) {
                        loadedSoundIds.add(sampleId)
                        val pending = pendingSound
                        if (pending != null && soundIds[pending] == sampleId) {
                            pendingSound = null
                            val streamId = loadedPool.play(sampleId, 1f, 1f, 1, 0, 1f)
                            if (streamId == 0) {
                                Log.w(TAG, "Deferred SoundPool.play failed for $pending (soundId=$sampleId)")
                            }
                        }
                    } else {
                        Log.e(TAG, "SoundPool failed to load soundId=$sampleId with status=$status")
                    }
                }

                val soundsDir = File(context.cacheDir, SOUNDS_CACHE_DIR).apply { mkdirs() }

                TasbihSound.entries.forEach { sound ->
                    val samples = synthesizeSamplesFor(sound) ?: return@forEach
                    val wavFile = File(soundsDir, "${sound.name.lowercase()}.wav")
                    ensureWavFile(wavFile, samples)

                    val soundId = pool.load(wavFile.absolutePath, 1)
                    if (soundId > 0) {
                        soundIds[sound] = soundId
                    } else {
                        Log.e(TAG, "SoundPool.load returned invalid soundId=$soundId for $sound")
                    }
                }

                soundPool = pool
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize SoundPool for Tasbih feedback", e)
            } finally {
                isInitializing = false
            }
        }
    }

    private fun playSound(sound: TasbihSound) {
        if (sound == TasbihSound.SILENT || isReleased) return

        val pool = soundPool
        if (pool == null) {
            pendingSound = sound
            preloadSounds()
            return
        }

        val soundId = soundIds[sound]
        if (soundId == null || !loadedSoundIds.contains(soundId)) {
            pendingSound = sound
            Log.w(TAG, "Sound $sound is not ready yet; queued for playback once loaded")
            return
        }

        val streamId = pool.play(soundId, 1f, 1f, 1, 0, 1f)
        if (streamId == 0) {
            Log.w(TAG, "SoundPool.play failed (streamId=0) for sound=$sound, soundId=$soundId")
        }
    }

    private fun ensureWavFile(file: File, samples: ShortArray) {
        val expectedBytes = WAV_HEADER_SIZE + (samples.size * BYTES_PER_SAMPLE)
        if (file.exists() && file.length() == expectedBytes.toLong()) {
            return
        }

        val dataSize = samples.size * BYTES_PER_SAMPLE
        val buffer = ByteBuffer.allocate(WAV_HEADER_SIZE + dataSize)
            .order(ByteOrder.LITTLE_ENDIAN)

        buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        buffer.putInt(36 + dataSize)
        buffer.put("WAVE".toByteArray(Charsets.US_ASCII))
        buffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        buffer.putInt(16)
        buffer.putShort(1.toShort())
        buffer.putShort(CHANNELS.toShort())
        buffer.putInt(SAMPLE_RATE)
        buffer.putInt(SAMPLE_RATE * CHANNELS * BYTES_PER_SAMPLE)
        buffer.putShort((CHANNELS * BYTES_PER_SAMPLE).toShort())
        buffer.putShort(BITS_PER_SAMPLE.toShort())
        buffer.put("data".toByteArray(Charsets.US_ASCII))
        buffer.putInt(dataSize)
        samples.forEach { sample -> buffer.putShort(sample) }

        FileOutputStream(file).use { output ->
            output.write(buffer.array())
        }
    }

    private fun synthesizeSamplesFor(sound: TasbihSound): ShortArray? =
        when (sound) {
            TasbihSound.SILENT -> null
            TasbihSound.WOOD_BEAD -> synthesizeWoodBead()
            TasbihSound.DIGITAL_CLICK -> synthesizeDigitalClick()
            TasbihSound.SOFT_TICK -> synthesizeSoftTick()
            TasbihSound.CRYSTAL_TONE -> synthesizeCrystalTone()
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
        const val TAG = "TasbihFeedbackPlayer"
        const val SOUNDS_CACHE_DIR = "tasbih_sounds"
        const val SAMPLE_RATE = 44100
        const val CHANNELS = 1
        const val BITS_PER_SAMPLE = 16
        const val BYTES_PER_SAMPLE = BITS_PER_SAMPLE / 8
        const val WAV_HEADER_SIZE = 44
        const val MAX_STREAMS = 2
        const val MILESTONE_STEP = 33
    }
}
