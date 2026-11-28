# Chemistry Minesweeper Mobile — Android

Modern, offline-first **Minesweeper** upgraded with a **Vietnamese High School Chemistry (Grades 10–12)** challenge loop, built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Room**, and **DataStore**.

## Features

- **First-Turn Flood Fill + Reverse-Lookup Chemistry Flow**:
  1. **First Click Opens Region Normally**: Safe first tap opens a full flood-fill patch just like classic Minesweeper. Empty `0`-cells open flat, while boundary numbered cells (`1–8`) appear in a distinct **Chemistry-Sealed** style (cyan-amber frame + flask icon) so they stand out immediately.
  2. **Reverse-Lookup Chemistry Challenge (`truy ngược câu hỏi`)**: Tapping a Chemistry-sealed cell reads its underlying Minesweeper number (`1..8`), reverse-queries a Vietnamese High School Chemistry question (Grades 10–12) whose exact answer equals that number, and presents 4 numeric options (`1–8`).
  3. **Solve to Reveal / Retry on Wrong**: Answering correctly unlocks the cell and reveals its true Minesweeper number (`1–8`); answering incorrectly records the attempt in Chemistry stats and keeps the cell sealed so you can retry with a fresh question.
- **Classic Minesweeper Core Preserved**: Guaranteed-safe first click, long-press flagging, Flag Mode toggle, chording on solved numbers, Undo (Second Chance), victory/loss detection, and lossless `MS3` board state persistence.
- **4 Board Modes & Independent Chemistry Settings**:
  - **Board Presets**: Beginner (`9×9`, 10 mines), Intermediate (`16×16`, 40 mines), Expert (`30×16`, 99 mines), Custom (`5–30 × 5–30`).
  - **Chemistry Question Difficulty**: `Easy`, `Normal`, `Hard`, `Expert`, `Mixed` (independent of board difficulty).
  - **Grade Scope**: Grade 10, Grade 11, Grade 12, or All 10–12.
- **Chemistry & Match Statistics**: Tracks total answered, correct/wrong counts, accuracy percentage, average answer time, strongest & weakest topics, plus grade and difficulty breakdowns alongside classic Minesweeper win/loss stats and personal best times.
- **Touch-First Responsive UI**: Auto-fit and pinch-to-zoom/pan board, Dark Navy / Light / System themes, Left-Handed mode, synthesized offline audio, and haptic feedback.

## Build Instructions

### Prerequisites
- Android Studio Ladybug / Narwhal or newer (JDK 11+, Android SDK 36)
- Or CLI Gradle (`gradle`)

### Build Debug APK
```bash
gradle :app:assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### Build Release APK
Configure signing credentials via environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) or build via Android Studio:
```bash
gradle :app:assembleRelease
```
Output APK: `app/build/outputs/apk/release/app-release.apk`

### Run Unit & Robolectric Tests
```bash
gradle :app:testDebugUnitTest
```

## Documentation
See [`ARCHITECTURE.md`](ARCHITECTURE.md) for the software architecture, Chemistry Challenge state machine, and Question Bank schema.
