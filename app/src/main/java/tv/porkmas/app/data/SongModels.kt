package tv.porkmas.app.data

import kotlinx.serialization.Serializable

@Serializable
data class PlaylistSong(
    val id: String,
    val title: String,
    val parodyOf: String = "",
    val filename: String,
    val bpm: Int = 120,
    val lyrics: List<String> = emptyList(),
)