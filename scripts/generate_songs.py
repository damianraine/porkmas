#!/usr/bin/env python3
"""
Synthesise original festive Porkmas instrumentals (no copyrighted melodies).
Outputs OGG via WAV + ffmpeg to app/src/main/assets/music/.
"""

from __future__ import annotations

import json
import math
import subprocess
import sys
import wave
from pathlib import Path

import numpy as np

ROOT = Path(__file__).resolve().parents[1]
PLAYLIST = ROOT / "content" / "songs" / "playlist.json"
OUT_DIR = ROOT / "app" / "src" / "main" / "assets" / "music"
SAMPLE_RATE = 44100


def adsr(
    length: int,
    attack: float = 0.01,
    decay: float = 0.05,
    sustain: float = 0.6,
    release: float = 0.08,
) -> np.ndarray:
    a = int(attack * SAMPLE_RATE)
    d = int(decay * SAMPLE_RATE)
    r = int(release * SAMPLE_RATE)
    s_len = max(1, length - a - d - r)
    env = np.concatenate(
        [
            np.linspace(0, 1, max(1, a)),
            np.linspace(1, sustain, max(1, d)),
            np.full(s_len, sustain),
            np.linspace(sustain, 0, max(1, r)),
        ]
    )
    if len(env) < length:
        env = np.pad(env, (0, length - len(env)), constant_values=0)
    return env[:length]


def sine(freq: float, t: np.ndarray, phase: float = 0.0) -> np.ndarray:
    return np.sin(2 * math.pi * freq * t + phase)


def brass_tone(freq: float, duration: float, brightness: float = 0.4) -> np.ndarray:
    n = int(duration * SAMPLE_RATE)
    t = np.arange(n, dtype=np.float64) / SAMPLE_RATE
    env = adsr(n, attack=0.02, decay=0.12, sustain=0.45, release=0.15)
    harmonics = [1, 2, 3, 5]
    sig = np.zeros(n)
    for h in harmonics:
        amp = 1.0 / (h ** (1.0 + (1.0 - brightness) * 0.5))
        sig += amp * sine(freq * h, t)
    sig /= np.max(np.abs(sig)) + 1e-9
    vibrato = 1.0 + 0.012 * np.sin(2 * math.pi * 5.5 * t)
    sig *= env * vibrato
    return sig.astype(np.float32)


def bass_note(freq: float, duration: float, pluck: bool = True) -> np.ndarray:
    n = int(duration * SAMPLE_RATE)
    t = np.arange(n, dtype=np.float64) / SAMPLE_RATE
    if pluck:
        env = np.exp(-4.5 * t)
        env[: int(0.008 * SAMPLE_RATE)] = np.linspace(0, 1, int(0.008 * SAMPLE_RATE))
    else:
        env = adsr(n, 0.005, 0.08, 0.7, 0.1)
    sig = sine(freq, t) + 0.45 * sine(freq * 2, t)
    sig *= env
    return (sig / (np.max(np.abs(sig)) + 1e-9)).astype(np.float32)


def sleigh_bell_hit(rng: np.random.Generator, gain: float = 1.0) -> np.ndarray:
    duration = 0.18
    n = int(duration * SAMPLE_RATE)
    t = np.arange(n, dtype=np.float64) / SAMPLE_RATE
    freqs = rng.uniform(2200, 5200, 6)
    sig = np.zeros(n)
    for f in freqs:
        sig += np.sin(2 * math.pi * f * t) * np.exp(-18 * t + rng.uniform(0, 0.02))
    noise = rng.normal(0, 0.25, n) * np.exp(-25 * t)
    sig = (sig * 0.35 + noise) * np.exp(-9 * t)
    sig *= gain
    return (sig / (np.max(np.abs(sig)) + 1e-9) * 0.35).astype(np.float32)


