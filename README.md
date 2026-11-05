# TiltIQ

An offline, motion-controlled party game where players guess words by tilting their phone — or swiping, if they'd rather.

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-FF6F61)](https://m3.material.io/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Status](https://img.shields.io/badge/Status-In%20Development-orange)](#)

TiltIQ is a local-first Android party game inspired by classic charades. One player holds the phone against their forehead with the screen facing their team, who sees a word and calls out clues while the guesser tries to identify it — then tilts the phone (or swipes the screen) up for **correct**, down for **wrong**, left to **skip**, right for **near-hit**.

No internet. No Bluetooth. No login. No ads. Just fast, private, local gameplay on a single Android device, with a Kenyan-flavored word bank (Swahili, Sheng, Kenyan foods, celebrities, music, and places).

## Features

- **Offline, local-first gameplay** — everything runs and persists on-device; no network calls anywhere in the app.
- **Two input modes** — tilt the phone (using the rotation-vector sensor, with an accelerometer-only fallback for devices without one) or switch to on-screen swipe gestures in Settings. Both drive the identical scoring/streak/sound pipeline.
- **Four-direction gesture scoring** — tilt/swipe up = correct, down = wrong (optional point penalty), left = skip (free), right = near-hit (tracked, no score impact).
- **Team management with live switching** — assemble 2–4 teams, and during an active match the Teams tab becomes a live standings view where tapping a team hands them the turn (handy when passing the phone around).
- **Persistent, resumable matches** — the in-progress match (teams, scores, current turn, best streaks, chosen categories) is saved locally and survives the app being killed; Home and History both surface a live "match in progress" card.
- **Kenyan word bank** — 150+ words across Swahili, Sheng, Kenyan Foods, Celebrities, Music, and Places, each tagged Easy / Medium / Hard, loaded from a bundled JSON pack on first launch.
- **Difficulty & category picker** — choose any combination of categories plus Easy / Medium / Hard / Random difficulty once per match.
- **Configurable rules** — round duration (30/60/90s), target score, tilt sensitivity, wrong-answer penalty, sound, and haptics, all persisted between sessions.
- **Full sound design** — dedicated effects for correct, wrong, skip, near-hit, streak milestones, a tension tick in the final 10 seconds, a round-end buzzer, and a winner fanfare.
- **Match history** — every completed match (and the live one, if any) is listed with final scores and categories played.
- **Material 3 UI** — an indigo-accented theme, confetti on the winner screen, gesture-flash feedback during rounds, and a landscape-locked gameplay screen (the phone sits on your forehead, after all).

## Screenshots

Design mockups for each screen in the app (`mockups/`), in the order they appear during a match:

<table>
<tr>
<td align="center" width="33%"><img src="mockups/splash_screen/screen.png" width="220"/><br/><sub><b>1. Splash</b></sub></td>
<td align="center" width="33%"><img src="mockups/home_dashboard/screen.png" width="220"/><br/><sub><b>2. Home</b></sub></td>
<td align="center" width="33%"><img src="mockups/team_setup/screen.png" width="220"/><br/><sub><b>3. Team Setup</b></sub></td>
</tr>
<tr>
<td align="center"><img src="mockups/select_categories/screen.png" width="220"/><br/><sub><b>4. Category Selection</b></sub></td>
<td align="center"><img src="mockups/game_settings/screen.png" width="220"/><br/><sub><b>5. Game Settings</b></sub></td>
<td align="center"><img src="mockups/gameplay_landscape/screen.png" width="220"/><br/><sub><b>6. Gameplay</b></sub></td>
</tr>
<tr>
<td align="center"><img src="mockups/round_summary/screen.png" width="220"/><br/><sub><b>7. Round Summary</b></sub></td>
<td align="center"><img src="mockups/match_winner/screen.png" width="220"/><br/><sub><b>8. Winner Screen</b></sub></td>
<td align="center"><img src="mockups/match_history/screen.png" width="220"/><br/><sub><b>9. Match History</b></sub></td>
</tr>
</table>

> These are the original design mockups (`mockups/*/screen.png`), used as the visual source of truth during implementation. The shipped app's Gameplay and Round Summary screens extend the mockups with the full wrong/skip/near-hit gesture set, live streak display, and a Pass-the-Phone interstitial between turns.

---

## Tech Stack

- **Kotlin** 2.2.10
- **Jetpack Compose** (Material 3) — single-activity UI
- **Hilt** 2.60.1 — dependency injection
- **Room** 2.8.5 — local word/match database
- **DataStore (Preferences)** 1.3.0 — game settings and the persisted in-progress match
- **Kotlinx Coroutines & Flow** 1.11.0 — async work and reactive state
- **Navigation Compose** 2.9.8 — single `NavHost` driving the whole app
- **Kotlinx Serialization** 1.9.0 — JSON word-pack loading and active-match persistence
- **Android Sensor APIs** — `SensorManager`, `TYPE_GAME_ROTATION_VECTOR` / `TYPE_ROTATION_VECTOR` with an accelerometer-only fallback, `remapCoordinateSystem` for the locked-landscape gameplay screen
- **SoundPool** — low-latency gameplay sound effects
- **MockK + Turbine + kotlinx-coroutines-test** — unit testing; **Room testing + AndroidX Test** — instrumented testing

## Architecture

TiltIQ follows MVVM + a light Clean Architecture split: UI observes ViewModels, ViewModels talk to the domain layer through repository interfaces, and the data layer is the only place that knows about Room, DataStore, or the Android sensor framework.

```mermaid
flowchart LR
    UI["ui/ (Compose screens, ViewModels)"] --> Domain["domain/ (models, repository interfaces)"]
    Data["data/ (Room, DataStore, repository impls)"] -. implements .-> Domain
    Sensor["sensor/ (TiltDetector)"] --> UI
    DI["di/ (Hilt modules)"] -.wires.-> UI
    DI -.wires.-> Data
```

### Architectural Principles

- **MVVM** — each screen has a `HiltViewModel` exposing a `StateFlow` of its UI state; a shared `GameSession` ViewModel holds the in-progress match across screens.
- **Repository pattern** — `WordRepository`, `MatchRepository`, `SettingsRepository`, and `ActiveMatchRepository` are domain interfaces backed by Room/DataStore implementations in `data/`.
- **Dependency injection** — Hilt modules in `di/` wire the Room database, two DataStore instances (settings + active match), the sensor manager, and all repository bindings.
- **Single source of truth** — `GameSession` is the live match's source of truth in memory, write-through persisted to `ActiveMatchRepository` on every mutation so it survives process death.
- **Unidirectional data flow** — gestures (tilt or swipe) flow into `RoundViewModel.onGesture()`, which updates state once; the UI only ever renders that state.

## Project Structure

```text
app/src/main/java/com/example/tiltiq/
├── MainActivity.kt, TiltIQApp.kt
├── data/
│   ├── datastore/       # SettingsDataStore, ActiveMatchDataStore (+ DTOs)
│   ├── local/            # Room AppDatabase, DAOs, entities
│   ├── repository/       # Repository implementations
│   └── seed/              # WordSeeder (loads assets/tiltiq_words.json)
├── domain/
│   ├── model/             # Word, Team, Match, RoundSummary, ActiveMatch, GameSettings, enums/
│   └── repository/       # Repository interfaces
├── sensor/                 # TiltDetector interface + impl (rotation-vector / accelerometer)
├── di/                       # Hilt modules (Database, DataStore, Repository, Sensor)
├── ui/
│   ├── theme/              # Color, Type, Shape, Theme (Material 3 tokens)
│   ├── navigation/      # Screen routes, NavGraph
│   ├── components/      # Shared composables (top bar, bottom nav, timer, cards)
│   ├── session/           # GameSession (shared in-match ViewModel)
│   └── screens/           # One package per screen (home, teamsetup, categoryselect,
│                           #   passphone, gameplay, roundsummary, matchwinner, history, settings)
└── util/                    # FeedbackManager (sound + haptics)
```

## Application Flow

```text
Home ──Start New Match──▶ Team Setup ──▶ Category Select ──▶ Pass the Phone ──▶ Gameplay
  ▲                                                                                  │
  │                                                                     round ends   │
  │                                                                                  ▼
  └──── Match Winner ◀── (target score reached) ── Round Summary ── Next Team ──▶ Pass the Phone (loop)
```

- **Home**, **Teams**, **History**, and **Settings** are always reachable via the bottom navigation — except during Gameplay, which is full-bleed and landscape-locked.
- Category and difficulty are chosen **once per match**, not re-picked every round.
- The **Teams** tab doubles as a pre-match roster editor when no match is active, and a live standings/turn-switcher once one is.
- A match in progress is persisted locally; Home shows a "Match in Progress" card and History pins a "LIVE" entry, both tappable to resume exactly where you left off — even after the app was fully killed.
- Leaving mid-round (back button) asks to pause rather than silently discarding the round; ending a match early from the Teams tab still records it to history with current standings.

## Database

### Room (`data/local/`)

| Entity              | Purpose                                                                                                                             |
| ------------------- | ----------------------------------------------------------------------------------------------------------------------------------- |
| `WordEntity`        | The word bank — text, category, difficulty, and whether it's a user-added custom word. Seeded once from `assets/tiltiq_words.json`. |
| `MatchEntity`       | One completed match: timestamp, categories played, team names/scores (CSV-encoded), and the winning team.                           |
| `RoundRecordEntity` | One team's round within a match: category, correct/skipped counts, and points earned.                                               |

### DataStore (`data/datastore/`)

| Store                  | Purpose                                                                                                                                                                            |
| ---------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `SettingsDataStore`    | Round duration, target score, tilt sensitivity, input mode (tilt/swipe), wrong-penalty/sound/haptics toggles.                                                                      |
| `ActiveMatchDataStore` | The in-progress match, serialized as JSON (teams with scores & best streaks, current turn, categories, difficulty) — this is what makes a match resumable after the app is killed. |

## Sensor Detection

TiltIQ reads the phone's pitch (forward/back) and roll (left/right) while it rests screen-out on the guesser's forehead, relative to a calibrated neutral position:

- **Primary sensor**: `TYPE_GAME_ROTATION_VECTOR` (falls back to `TYPE_ROTATION_VECTOR`) — fused, low-noise, gyro-backed orientation.
- **Fallback**: the accelerometer alone, since every Android phone has one (unlike a magnetometer, which the original implementation relied on and which budget devices often omit). Pitch/roll are computed directly from the gravity vector with light exponential smoothing.
- **Landscape-aware**: the gameplay screen is orientation-locked to landscape, so raw sensor axes are remapped to the current display orientation via `SensorManager.remapCoordinateSystem` (rotation-vector path) or an equivalent manual axis swap (accelerometer path) — without this, pitch and roll would swap depending on which way the phone is held.
- **Calibration**: the first ~6 samples after a round starts establish the neutral pitch/roll; gestures fire relative to that baseline.
- **Threshold + hysteresis + debounce**: a tilt must cross the configured sensitivity threshold (10–35°, tunable in Settings) to fire, must return roughly to neutral before firing again, and firings are rate-limited to avoid double-triggers.
- **Sampling rate**: `SENSOR_DELAY_FASTEST` to keep gesture-to-feedback latency low (a round only runs the sensor for 30–90s, so the extra power draw is a non-issue).
- **Swipe alternative**: Settings → Input Mode → Swipe disables the sensor entirely and reads the same four directions as on-screen drag gestures instead, for noisy environments or players who'd rather not tilt.

## Installation

### Clone the repository

```bash
git clone https://github.com/eddgachi/tiltiq-kotlin-charades-android-game
cd tiltiq-kotlin-charades-android-game
```

### Open in Android Studio

1. Open Android Studio.
2. Choose `Open an existing project`.
3. Select the repository root.
4. Let Gradle sync complete.

### Run the app

- Connect an Android device or start an emulator (API 24+).
- Select the `app` run configuration.
- Press `Run`.

## Requirements

- Android Studio with support for AGP 9.2.1 / Kotlin 2.2.10
- Android SDK Platform 36 (+ build-tools 36.x)
- Minimum Android version: Android 7.0 (API 24)
- Target Android version: API 36
- Gradle wrapper included with the repository — no separate Gradle install needed

## Build Instructions

### Debug build

```bash
./gradlew assembleDebug
```

### Release build

```bash
./gradlew assembleRelease
```

### Generate APK

```text
app/build/outputs/apk/debug/
app/build/outputs/apk/release/
```

## Configuration

All of the following are configurable from the **Settings** screen and persisted via DataStore:

- **Round Duration** — 30 / 60 / 90 seconds
- **Target Score** — 5–30 points, match ends once any team reaches it
- **Input Mode** — Tilt (sensor) or Swipe (on-screen gestures)
- **Tilt Sensitivity** — 10–35°, only shown in Tilt mode
- **Wrong Penalty** — −1 point for a wrong answer (tilt/swipe down); passing is always free
- **Game Sounds** — toggles all sound effects
- **Haptic Feedback** — toggles vibration pulses on correct/wrong/skip

## Roadmap

- [x] Team management, including live mid-match team switching
- [x] Core gameplay loop (category/difficulty select → rounds → round summary → winner)
- [x] Tilt sensor detection (rotation-vector + accelerometer fallback) and swipe alternative
- [x] Local match history
- [x] Persistent, resumable in-progress matches (survives app kill)
- [x] Full sound design and haptics
- [ ] Per-match statistics / analytics screen
- [ ] Achievements and progression
- [ ] Custom word pack creation UI
- [ ] Match detail drill-down (round-by-round breakdown from History)
- [ ] Tablet / foldable layout optimization

## Future Improvements

- Online multiplayer support
- Cloud sync and backup
- Custom themes and visual skins
- Voice packs and additional word-pack languages
- AI-generated word packs
- Tournament mode and bracket support
- Leaderboards and local ranking history
- Wear OS support

## Testing

### Automated

- **Unit tests** (`app/src/test/`) — `RoundViewModelTest` covers correct/wrong/skip scoring, streaks, the wrong-answer penalty, and timer-expiry behavior, using `kotlinx-coroutines-test` to control virtual time and a fake `TiltDetector`.
- **Instrumented tests** (`app/src/androidTest/`) — `WordDaoTest` exercises the Room word bank (category counts, difficulty filtering, custom-word queries) against a real in-memory database on-device.

Run them with:

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest   # requires a connected device/emulator
```

### Manual gameplay testing

- Full match loop verified on an Android emulator: team setup → category select → pass-the-phone → gameplay (both tilt and swipe input) → round summary → next team → match winner.
- Verified a match persists and resumes correctly after a full app force-stop/relaunch.
- Verified sensor registration via `dumpsys sensorservice` and confirmed no crashes across the flow via `logcat`.

## Contributing

Contributions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Make your changes with clear, well-tested code.
4. Run `./gradlew testDebugUnitTest` and verify app behavior manually.
5. Open a pull request with a clear description of the change.

Please keep commits focused, documentation up to date, and gameplay behavior predictable.

## License

TiltIQ is licensed under the [MIT License](LICENSE).

## Acknowledgements

- Android & Jetpack Compose
- Material Design 3
- Kotlin & the JetBrains team
- The open source community

---

Built for local multiplayer fun, motion-based play, and memorable party nights.
