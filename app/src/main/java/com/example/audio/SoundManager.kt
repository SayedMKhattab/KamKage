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
import kotlin.math.tanh
import kotlin.random.Random

class SoundManager(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val voiceSemaphore = Semaphore(6)
    private val sampleRate = 44100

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

    private val slashBuffer: ShortArray by lazy { synthSlash() }
    private val hitBuffer: ShortArray by lazy { synthHit() }
    private val specialBuffer: ShortArray by lazy { synthSpecial() }
    private val ultimateBuffer: ShortArray by lazy { synthUltimate() }
    private val blockBuffer: ShortArray by lazy { synthBlock() }
    private val dodgeBuffer: ShortArray by lazy { synthDodge() }
    private val uiClickBuffer: ShortArray by lazy { synthUiClick() }
    private val victoryBuffer: ShortArray by lazy { synthVictory() }

    fun playSlash() = playPcm(slashBuffer)
    fun playHit() = playPcm(hitBuffer)
    fun playSpecial() = playPcm(specialBuffer)
    fun playUltimate() = playPcm(ultimateBuffer)
    fun playBlock() = playPcm(blockBuffer)
    fun playDodge() = playPcm(dodgeBuffer)
    fun playUiClick() = playPcm(uiClickBuffer)
    fun playVictory() = playPcm(victoryBuffer)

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

    private fun playPcm(buffer: ShortArray) {
        if (!soundEnabled) return
        if (!voiceSemaphore.tryAcquire()) return
        scope.launch {
            try {
                runCatching {
                    val durationMs = (buffer.size * 1000L) / sampleRate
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
                    delay(durationMs + 45L)
                    track.stop()
                    track.release()
                }
            } finally {
                voiceSemaphore.release()
            }
        }
    }

    private fun toPcm16(samples: DoubleArray): ShortArray {
        return ShortArray(samples.size) { i ->
            val v = (samples[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt()
            v.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthSlash(): ShortArray {
        val durationSec = 0.135
        val n = (sampleRate * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(101)
        var lp1 = 0.0
        var lp2 = 0.0
        var bladePhase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val p = t / durationSec
            val white = rng.nextDouble() * 2.0 - 1.0
            // Swept bandpass air-cut noise
            val cutoffHigh = (0.36 * (1.0 - p * 0.72)).coerceIn(0.05, 0.45)
            val cutoffLow = (0.08 * (1.0 - p * 0.5)).coerceIn(0.02, 0.15)
            lp1 += cutoffHigh * (white - lp1)
            lp2 += cutoffLow * (lp1 - lp2)
            val swooshNoise = (lp1 - lp2) * 2.3
            // Steel blade shimmer
            val bladeFreq = 2650.0 - 1500.0 * p
            bladePhase += 2.0 * PI * bladeFreq / sampleRate
            val blade = sin(bladePhase) * 0.14 * exp(-16.0 * t)
            val env = sin(PI * p.coerceIn(0.0, 1.0)) * exp(-7.5 * t)
            out[i] = tanh((swooshNoise * env * 0.85 + blade) * 0.9) * 0.48
        }
        return toPcm16(out)
    }

    private fun synthHit(): ShortArray {
        val durationSec = 0.165
        val n = (sampleRate * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(202)
        var bodyPhase = 0.0
        var snapLp = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            // Punchy sub-bass chest thud
            val bodyFreq = 38.0 + 135.0 * exp(-55.0 * t)
            bodyPhase += 2.0 * PI * bodyFreq / sampleRate
            val thud = sin(bodyPhase) * exp(-20.0 * t) * 0.95
            // Crunchy impact transient burst
            val white = rng.nextDouble() * 2.0 - 1.0
            snapLp += 0.38 * (white - snapLp)
            val crack = snapLp * exp(-75.0 * t) * 1.15
            out[i] = tanh((thud + crack) * 1.35) * 0.72
        }
        return toPcm16(out)
    }

    private fun synthSpecial(): ShortArray {
        val durationSec = 0.34
        val n = (sampleRate * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(303)
        var basePhase = 0.0
        var modPhase = 0.0
        var windLp1 = 0.0
        var windLp2 = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val p = t / durationSec
            // Swelling chakra turbine + flame crackle
            val freq = 200.0 + 580.0 * p - 160.0 * p * p
            modPhase += 2.0 * PI * 36.0 / sampleRate
            basePhase += 2.0 * PI * (freq + sin(modPhase) * 48.0) / sampleRate
            val harmonic = (sin(basePhase) * 0.55 + sin(basePhase * 2.01) * 0.28 + sin(basePhase * 3.03) * 0.14)
            val white = rng.nextDouble() * 2.0 - 1.0
            windLp1 += (0.28 - 0.14 * p) * (white - windLp1)
            windLp2 += 0.06 * (windLp1 - windLp2)
            val roar = (windLp1 - windLp2) * 1.9
            val attack = (t / 0.028).coerceIn(0.0, 1.0)
            val env = attack * exp(-5.2 * t)
            out[i] = tanh((harmonic * 0.65 + roar * 0.7) * env * 1.2) * 0.58
        }
        return toPcm16(out)
    }

    private fun synthUltimate(): ShortArray {
        val durationSec = 0.58
        val n = (sampleRate * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(404)
        var risePhase = 0.0
        var boomPhase = 0.0
        var thunderLp = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val s = if (t < 0.19) {
                // Chakra charge riser
                val rp = t / 0.19
                val riseFreq = 140.0 + 780.0 * rp * rp
                risePhase += 2.0 * PI * riseFreq / sampleRate
                val riseHarm = sin(risePhase) * 0.5 + sin(risePhase * 1.5) * 0.3
                riseHarm * (0.25 + 0.75 * rp)
            } else {
                // Deep taiko + shockwave detonation
                val dt = t - 0.19
                val boomFreq = 32.0 + 115.0 * exp(-28.0 * dt)
                boomPhase += 2.0 * PI * boomFreq / sampleRate
                val boom = sin(boomPhase) * exp(-6.5 * dt) * 1.15
                val white = rng.nextDouble() * 2.0 - 1.0
                thunderLp += 0.16 * (white - thunderLp)
                val shockwave = thunderLp * exp(-7.2 * dt) * 1.4
                boom + shockwave
            }
            out[i] = tanh(s * 1.25) * 0.78
        }
        return toPcm16(out)
    }

    private fun synthBlock(): ShortArray {
        val durationSec = 0.16
        val n = (sampleRate * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(505)
        var p1 = 0.0
        var p2 = 0.0
        var p3 = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            // Inharmonic kunai-parry steel partials
            p1 += 2.0 * PI * 1190.0 / sampleRate
            p2 += 2.0 * PI * 1875.0 / sampleRate
            p3 += 2.0 * PI * 2840.0 / sampleRate
            val steel = sin(p1) * 0.45 * exp(-19.0 * t) +
                sin(p2) * 0.38 * exp(-26.0 * t) +
                sin(p3) * 0.30 * exp(-34.0 * t)
            val clack = (rng.nextDouble() * 2.0 - 1.0) * exp(-130.0 * t) * 0.75
            out[i] = tanh((steel + clack) * 1.15) * 0.55
        }
        return toPcm16(out)
    }

    private fun synthDodge(): ShortArray {
        val durationSec = 0.13
        val n = (sampleRate * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(606)
        var lp1 = 0.0
        var lp2 = 0.0
        var wispPhase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val p = t / durationSec
            // Shunshin wind-step burst
            val white = rng.nextDouble() * 2.0 - 1.0
            lp1 += 0.34 * (white - lp1)
            lp2 += 0.10 * (lp1 - lp2)
            val wind = (lp1 - lp2) * 2.2
            wispPhase += 2.0 * PI * (480.0 + 520.0 * p) / sampleRate
            val wisp = sin(wispPhase) * 0.14
            val env = sin(PI * p.coerceIn(0.0, 1.0)) * exp(-8.5 * t)
            out[i] = (wind + wisp) * env * 0.45
        }
        return toPcm16(out)
    }

    private fun synthUiClick(): ShortArray {
        val durationSec = 0.042
        val n = (sampleRate * durationSec).toInt()
        val out = DoubleArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val freq = 410.0 + 560.0 * exp(-75.0 * t)
            phase += 2.0 * PI * freq / sampleRate
            val click = (sin(phase) * 0.7 + sin(phase * 2.1) * 0.25) * exp(-62.0 * t)
            out[i] = click * 0.32
        }
        return toPcm16(out)
    }

    private fun synthVictory(): ShortArray {
        val durationSec = 0.65
        val n = (sampleRate * durationSec).toInt()
        val out = DoubleArray(n)
        // Japanese pentatonic victory arpeggio (D4, F#4, A4, D5) + taiko accent
        val freqs = doubleArrayOf(293.66, 369.99, 440.00, 587.33)
        val starts = doubleArrayOf(0.00, 0.075, 0.15, 0.225)
        val phases = DoubleArray(4)
        var taikoPhase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val taikoFreq = 45.0 + 75.0 * exp(-32.0 * t)
            taikoPhase += 2.0 * PI * taikoFreq / sampleRate
            var sample = sin(taikoPhase) * exp(-16.0 * t) * 0.55

            for (k in freqs.indices) {
                val nt = t - starts[k]
                if (nt >= 0.0) {
                    phases[k] += 2.0 * PI * freqs[k] / sampleRate
                    val att = (nt / 0.012).coerceIn(0.0, 1.0)
                    val note = sin(phases[k]) * 0.65 + sin(phases[k] * 2.0) * 0.22
                    sample += note * att * exp(-5.0 * nt) * 0.34
                }
            }
            out[i] = tanh(sample) * 0.58
        }
        return toPcm16(out)
    }
}
