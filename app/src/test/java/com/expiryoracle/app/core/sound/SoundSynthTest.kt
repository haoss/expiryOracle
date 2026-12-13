package com.expiryoracle.app.core.sound

import kotlin.math.abs
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundSynthTest {

    @Test
    fun everySoundIsShortAudibleAndStartsAndEndsQuietly() {
        OracleSound.entries.forEach { sound ->
            val pcm = SoundSynth.render(sound)
            val ms = pcm.size * 1_000 / SoundSynth.SAMPLE_RATE
            assertTrue("$sound lasts $ms ms", ms in 40..1_000)
            assertTrue("$sound is silent", pcm.maxOf { abs(it.toInt()) } > 1_000)
            // Fades in and out, so playback never starts or stops with a click.
            assertTrue("$sound starts loud", abs(pcm.first().toInt()) < 200)
            assertTrue("$sound ends loud", abs(pcm.last().toInt()) < 200)
        }
    }

    @Test
    fun soundsAreTheSameEveryTime() {
        OracleSound.entries.forEach { sound ->
            assertArrayEquals(SoundSynth.render(sound), SoundSynth.render(sound))
        }
    }
}
