# Chess Mastery Academy — Expanded Product Roadmap

## Product principles
- Offline-first: core chess play, lessons, puzzles, tutor reference content, local tournaments and game review must work without a network connection.
- Online is an enhancement: accounts, human multiplayer, online tournaments, cloud sync and richer AI tutor responses require connectivity.
- Never make the offline app dependent on a server for starting or completing a game.

## 1. In-game difficulty
- Allow the player to change Stockfish Elo while a game is in progress.
- Presets: Beginner (1320), Club (1600), Advanced (2000), Expert (2400), plus the fine-grained slider.
- A changed level takes effect on the computer's next move; do not reset the board or game clock.

## 2. Online multiplayer (networked phase)
- Player identity/profile, sign-in and guest practice.
- Quick pairing, rated/casual choice, private invite codes and friend challenges.
- Server-authoritative legal move validation, clocks, reconnect/resume, resign, draw offer/accept and timeout handling.
- Use a realtime backend (Firebase or equivalent) only after selecting and configuring the project credentials, security rules and hosting. Never embed privileged server secrets in the APK.
- Keep local-vs-Stockfish fully playable when signed out or offline.

## 3. Tournaments
- Offline: local round-robin and knockout events against Stockfish, with configurable field size, time control, pairings, standings and saved results.
- Online: server-managed Swiss/round-robin/knockout events, registration, pairing, clocks, standings and fair-play reporting.
- Tournament records must identify whether opponents were engines or human accounts.

## 4. AI tutor
- Offline tutor: curated chess knowledge, opening plans, tactical motifs, endgame principles, guided question prompts and board-position explanations using local rules/engine analysis where available.
- Online tutor: conversational natural-language Q&A and richer multi-step coaching through a secured backend. The mobile app must not contain a private AI API key.
- Tutor modes: explain a position, find candidate moves, ask me questions, opening coach, tactics coach and endgame coach.
- Coaching should explain why a move works, ask the learner to calculate, and adapt explanations to the learner's level.

## 5. Full opening courses
- White: Scotch Gambit and Italian Game.
- Black vs 1.e4: Sicilian Defence — Taimanov.
- Black vs 1.d4: King's Indian Defence.
- Each course: opening move order, plans and pawn structures, common tactical patterns, transition into middlegames, model middlegame plans, typical endgames, annotated model games and practice positions.
- Include repertoire branches and explanations rather than only move lists.

## 6. Further quality features
- Full game review with centipawn-loss estimates and blunder/mistake/inaccuracy/missed-win labels.
- Training plan that targets recurring weaknesses and recommends due puzzles.
- Player profile, local rating history, achievements and statistics.
- Accessibility: board orientation, piece/board themes, sound and clock preferences.
- Data export/backup and privacy controls.

## Delivery gates
1. Complete and verify offline core features and preserve existing saved games.
2. Build tutor lessons, expanded openings, offline tournaments and game review.
3. Configure and test secure online accounts, multiplayer and online tournaments.
4. Release candidate: CI build, install on physical Android devices, offline/online regression tests, performance and security checks.

Online features are not considered implemented until a real backend is configured and end-to-end tested. A UI mockup alone does not count as multiplayer.
