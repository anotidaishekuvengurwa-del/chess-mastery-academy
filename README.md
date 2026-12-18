# Chess Mastery Academy

Chess Mastery Academy is an offline-first Android chess training app built with Kotlin, Jetpack Compose, and chesslib. The current milestone is the **offline edition**. Online accounts, cloud sync, and human multiplayer are deliberately out of scope until the offline app has been installed and accepted on a physical device.

## Current offline feature set

- **Play:** legal chess moves, board interaction, game controls, saved local games, game replay, and Stockfish opponent/analysis support when the bundled native engine is available.
- **Learn:** searchable opening catalogue for White and Black, explicit all-level / difficulty filters, annotated model move orders, opening/middlegame/endgame plans, interactive move-recall practice, and locally saved opening mastery achievements. The catalogue has no password-locked levels.
- **Progress:** the dashboard, lesson library, and performance centre share one opening-course completion percentage based on mastered lessons. Date filters apply to game-result history; puzzle accuracy, streaks, and opening mastery are clearly identified as all-time statistics.
- **Puzzles:** tactical training with answer feedback, puzzle themes, streaks, and spaced-review scheduling.
- **Tutor:** curated offline chess explanations and guided prompts; it does not require a network service or an embedded AI API key.
- **Tournament:** local round-robin scheduling, fixtures against Stockfish, manual result entry for other pairings, saved standings, and resumable active fixtures.
- **Progress:** local learning and puzzle statistics, tactical accuracy by theme, opening-family statistics inferred from archived game openings, and game replay.
- **Settings/data:** local progress and game data persist on-device, with a deliberate reset-all-data action.

All app data is stored locally using Android SharedPreferences. Uninstalling the app or using Reset local data removes that local history. The opening-family statistics are inferred from the first White move and should be treated as broad opening-family indicators, not a full ECO classifier or a player's personal win rate.

## Technology

- Kotlin / Android Gradle Plugin
- Jetpack Compose + Material 3
- chesslib for legal chess rules and board state
- Stockfish 19 Android ARM64 binary bundled by CI
- SharedPreferences for offline persistence
- JUnit unit tests for chess rules, opening move sequences, puzzle integrity, and tournament scheduling/results

## Build and test

Requirements: JDK 17, Android SDK platform 35, Android build-tools 35.0.0, and Gradle 8.9.

From the repository root:

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

The CI workflow performs the same unit-test and debug-APK steps and uploads the generated APK as the `chess-mastery-academy-debug-apk` artifact for 14 days. The workflow downloads the official Stockfish 19 Android ARM64 release and places it in the app's native library directory before building.

## Build verification and release status

- Latest verified CI build: [Android debug build #136](https://github.com/anotidaishekuvengurwa-del/chess-mastery-academy/actions/runs/50321948472), commit `6af44be39adf4ad413be421faf0e90e3ee8e3b67`. It passed the configured unit tests and debug APK/source packaging pipeline.
- The finalisation work continues in the current branch: game completion now updates the live dashboard counter, duplicate undo controls were removed, and undoing the engine's opening move no longer immediately triggers the same engine move again.
- CI now checks that the app manifest does not request internet permission and that the built APK contains the Stockfish ARM64 native binary.
- A successful CI build verifies compilation, unit tests and packaging. It does not prove physical-device behaviour or certify the interface as equivalent to Chess.com. Those require device acceptance and visual review.
- Download the latest APK artifact from the most recent successful workflow run under Artifacts.

## Finalisation and physical-device acceptance checklist

The offline release is ready for user acceptance only after the automated checks pass and the following device checklist is completed. The CI pipeline can verify source-level and packaging requirements; it cannot simulate every real-device interaction.



The repository CI build is not a substitute for installing and testing on a real Android device. Before calling the offline edition accepted, verify:

1. Install and launch the APK; confirm all six navigation areas open.
2. Enable airplane mode and confirm Play, Learn, Tutor, Puzzles, Tournament, and Progress remain usable.
3. Play a legal game against the engine; check engine response, restart, undo, save/reopen, and replay.
4. Open several White and Black lessons; test search, move navigation, recall answers, and mastery unlock persistence after restarting the app.
5. Solve and retry puzzles; check streak, theme accuracy, and due-puzzle selection persist after restart.
6. Create an even- and odd-sized tournament; enter results, inspect standings/byes, start a Stockfish fixture, leave and resume it, then finish it.
7. Check progress statistics against the games and training actions performed.
8. Test Reset local data only after confirming you are willing to erase the app's local records.
9. Record any crash, incorrect move, layout issue, missing engine response, or data loss with the device model and reproduction steps.

## Scope boundary

This handoff is for the offline milestone only. Do not interpret the presence of an offline tutor or tournament screen as online AI chat or online multiplayer. Those require a separately configured and secured backend and are not part of this build.
