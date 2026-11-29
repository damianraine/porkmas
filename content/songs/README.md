# Porkmas songs (owner drop-in)

When your vocal MP3s are ready:

1. Copy `*.mp3` → `app/src/main/assets/music/`
2. Copy `*.lrc` → `app/src/main/assets/lyrics/` (standard `[mm:ss.xx]` timestamps)
3. Update `app/src/main/assets/songs.json` — see `songs.schema.json` for fields:
   - `title`, `filename`, `durationMs`, `parodyOf`, `lyricsFile`

Until then the app ships with `placeholder.mp3` + `placeholder.lrc` only.

Procedural OGG generation has been removed; the app uses **ExoPlayer** looping over the manifest list.