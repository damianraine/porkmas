# Porkmas 🐷🎄

**Porkmas** is a pig-themed Christmas family party game for **Android TV** / Google TV. Silly, warm, British, and family-friendly (with the occasional cheeky pun in Adults mode). Pass the remote, pick teams, collect curly tails, and let **Spotify** supply the party playlist — Porkmas only plays short sound effects during games.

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
- **Spotify for music** — start a playlist in Spotify; Porkmas never plays background music or takes audio focus. **Open Spotify** on the menu launches the TV app (`com.spotify.tv.android`, falling back to `com.spotify.music`). **Musical Porktues** pauses/resumes Spotify via media keys.
- **Name the Cut** — team game: identify highlighted pork cuts on a side-view pig diagram (UK/US naming).
- **Party Pigs** — full-screen ambient dancing pigs (snow, disco lights, confetti) to leave running while Spotify plays; remote shows a brief pause/back overlay.
- **Reward pig** — jig, disco, conga, or (Adults) cartoon mooning celebrate; wrong answers get a muddy oink.

## Project layout

| Path | Purpose |
|------|---------|
| `app/` | Android TV Compose UI, sound effects, assets |
| `core/` | Game logic (teams, scoring, question sessions) + unit tests |
| `content/questions/*.json` | Question banks (source of truth; copied into APK assets) |
| `content/songs/` | Archived song production metadata (not shipped in the APK) |
| `scripts/generate_questions.py` | Regenerate / extend trivia JSON |
| `scripts/validate_questions.py` | CI validation (≥40 per tier, no template artifacts) |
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

## Art & audio notes

UI pigs are **Compose vector/canvas** drawables so they stay sharp at 1080p/4K. Drop in richer illustrations under `app/src/main/res/` or extend `ui/components/` when custom art arrives.

Short **WAV** sound effects (OINK, rewards, wrong answers) ship in `app/src/main/res/raw/`. Full-length music is **Spotify only**.

## Licence

Apache 2.0 — see [LICENSE](LICENSE).