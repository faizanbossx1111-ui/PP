package com.jarvis.assistant.audio

import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.SystemClock
import android.util.Log
import com.jarvis.assistant.JarvisApp
import com.jarvis.assistant.R

/** Plays the activation and sleep voice clips from res/raw. */
object JarvisSoundEffects {
    private const val TAG = "JarvisSoundEffects"

    private var player: MediaPlayer? = null

    @Volatile
    private var playingUntil = 0L

    /** True while a clip is audible, so the microphone does not hear it as a command. */
    fun isClipPlaying(): Boolean = SystemClock.elapsedRealtime() < playingUntil

    fun playWakeSound() = play(R.raw.jarvis_activate)

    fun playStandbySound() = play(R.raw.jarvis_sleep)

    @Synchronized
    private fun play(resId: Int) {
        try {
            player?.release()
            player = null
            playingUntil = 0L
            val context = JarvisApp.instance
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val session = (context.getSystemService(android.content.Context.AUDIO_SERVICE) as AudioManager)
                .generateAudioSessionId()
            val created = MediaPlayer.create(context, resId, attributes, session) ?: return
            created.setOnCompletionListener { finished -> release(finished) }
            player = created
            playingUntil = SystemClock.elapsedRealtime() + created.duration + 300L
            created.start()
        } catch (e: Exception) {
            playingUntil = 0L
            Log.w(TAG, "Could not play voice clip: ${e.message}")
        }
    }

    @Synchronized
    private fun release(finished: MediaPlayer) {
        finished.release()
        if (player === finished) player = null
    }
}
