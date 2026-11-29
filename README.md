# Porkmas 🐷🎄

**Porkmas** is a pig-themed Christmas family party game for **Android TV** / Google TV. Silly, warm, British, and family-friendly (with the occasional cheeky pun in Adults mode). Pass the remote, pick teams, collect curly tails, and keep the festive oink-music rolling.

## Download

Sideload the rolling build:

**https://github.com/damianraine/porkmas/releases/download/continuous/porkmas.apk**

Built and signed by GitHub Actions (same pattern as [NetSky](https://github.com/damianraine/netsky)).

### In-app updates

The app reads `versionCode` / `versionName` from the GitHub **`continuous`** release notes (and `version-meta.properties` on the release). On launch and from **Settings → Update app** it downloads `porkmas.apk`, shows progress, and runs the Android TV installer (`PackageInstaller` + `FileProvider`).

**Signing:** every release build uses the committed sideload keystore `app/porkmas-sideload.jks` (password in `app/build.gradle.kts`), matching [NetSky](https://github.com/damianraine/netsky) — no repo secret required. Updates install over the previous copy **only if** the same key signed both. If you ever sideloaded an APK signed with a different key, uninstall Porkmas once, then use **Update app**.

**Android TV:** if install is blocked, allow **Install unknown apps** for Porkmas when prompted.

## What’s in the box

- **Kids / Family / Adults trivia** — team setup (2–6 teams), curly-tail category pursuit, multiple choice, true/false, guess-the-number, picture questions, optional timer.
- **Piglet Playground** — seven D-pad mini-games for little trotters.
- **Always-on music** — looping playlist from `songs.json` (MP3 assets); Jukebox shows **timed LRC karaoke**.
- **Reward pig** — jig, disco, conga, or (Adults) cartoon mooning celebrate; wrong answers get a muddy oink.

## Project layout

| Path | Purpose |
|------|---------|
| `app/` | Android TV Compose UI, music player, assets |
| `core/` | Game logic (teams, scoring, question sessions) + unit tests |
| `content/questions/*.json` | Question banks (source of truth; copied into APK assets) |
| `content/songs/` | Manifest schema + drop-in instructions |
| `app/src/main/assets/songs.json` | Playlist manifest (7 vocal tracks; shuffled loop) |
| `app/src/main/assets/music/*.mp3` | Owner-produced vocal MP3s |
| `docs/songs-production.md` | How the soundtrack was made |
| `app/src/main/assets/lyrics/*.lrc` | Karaoke timing for the Jukebox |
| `scripts/generate_questions.py` | Regenerate / extend trivia JSON |
| `scripts/validate_questions.py` | CI validation (≥150 per tier) |
| `scripts/generate_songs.py` | Regenerate OGG instrumentals |
| `app/porkmas-sideload.jks` | Public sideload signing key (password in `app/build.gradle.kts`) |

## Build locally

Requirements: **JDK 21**, Android SDK platform **android-37.2**, build-tools **36.0.0**.

```bash
python3 scripts/validate_questions.py
./gradlew :core:test :app:assembleRelease exportApk \
  -PporkmasVersionCode=1 -PporkmasVersionName=1.0.0
```

APK output: `dist/porkmas.apk`

Fire TV / Android TV install:

```bash
adb connect <tv-ip>
adb install -r dist/porkmas.apk
```

## Regenerating content

```bash
python3 scripts/generate_questions.py
python3 scripts/validate_questions.py
cp content/questions/*.json app/src/main/assets/questions/

```

Add your finished **MP3 + LRC** files per `content/songs/README.md`.

## Art & audio notes

UI pigs are **Compose vector/canvas** drawables so they stay sharp at 1080p/4K. Drop in richer illustrations under `app/src/main/res/` or extend `ui/components/` when custom art arrives.

A tiny **placeholder MP3** loops until owner-produced vocal tracks replace the manifest entries.

## Licence

Apache 2.0 — see [LICENSE](LICENSE).