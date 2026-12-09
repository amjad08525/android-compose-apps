# Android Compose Apps

Three small Android apps written in Kotlin with Jetpack Compose and Material 3, built as one Gradle project.

| Module | App | What it does |
|---|---|---|
| `calculator` | **Calculator** | A calculator with operator precedence, percent, sign toggle, backspace and a live result preview. |
| `todo` | **TaskFlow** | A to-do list with All/Active/Done filters and "clear done". Tasks persist across restarts. |
| `converter` | **Unit Converter** | Converts length, weight and temperature units, with a swap button. |

## Build

- **Android Studio:** open the folder and run any of the three app configurations. Gradle 8.9 or newer is required.
- **Command line:** run `gradle assembleDebug`. The APKs are written to `*/build/outputs/apk/debug/`.
- **CI:** every push to `main` is built by GitHub Actions. The debug APKs can be downloaded from the run's **Artifacts**.

Requirements: JDK 17, Android SDK 34 and minimum Android 7.0 (API 24).

## About this project

These apps were written with AI assistance (Claude) as a learning and portfolio project.
