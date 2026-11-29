package tv.porkmas.app.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import tv.porkmas.app.R

/** Trivia feedback SFX — USAGE_ASSISTANCE_SONIFICATION (does not take audio focus). */
class TriviaAnswerSfx(context: Context) {
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private var delightId: Int = 0
    private var vomitId: Int = 0
    @Volatile private var delightReady = false
    @Volatile private var vomitReady = false

    init {
        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status != 0) {
                Log.w(TAG, "Sound load failed for sampleId=$sampleId status=$status")
                return@setOnLoadCompleteListener
            }
            when (sampleId) {
                delightId -> delightReady = true
                vomitId -> vomitReady = true
            }
        }
        try {
            delightId = pool.load(context, R.raw.delight_squeal, 1)
            vomitId = pool.load(context, R.raw.bleugh_vomit, 1)
        } catch (e: Exception) {
            Log.w(TAG, "SoundPool load threw", e)
        }
    }

    fun playCorrect(volume: Float = 1f) {
        playSafe(delightId, delightReady, volume)
    }

    fun playIncorrect(volume: Float = 1f) {
        playSafe(vomitId, vomitReady, volume)
    }

    private fun playSafe(soundId: Int, ready: Boolean, volume: Float) {
        if (!ready || soundId <= 0) return
        val v = volume.coerceIn(0f, 1f)
        try {
            pool.play(soundId, v, v, 1, 0, 1f)
        } catch (e: Exception) {
            Log.w(TAG, "SoundPool.play failed soundId=$soundId", e)
        }
    }

    fun release() {
        try {
            pool.release()
        } catch (e: Exception) {
            Log.w(TAG, "SoundPool.release failed", e)
        }
        delightReady = false
        vomitReady = false
    }

    companion object {
        private const val TAG = "TriviaAnswerSfx"
    }
}