package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val voiceSemaphore = Semaphore(4)
    private val sampleRate = 22050

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun playSlash() = playTone(startFreq = 620f, endFreq = 190f, durationMs = 75, volume = 0.25f)
    fun playHit() = playTone(startFreq = 180f, endFreq = 55f, durationMs = 95, volume = 0.42f)
    fun playSpecial() = playTone(startFreq = 320f, endFreq = 860f, durationMs = 190, volume = 0.35f)
    fun playUltimate() = playTone(startFreq = 140f, endFreq = 980f, durationMs = 340, volume = 0.45f)
    fun playBlock() = playTone(startFreq = 920f, endFreq = 460f, durationMs = 70, volume = 0.26f)
    fun playDodge() = playTone(startFreq = 480f, endFreq = 760f, durationMs = 65, volume = 0.20f)
    fun playUiClick() = playTone(startFreq = 540f, endFreq = 660f, durationMs = 40, volume = 0.16f)
    fun playVictory() = playTone(startFreq = 440f, endFreq = 880f, durationMs = 280, volume = 0.32f)

    fun vibrateImpact(heavy: Boolean = false) {
        if (!hapticsEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        val ms = if (heavy) 42L else 18L
        val amp = if (heavy) 180 else 95
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(ms, amp))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(ms)
            }
        }
    }

    private fun playTone(startFreq: Float, endFreq: Float, durationMs: Int, volume: Float) {
        if (!soundEnabled) return
        if (!voiceSemaphore.tryAcquire()) return
        scope.launch {
            try {
                runCatching {
                    val numSamples = (sampleRate * durationMs) / 1000
                    val buffer = ShortArray(numSamples)
                    var phase = 0.0
                    for (i in 0 until numSamples) {
                        val t = i.toFloat() / numSamples
                        val freq = startFreq + (endFreq - startFreq) * t
                        val env = exp((-4.2f * t).toDouble())
                        phase += 2.0 * PI * freq / sampleRate
                        val sample = (sin(phase) * env * volume * Short.MAX_VALUE).toInt()
                        buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    val track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(buffer.size * 2)
                        .build()

                    track.write(buffer, 0, buffer.size)
                    track.play()
                    delay(durationMs.toLong() + 30L)
                    track.stop()
                    track.release()
                }
            } finally {
                voiceSemaphore.release()
            }
        }
    }
}
