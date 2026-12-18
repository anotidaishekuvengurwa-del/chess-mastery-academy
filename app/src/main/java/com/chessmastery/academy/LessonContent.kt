package com.chessmastery.academy

data class ChessLesson(
    val title: String,
    val opening: String,
    val level: String,
    val objective: String,
    val keyIdeas: List<String>,
    val moves: String,
    val uciMoves: List<String>
)

val academyLessons = listOf(
    ChessLesson(
        "Scotch Gambit: rapid development", "White repertoire • Scotch Gambit", "Core",
        "Learn to use quick development and open lines to create practical attacking chances.",
        listOf(
            "OPENING: Develop pieces before launching an attack. Use the open d-file and central space carefully. Do not sacrifice material without checking defensive resources.",
            "MIDDLEGAME: If Black consolidates, improve your worst-placed piece, pressure the central squares and use open lines for rooks. Look for kingside pressure only when development supports it.",
            "ENDGAME: If queens are exchanged, reassess the gambit material. Activate the king, target weak pawns and use open files; do not keep attacking as if the queens were still on the board."
        ),
        "1. e4 e5 2. Nf3 Nc6 3. d4 exd4 4. Bc4",
        listOf("e2e4", "e7e5", "g1f3", "b8c6", "d2d4", "e5d4", "f1c4")
    ),
    ChessLesson(
        "Italian Game: the Giuoco Piano", "White repertoire • Italian Game", "Core",
        "Build a sound centre and develop the bishop actively.",
        listOf(
            "OPENING: Control the centre with e4 and d4 when safe, develop the king's bishop to c4, castle and coordinate rooks.",
            "MIDDLEGAME: In quiet Giuoco Piano structures, prepare c3 and d4 when tactically sound. If the centre is closed, consider a prepared kingside expansion; avoid premature pawn pushes.",
            "ENDGAME: Use central control to activate the king and create a passed pawn. Bishops often benefit from open diagonals; knights can be strong in blocked structures."
        ),
        "1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5",
        listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5")
    ),
    ChessLesson(
        "Sicilian Defence: Taimanov setup", "Black repertoire • Sicilian Taimanov", "Core",
        "Understand the flexible ...e6 and ...Nc6 setup against 1.e4.",
        listOf(
            "OPENING: Challenge White's central pawn with ...c5, develop with ...Nc6 and ...e6, and choose ...Qc7, ...Nf6 and ...a6 according to the position.",
            "MIDDLEGAME: Use pressure against d4 and the half-open c-file. Coordinate pieces before choosing ...d5 or a kingside initiative; calculate whether White can exploit d6 or e6.",
            "ENDGAME: The Sicilian often leaves an asymmetrical pawn structure. Use the c-file, create queenside majorities or targets, and activate the king before pushing passed pawns."
        ),
        "1. e4 c5 2. Nf3 e6 3. d4 cxd4 4. Nxd4 Nc6",
        listOf("e2e4", "c7c5", "g1f3", "e7e6", "d2d4", "c5d4", "f3d4", "b8c6")
    ),
    ChessLesson(
        "King's Indian Defence: the fianchetto", "Black repertoire • King's Indian Defence", "Core",
        "Develop the king's bishop on g7 and prepare a counterattack against the centre.",
        listOf(
            "OPENING: Build with ...Nf6, ...g6 and ...Bg7. Castle before beginning a pawn storm. Understand when ...e5 or ...c5 challenges White's centre.",
            "MIDDLEGAME: In many King's Indian structures, Black seeks ...f5 and kingside play while White may expand on the queenside. The correct plan depends on the centre; calculate pawn breaks before committing.",
            "ENDGAME: If the attack fades and queens are exchanged, switch plans. Challenge White's space, improve the king and seek weak pawns rather than continuing an unsupported attack."
        ),
        "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6",
        listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6")
    )
)
