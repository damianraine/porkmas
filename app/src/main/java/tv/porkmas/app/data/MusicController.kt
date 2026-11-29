package tv.porkmas.app.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import tv.porkmas.core.music.LrcLine
import tv.porkmas.core.music.LrcParser

class MusicController(context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val assets = context.assets

    val manifest: SongsManifest by lazy {
        val text = assets.open("songs.json").bufferedReader().readText()
        json.decodeFromString(SongsManifest.serializer(), text)
    }

    val songs: List<SongEntry> get() = manifest.songs

    private val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_ALL
        shuffleModeEnabled = false
        volume = 0.75f
    }

    private val _nowPlaying = MutableStateFlow(songs.firstOrNull()?.title.orEmpty())
    val nowPlaying: StateFlow<String> = _nowPlaying

    private val _trackIndex = MutableStateFlow(0)
    val trackIndex: StateFlow<Int> = _trackIndex

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs

    private val _lyrics = MutableStateFlow<List<LrcLine>>(emptyList())
    val lyrics: StateFlow<List<LrcLine>> = _lyrics

    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            if (player.isPlaying) {
                _positionMs.value = player.currentPosition
            }
            handler.postDelayed(this, 120)
        }
    }

    init {
        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val idx = player.currentMediaItemIndex.coerceAtLeast(0)
                _trackIndex.value = idx
                val song = songs.getOrNull(idx)
                _nowPlaying.value = song?.title.orEmpty()
                _positionMs.value = 0L
                _lyrics.value = song?.let { loadLrc(it) }.orEmpty()
            }
        })
        if (songs.isNotEmpty()) {
            songs.forEach { song ->
                player.addMediaItem(MediaItem.fromUri("asset:///music/${song.filename}"))
            }
            player.prepare()
            player.playWhenReady = true
            _lyrics.value = loadLrc(songs.first())
        }
        handler.post(tick)
    }

    private fun loadLrc(song: SongEntry): List<LrcLine> {
        if (song.lyricsFile.isBlank()) return emptyList()
        return try {
            val text = assets.open("lyrics/${song.lyricsFile}").bufferedReader().readText()
            LrcParser.parse(text)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun setVolume(volume: Float, muted: Boolean) {
        player.volume = if (muted) 0f else volume.coerceIn(0f, 1f)
    }

    fun skipNext() {
        if (player.mediaItemCount > 0) player.seekToNextMediaItem()
    }

    fun currentSong(): SongEntry? = songs.getOrNull(_trackIndex.value)

    fun release() {
        handler.removeCallbacks(tick)
        player.release()
    }
}