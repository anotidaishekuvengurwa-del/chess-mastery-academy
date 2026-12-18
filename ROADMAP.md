# Chess Mastery Academy — Delivery Roadmap

## Delivery boundary

The current delivery target is the **offline Android edition**. Online accounts, cloud sync, human multiplayer, and server-hosted tournaments are deferred. Do not begin online implementation until the offline app has passed physical-device acceptance.

## Offline edition — implemented in the current source

- [x] Native Android app structure using Kotlin and Jetpack Compose.
- [x] Legal chessboard interaction using chesslib.
- [x] Stockfish UCI integration, with the official Stockfish 19 Android ARM64 binary supplied by CI.
- [x] Local game persistence, replay, and computer-game controls.
- [x] Searchable White/Black opening repertoire with model move sequences and opening, middlegame, and endgame guidance.
- [x] Interactive opening move-recall practice.
- [x] Persistent opening mastery achievements.
- [x] Tactical puzzle training, answer feedback, streak tracking, theme accuracy, and spaced review scheduling.
- [x] Offline tutor content and guided prompts.
- [x] Offline round-robin tournament scheduling, results, standings, byes, and active-fixture resume.
- [x] Local progress dashboard, opening-family archive statistics, and game replay.
- [x] Local data reset with confirmation.
- [x] Automated unit tests for chess rules, opening line legality and metadata, puzzle integrity, and tournament logic.
- [x] CI debug APK build and APK artifact upload.

## Offline edition — handoff remaining

- [ ] User installs the latest CI APK on the intended Android device(s).
- [ ] User completes the physical-device acceptance checklist in README.md, including airplane-mode operation and persistence across app restarts.
- [ ] User reports device-specific defects; fix and rerun CI if any are found.

**Important:** Physical-device testing is intentionally left to the user. CI success verifies the automated unit-test and APK-build workflow; it does not prove that every feature behaves correctly on the user's handset.

## Deferred online phase — not started

- Player identity, secure sign-in, and guest mode.
- Human multiplayer with server-authoritative move validation, clocks, reconnect/resume, resign, draw offers, and timeouts.
- Online pairing, friend invites, and online tournaments.
- Cloud backup and cross-device sync.
- Secure online conversational AI tutor through a backend. No private AI API key may be embedded in the APK.

## Future enhancements — not required for this offline handoff

- Deeper game review with centipawn-loss and move-quality labels.
- More repertoire branches, annotated model games, and additional practice positions.
- More accessibility options, board themes, and sound preferences.
- Export/import backup format for local records.

## CI verification

Latest source commit: `36e0c6662180a24ee35b387d9469e2794980ed94`

Latest workflow: [Android debug build #114](https://github.com/anotidaishekuvengurwa-del/chess-mastery-academy/actions/runs/50239816044) — passed. The workflow runs `gradle :app:testDebugUnitTest`, builds `app-debug.apk`, and uploads it as a 14-day artifact.

A successful CI run is a development verification gate, not final release approval. Physical-device acceptance remains with the user.
