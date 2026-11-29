#!/usr/bin/env python3
"""Procedural trivia answer SFX (SoundPool-friendly WAV, mono 16-bit)."""

from __future__ import annotations

import math
import struct
import wave
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res" / "raw"
RATE = 44100


def write_wav(path: Path, samples: list[float]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    peak = max(0.01, max(abs(s) for s in samples))
    scale = 0.92 / peak
    with wave.open(str(path), "w") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(RATE)
        frames = bytearray()
        for s in samples:
            v = int(max(-1.0, min(1.0, s * scale)) * 32767)
            frames += struct.pack("<h", v)
        wf.writeframes(frames)


def delight_squeal(duration_s: float = 2.2) -> list[float]:
    n = int(RATE * duration_s)
    out: list[float] = []
    for i in range(n):
        t = i / RATE
        env = math.sin(math.pi * min(1.0, t / 0.08)) * (0.4 + 0.6 * (1.0 - t / duration_s))
        f0 = 320 + 180 * math.sin(t * 5.2) + 40 * t
        phase = 2 * math.pi * f0 * t
        s = (
            0.55 * math.sin(phase)
            + 0.35 * math.sin(phase * 2.1)
            + 0.25 * math.sin(phase * 3.3)
            + 0.15 * math.sin(phase * 5.7)
        )
        wobble = 1.0 + 0.12 * math.sin(t * 18)
        burst = 0.2 * math.sin(t * 42) if 0.3 < t < 1.6 else 0.0
        out.append(env * wobble * s + burst)
    return out


def vomit_bleugh(duration_s: float = 1.9) -> list[float]:
    n = int(RATE * duration_s)
    out: list[float] = []
    for i in range(n):
        t = i / RATE
        if t < 0.25:
            env = math.sin(math.pi * t / 0.25)
            s = 0.4 * math.sin(2 * math.pi * 95 * t) + 0.3 * math.sin(2 * math.pi * 130 * t)
        elif t < 0.55:
            env = 1.0
            s = (
                0.5 * math.sin(2 * math.pi * (180 + 90 * (t - 0.25)) * t)
                + 0.2 * math.sin(2 * math.pi * 67 * t)
            )
        else:
            env = 1.0 - (t - 0.55) / (duration_s - 0.55)
            noise = math.sin(2 * math.pi * (210 + 70 * t) * t + i * 0.17)
            s = 0.35 * noise + 0.2 * math.sin(2 * math.pi * 48 * t)
        out.append(env * s)
    return out


def main() -> None:
    write_wav(OUT / "delight_squeal.wav", delight_squeal())
    write_wav(OUT / "bleugh_vomit.wav", vomit_bleugh())
    print(f"Wrote {OUT / 'delight_squeal.wav'} and {OUT / 'bleugh_vomit.wav'}")


if __name__ == "__main__":
    main()