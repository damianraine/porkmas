package tv.porkmas.app.data

import kotlinx.serialization.Serializable

@Serializable
data class SongsManifest(
    val version: Int = 1,
    val songs: List<SongEntry> = emptyList(),
)

@Serializable
data class SongEntry(
    val id: String,
    val title: String,
    val filename: String,
    val durationMs: Long = 0,
    val parodyOf: String = "",
    val lyricsFile: String = "",
)