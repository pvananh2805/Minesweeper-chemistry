# Architecture & Game Engine Specification

## Layer Architecture (Clean MVVM)

```
com.example
├── di/
│   └── AppContainer.kt                # Manual constructor-injection container (Engine, Repo, Settings, QuestionBank)
├── domain/
│   ├── model/
│   │   ├── Difficulty.kt              # DifficultyPreset & validated GameConfig
│   │   ├── ChemistryModels.kt         # ChemistryDifficulty, ChemistryGradeScope, ChemistryQuestion, ActiveChemistryChallenge
│   │   ├── CellState.kt               # Immutable cell state (isPending, predictedNumber, displayNumber, adjacentMines)
│   │   └── GameState.kt               # GameState, GameStatus, MoveOutcome, UndoSnapshot, question tracking
│   └── engine/
│       ├── MinesweeperEngine.kt       # Pure Kotlin deterministic engine + 5-step Chemistry Challenge transitions
│       └── BoardSerializer.kt         # Pure-Kotlin MS2 lossless serializer (backward-compatible with MS1)
├── data/
│   ├── chemistry/
│   │   └── ChemistryQuestionBank.kt   # Pure-Kotlin JSON parser & non-repeating filtered selector
│   ├── local/
│   │   ├── db/                        # Room Entities (v2 w/ MIGRATION_1_2), DAOs, MinesweeperDatabase
│   │   └── prefs/                     # DataStore SettingsRepository (board + independent chemistry settings)
│   └── repository/
│       └── MinesweeperRepository.kt   # Reactive Minesweeper & Chemistry stats aggregation + save/load coordinator
├── feedback/
│   ├── SoundManager.kt                # Zero-asset offline PCM AudioTrack synthesizer
│   └── HapticManager.kt               # Vibrator / VibratorManager tactile feedback
└── ui/
    ├── theme/                         # Color.kt, Type.kt (local TTF fonts), Theme.kt
    ├── components/                    # MinesweeperBoard, ChemistryChallengeModal, VictoryParticles, Formatters
    ├── navigation/                    # MinesweeperNavGraph (Navigation Compose)
    ├── screens/                       # Home, Difficulty, Game, Statistics, Settings, HowToPlay
    └── MinesweeperViewModel.kt        # Unidirectional state holder, pause-safe timer, question tracking, auto-save
```

## Game Engine & Reverse-Lookup Chemistry Flow (`MinesweeperEngine`)

1. **Zero UI Coupling**: `MinesweeperEngine` and `BoardSerializer` are pure Kotlin with zero Android/framework JSON dependencies, enabling fast deterministic JVM and Robolectric tests.
2. **Safe First-Click Flood Fill**: `revealCell(..., lockNumberedCells = true)` places mines safely after the first tap (excluding the clicked cell and 3×3 neighborhood when `totalCells - mineCount >= 9`) and runs `floodFill`: blank `0`-cells open normally while boundary `1..8`-cells open with `isChemistryLocked = true` (styled distinctly in `MinesweeperBoard`).
3. **Reverse-Lookup Chemistry State Machine**:
   - `beginCellChallenge(state, row, col, questionId)`: Opens a Chemistry Challenge on a Chemistry-sealed (`isChemistryLocked`) cell or an untouched safe `1..8` cell, recording `targetNumber = cell.adjacentMines` and marking `isPending = true`.
   - `submitChallengeAnswer(state, selectedOption, correctAnswer)`: Evaluates the numeric A/B/C/D answer (`1..8`) without modifying mine locations.
   - `completeSolvedChallenge(state)`: Unlocks `isChemistryLocked = false`, clears `isPending`, displays the cell's true Minesweeper number (`1..8`), increments `questionsAnsweredCount`, and checks victory (`all { isMine || (isRevealed && !isChemistryLocked) }`).
   - `retryChallengeWithQuestion(state, newQuestionId)`: Swaps in a fresh non-repeating question for the same `targetNumber` if answered incorrectly.
   - `cancelCellChallenge(state)`: Clears `isPending` while keeping `isChemistryLocked = true` intact on the board.
4. **Chording & Mine Explosions**: Solved numbered cells (`!isChemistryLocked`) support classic chording (`chordCell(..., lockNumberedCells = true)`). Tapping an actual mine triggers `GameStatus.LOST` immediately with `UndoSnapshot` recovery.
5. **Reverse-Lookup Question Bank (`app/src/main/assets/chemistry_questions.json`)**: Contains 96 Vietnamese High School Chemistry questions (12 per target number `1..8`, Grades 10–12, difficulties `Easy`/`Normal`/`Hard`/`Expert`) with `selectNextQuestionForNumber(...)`.
6. **Persistence (Room v2 & MS3 Envelope)**:
   - `BoardSerializer` (`MS3`, backward-compatible with `MS1`/`MS2`) stores `isChemistryLocked`, `isPending`, `targetNumber`, `usedQuestionIds`, `lastQuestionId`, and `ActiveChemistryChallenge`.
   - `chemistry_attempts` table (`ChemistryAttemptEntity`, migrated via `MIGRATION_1_2`) aggregates answer accuracy, average answer time, best/weakest topic, grade breakdown, and difficulty breakdown.
