# TiltIQ

An offline, motion-controlled party game where players guess words by tilting their heads.

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-FF6F61)](https://m3.material.io/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Status](https://img.shields.io/badge/Status-Prototype-orange)](#)

TiltIQ is a local-first Android party game inspired by classic charades. One player holds the phone against their forehead with the screen facing the audience. The audience sees a word and provides clues while the guesser tries to identify it using natural head movements.

No internet. No Bluetooth. No login. No ads. Just fast, private, local gameplay on a single Android device.

## Features

- Offline gameplay with no network dependency
- Motion-controlled interactions using device sensor data
- Team management and turn rotation
- Match history and local game persistence
- Kenyan-themed word packs and themed categories
- Difficulty levels for varied challenge intensity
- Configurable gameplay settings
- Material 3-based UI with polished visual feedback
- Landscape-friendly gameplay for party sessions
- Smooth transitions and lightweight animations

## Screenshots

The intended flow, from launch to gameplay:

<table>
<tr>
<td align="center" width="33%"><img src="designs/splash/screen.png" width="220"/><br/><sub><b>1. Splash Screen</b></sub></td>
<td align="center" width="33%"><img src="designs/home/screen.png" width="220"/><br/><sub><b>2. Home</b></sub></td>
<td align="center" width="33%"><img src="designs/team_setup/screen.png" width="220"/><br/><sub><b>3. Team Setup</b></sub></td>
</tr>

<tr>
<td align="center"><img src="designs/category_selection/screen.png" width="220"/><br/><sub><b>4. Category Selection</b></sub></td>
<td align="center"><img src="designs/game_settings/screen.png" width="220"/><br/><sub><b>5. Game Settings</b></sub></td>
<td align="center"><img src="designs/gameplay/screen.png" width="220"/><br/><sub><b>6. Gameplay</b></sub></td>
</tr>

<tr>
<td align="center"><img src="designs/round_summary/screen.png" width="220"/><br/><sub><b>7. Round Summary</b></sub></td>
<td align="center"><img src="designs/winner/screen.png" width="220"/><br/><sub><b>8. Winner Screen</b></sub></td>
<td align="center"><img src="designs/history/screen.png" width="220"/><br/><sub><b>9. Match History</b></sub></td>
</tr>
</table>

---

## Tech Stack

TiltIQ is built with a modern Android stack focused on fast iteration, clean state handling, and local-first architecture.

- Kotlin
- Jetpack Compose
- Material 3
- MVVM Architecture
- Hilt
- Room
- Kotlin Coroutines
- StateFlow
- Navigation Compose
- DataStore
- Android Sensor APIs
- SoundPool / MediaPlayer
- Repository Pattern
- Clean Architecture principles

## Architecture

TiltIQ follows a layered, testable architecture that separates UI, business rules, and persistence.

The app is organized around a clear flow of responsibility:

- Presentation layer renders screens and captures user interaction.
- Domain layer defines the rules, models, and decisions that drive gameplay.
- Data layer provides persistence, local storage, and sensor-backed repositories.

```mermaid
flowchart LR
    A[Presentation] --> B[Domain]
    B --> C[Data]
```

### Architectural Principles

- MVVM: ViewModels own and expose UI state for screens.
- Repository Pattern: data access is abstracted behind repositories.
- Dependency Injection: Hilt provides app-scoped construction and wiring.
- Single Source of Truth: state is derived and observed from a stable state holder.
- Unidirectional Data Flow: UI events flow into state changes and back to the interface.

This structure keeps the gameplay logic independent from UI concerns while making the application easier to evolve, test, and maintain.

## Project Structure

```text
app/

core/

data/

domain/

features/

di/

designsystem/

navigation/
```

### Folder Responsibilities

- `app/`: Android application module, entry point, manifest, and Compose-based runtime wiring.
- `core/`: shared utilities, constants, extensions, and common support code.
- `data/`: repository implementations, Room database access, DataStore, and any sensor or persistence adapters.
- `domain/`: application models, business rules, and use cases that define TiltIQ's gameplay logic.
- `features/`: feature-specific screens, view models, and state handling for Home, Teams, Settings, Gameplay, and History.
- `di/`: Hilt dependency injection modules and provider wiring.
- `designsystem/`: shared theme tokens, colors, typography, and reusable UI components built with Material 3.
- `navigation/`: navigation graph, routes, and Compose navigation composition.

## Application Flow

The typical user journey is intentionally simple and fast:

Splash → Home → Create Match → Teams → Categories → Settings → Gameplay → Round Summary → Next Team → Winner → History

This flow is designed to keep the game accessible to first-time users while still supporting repeated party sessions and score tracking.

## Database

TiltIQ uses Room as its persistence layer for local game state and history. The database stores match outcomes, team data, round results, and word references in a structure that supports repeat play without any external services.

### Tables

| Table | Purpose |
| --- | --- |
| `Team` | Stores team identity, score history, and metadata for each match. |
| `Match` | Represents a complete game session, including teams, categories, and timestamps. |
| `Round` | Captures individual round-level state such as the current player, score impact, and result. |
| `Word` | Maintains the available word bank, categories, and difficulty information. |
| `RoundWord` | Joins a round to the word that was presented during that round. |
| `Settings` | Stores user-configurable game preferences such as timer length, sensitivity, and sound options. |

### Relationships

- One `Match` contains many `Round` records.
- One `Match` can include multiple `Team` records.
- One `Round` references a `Word` through `RoundWord`.
- One `Settings` record defines the persistent preferences used by the game session.
- The design keeps match state local and queryable for history, replay analysis, and winner determination.

## Sensor Detection

TiltIQ uses the device's motion sensors to interpret player intent in a lightweight, low-friction way.

### How It Works

- Accelerometer: measures acceleration and helps detect directional tilt motion.
- Magnetometer: provides orientation context to improve the stability of head-tilt interpretation.
- Pitch Calculation: the device's pitch angle is computed from sensor orientation to infer whether the player is tilting upward or downward.
- Debouncing: short sensor spikes are filtered so accidental flicks do not trigger immediate state changes.
- Threshold Detection: a recognized tilt must exceed a configured sensitivity threshold before the app registers a positive action.

This approach allows the game to remain responsive while avoiding over-triggering from minor movement or vibration noise.

## Installation

### Clone the repository

```bash
git clone https://github.com/<your-username>/TiltIQ.git
cd TiltIQ
```

### Open in Android Studio

1. Open Android Studio.
2. Choose `Open an existing project`.
3. Select the repository root.
4. Let Gradle sync complete.

### Run the app

- Connect an Android device or start an emulator.
- Select the `app` configuration.
- Press `Run`.

## Requirements

- Android Studio latest stable version
- Latest Kotlin toolchain
- Android SDK 36
- Minimum Android version: Android 7.0 (API 24)
- Target Android version: Android 16 / API 36
- Gradle wrapper included with the repository

## Build Instructions

### Debug Build

```bash
./gradlew assembleDebug
```

### Release Build

```bash
./gradlew assembleRelease
```

### Generate APK

The generated APKs are typically available in:

```text
app/build/outputs/apk/debug/
app/build/outputs/apk/release/
```

## Configuration

TiltIQ is designed to be adaptable for live gameplay sessions. The following are expected configuration surfaces:

- Timer: round duration and countdown behavior
- Tilt Sensitivity: threshold tuning for gesture recognition
- Sound: enable or disable sound effects and cues
- Vibration: toggle haptic feedback during events
- Wrong Penalty: scoring impact for incorrect skips or misses
- Categories: select word packs by theme or challenge level
- Difficulty: tune word complexity and round pacing

## Roadmap

- [x] Team management
- [x] Gameplay
- [x] Sensors
- [x] Match history
- [ ] Statistics
- [ ] Achievements
- [ ] Custom decks
- [ ] Tablet optimization

## Future Improvements

- Online multiplayer support
- Cloud sync and backup
- Custom themes and visual skins
- Voice packs and audio cues
- AI-generated word packs
- Tournament mode and bracket support
- Achievements and progression
- Leaderboards and local ranking history
- Wear OS support

## Testing

TiltIQ should be validated across both automated and real-world gameplay scenarios.

### Automated Testing

- Unit tests for gameplay rules and score calculations
- UI tests for Compose navigation and screen flows
- Repository tests for Room and DataStore behavior

### Manual Gameplay Testing

- Verify gesture responsiveness during party-use conditions
- Confirm turn rotation and scoring consistency
- Validate behavior on both portrait and landscape layouts

### Sensor Calibration Testing

- Confirm tilt detection works across different devices
- Tune sensitivity thresholds for low-noise and high-noise environments
- Test that player movement does not create accidental false positives

## Contributing

Contributions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Make your changes with clear, well-tested code.
4. Run the relevant tests and verify the app behavior.
5. Open a pull request with a clear description of the change.

Please keep commits focused, documentation up to date, and gameplay behavior predictable.

## License

TiltIQ is currently documented with an MIT License placeholder and should be published with an accompanying `LICENSE` file before public release.

## Acknowledgements

- Android
- Jetpack Compose
- Material Design
- Kotlin
- The open source community

---

Built for local multiplayer fun, motion-based play, and memorable party nights.
