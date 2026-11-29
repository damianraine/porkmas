package tv.porkmas.app.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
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
        shuffleModeEnabled = true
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

    private val mediaSession: MediaSession = MediaSession.Builder(context, player).build()

    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            _positionMs.value = player.currentPosition
            handler.postDelayed(this, 120)
        }
    }

    init {
        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                syncFromPlayer()
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                syncFromPlayer()
            }
        })
        if (songs.isNotEmpty()) {
            songs.forEach { song ->
                player.addMediaItem(
                    MediaItem.Builder()
                        .setUri("asset:///music/${song.filename}")
                        .setMediaId(song.id)
                        .build(),
                )
            }
            player.prepare()
            player.shuffleModeEnabled = true
            player.playWhenReady = true
            syncFromPlayer()
        }
        handler.post(tick)
    }

    private fun syncFromPlayer() {
        val id = player.currentMediaItem?.mediaId
        val song = songs.find { it.id == id } ?: songs.getOrNull(player.currentMediaItemIndex)
        _trackIndex.value = songs.indexOfFirst { it.id == song?.id }.coerceAtLeast(0)
        _nowPlaying.value = song?.title.orEmpty()
        _lyrics.value = song?.let { loadLrc(it) }.orEmpty()
        if (!player.isPlaying && player.playbackState == Player.STATE_IDLE) {
            _positionMs.value = 0L
        }
    }

    private fun loadLrc(song: SongEntry): List<LrcLine> {
        val path = song.lrcAssetPath()
        if (path.isBlank()) return emptyList()
        return try {
            val text = assets.open("lyrics/$path").bufferedReader().readText()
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

    private var exclusivePlayback = false
    private var savedBackgroundPlayWhenReady = false

    /** Temporarily pauses the ambient jukebox so a party game owns the ExoPlayer (no double audio). */
    fun acquireExclusivePlayback(): MusicPlaybackLease {
        if (!exclusivePlayback) {
            exclusivePlayback = true
            savedBackgroundPlayWhenReady = player.playWhenReady
            player.playWhenReady = false
            player.pause()
        }
        return MusicPlaybackLease(this)
    }

    internal fun endExclusivePlayback() {
        if (!exclusivePlayback) return
        exclusivePlayback = false
        player.playWhenReady = savedBackgroundPlayWhenReady
        if (savedBackgroundPlayWhenReady) {
            player.play()
        }
    }

    fun gamePlay() {
        player.playWhenReady = true
        if (player.playbackState == Player.STATE_ENDED) {
            player.seekToDefaultPosition()
        }
        player.play()
    }

    fun gamePause() {
        player.pause()
    }

    fun isExclusivePlayback(): Boolean = exclusivePlayback

    fun currentSong(): SongEntry? {
        val id = player.currentMediaItem?.mediaId
        return songs.find { it.id == id } ?: songs.getOrNull(_trackIndex.value)
    }

    fun release() {
        handler.removeCallbacks(tick)
        mediaSession.release()
        player.release()
    }
}