def oink_percussion(rng: np.random.Generator) -> np.ndarray:
    duration = 0.22
    n = int(duration * SAMPLE_RATE)
    t = np.arange(n, dtype=np.float64) / SAMPLE_RATE
    mod = sine(280, t) * (1 + 0.8 * sine(12, t))
    body = mod * np.exp(-7 * t)
    pop = rng.normal(0, 0.5, n) * np.exp(-35 * t)
    sig = (body * 0.7 + pop * 0.3).astype(np.float32)
    return sig / (np.max(np.abs(sig)) + 1e-9) * 0.45


def mix_at(buffer: np.ndarray, position: int, clip: np.ndarray) -> None:
    end = position + len(clip)
    if position < 0 or position >= len(buffer):
        return
    chunk = clip[: max(0, len(buffer) - position)]
    buffer[position : position + len(chunk)] += chunk


def beat_samples(bpm: float) -> int:
    return int((60.0 / bpm) * SAMPLE_RATE)


def write_wav(path: Path, audio: np.ndarray) -> None:
    audio = np.clip(audio, -1.0, 1.0)
    pcm = (audio * 32767).astype(np.int16)
    path.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes(pcm.tobytes())


def wav_to_ogg(wav_path: Path, ogg_path: Path) -> None:
    subprocess.run(
        [
            "ffmpeg",
            "-y",
            "-loglevel",
            "error",
            "-i",
            str(wav_path),
            "-c:a",
            "libvorbis",
            "-q:a",
            "5",
            str(ogg_path),
        ],
        check=True,
    )


# Procedural pitch sets per track (original; not borrowed melodies)
TRACK_SCALES: dict[str, dict] = {
    "all-i-want-is-pork": {
        "root": 261.63,  # C4
        "chords": [0, 4, 5, 3],  # degrees
        "bells_every": 2,
        "oink_every": 16,
        "loop_bars": 8,
        "duration_lo": 58,
        "duration_hi": 62,
    },
    "holy-pork": {
        "root": 196.0,  # G3
        "chords": [0, 3, 4, 0],
        "bells_every": 4,
        "oink_every": 24,
        "loop_bars": 8,
        "duration_lo": 70,
        "duration_hi": 75,
    },
    "jingle-swine": {
        "root": 329.63,  # E4
        "chords": [0, 4, 0, 4],
        "bells_every": 1,
        "oink_every": 8,
        "loop_bars": 4,
        "duration_lo": 48,
        "duration_hi": 52,
    },
    "rockin-trough": {
        "root": 246.94,  # B3
        "chords": [0, 6, 4, 5],
        "bells_every": 2,
        "oink_every": 12,
        "loop_bars": 8,
        "duration_lo": 55,
        "duration_hi": 60,
    },
    "last-christmas-ham": {
        "root": 220.0,  # A3
        "chords": [0, 5, 3, 4],
        "bells_every": 3,
        "oink_every": 16,
        "loop_bars": 8,
        "duration_lo": 65,
        "duration_hi": 72,
    },
    "blanket-wonderland": {
        "root": 277.18,  # C#4
        "chords": [0, 4, 1, 5],
        "bells_every": 2,
        "oink_every": 14,
        "loop_bars": 8,
        "duration_lo": 60,
        "duration_hi": 68,
    },
}


def degree_to_freq(root: float, degree: int) -> float:
    semitones = [0, 2, 4, 5, 7, 9, 11]
    return root * (2 ** (semitones[degree % 7] / 12))


