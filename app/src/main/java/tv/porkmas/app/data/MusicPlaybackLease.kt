package tv.porkmas.app.data

class MusicPlaybackLease internal constructor(private val controller: MusicController) : AutoCloseable {
    fun play() = controller.gamePlay()
    fun pause() = controller.gamePause()
    fun skipNext() = controller.skipNext()

    override fun close() {
        controller.endExclusivePlayback()
    }
}