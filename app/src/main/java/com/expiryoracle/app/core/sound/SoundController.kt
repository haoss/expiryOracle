package com.expiryoracle.app.core.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.EnumMap
import java.util.concurrent.Executors

/**
 * Plays the instrument sounds. Off unless [enabled] (the Settings switch plus
 * the Support purchase), and always silent while the phone is muted or on vibrate.
 */
class SoundController(context: Context) {

    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val worker = Executors.newSingleThreadExecutor()
    private val tracks = EnumMap<OracleSound, AudioTrack>(OracleSound::class.java)

    @Volatile
    var enabled: Boolean = false

    fun play(sound: OracleSound) {
        if (enabled) playIfNotMuted(sound)
    }

    /** For the Settings switch: plays once even before [enabled] catches up. */
    fun preview(sound: OracleSound) = playIfNotMuted(sound)

    private fun playIfNotMuted(sound: OracleSound) {
        if (audioManager?.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        worker.execute {
            runCatching {
                val track = tracks.getOrPut(sound) { buildTrack(SoundSynth.render(sound)) }
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                track.reloadStaticData()
                track.play()
            }
        }
    }

    private fun buildTrack(pcm: ShortArray): AudioTrack {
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
                    .setSampleRate(SoundSynth.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * 2)
            .build()
        track.write(pcm, 0, pcm.size)
        return track
    }
}
