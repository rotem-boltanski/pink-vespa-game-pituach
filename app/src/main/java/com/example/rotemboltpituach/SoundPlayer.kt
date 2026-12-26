package com.example.rotemboltpituach

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/** Plays the short sound effects of the game. */
class SoundPlayer(context: Context) {

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    // Loading happens in the background, so we do it once, long before the first crash
    private val crashSoundId = soundPool.load(context, R.raw.crash, 1)

    fun playCrash() {
        // sound, left volume, right volume, priority, loop (0 = no), speed
        soundPool.play(crashSoundId, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }
}
