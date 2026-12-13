package com.expiryoracle.app.core.sound

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class OracleSound { WARM_UP, STAGE_BEEP, SHUTTER, PRINT }

/**
 * Builds every instrument sound from plain sine waves and seeded noise, so the
 * app ships no audio files and needs no licence. Output is 16-bit mono PCM.
 */
object SoundSynth {
    const val SAMPLE_RATE = 22_050

    fun render(sound: OracleSound): ShortArray = when (sound) {
        OracleSound.WARM_UP -> warmUp()
        OracleSound.STAGE_BEEP -> tone(frequency = 1_760.0, durationMs = 45, volume = 0.18)
        OracleSound.SHUTTER -> concat(
            tone(frequency = 1_200.0, durationMs = 35, volume = 0.28),
            silence(25),
            tone(frequency = 1_600.0, durationMs = 55, volume = 0.28)
        )
        OracleSound.PRINT -> printer()
    }

    /** Rising hum, like an old instrument powering up. */
    private fun warmUp(): ShortArray {
        val count = samples(700)
        var phase = 0.0
        return ShortArray(count) { i ->
            val t = i.toDouble() / count
            val frequency = 220.0 + 660.0 * t * t
            phase += 2 * PI * frequency / SAMPLE_RATE
            val wobble = 0.85 + 0.15 * sin(2 * PI * 9.0 * i / SAMPLE_RATE)
            val wave = sin(phase) + 0.3 * sin(2 * phase)
            pcm(wave / 1.3 * wobble * envelope(i, count, attack = 120, release = 160) * 0.22)
        }
    }

    /** Dot-matrix style: short noise ticks over a low motor hum. */
    private fun printer(): ShortArray {
        val count = samples(760)
        val tickEvery = samples(52)
        val tickLength = samples(14)
        val noise = Random(seed = 42)
        return ShortArray(count) { i ->
            val inTick = i % tickEvery
            val tick = if (inTick < tickLength) {
                (noise.nextDouble() * 2 - 1) * exp(-inTick / (tickLength / 3.0))
            } else {
                0.0
            }
            val hum = 0.25 * sin(2 * PI * 95.0 * i / SAMPLE_RATE)
            pcm((tick + hum) * envelope(i, count, attack = 20, release = 80) * 0.3)
        }
    }

    private fun tone(frequency: Double, durationMs: Int, volume: Double): ShortArray {
        val count = samples(durationMs)
        return ShortArray(count) { i ->
            val wave = sin(2 * PI * frequency * i / SAMPLE_RATE)
            pcm(wave * envelope(i, count, attack = 5, release = 15) * volume)
        }
    }

    private fun silence(durationMs: Int) = ShortArray(samples(durationMs))

    private fun concat(vararg parts: ShortArray): ShortArray {
        val out = ShortArray(parts.sumOf { it.size })
        var offset = 0
        parts.forEach { it.copyInto(out, offset); offset += it.size }
        return out
    }

    /** Linear fade in and out (in ms) so no sound starts or ends with a click. */
    private fun envelope(i: Int, count: Int, attack: Int, release: Int): Double {
        val fadeIn = min(1.0, i / samples(attack).coerceAtLeast(1).toDouble())
        val fadeOut = min(1.0, (count - 1 - i) / samples(release).coerceAtLeast(1).toDouble())
        return min(fadeIn, fadeOut).coerceIn(0.0, 1.0)
    }

    private fun samples(ms: Int) = SAMPLE_RATE * ms / 1_000

    private fun pcm(value: Double): Short =
        (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).roundToInt().toShort()
}
