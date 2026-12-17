package com.chessmastery.academy

data class ChessLesson(
    val title: String,
    val opening: String,
    val level: String,
    val objective: String,
    val keyIdeas: List<String>,
    val moves: String
)

val academyLessons = listOf(
    ChessLesson(
        "Scotch Gambit: rapid development", "White repertoire • Scotch Gambit", "Core",
        "Learn to use quick development and open lines to create practical attacking chances.",
        listOf("Develop pieces before launching an attack.", "Use the open d-file and central space carefully.", "Do not sacrifice material without checking the opponent's defensive resources."),
        "1. e4 e5 2. Nf3 Nc6 3. d4 exd4 4. Bc4"
    ),
    ChessLesson(
        "Italian Game: the Giuoco Piano", "White repertoire • Italian Game", "Core",
        "Build a sound centre and develop the bishop actively.",
        listOf("Control the centre with e4 and d4 when safe.", "Develop the king's bishop to c4.", "Castle early and coordinate rooks."),
        "1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5"
    ),
    ChessLesson(
        "Sicilian Defence: Taimanov setup", "Black repertoire • Sicilian Taimanov", "Core",
        "Understand the flexible ...e6 and ...Nc6 setup against 1.e4.",
        listOf("Challenge White's central pawn with ...c5.", "Develop with ...Nc6 and ...e6.", "Choose ...Qc7, ...Nf6 and ...a6 according to the position."),
        "1. e4 c5 2. Nf3 e6 3. d4 cxd4 4. Nxd4 Nc6"
    ),
    ChessLesson(
        "King's Indian Defence: the fianchetto", "Black repertoire • King's Indian Defence", "Core",
        "Develop the king's bishop on g7 and prepare a counterattack against the centre.",
        listOf("Build with ...Nf6, ...g6 and ...Bg7.", "Castle before beginning a pawn storm.", "Understand when ...e5 or ...c5 challenges White's centre."),
        "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6"
    )
)