def synth_track(track_id: str, bpm: float, seed: int) -> np.ndarray:
    cfg = TRACK_SCALES[track_id]
    rng = np.random.default_rng(seed)
    duration = int(rng.integers(cfg["duration_lo"], cfg["duration_hi"] + 1))
    n_samples = duration * SAMPLE_RATE
    mix = np.zeros(n_samples, dtype=np.float32)

    beat = beat_samples(bpm)
    bar = beat * 4
    bar_seconds = 4.0 * 60.0 / bpm
    root = cfg["root"]
    chords = cfg["chords"]

    bell_counter = 0
    beat_index = 0
    bar_index = 0

    pos = 0
    while pos < n_samples - beat:
        chord_deg = chords[bar_index % len(chords)]
        bass_f = degree_to_freq(root / 2, chord_deg)
        bass = bass_note(bass_f, 60.0 / bpm * 0.85, pluck=track_id != "holy-pork")
        mix_at(mix, pos, bass[: min(len(bass), n_samples - pos)])

        if beat_index % 2 == (1 if track_id in {"rockin-trough", "jingle-swine"} else 0):
            arp_deg = (chord_deg + beat_index) % 7
            arp_f = degree_to_freq(root, arp_deg)
            brass = brass_tone(
                arp_f,
                60.0 / bpm * (0.45 if track_id == "jingle-swine" else 0.55),
                brightness=0.55 if track_id in {"last-christmas-ham", "all-i-want-is-pork"} else 0.38,
            )
            brass_pos = pos + (beat // 3 if track_id == "rockin-trough" else 0)
            mix_at(mix, brass_pos, brass[: min(len(brass), n_samples - brass_pos)])

        if track_id == "last-christmas-ham" and beat_index % 4 == 2:
            pad_f = degree_to_freq(root * 0.5, chord_deg)
            pad = brass_tone(pad_f, bar_seconds * 0.9, brightness=0.25) * 0.35
            mix_at(mix, pos, pad[: min(len(pad), n_samples - pos)])

        if track_id == "holy-pork" and beat_index == 0:
            mel_deg = (chord_deg + 2) % 7
            mel = brass_tone(degree_to_freq(root, mel_deg), bar_seconds * 0.75, 0.3) * 0.6
            mix_at(mix, pos, mel[: min(len(mel), n_samples - pos)])

        bell_counter += 1
        if bell_counter % cfg["bells_every"] == 0:
            swing = int(rng.integers(0, max(1, beat // 8)))
            bell = sleigh_bell_hit(rng, gain=1.1 if track_id == "jingle-swine" else 0.85)
            mix_at(mix, pos + swing, bell[: min(len(bell), n_samples - pos - swing)])

        if beat_index % cfg["oink_every"] == (cfg["oink_every"] // 2):
            oink = oink_percussion(rng)
            oink_pos = pos + beat // 2
            mix_at(mix, oink_pos, oink[: min(len(oink), n_samples - oink_pos)])

        beat_index += 1
        pos += beat
        if beat_index % 4 == 0:
            bar_index += 1

    # Soft festive shimmer (original pad — not a known tune)
    t = np.arange(n_samples, dtype=np.float64) / SAMPLE_RATE
    shimmer = (0.04 * sine(659.25, t) * (0.5 + 0.5 * sine(0.25, t))).astype(np.float32)
    mix += shimmer

    peak = np.max(np.abs(mix))
    if peak > 0:
        mix *= 0.92 / peak
    return mix


def load_playlist() -> list[dict]:
    with PLAYLIST.open(encoding="utf-8") as f:
        return json.load(f)


def main() -> int:
    if not PLAYLIST.is_file():
        print(f"Missing playlist: {PLAYLIST}", file=sys.stderr)
        return 1

    songs = load_playlist()
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    report: list[tuple[str, int]] = []

    for i, song in enumerate(songs):
        track_id = song["id"]
        bpm = float(song["bpm"])
        filename = song["filename"]
        if track_id not in TRACK_SCALES:
            print(f"No synth profile for id={track_id}", file=sys.stderr)
            return 1

        print(f"Synthesising: {song['title']} ({bpm} BPM)…")
        audio = synth_track(track_id, bpm, seed=1000 + i * 17)
        wav_path = OUT_DIR / filename.replace(".ogg", ".wav")
        ogg_path = OUT_DIR / filename
        write_wav(wav_path, audio)
        wav_to_ogg(wav_path, ogg_path)
        wav_path.unlink(missing_ok=True)
        size = ogg_path.stat().st_size
        report.append((filename, size))
        print(f"  -> {ogg_path} ({size:,} bytes, ~{len(audio) / SAMPLE_RATE:.1f}s)")

    print("\nPorkmas playlist generated:")
    for name, size in report:
        print(f"  - {name}: {size:,} bytes")
    total = sum(s for _, s in report)
    print(f"Total: {total:,} bytes across {len(report)} tracks")
    return 0


if __name__ == "__main__":
    sys.exit(main())