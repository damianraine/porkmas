# Porkmas soundtrack

Seven original, pig-themed Christmas songs with sung vocals for the Porkmas Android TV app.
The titles parody Christmas classics, but every **melody is generated from scratch** (seeded per song in
`scripts/compose.py`) and every **lyric is original** (`scripts/songs_data.py`). No real tunes or lyric lines are reused.

## Files
| Path | What it is |
|---|---|
| `*.mp3` | Finished songs: 256 kbps, 44.1 kHz stereo, normalised to -14 LUFS (true peak about -1.3 dBTP), start straight away with a tight ending so they loop cleanly in a playlist |
| `lyrics/<id>.txt` | Plain-text lyrics with section headers |
| `lyrics/<id>.lrc` | Timestamped LRC (one line per lyric line, timed to the sung audio) for karaoke display; `♪ ♪ ♪` marks instrumental parts |
| `songs.json` | Manifest: title, id, filename, duration, parody_of, bpm, voices, lyric files, stems |
| `stems/<id>_vocals.flac`, `stems/<id>_instrumental.flac` | Separate vocal and backing stems (can be used for a karaoke "sing it yourself" mode) |
| `verification.json` | Objective QA results (see below) |
| `scripts/` | Everything needed to regenerate |

## Pipeline (CPU only; this box has no GPU)
1. **Composition** (`compose.py`): a seeded generator writes each lyric line's rhythm (one note per syllable) and melody over the chord progression. Choruses reuse their hook, and the last chorus goes up a key.
2. **Backing** (`compose.py` + `build_song.py`): a General MIDI arrangement in one of seven styles (wall-of-sound pop, hymn, polka, rock'n'roll shuffle, synth-pop, jazz swing with brushes, folk), with sleigh/jingle bells, brass or sax stabs, a glockenspiel doubling the tune, a bouncy bass and drum fills. Rendered with **FluidSynth** and the FluidR3 GM soundfont.
3. **Vocals** (`sing.py`): **Piper** neural TTS (British voices: Jenny, Alan, Cori) speaks each word using phonemes taken from the whole line. **WORLD** (pyworld) then splits each word into syllables, stretches the vowel to the note length, replaces the pitch with the melody (scoop, portamento, vibrato) and resynthesises it. Unvoiced consonants are spliced in from the original speech so they stay crisp. Choruses add a harmony voice (a third above) and a double-tracked lead; bridges switch singers.
4. **Oinks**: pig grunts and squeals are synthesised (source-filter) and used as percussion at the ends of chorus lines, in the intro and breaks, and as a final squeal.
5. **Mix and master**: SoX vocal chain (high-pass, presence EQ, compression, reverb), voice-band level matching against the backing, a tail trim, then a two-pass **ffmpeg loudnorm** to -14 LUFS and libmp3lame at 256k.

## Regenerate
```bash
scripts/setup.sh              # apt + venv + Piper voices (one-off)
scripts/build_all.sh          # all songs + QA   (about 4 min of build + 3 min of QA on 8 CPUs)
scripts/build_all.sh holy-pork    # just one song
VERIFY_ARGS=--no-asr scripts/build_all.sh   # skip the Whisper intelligibility check
```
Edit lyrics or tempo/key/voices/style in `scripts/songs_data.py`. Put hyphens between syllables (`Christ-mas`); each line is sung over two bars.
Piper adds a little randomness, so each rebuild sounds slightly different.

## QA (no listening was possible, so it's all measured)
`scripts/verify.py` checks duration, bitrate, integrated loudness (EBU R128), true peak, clipped samples, silence gaps
(-45 dB, 0.4 s), silence at the start and end, whether vocals are present (vocal stem energy in sung lines compared with instrumental sections, and
vocal vs backing energy in the 300 to 3400 Hz voice band), and intelligibility: Whisper `small.en` transcribes the vocal stem line by line and the result is compared with the lyrics.
