package tv.porkmas.app.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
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

    private val delightId: Int = pool.load(context, R.raw.delight_squeal, 1)
    private val vomitId: Int = pool.load(context, R.raw.bleugh_vomit, 1)

    fun playCorrect(volume: Float = 1f) {
        val v = volume.coerceIn(0f, 1f)
        pool.play(delightId, v, v, 1, 0, 1f)
    }

    fun playIncorrect(volume: Float = 1f) {
        val v = volume.coerceIn(0f, 1f)
        pool.play(vomitId, v, v, 1, 0, 1f)
    }

    fun release() {
        pool.release()
    }
}