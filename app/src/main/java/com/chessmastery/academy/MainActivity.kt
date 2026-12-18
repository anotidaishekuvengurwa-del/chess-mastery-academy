package com.chessmastery.academy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

private val Forest = Color(0xFF27C781)
private val Cream = Color(0xFFF0EDE3)
private val Ink = Color(0xFFF5F7F5)
private val Page = Color(0xFF0B100E)
private val CardSurface = Color(0xFF17211C)
private val MutedText = Color(0xFF9AA9A0)
private val AccentGold = Color(0xFFE4B85C)
private val DeepSurface = Color(0xFF101914)
private val BoardDark = Color(0xFF477B5C)

internal fun displaySquare(row: Int, col: Int, flipped: Boolean): String {
    require(row in 0..7 && col in 0..7)
    val fileIndex = if (flipped) 7 - col else col
    val rank = if (flipped) row + 1 else 8 - row
    return "${'a' + fileIndex}$rank"
}

internal fun completionPercent(completed: Int, total: Int): Int =
    if (total <= 0) 0 else (completed.coerceIn(0, total) * 100f / total).toInt()

private enum class AcademyTab(val label: String, val icon: String) {
    PLAY("Play", "♟"), LEARN("Learn", "▤"), TUTOR("Tutor", "✧"), PUZZLES("Puzzles", "✦"), TOURNAMENT("Tournament", "🏆"), PROGRESS("Progress", "◷")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Forest, secondary = AccentGold, background = Page, surface = CardSurface, onPrimary = Color(0xFF142016), onBackground = Ink, onSurface = Ink)) { ChessMasteryApp() } }
    }
}

@Composable
private fun ChessMasteryApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("academy_progress", 0) }
    var tab by remember { mutableStateOf(AcademyTab.PLAY) }
    var gamesPlayed by remember { mutableIntStateOf(prefs.getInt("games", 0)) }
    var lessonsCompleted by remember { mutableIntStateOf(prefs.getInt("lessons", 0)) }
    var puzzlesSolved by remember { mutableIntStateOf(prefs.getInt("puzzles", 0)) }
    var selectedLesson by remember { mutableIntStateOf(-1) }
    var lessonDone by remember { mutableStateOf(false) }
    var puzzleIndex by remember { mutableIntStateOf(0) }
    var puzzleAnswered by remember { mutableStateOf(false) }
    var puzzleCorrect by remember { mutableStateOf(false) }
    var replayRecord by remember { mutableStateOf<String?>(null) }
    var settingsOpen by remember { mutableStateOf(false) }
    var profileEditorOpen by remember { mutableStateOf(false) }
    var profileName by remember { mutableStateOf(prefs.getString("player_name", "Player").orEmpty()) }
    var ratingGoal by remember { mutableIntStateOf(prefs.getInt("rating_goal", 1200)) }
    var confirmLocalReset by remember { mutableStateOf(false) }
    var offlineResetVersion by remember { mutableIntStateOf(0) }

    fun saveProgress(games: Int = gamesPlayed, lessons: Int = lessonsCompleted, puzzles: Int = puzzlesSolved) {
        gamesPlayed = games
        lessonsCompleted = lessons
        puzzlesSolved = puzzles
        prefs.edit().putInt("games", games).putInt("lessons", lessons).putInt("puzzles", puzzles).apply()
    }

    Scaffold(
        containerColor = Page,
        bottomBar = {
            NavigationBar(containerColor = DeepSurface, contentColor = Ink) {
                AcademyTab.values().forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item; selectedLesson = -1 },
                        icon = { Text(item.icon, fontSize = 20.sp) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(42.dp).background(Color(0xFF1C3A2B), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("♞", color = Forest, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("CHESS MASTERY", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
                    Text("ACADEMY", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                }
                Surface(color = Color(0xFF1B3025), shape = RoundedCornerShape(50)) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(6.dp).background(Forest, RoundedCornerShape(50)))
                        Text("OFFLINE", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.7.sp)
                    }
                }
                IconButton(onClick = { settingsOpen = true }) {
                    Text("⚙", color = Ink, fontSize = 21.sp)
                }
            }
            HorizontalDivider(color = Color(0xFF202C25), thickness = 1.dp)
            if (tab == AcademyTab.PLAY) {
                LocalPlayerDashboard(profileName, ratingGoal, gamesPlayed, lessonsCompleted, puzzlesSolved, onEditProfile = { profileEditorOpen = true }, onOpenProgress = { tab = AcademyTab.PROGRESS })
            }
            when (tab) {
                AcademyTab.PLAY -> PlayScreen(offlineResetVersion)
                AcademyTab.LEARN -> LearnScreen(
                    selectedLesson, { selectedLesson = it; lessonDone = false },
                    { saveProgress(lessons = lessonsCompleted + 1); lessonDone = true },
                    lessonDone
                )
                AcademyTab.TUTOR -> OfflineTutorScreen()
                AcademyTab.PUZZLES -> PuzzleScreen(
                    puzzleIndex, puzzleAnswered, puzzleCorrect,
                    onAnswer = { correct ->
                        puzzleAnswered = true
                        puzzleCorrect = correct
                        val attempts = prefs.getInt("puzzle_attempts", 0) + 1
                        val themeKey = trainingPuzzles[puzzleIndex].theme.replace(Regex("[^A-Za-z0-9]+"), "_")
                        val themeAttempts = prefs.getInt("theme_attempts_$themeKey", 0) + 1
                        val themeCorrect = prefs.getInt("theme_correct_$themeKey", 0) + if (correct) 1 else 0
                        val solved = prefs.getInt("puzzle_correct", 0) + if (correct) 1 else 0
                        val streak = if (correct) prefs.getInt("puzzle_streak", 0) + 1 else 0
                        val previousSuccesses = prefs.getInt("puzzle_success_$puzzleIndex", 0)
                        val nextSuccesses = if (correct) previousSuccesses + 1 else 0
                        val intervalDays = when (nextSuccesses) { 1 -> 1L; 2 -> 3L; 3 -> 7L; else -> 14L }
                        val due = System.currentTimeMillis() + if (correct) intervalDays * 24L * 60L * 60L * 1000L else 10L * 60L * 1000L
                        prefs.edit().putInt("puzzle_attempts", attempts).putInt("puzzle_correct", solved)
                            .putInt("theme_attempts_$themeKey", themeAttempts).putInt("theme_correct_$themeKey", themeCorrect)
                            .putInt("puzzle_streak", streak).putInt("puzzle_success_$puzzleIndex", nextSuccesses)
                            .putLong("puzzle_due_$puzzleIndex", due).apply()
                        if (correct) saveProgress(puzzles = puzzlesSolved + 1)
                    },
                    onNext = {
                        val now = System.currentTimeMillis()
                        val next = trainingPuzzles.indices.filter { it != puzzleIndex }
                            .minByOrNull { idx ->
                                val due = prefs.getLong("puzzle_due_$idx", 0L)
                                if (due <= now) due else due + 365L * 24L * 60L * 60L * 1000L
                            } ?: ((puzzleIndex + 1) % trainingPuzzles.size)
                        puzzleIndex = next
                        puzzleAnswered = false
                        puzzleCorrect = false
                    }
                )
                AcademyTab.TOURNAMENT -> OfflineTournamentScreen(onResumeFixture = { tab = AcademyTab.PLAY }, onPlayFixture = { round, whiteId, blackId, userColor ->
                    context.getSharedPreferences("academy_games", 0).edit()
                        .putString("current_fen", com.github.bhlangonijr.chesslib.Constants.startStandardFENPosition)
                        .putString("current_moves", "")
                        .remove("last_archived_signature")
                        .putBoolean("computer_enabled", true)
                        .putString("computer_side", if (userColor == "WHITE") "BLACK" else "WHITE")
                        .apply()
                    context.getSharedPreferences("academy_tournament", 0).edit()
                        .putString("active_fixture", round.toString() + "," + whiteId + "," + blackId).apply()
                    tab = AcademyTab.PLAY
                })
                AcademyTab.PROGRESS -> ProgressScreen(gamesPlayed, lessonsCompleted, puzzlesSolved, onReplay = { replayRecord = it })
            }
        }
    }
    if (profileEditorOpen) {
        var draftName by remember(profileEditorOpen) { mutableStateOf(profileName) }
        var draftGoal by remember(profileEditorOpen) { mutableIntStateOf(ratingGoal) }
        AlertDialog(
            onDismissRequest = { profileEditorOpen = false },
            title = { Text("Your player profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("This profile is stored only on this device.", color = MutedText, fontSize = 12.sp)
                    OutlinedTextField(value = draftName, onValueChange = { draftName = it.take(24) }, label = { Text("Display name") }, singleLine = true)
                    Text("Target chess rating: $draftGoal", color = Ink, fontWeight = FontWeight.SemiBold)
                    Slider(value = draftGoal.toFloat(), onValueChange = { draftGoal = (it.toInt() / 100) * 100 }, valueRange = 600f..2400f, steps = 17)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    profileName = draftName.trim().ifBlank { "Player" }
                    ratingGoal = draftGoal
                    prefs.edit().putString("player_name", profileName).putInt("rating_goal", ratingGoal).apply()
                    profileEditorOpen = false
                }) { Text("Save profile") }
            },
            dismissButton = { TextButton(onClick = { profileEditorOpen = false }) { Text("Cancel") } }
        )
    }
    if (settingsOpen) {
        AlertDialog(
            onDismissRequest = { settingsOpen = false },
            title = { Text("Offline app settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chess Mastery Academy works offline. Your games, tournament data, puzzle history and learning statistics are stored locally on this device.")
                    Text("Engine and board controls are available from the Play screen. Lesson and puzzle progress is saved automatically.")
                    Text("Access: no password is required. All learning levels are available offline; progress is saved on this device.", color = MutedText, fontSize = 12.sp)
                    Text("App version: 0.2.0", color = MutedText, fontSize = 12.sp)
                }
            },
            confirmButton = { TextButton(onClick = { settingsOpen = false }) { Text("Close") } },
            dismissButton = { TextButton(onClick = { confirmLocalReset = true }) { Text("Reset local data", color = Color(0xFF9A3D32)) } }
        )
    }
    if (confirmLocalReset) {
        AlertDialog(
            onDismissRequest = { confirmLocalReset = false },
            title = { Text("Reset all offline data?") },
            text = { Text("This permanently clears saved games, the current board, tournament players and results, puzzle review history, and learning statistics on this device. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    context.getSharedPreferences("academy_progress", 0).edit().clear().apply()
                    context.getSharedPreferences("academy_games", 0).edit().clear().apply()
                    context.getSharedPreferences("academy_tournament", 0).edit().clear().apply()
                    offlineResetVersion++
                    gamesPlayed = 0
                    lessonsCompleted = 0
                    puzzlesSolved = 0
                    profileName = "Player"
                    ratingGoal = 1200
                    puzzleIndex = 0
                    puzzleAnswered = false
                    puzzleCorrect = false
                    selectedLesson = -1
                    replayRecord = null
                    confirmLocalReset = false
                    settingsOpen = false
                    tab = AcademyTab.PLAY
                }) { Text("Reset everything", color = Color(0xFF9A3D32)) }
            },
            dismissButton = { TextButton(onClick = { confirmLocalReset = false }) { Text("Cancel") } }
        )
    }
    replayRecord?.let { record ->
        GameReplayDialog(record = record, onDismiss = { replayRecord = null })
    }
}


@Composable
private fun LocalPlayerDashboard(playerName: String, ratingGoal: Int, games: Int, lessons: Int, puzzles: Int, onEditProfile: () -> Unit, onOpenProgress: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("academy_progress", 0) }
    val streak = prefs.getInt("puzzle_streak", 0)
    val attempts = prefs.getInt("puzzle_attempts", 0)
    val correct = prefs.getInt("puzzle_correct", 0)
    val accuracy = if (attempts == 0) 0 else correct * 100 / attempts
    val masteredOpenings = academyLessons.indices.count { prefs.getBoolean("opening_mastered_$it", false) }
    val openingCompletion = completionPercent(masteredOpenings, academyLessons.size)
    val awards = listOf(
        "First steps" to (games + lessons + puzzles > 0),
        "Tactical thinker" to (puzzles >= 10),
        "Dedicated learner" to (lessons >= 5),
        "Game explorer" to (games >= 5),
        "Opening scholar" to (masteredOpenings >= 3)
    )
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF14251B)),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("YOUR TRAINING SPACE", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                        Text("Good to see you,", color = Color(0xFFB7C7BD), fontSize = 13.sp)
                        Text(playerName.ifBlank { "Player" }, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
                        Text("Build better habits. Make stronger moves.", color = Color(0xFFB7C7BD), fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            Modifier.size(58.dp).background(Color(0xFF28543B), RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(playerName.trim().firstOrNull()?.uppercase() ?: "♞", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = onEditProfile, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                            Text("EDIT PROFILE", color = Forest, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().background(Color(0xFF1C3426), RoundedCornerShape(16.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("CURRENT GOAL", color = Color(0xFFB7C7BD), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("Reach $ratingGoal rating", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("♛", color = AccentGold, fontSize = 30.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            DashboardMetric("GAMES PLAYED", games.toString(), Modifier.weight(1f))
            DashboardMetric("LESSONS", lessons.toString(), Modifier.weight(1f))
            DashboardMetric("PUZZLES", puzzles.toString(), Modifier.weight(1f))
        }
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("OPENING MASTERY", color = MutedText, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                        Text("$masteredOpenings of ${academyLessons.size} lessons mastered", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("$openingCompletion%", color = Forest, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
                LinearProgressIndicator(
                    progress = { openingCompletion / 100f },
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    color = Forest,
                    trackColor = Color(0xFF2A3930)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("TACTICAL ACCURACY", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Text(if (attempts == 0) "Start solving puzzles" else "$accuracy% correct", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("CURRENT STREAK", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Text("♨  $streak", color = AccentGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = onOpenProgress, modifier = Modifier.align(Alignment.End)) {
                    Text("VIEW FULL ANALYTICS  →", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ACHIEVEMENTS", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
            Text("${awards.count { it.second }} / ${awards.size} unlocked", color = MutedText, fontSize = 10.sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            awards.forEach { (name, unlocked) ->
                Column(
                    Modifier.weight(1f)
                        .background(if (unlocked) Color(0xFF1C3828) else CardSurface, RoundedCornerShape(13.dp))
                        .padding(vertical = 9.dp, horizontal = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(if (unlocked) "🏅" else "♙", fontSize = 18.sp)
                    Text(name, color = if (unlocked) Forest else MutedText, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                }
            }
        }
    }
}
@Composable
private fun DashboardMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(CardSurface, RoundedCornerShape(12.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun OfflineTournamentScreen(onPlayFixture: (Int, String, String, String) -> Unit, onResumeFixture: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("academy_tournament", 0) }
    var names by remember { mutableStateOf(prefs.getString("players", "You|Rival 1|Rival 2|Rival 3").orEmpty().split("|")) }
    var matches by remember { mutableStateOf(emptyList<TournamentMatch>()) }
    var created by remember { mutableStateOf(prefs.getBoolean("created", false)) }
    LaunchedEffect(Unit) {
        if (created) {
            val entrants = names.mapIndexed { index, name -> TournamentPlayer(index.toString(), name) }
            if (entrants.size >= 2) {
                matches = TournamentManager.restoreResults(TournamentManager.createRoundRobin(entrants), prefs.getString("results", "").orEmpty())
            } else {
                created = false
            }
        }
    }
    fun save(updated: List<TournamentMatch>) {
        matches = updated
        prefs.edit().putString("results", TournamentManager.serializeResults(updated)).apply()
    }
    fun create() {
        val entrants = names.mapIndexed { i, n -> TournamentPlayer(i.toString(), n.trim()) }
        if (entrants.size >= 2 && entrants.all { it.name.isNotBlank() }) {
            names = entrants.map { it.name }
            matches = TournamentManager.restoreResults(TournamentManager.createRoundRobin(entrants), prefs.getString("results", "").orEmpty())
            prefs.edit().putString("players", names.joinToString("|")).putBoolean("created", true).apply()
            created = true
        }
    }
    val players = names.mapIndexed { i, n -> TournamentPlayer(i.toString(), n) }
    var activeFixture by remember { mutableStateOf(prefs.getString("active_fixture", null)) }
    val activeFixtureMatch = TournamentManager.findActiveFixture(matches, activeFixture)
    val invalidActiveFixture = created && matches.isNotEmpty() && !activeFixture.isNullOrBlank() && activeFixtureMatch == null
    val standings = TournamentManager.standings(players, matches)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("OFFLINE COMPETITION", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("Round-robin tournament", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Create a schedule, play your own fixtures against Stockfish, enter other results and track standings.", color = MutedText, fontSize = 12.sp)
        if (!created) {
            Text("PLAYER NAMES", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            names.forEachIndexed { i, name ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { value -> names = names.toMutableList().also { it[i] = value } }, label = { Text("Player " + (i + 1)) }, singleLine = true, modifier = Modifier.weight(1f))
                    TextButton(onClick = { names = names.toMutableList().also { it.removeAt(i) } }, enabled = names.size > 2) { Text("Remove") }
                }
            }
            Button(onClick = { if (names.size < 8) names = names + ("Player " + (names.size + 1)) }, enabled = names.size < 8, modifier = Modifier.fillMaxWidth()) { Text("Add player") }
            Button(onClick = { create() }, enabled = names.size >= 2 && names.all { it.isNotBlank() }, modifier = Modifier.fillMaxWidth()) { Text("Create tournament") }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("FIXTURES", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    // Changing the field invalidates the old pairings and their results.
                    prefs.edit().remove("results").remove("active_fixture").apply()
                    matches = emptyList()
                    created = false
                }, enabled = activeFixture == null) { Text("Change players (resets results)") }
            }
            if (activeFixtureMatch != null) {
                Text("A tournament game is in progress. Finish it before changing players or resetting results.", color = Forest, fontSize = 11.sp)
                Button(onClick = onResumeFixture, modifier = Modifier.fillMaxWidth()) {
                    Text("Resume active tournament game")
                }
            } else if (invalidActiveFixture) {
                Text("The saved tournament-game link no longer matches an unfinished fixture. Your schedule and recorded results are preserved.", color = Color(0xFF9A5B16), fontSize = 11.sp)
                OutlinedButton(onClick = {
                    prefs.edit().remove("active_fixture").apply()
                    activeFixture = null
                }, modifier = Modifier.fillMaxWidth()) { Text("Clear invalid tournament-game link") }
            }
            val completedFixtures = matches.count { it.result != null }
            val totalFixtures = matches.size
            Text("Tournament progress: $completedFixtures / $totalFixtures fixtures completed", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(
                progress = { if (totalFixtures == 0) 0f else completedFixtures.toFloat() / totalFixtures },
                modifier = Modifier.fillMaxWidth(),
                color = Forest
            )
            if (completedFixtures == totalFixtures && totalFixtures > 0) {
                val champion = standings.firstOrNull()
                Card(colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TOURNAMENT COMPLETE", color = Forest, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("Champion: ${champion?.name ?: "—"}", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("${champion?.points ?: 0} points", color = MutedText, fontSize = 12.sp)
                    }
                }
            }
            matches.groupBy { it.round }.toSortedMap().forEach { (round, games) ->
                Card(colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Round " + round, color = Ink, fontWeight = FontWeight.Bold)
                        val byePlayer = players.firstOrNull { player -> games.none { it.whiteId == player.id || it.blackId == player.id } }
                        byePlayer?.let { Text(it.name + " — BYE (+1 point)", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                        games.forEach { game ->
                            val white = names.getOrNull(game.whiteId.toIntOrNull() ?: -1) ?: "White"
                            val black = names.getOrNull(game.blackId.toIntOrNull() ?: -1) ?: "Black"
                            Text(white + " vs " + black, color = Ink, fontSize = 13.sp)
                            if (game.result == null) {
                                val fixtureKey = game.round.toString() + "," + game.whiteId + "," + game.blackId
                                val activeKey = prefs.getString("active_fixture", null)
                                val fixtureInProgress = activeKey == fixtureKey
                                val tournamentBusy = activeKey != null
                                if (fixtureInProgress) {
                                    Text("IN PROGRESS — finish this game to record the result", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                } else if (tournamentBusy) {
                                    Text("Another tournament fixture is in progress.", color = MutedText, fontSize = 11.sp)
                                } else if (game.whiteId == "0" || game.blackId == "0") {
                                    val userColor = if (game.whiteId == "0") "WHITE" else "BLACK"
                                    OutlinedButton(onClick = { onPlayFixture(game.round, game.whiteId, game.blackId, userColor) }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Play as $userColor vs Stockfish")
                                    }
                                }
                                if (!tournamentBusy) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        OutlinedButton(onClick = { save(TournamentManager.recordFixtureResult(matches, game.round, game.whiteId, game.blackId, "WHITE_WIN")) }, modifier = Modifier.weight(1f)) { Text("1–0") }
                                        OutlinedButton(onClick = { save(TournamentManager.recordFixtureResult(matches, game.round, game.whiteId, game.blackId, "DRAW")) }, modifier = Modifier.weight(1f)) { Text("½–½") }
                                        OutlinedButton(onClick = { save(TournamentManager.recordFixtureResult(matches, game.round, game.whiteId, game.blackId, "BLACK_WIN")) }, modifier = Modifier.weight(1f)) { Text("0–1") }
                                    }
                                }
                            } else {
                                Text("Recorded: " + when (game.result) { "WHITE_WIN" -> "1–0"; "BLACK_WIN" -> "0–1"; else -> "½–½" }, color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            Text("STANDINGS", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Card(colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Player                 P  W  D  L  Bye  Pts", color = Forest, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    standings.forEachIndexed { i, row ->
                        Text((i + 1).toString() + ". " + row.name + "   " + row.played + "  " + row.wins + "  " + row.draws + "  " + row.losses + "  " + row.byes + "  " + row.points, color = Ink, fontSize = 12.sp)
                    }
                    Text("Scoring: win 3 • draw 1 • bye 1 • loss 0", color = MutedText, fontSize = 10.sp)
                }
            }
            OutlinedButton(onClick = { prefs.edit().remove("results").apply(); matches = TournamentManager.createRoundRobin(players) }, enabled = activeFixture == null, modifier = Modifier.fillMaxWidth()) { Text("Reset results") }
        }
    }
}

@Composable
private fun PlayScreen(resetVersion: Int) {
    val context = LocalContext.current
    val gamePrefs = remember { context.getSharedPreferences("academy_games", 0) }
    val tournamentPrefs = remember { context.getSharedPreferences("academy_tournament", 0) }
    val activeTournamentFixture = remember { tournamentPrefs.getString("active_fixture", null) }
    val savedFen = remember(resetVersion) { gamePrefs.getString("current_fen", null) }
    val board = remember(resetVersion) { Board().also { if (savedFen != null) runCatching { it.loadFromFen(savedFen) } } }
    var moveLog by remember(resetVersion) { mutableStateOf(gamePrefs.getString("current_moves", "").orEmpty().split("|").filter { it.isNotBlank() }) }
    var revision by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var promotionMoves by remember { mutableStateOf<List<Move>>(emptyList()) }
    var computerEnabled by remember(resetVersion) { mutableStateOf(gamePrefs.getBoolean("computer_enabled", true)) }
    var boardFlipped by remember(resetVersion) { mutableStateOf(gamePrefs.getBoolean("board_flipped", false)) }
    var computerSide by remember(resetVersion) { mutableStateOf(gamePrefs.getString("computer_side", "BLACK").orEmpty()) }
    var computerElo by remember(resetVersion) { mutableIntStateOf(gamePrefs.getInt("computer_elo", 1400).coerceIn(1320, 2400)) }
    var engineThinking by remember { mutableStateOf(false) }
    var engineError by remember { mutableStateOf(false) }
    var analysisText by remember { mutableStateOf<String?>(null) }
    var analysisBusy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val legalMoves = remember(revision) { board.legalMoves() }
    val fen = remember(revision) { board.getFen() }
    val gameOver = remember(revision) { board.isMated() || board.isStaleMate() || board.isDraw() }
    val side = remember(revision) { board.getSideToMove().toString() }
    val legalTargets = remember(revision, selected) {
        if (selected == null) emptySet()
        else legalMoves.filter { it.toString().startsWith(selected!!) }.map { it.toString().substring(2, 4) }.toSet()
    }

    LaunchedEffect(gameOver, revision) {
        if (gameOver && moveLog.isNotEmpty()) {
            val signature = fen + "|" + moveLog.joinToString(" ")
            val result = when {
                board.isMated() -> if (board.getSideToMove().toString() == "WHITE") "Black wins" else "White wins"
                board.isStaleMate() -> "Draw · stalemate"
                board.isDraw() -> "Draw"
                else -> "Completed"
            }
            if (gamePrefs.getString("last_archived_signature", "") != signature) {
                val archive = gamePrefs.getString("saved_games", "").orEmpty()
                val startFen = com.github.bhlangonijr.chesslib.Constants.startStandardFENPosition
                val record = "${System.currentTimeMillis()},${startFen},${fen},${result},${moveLog.joinToString(" ")}"
                gamePrefs.edit()
                    .putString("saved_games", listOf(record, archive).filter { it.isNotBlank() }.take(30).joinToString("\n"))
                    .putString("last_archived_signature", signature)
                    .apply()
                val progress = context.getSharedPreferences("academy_progress", 0)
                progress.edit().putInt("games", progress.getInt("games", 0) + 1).apply()
            }

            // Tournament recording is independent of game-archive deduplication.
            val tournamentPrefs = context.getSharedPreferences("academy_tournament", 0)
            val activeFixture = tournamentPrefs.getString("active_fixture", null)
            if (activeFixture != null) {
                val fixture = activeFixture.split(",")
                if (fixture.size == 3) {
                    val outcome = when {
                        board.isMated() && board.getSideToMove().toString() == "BLACK" -> "WHITE_WIN"
                        board.isMated() && board.getSideToMove().toString() == "WHITE" -> "BLACK_WIN"
                        else -> "DRAW"
                    }
                    val currentPlayers = tournamentPrefs.getString("players", "").orEmpty().split("|")
                    val updated = runCatching {
                        require(currentPlayers.size >= 2 && currentPlayers.all { it.isNotBlank() })
                        val schedule = TournamentManager.createRoundRobin(
                            currentPlayers.mapIndexed { index, name -> TournamentPlayer(index.toString(), name) }
                        )
                        val restored = TournamentManager.restoreResults(schedule, tournamentPrefs.getString("results", "").orEmpty())
                        TournamentManager.recordFixtureResult(restored, fixture[0].toInt(), fixture[1], fixture[2], outcome)
                    }.getOrNull()
                    if (updated != null) {
                        tournamentPrefs.edit()
                            .putString("results", TournamentManager.serializeResults(updated))
                            .remove("active_fixture")
                            .apply()
                    }
                } else {
                    tournamentPrefs.edit().remove("active_fixture").apply()
                }
            }
        }
    }

    LaunchedEffect(revision, computerEnabled, computerSide) {
        if (computerEnabled && side == computerSide && !gameOver && promotionMoves.isEmpty()) {
            engineThinking = true
            val position = fen
            val uci = withContext(Dispatchers.IO) { StockfishEngine.bestMove(context, position, computerElo) }
            val engineMove = legalMoves.firstOrNull { it.toString() == uci }
            if (engineMove != null && board.doMove(engineMove, true)) {
                engineError = false
                moveLog = moveLog + engineMove.toString()
                gamePrefs.edit().putString("current_fen", board.getFen()).putString("current_moves", moveLog.joinToString("|")).apply()
                revision++
            } else {
                engineError = true
            }
            engineThinking = false
        }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("PLAY ARENA  /  OFFLINE", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(if (gameOver) if (board.isMated()) "Checkmate" else "Draw" else "${side} to move", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(if (board.isKingAttacked()) "King is in check" else if (computerEnabled) "You: ${if (computerSide == "BLACK") "White" else "Black"}  •  Stockfish: $computerSide" else "Local two-player game  •  Select a legal destination", color = MutedText, fontSize = 12.sp)
                }
                OutlinedButton(onClick = {
                    board.loadFromFen(com.github.bhlangonijr.chesslib.Constants.startStandardFENPosition)
                    moveLog = emptyList()
                    gamePrefs.edit().putString("current_fen", board.getFen()).putString("current_moves", "").remove("last_archived_signature").apply()
                    selected = null; revision++
                }, enabled = activeTournamentFixture == null) {
                    Text("New game")
                }
            }
        }

        Column(Modifier.fillMaxWidth().aspectRatio(1f)) {
            repeat(8) { row ->
                Row(Modifier.weight(1f)) {
                    repeat(8) { col ->
                        val square = displaySquare(row, col, boardFlipped)
                        val fileIndex = square[0] - 'a'
                        val rank = square.substring(1)
                        val piece = board.getPiece(Square.valueOf(square.uppercase()))
                        val symbol = if (piece == Piece.NONE) "" else piece.getFanSymbol()
                        val isSelected = selected == square
                        val isTarget = square in legalTargets
                        Box(
                            Modifier.weight(1f).fillMaxHeight()
                                .background(when { isSelected -> Color(0xFFE5C35C); (row + col) % 2 == 0 -> Cream; else -> BoardDark })
                                .border(0.35.dp, Color(0x33202A24))
                                .clickable {
                                    if (gameOver || (computerEnabled && side == computerSide) || engineThinking) return@clickable
                                    if (selected == null) {
                                        if (legalMoves.any { it.toString().startsWith(square) }) selected = square
                                    } else {
                                        val candidates = legalMoves.filter {
                                            it.toString().startsWith(selected!!) && it.toString().substring(2, 4) == square
                                        }
                                        val candidate = candidates.firstOrNull()
                                        if (candidates.size > 1 && candidates.any { it.toString().length > 4 }) {
                                            promotionMoves = candidates
                                        } else if (candidate != null && board.doMove(candidate, true)) {
                                            moveLog = moveLog + candidate.toString()
                                            gamePrefs.edit().putString("current_fen", board.getFen()).putString("current_moves", moveLog.joinToString("|")).apply()
                                            revision++
                                            selected = null
                                        } else if (legalMoves.any { it.toString().startsWith(square) }) {
                                            selected = square
                                        } else {
                                            selected = null
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (symbol.isNotEmpty()) Text(symbol, fontSize = 28.sp)
                            if (isTarget && symbol.isEmpty()) Box(Modifier.size(10.dp).background(Color(0x88505A50), RoundedCornerShape(50)))
                            if (col == 0) Text("$rank", Modifier.align(Alignment.TopStart).padding(2.dp), color = if ((row + col) % 2 == 0) Forest else Cream, fontSize = 8.sp)
                            if (row == 7) Text("${'a'+fileIndex}", Modifier.align(Alignment.BottomEnd).padding(2.dp), color = if ((row + col) % 2 == 0) Forest else Cream, fontSize = 8.sp)
                        }
                    }
                }
            }
        }

        if (moveLog.isNotEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = DeepSurface), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("RECENT MOVES", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Text(moveLog.takeLast(8).mapIndexed { i, move -> "${moveLog.size - minOf(moveLog.size, 8) + i + 1}. $move" }.joinToString("   "), color = Ink, fontSize = 11.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val pliesToUndo = if (computerEnabled) minOf(2, moveLog.size) else minOf(1, moveLog.size)
                    if (pliesToUndo > 0 && !engineThinking) {
                        val remainingMoves = moveLog.dropLast(pliesToUndo)
                        board.loadFromFen(com.github.bhlangonijr.chesslib.Constants.startStandardFENPosition)
                        remainingMoves.forEach { uci ->
                            val legal = board.legalMoves().firstOrNull { it.toString() == uci }
                            if (legal != null) board.doMove(legal, true)
                        }
                        moveLog = remainingMoves
                        gamePrefs.edit()
                            .putString("current_fen", board.getFen())
                            .putString("current_moves", remainingMoves.joinToString("|"))
                            .remove("last_archived_signature")
                            .apply()
                        selected = null
                        promotionMoves = emptyList()
                        engineError = false
                        analysisText = null
                        revision++
                    }
                },
                enabled = moveLog.isNotEmpty() && !engineThinking && activeTournamentFixture == null,
                modifier = Modifier.weight(1f)
            ) { Text(if (computerEnabled) "↶ Undo turn" else "↶ Undo move") }
            OutlinedButton(
                onClick = {
                    boardFlipped = !boardFlipped
                    gamePrefs.edit().putBoolean("board_flipped", boardFlipped).apply()
                },
                modifier = Modifier.weight(1f)
            ) { Text(if (boardFlipped) "Show White side" else "Show Black side") }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Play against Stockfish", modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
            Switch(checked = computerEnabled, onCheckedChange = {
                computerEnabled = it
                gamePrefs.edit().putBoolean("computer_enabled", it).apply()
            }, enabled = activeTournamentFixture == null)
        }
        if (activeTournamentFixture != null) {
            Text("Tournament fixture active — finish this game to record its result. New Game and opponent changes are locked.", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        if (computerEnabled) {
            Text("CHOOSE YOUR SIDE", color = MutedText, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = computerSide == "BLACK", onClick = { computerSide = "BLACK"; gamePrefs.edit().putString("computer_side", computerSide).apply() }, label = { Text("♙  Play White", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
                FilterChip(selected = computerSide == "WHITE", onClick = { computerSide = "WHITE"; gamePrefs.edit().putString("computer_side", computerSide).apply() }, label = { Text("♟  Play Black", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
            }
            Text("STOCKFISH PROFILE  •  $computerElo Elo", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Starter" to 1320, "Club" to 1600, "Advanced" to 2000, "Expert" to 2400).forEach { (label, rating) ->
                    FilterChip(
                        selected = computerElo == rating,
                        onClick = {
                            computerElo = rating
                            gamePrefs.edit().putInt("computer_elo", rating).apply()
                        },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
            Slider(value = computerElo.toFloat(), onValueChange = {
                computerElo = it.toInt()
                gamePrefs.edit().putInt("computer_elo", computerElo).apply()
            }, valueRange = 1320f..2400f)
            Text("You can change this during a game. The new strength is used for the computer's next move.", color = Color.DarkGray, fontSize = 10.sp)
        }
        if (engineThinking) Text("Stockfish is thinking…", color = Forest, fontWeight = FontWeight.Bold)
        Button(
            onClick = {
                analysisBusy = true
                analysisText = null
                val position = fen
                scope.launch {
                    val result = withContext(Dispatchers.IO) { StockfishEngine.analyze(context, position) }
                    analysisText = result?.let { "Engine evaluation: ${it.evaluation} • depth ${it.depth} • best move ${it.bestMove ?: "none"}" }
                        ?: "Analysis unavailable. Check that Stockfish is installed correctly."
                    analysisBusy = false
                }
            },
            enabled = !analysisBusy && !engineThinking,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (analysisBusy) "Analysing…" else "Analyse position") }
        analysisText?.let { Text(it, color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
        if (engineError) Text("Stockfish could not start or return a move. Check the installed build and try a new game.", color = Color(0xFF9B4B36), fontSize = 11.sp)
        Text(
            "Legal moves are validated locally. Castling, en passant, promotion and check rules come from the chess rules library.",
            color = Color(0xFF6B6258), fontSize = 10.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                val pliesToUndo = if (computerEnabled) 2 else 1
                var undone = 0
                repeat(pliesToUndo) {
                    if (board.undoMove() != null) {
                        moveLog = moveLog.dropLast(1)
                        undone++
                    }
                }
                if (undone > 0) {
                    gamePrefs.edit().putString("current_fen", board.getFen()).putString("current_moves", moveLog.joinToString("|")).apply()
                    revision++
                    selected = null
                }
            }, enabled = moveLog.isNotEmpty() && !engineThinking, modifier = Modifier.weight(1f)) { Text(if (computerEnabled) "Undo turn" else "Undo") }
            OutlinedButton(onClick = { selected = null }, modifier = Modifier.weight(1f)) { Text("Clear selection") }
        }
        Text("Moves: ${moveLog.size}", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(if (moveLog.isEmpty()) "No moves yet" else moveLog.takeLast(8).joinToString("  "), color = MutedText, fontSize = 10.sp)
        Text("FEN: ${fen.take(48)}…", color = Color.Gray, fontSize = 9.sp)
    }
    if (promotionMoves.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { promotionMoves = emptyList() },
            title = { Text("Choose promotion piece") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    promotionMoves.forEach { move ->
                        TextButton(onClick = {
                            if (board.doMove(move, true)) {
                                moveLog = moveLog + move.toString()
                                gamePrefs.edit().putString("current_fen", board.getFen()).putString("current_moves", moveLog.joinToString("|")).apply()
                                revision++
                                selected = null
                            }
                            promotionMoves = emptyList()
                        }) { Text(move.toString().last().uppercase()) }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun LearnScreen(
    selectedLesson: Int,
    onSelect: (Int) -> Unit,
    onComplete: () -> Unit,
    completed: Boolean
) {
    val achievementPrefs = LocalContext.current.getSharedPreferences("academy_progress", 0)
    var masteryRefresh by remember { mutableIntStateOf(0) }
    var lastOpenedLesson by remember { mutableIntStateOf(achievementPrefs.getInt("last_opening_lesson", -1)) }
    fun openLesson(index: Int) {
        val safeIndex = index.coerceIn(0, academyLessons.lastIndex)
        lastOpenedLesson = safeIndex
        achievementPrefs.edit().putInt("last_opening_lesson", safeIndex).apply()
        onSelect(safeIndex)
    }
    val masteredCount = remember(masteryRefresh) { academyLessons.indices.count { achievementPrefs.getBoolean("opening_mastered_$it", false) } }
    if (selectedLesson >= 0) {
        val lesson = academyLessons[selectedLesson]
        val masteryPercent = completionPercent(masteredCount, academyLessons.size)
        val isMastered = remember(selectedLesson, masteryRefresh) { achievementPrefs.getBoolean("opening_mastered_$selectedLesson", false) }
        var lineStep by remember(selectedLesson) { mutableIntStateOf(0) }
        val lessonBoard = remember(selectedLesson, lineStep) {
            Board().also { position ->
                lesson.uciMoves.take(lineStep).forEach { uci ->
                    val legal = position.legalMoves().firstOrNull { it.toString() == uci }
                    if (legal != null) position.doMove(legal, true)
                }
            }
        }
        Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { onSelect(-1) }) { Text("← Opening library") }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("LESSON ${selectedLesson + 1} OF ${academyLessons.size}", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                Text("${lesson.level.uppercase()}  •  ${if (isMastered) "MASTERED" else "IN PROGRESS"}", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Text("COURSE MASTERY • $masteredCount / ${academyLessons.size} • $masteryPercent%", color = MutedText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { masteryPercent / 100f }, modifier = Modifier.fillMaxWidth(), color = Forest, trackColor = CardSurface)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { openLesson((selectedLesson - 1).coerceAtLeast(0)) }, enabled = selectedLesson > 0, modifier = Modifier.weight(1f)) { Text("← Previous") }
                OutlinedButton(onClick = { openLesson((selectedLesson + 1).coerceAtMost(academyLessons.lastIndex)) }, enabled = selectedLesson < academyLessons.lastIndex, modifier = Modifier.weight(1f)) { Text("Next lesson →") }
            }
            Text(lesson.opening.uppercase(), color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(lesson.title, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(lesson.objective, color = MutedText, fontSize = 15.sp)
            Text("KEY IDEAS", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            lesson.keyIdeas.forEachIndexed { i, idea ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${i+1}.", color = Forest, fontWeight = FontWeight.Bold)
                    Text(idea, color = Ink)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("INTERACTIVE MODEL LINE", color = Forest, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Position after ${lineStep} of ${lesson.uciMoves.size} plies", color = MutedText, fontSize = 11.sp)
                    Column(Modifier.fillMaxWidth().aspectRatio(1f)) {
                        repeat(8) { row ->
                            Row(Modifier.weight(1f)) {
                                repeat(8) { col ->
                                    val square = "${'a' + col}${8 - row}"
                                    val piece = lessonBoard.getPiece(Square.valueOf(square.uppercase()))
                                    Box(
                                        Modifier.weight(1f).fillMaxHeight()
                                            .background(if ((row + col) % 2 == 0) Cream else BoardDark),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (piece != Piece.NONE) Text(piece.getFanSymbol(), fontSize = 25.sp)
                                    }
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { lineStep = 0 }, enabled = lineStep > 0, modifier = Modifier.weight(1f)) { Text("Start") }
                        OutlinedButton(onClick = { lineStep = (lineStep - 1).coerceAtLeast(0) }, enabled = lineStep > 0, modifier = Modifier.weight(1f)) { Text("Previous") }
                        Button(onClick = { lineStep = (lineStep + 1).coerceAtMost(lesson.uciMoves.size) }, enabled = lineStep < lesson.uciMoves.size, modifier = Modifier.weight(1f)) { Text("Next") }
                        OutlinedButton(onClick = { lineStep = lesson.uciMoves.size }, enabled = lineStep < lesson.uciMoves.size, modifier = Modifier.weight(1f)) { Text("End") }
                    }
                    Text("VARIATION SCORECARD", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Text("Main line: ${lesson.moves}", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Replay each move, then explain its purpose: development, centre control, king safety or a concrete threat.", color = MutedText, fontSize = 11.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Opening phase", color = MutedText, fontSize = 10.sp)
                        Text("${lineStep}/${lesson.uciMoves.size} moves explored", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Divider(color = MutedText)
                    Text("OPENING RECALL CHALLENGE", color = Forest, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    val nextMove = lesson.uciMoves.getOrNull(lineStep)
                    val moveChoices = remember(selectedLesson, lineStep) {
                        val legalChoices = lessonBoard.legalMoves().map { it.toString() }
                        (listOfNotNull(nextMove) + legalChoices.filter { it != nextMove }.take(3)).distinct()
                    }
                    var quizChoice by remember(selectedLesson, lineStep) { mutableStateOf<String?>(null) }
                    Text(if (nextMove == null) "You have reached the end of this model line." else "Which move comes next? Choose the correct legal move.")
                    moveChoices.forEach { choice ->
                        OutlinedButton(
                            onClick = { if (quizChoice == null) quizChoice = choice },
                            enabled = quizChoice == null,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(choice) }
                    }
                    if (quizChoice != null) {
                        val correct = quizChoice == nextMove
                        Text(
                            if (correct) "Correct! The move is $nextMove." else "Not quite. The correct move is $nextMove. Review the position, then try again.",
                            color = if (correct) Forest else Color(0xFFB45309),
                            fontWeight = FontWeight.SemiBold
                        )
                        if (correct) {
                            Button(onClick = { lineStep = (lineStep + 1).coerceAtMost(lesson.uciMoves.size) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Play next move")
                            }
                        } else {
                            TextButton(onClick = { quizChoice = null }) { Text("Try again") }
                        }
                    }
                }
            }
            Button(onClick = {
                achievementPrefs.edit().putBoolean("opening_mastered_$selectedLesson", true).apply()
                masteryRefresh++
                onComplete()
            }, enabled = !completed && !isMastered, modifier = Modifier.fillMaxWidth()) {
                Text(if (completed || isMastered) "Opening mastered ✓" else "Complete opening lesson")
            }
            if (isMastered) Text("ACHIEVEMENT UNLOCKED • Opening learner", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        var repertoireSide by remember { mutableStateOf("WHITE") }
        var selectedFamily by remember { mutableStateOf<String?>(null) }
        var openingSearch by remember { mutableStateOf("") }
        var levelFilter by remember { mutableStateOf("ALL") }
        val availableLevels = academyLessons.filter { lesson ->
            if (repertoireSide == "WHITE") lesson.opening.startsWith("White repertoire")
            else lesson.opening.startsWith("Black repertoire")
        }.map { it.level }.distinct().sorted()
        val sideLessons = academyLessons.withIndex().filter { (_, lesson) ->
            val matchesSide = if (repertoireSide == "WHITE") lesson.opening.startsWith("White repertoire")
                else lesson.opening.startsWith("Black repertoire")
            val matchesLevel = levelFilter == "ALL" || lesson.level.equals(levelFilter, ignoreCase = true)
            val query = openingSearch.trim()
            matchesSide && matchesLevel && (query.isBlank() || lesson.title.contains(query, true) ||
                lesson.opening.contains(query, true) || lesson.objective.contains(query, true) ||
                lesson.moves.contains(query, true))
        }
        val families = sideLessons.groupBy { it.value.opening.substringAfter("•").trim() }.toSortedMap()
        val familyLessons = selectedFamily?.let { family -> sideLessons.filter { it.value.opening.substringAfter("•").trim() == family } }.orEmpty()
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Text("Opening laboratory", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Text("LEARNING PATH", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
            LinearProgressIndicator(progress = { if (academyLessons.isEmpty()) 0f else masteredCount.toFloat() / academyLessons.size }, modifier = Modifier.fillMaxWidth(), color = Forest, trackColor = CardSurface)
            Text("Build a repertoire with purpose. Explore opening families, compare your study coverage and drill individual variations.", color = MutedText, fontSize = 13.sp)
            Text("$masteredCount / ${academyLessons.size} openings mastered • achievements are saved on this device", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            if (lastOpenedLesson in academyLessons.indices) {
                val lastLesson = academyLessons[lastOpenedLesson]
                val lastMastered = achievementPrefs.getBoolean("opening_mastered_$lastOpenedLesson", false)
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { openLesson(lastOpenedLesson) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF183B2C)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(if (lastMastered) "CONTINUE REVIEWING" else "PICK UP WHERE YOU LEFT OFF", color = AccentGold, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            Text(lastLesson.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(if (lastMastered) "Previously studied • review this line" else "Lesson ${lastOpenedLesson + 1} • continue your study", color = Color(0xFFC4D2CA), fontSize = 11.sp)
                        }
                        Text("Continue →", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YOUR REPERTOIRE", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${academyLessons.count { it.opening.startsWith("White repertoire") }}", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                            Text("White study lines", color = Color(0xFFC4D2CA), fontSize = 11.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("${academyLessons.count { it.opening.startsWith("Black repertoire") }}", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Black study lines", color = Color(0xFFC4D2CA), fontSize = 11.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("${families.size}", color = AccentGold, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Families shown", color = Color(0xFFC4D2CA), fontSize = 11.sp)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = repertoireSide == "WHITE", onClick = { repertoireSide = "WHITE"; selectedFamily = null; levelFilter = "ALL" }, label = { Text("♙  White") })
                FilterChip(selected = repertoireSide == "BLACK", onClick = { repertoireSide = "BLACK"; selectedFamily = null; levelFilter = "ALL" }, label = { Text("♟  Black") })
            }
            Text("ACCESS LEVEL", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = levelFilter == "ALL", onClick = { levelFilter = "ALL"; selectedFamily = null }, label = { Text("All levels") })
                availableLevels.forEach { level ->
                    FilterChip(
                        selected = levelFilter.equals(level, ignoreCase = true),
                        onClick = { levelFilter = level; selectedFamily = null },
                        label = { Text(level, fontSize = 10.sp) }
                    )
                }
            }
            OutlinedTextField(
                value = openingSearch,
                onValueChange = { openingSearch = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search openings and variations") },
                placeholder = { Text("e.g. Sicilian, Italian, Najdorf…") }
            )
            if (selectedFamily != null) {
                TextButton(onClick = { selectedFamily = null }) { Text("← All ${repertoireSide.lowercase()} openings") }
                Text(selectedFamily.orEmpty(), color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(familyLessons) { _, indexedLesson ->
                        val index = indexedLesson.index
                        val lesson = indexedLesson.value
                        Card(Modifier.fillMaxWidth().clickable { openLesson(index) }, colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(lesson.level.uppercase(), color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(lesson.title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text(lesson.objective, color = MutedText, fontSize = 12.sp)
                                val mastered = achievementPrefs.getBoolean("opening_mastered_$index", false)
                                Text(if (mastered) "✓ MASTERED • Review anytime" else "Not mastered yet • Study this line", color = if (mastered) Forest else MutedText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text("Study this variation →", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(families.entries.toList()) { _, entry ->
                        val family = entry.key
                        val count = entry.value.size
                        Card(Modifier.fillMaxWidth().clickable { selectedFamily = family }, colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(if (repertoireSide == "WHITE") "WHITE REPERTOIRE" else "BLACK REPERTOIRE", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(family, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                val masteredInFamily = entry.value.count { indexed -> achievementPrefs.getBoolean("opening_mastered_${indexed.index}", false) }
                                Text("$count course line(s) and variation(s) • $masteredInFamily mastered", color = MutedText, fontSize = 12.sp)
                                LinearProgressIndicator(
                                    progress = { if (count == 0) 0f else masteredInFamily.toFloat() / count },
                                    modifier = Modifier.fillMaxWidth(), color = Forest
                                )
                                Text("Explore opening →", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

internal data class TrainingPuzzle(val theme: String, val question: String, val options: List<String>, val answer: Int, val explanation: String, val fen: String? = null, val expectedMove: String? = null, val requiresMate: Boolean = false)

internal val trainingPuzzles = listOf(
    TrainingPuzzle("MATE IN ONE", "White to move. Find the forced checkmate.", listOf("Qg7#", "Kf7", "Qf7+"), 0, "Qg7 is checkmate: the queen checks the king on h8, while the white king on f6 protects g7 and covers the escape squares.", "7k/8/5KQ1/8/8/8/8/8 w - - 0 1", "g6g7", true),
    TrainingPuzzle("MATE IN ONE", "White to move. Find the forced checkmate.", listOf("Qg7#", "Qf7+", "Kf7"), 0, "Qg7 is checkmate: the queen gives a diagonal check on h8 and is protected by the king on f6.", "7k/8/5K2/8/6Q1/8/8/8 w - - 0 1", "g4g7", true),
    TrainingPuzzle("KNIGHT FORK", "White to move. Find the knight fork that checks the king and attacks the queen.", emptyList(), 0, "Nd6+ checks the king on e8 while attacking the queen on f7. The check forces a response, giving White time to capture the queen if it remains en prise.", "4k3/5q2/8/1N6/8/8/8/K7 w - - 0 1", "b5d6"),
    TrainingPuzzle("KING SAFETY", "Which is usually the safest way to protect your king in the opening?", listOf("Move the same piece repeatedly", "Castle after developing", "Bring the queen out immediately"), 1, "Castling normally places the king safer and connects the rooks. Always check whether castling is legal and tactically safe."),
    TrainingPuzzle("CALCULATION", "When your opponent makes a move, what should you check first?", listOf("Only your planned attack", "Checks, captures and threats for both sides", "Whether you can move a rook"), 1, "Start by identifying the opponent's threats, then examine forcing moves: checks, captures and threats."),
    TrainingPuzzle("HANGING PIECES", "You notice an opponent's piece is undefended. What is the best first step?", listOf("Capture it immediately without calculating", "Check whether taking it is safe and what happens next", "Ignore it and attack the king"), 1, "An undefended piece may be tactically protected. Calculate the capture, the opponent's forcing replies and the material outcome before taking it."),
    TrainingPuzzle("FORKS", "What makes a knight fork especially dangerous?", listOf("It can attack two or more targets at once", "It always gives checkmate", "It cannot be captured"), 0, "A fork is a double attack. A knight can attack a king and a queen together, forcing the king to respond and potentially losing the queen."),
    TrainingPuzzle("PINS", "In a pin, what is the usual tactical reason a piece cannot safely move?", listOf("It is not allowed to move diagonally", "Moving it exposes a more valuable piece or the king behind it", "It is on the edge of the board"), 1, "A pinned piece is restricted because moving it can expose a higher-value target or leave its king in check."),
    TrainingPuzzle("DEFENCE FIRST", "Your opponent threatens checkmate on the next move. What should take priority?", listOf("Continue your attack regardless", "Find and stop the immediate mating threat", "Trade an unrelated pawn"), 1, "When facing a direct threat, first establish whether it is real and find a forcing defence. An attack that ignores mate usually loses."),
    TrainingPuzzle("CANDIDATE MOVES", "Before choosing a move in a sharp position, what is a sound calculation routine?", listOf("Choose the first legal move you see", "List forcing candidate moves, calculate replies, then compare", "Move quickly to surprise the opponent"), 1, "Generate candidate checks, captures and threats, calculate the opponent's strongest replies, and compare the resulting positions.")
)

@Composable
private fun PuzzleScreen(index: Int, answered: Boolean, correct: Boolean, onAnswer: (Boolean) -> Unit, onNext: () -> Unit) {
    val puzzle = trainingPuzzles[index]
    val progressPrefs = LocalContext.current.getSharedPreferences("academy_progress", 0)
    val totalAttempts = progressPrefs.getInt("puzzle_attempts", 0)
    val totalCorrect = progressPrefs.getInt("puzzle_correct", 0)
    val currentStreak = progressPrefs.getInt("puzzle_streak", 0)
    val overallAccuracy = if (totalAttempts == 0) 0 else totalCorrect * 100 / totalAttempts
    var chosen by remember(index) { mutableIntStateOf(-1) }
    var hintVisible by remember(index) { mutableStateOf(false) }
    val hint = when (puzzle.theme) {
        "MATE IN ONE" -> "Look for a forcing queen move. Check every king escape square and whether the queen is protected."
        "KNIGHT FORK" -> "Look for a knight move that gives check while attacking the queen. The king must respond to check."
        "KING SAFETY" -> "Think about getting the king away from the centre and connecting your rooks."
        "CALCULATION" -> "Start with forcing moves: checks, captures and direct threats."
        "HANGING PIECES" -> "An undefended piece may still be tactically protected. Calculate the reply before capturing."
        "FORKS" -> "A fork attacks two targets at the same time, often with one move."
        "PINS" -> "Ask what valuable piece or king would be exposed if the pinned piece moved."
        "DEFENCE FIRST" -> "Identify the opponent's immediate threat before choosing an attacking move."
        else -> "Compare candidate moves and calculate your opponent's strongest reply."
    }
    Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("TACTICAL TRAINING PATH", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
        val difficulty = when { index < 3 -> "FOUNDATION"; index < 7 -> "DEVELOPING"; else -> "CLUB LEVEL" }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("PUZZLE ${index + 1} OF ${trainingPuzzles.size}", color = MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(difficulty, color = Forest, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        }
        LinearProgressIndicator(progress = { (index + 1).toFloat() / trainingPuzzles.size }, modifier = Modifier.fillMaxWidth(), color = Forest, trackColor = CardSurface)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CardSurface)) { Column(Modifier.padding(10.dp)) { Text("$overallAccuracy%", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold); Text("Accuracy", color = MutedText, fontSize = 10.sp) } }
            Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CardSurface)) { Column(Modifier.padding(10.dp)) { Text("$currentStreak", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold); Text("Current streak", color = MutedText, fontSize = 10.sp) } }
            Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CardSurface)) { Column(Modifier.padding(10.dp)) { Text("$totalCorrect", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold); Text("Solved", color = MutedText, fontSize = 10.sp) } }
        }
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(puzzle.theme, color = Forest, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                Text(when (difficulty) { "FOUNDATION" -> "Build recognition and learn the core pattern."; "DEVELOPING" -> "Calculate forcing replies and compare candidate moves."; else -> "Apply the motif under greater calculation pressure." }, color = MutedText, fontSize = 11.sp)
            }
        }
        Text(puzzle.question, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        if (!answered) {
            TextButton(onClick = { hintVisible = !hintVisible }) { Text(if (hintVisible) "Hide hint" else "Show hint", color = Forest) }
            if (hintVisible) Card(colors = CardDefaults.cardColors(containerColor = CardSurface)) { Text(hint, modifier = Modifier.padding(12.dp), color = MutedText, fontSize = 12.sp) }
        }
        if (puzzle.fen != null && puzzle.expectedMove != null) {
            var selectedSquare by remember(index) { mutableStateOf<String?>(null) }
            val puzzleBoard = remember(index) { Board().also { it.loadFromFen(puzzle.fen) } }
            val legalPuzzleMoves = remember(index) { puzzleBoard.legalMoves() }
            val targets = legalPuzzleMoves.filter { selectedSquare != null && it.toString().startsWith(selectedSquare!!) }
                .map { it.toString().substring(2, 4) }.toSet()
            Text("Tap the piece you want to move, then tap its destination.", color = MutedText, fontSize = 12.sp)
            Column(Modifier.fillMaxWidth().aspectRatio(1f)) {
                repeat(8) { row ->
                    Row(Modifier.weight(1f)) {
                        repeat(8) { col ->
                            val sq = "${'a' + col}${8 - row}"
                            val pc = puzzleBoard.getPiece(Square.valueOf(sq.uppercase()))
                            val active = selectedSquare == sq
                            Box(
                                Modifier.weight(1f).fillMaxHeight()
                                    .background(when { active -> Color(0xFFE5C35C); (row + col) % 2 == 0 -> Cream; else -> BoardDark })
                                    .clickable(enabled = !answered) {
                                        if (selectedSquare == null) {
                                            if (legalPuzzleMoves.any { it.toString().startsWith(sq) }) selectedSquare = sq
                                        } else {
                                            val move = legalPuzzleMoves.firstOrNull {
                                                it.toString().startsWith(selectedSquare!!) && it.toString().substring(2, 4) == sq
                                            }
                                            if (move != null) onAnswer(move.toString() == puzzle.expectedMove)
                                            else if (legalPuzzleMoves.any { it.toString().startsWith(sq) }) selectedSquare = sq
                                            else selectedSquare = null
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (pc != Piece.NONE) Text(pc.getFanSymbol(), fontSize = 28.sp)
                                if (sq in targets && pc == Piece.NONE) Box(Modifier.size(10.dp).background(Color(0x88505A50), RoundedCornerShape(50)))
                            }
                        }
                    }
                }
            }
        } else puzzle.options.forEachIndexed { optionIndex, option ->
            Card(
                Modifier.fillMaxWidth().clickable(enabled = !answered) { chosen = optionIndex },
                colors = CardDefaults.cardColors(containerColor = if (chosen == optionIndex) Color(0xFF263B2B) else CardSurface)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = chosen == optionIndex, onClick = { chosen = optionIndex }, enabled = !answered)
                    Text(option, color = Ink, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        if (puzzle.expectedMove == null) {
            Button(onClick = { if (chosen >= 0) onAnswer(chosen == puzzle.answer) }, enabled = chosen >= 0 && !answered, modifier = Modifier.fillMaxWidth()) {
                Text("Check answer")
            }
        }
        if (answered) {
            Text(if (correct) "Correct! Well done." else "Not quite. Review the idea below.", color = if (correct) Forest else Color(0xFF9B4B36), fontWeight = FontWeight.Bold)
            Text(puzzle.explanation, color = Ink)
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text("Next exercise") }
        }
    }
}

private data class TutorMessage(val fromLearner: Boolean, val text: String)

private fun offlineTutorReply(question: String): String {
    val q = question.lowercase()
    val matchedLesson = academyLessons.firstOrNull { lesson ->
        q.contains(lesson.title.lowercase()) ||
            q.contains(lesson.title.substringBefore(":").lowercase()) ||
            q.contains(lesson.opening.substringAfter("•").trim().lowercase())
    }
    return when {
        "scotch" in q || "gambit" in q ->
            "The Scotch Gambit begins 1.e4 e5 2.Nf3 Nc6 3.d4 exd4 4.Bc4. White prioritises rapid development, king safety and pressure on f7. Do not assume the gambit pawn must be recovered immediately. Which is more useful now: developing another piece or moving the same bishop again?"
        "italian" in q || "giuoco" in q ->
            "The Italian begins 1.e4 e5 2.Nf3 Nc6 3.Bc4. Aim for central control, coordinated development and castling. The bishop eyes f7, but an automatic attack is not always correct. What does castling achieve besides king safety?"
        "taimanov" in q || "sicilian" in q ->
            "The Taimanov starts 1.e4 c5 2.Nf3 e6 3.d4 cxd4 4.Nxd4 Nc6. Black challenges the centre asymmetrically and develops flexibly. Common ideas include ...Qc7, ...Nf6 and ...a6, chosen according to White's setup. Check whether White threatens e5 before selecting a plan."
        "king's indian" in q || "kings indian" in q ->
            "The King's Indian commonly develops ...Nf6, ...g6, ...Bg7 and ...d6, then castles. Black allows White space and later challenges the centre with ...e5 or ...c5 when appropriate. Do not start a pawn storm before development is ready."
        matchedLesson != null ->
            "Let's study ${matchedLesson.title}. Objective: ${matchedLesson.objective}\n\nModel line: ${matchedLesson.moves}\n\n${matchedLesson.keyIdeas.joinToString("\n\n")}\n\nStudy method: replay the line one move at a time. At every move, ask what the move controls, what it threatens, and what changed in the pawn structure. Then try to explain the plan in your own words."
        "middlegame" in q || "middle game" in q ->
            "Use this middlegame checklist: king safety, material balance, opponent threats, worst-placed piece, pawn breaks and open files. Choose a plan that fits the pawn structure. First identify your opponent's most forcing threat."
        "endgame" in q ->
            "Endgame foundations: activate your king, create and support passed pawns, put rooks behind passed pawns, and calculate pawn races precisely. In rook endings, activity can matter more than holding a passive pawn. Should your king remain passive after queens are exchanged?"
        "blunder" in q || "mistake" in q || "hanging" in q ->
            "Pause before every move: what did the opponent's last move attack? Are any of your pieces undefended? What checks, captures and threats will they have after your move? Does your move leave a piece en prise? Calculate their strongest reply, not only your intended line."
        "fork" in q || "pin" in q || "skewer" in q || "tactic" in q ->
            "For tactics, examine checks, captures and threats. A fork attacks multiple targets; a pin restricts a piece because moving it exposes a more valuable target or king; a skewer attacks a valuable piece that may move and expose another behind it. Calculate the opponent's best defence."
        "castle" in q || "king safety" in q ->
            "Castling usually improves king safety and connects rooks, but it is not automatic. Check whether the king's route and destination are safe, whether the centre is opening, and whether castling enters an attack."
        "calculate" in q || "candidate" in q ->
            "List two or three candidate moves. Prioritise checks, captures and threats. Calculate the opponent's strongest reply, continue until the position becomes quiet, then evaluate the result. Avoid calculating only the line you hope they choose."
        "opening" in q || "repertoire" in q ->
            "The repertoire now covers a wider range of White and Black systems. Ask about a named opening or variation to receive its model line, objective and guidance for the opening, middlegame and endgame. Learn why each move is played rather than memorising moves alone."
        else ->
            "I can coach your openings, tactics, calculation, king safety, middlegames, endgames and blunder prevention. Tell me the position, whose turn it is, and what move you are considering. A good first question in any position is: what changed after the opponent's last move, and what are they threatening?"
    }
}

@Composable
private fun OfflineTutorScreen() {
    var question by remember { mutableStateOf("") }
    var coachMode by remember { mutableStateOf("GUIDED") }
    var coachFocus by remember { mutableStateOf("ALL-ROUND") }
    var messages by remember {
        mutableStateOf(listOf(TutorMessage(false, "Welcome to your offline chess coach. Ask about the expanded White and Black opening library, named variations, tactics, calculation, middlegames, endgames or blunder prevention. I will guide your thinking with questions as well as explanations. This guided tutor uses built-in coaching material and works without internet.")))
    }
    val suggestions = when (coachFocus) {
        "OPENINGS" -> listOf("How do I play the Scotch Gambit?", "Explain the Italian Game", "Teach me the Sicilian Taimanov", "How should I build a repertoire?")
        "TACTICS" -> listOf("How do I stop blundering?", "Explain knight forks", "How do pins work?", "How should I calculate forcing moves?")
        "ENDGAMES" -> listOf("Teach me rook endgames", "How do I activate my king?", "Explain passed pawns", "How do I win king and pawn endings?")
        else -> listOf("How do I play the Scotch Gambit?", "How do I stop blundering?", "Explain middlegame planning", "Teach me rook endgames")
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("YOUR CHESS COACH", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("Ask. Calculate. Understand.", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Offline guided tutor • Available without internet", color = MutedText, fontSize = 11.sp)
        Text("COACHING STYLE", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = coachMode == "GUIDED", onClick = { coachMode = "GUIDED" }, label = { Text("Guided coach") }, modifier = Modifier.weight(1f))
            FilterChip(selected = coachMode == "QUICK", onClick = { coachMode = "QUICK" }, label = { Text("Quick tips") }, modifier = Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("ALL-ROUND", "OPENINGS", "TACTICS", "ENDGAMES").forEach { focus ->
                FilterChip(selected = coachFocus == focus, onClick = { coachFocus = focus }, label = { Text(focus.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 9.sp) })
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            messages.forEach { message ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (message.fromLearner) Color(0xFF263B2B) else CardSurface)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(if (message.fromLearner) "YOU" else "CHESS COACH", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(message.text, color = Ink, fontSize = 13.sp)
                    }
                }
            }
        }
        Text("TRY ASKING", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            suggestions.chunked(2).forEach { chipRow ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    chipRow.forEach { prompt -> AssistChip(onClick = { question = prompt }, label = { Text(prompt, fontSize = 10.sp) }) }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = question, onValueChange = { question = it }, modifier = Modifier.weight(1f), placeholder = { Text("Ask your chess question…") }, maxLines = 3)
            Button(onClick = {
                val asked = question.trim()
                if (asked.isNotEmpty()) {
                    messages = messages + TutorMessage(true, asked) + TutorMessage(false, if (coachMode == "QUICK") offlineTutorReply(asked).take(420).let { if (it.length == 420) it.substringBeforeLast(" ") + "…" else it } else offlineTutorReply(asked))
                    question = ""
                }
            }, enabled = question.isNotBlank()) { Text("Ask") }
        }
    }
}

@Composable
private fun ProgressScreen(games: Int, lessons: Int, puzzles: Int, onReplay: (String) -> Unit) {
    val context = LocalContext.current
    val progressPrefs = remember { context.getSharedPreferences("academy_progress", 0) }
    val gamePrefs = remember { context.getSharedPreferences("academy_games", 0) }
    val displayedGames = progressPrefs.getInt("games", games)
    val masteredOpenings = academyLessons.indices.count { progressPrefs.getBoolean("opening_mastered_$it", false) }
    val openingCompletion = completionPercent(masteredOpenings, academyLessons.size)
    val attempts = progressPrefs.getInt("puzzle_attempts", 0)
    val correct = progressPrefs.getInt("puzzle_correct", 0)
    val streak = progressPrefs.getInt("puzzle_streak", 0)
    val accuracy = if (attempts == 0) 0 else correct * 100 / attempts
    val themeStats = trainingPuzzles.map { it.theme }.distinct().map { theme ->
        val key = theme.replace(Regex("[^A-Za-z0-9]+"), "_")
        val tried = progressPrefs.getInt("theme_attempts_$key", 0)
        val solved = progressPrefs.getInt("theme_correct_$key", 0)
        Triple(theme, tried, if (tried == 0) 0 else solved * 100 / tried)
    }
    val allRecords = remember { gamePrefs.getString("saved_games", "").orEmpty().lines().filter { it.isNotBlank() } }
    var statsPeriod by remember { mutableStateOf("All") }
    val records = remember(allRecords, statsPeriod) {
        val days = when (statsPeriod) { "7D" -> 7; "30D" -> 30; "90D" -> 90; "1Y" -> 365; else -> 0 }
        if (days == 0) allRecords else {
            val cutoff = System.currentTimeMillis() - days.toLong() * 24L * 60L * 60L * 1000L
            allRecords.filter { record ->
                val timestamp = record.substringBefore(",").toLongOrNull()
                timestamp != null && timestamp >= cutoff
            }
        }
    }
    var archiveQuery by remember { mutableStateOf("") }
    var oldestFirst by remember { mutableStateOf(false) }
    var archiveResultFilter by remember { mutableStateOf("All") }
    val orderedArchiveEntries = records.mapIndexed { originalIndex, record -> originalIndex to record }
        .let { entries -> if (oldestFirst) entries.reversed() else entries }
    val filteredRecords = orderedArchiveEntries.filter { (_, record) ->
        val fields = record.split(",", limit = 5)
        val result = if (fields.size >= 5) fields.getOrNull(3).orEmpty() else "Legacy game"
        record.contains(archiveQuery, ignoreCase = true) && when (archiveResultFilter) {
            "Draws" -> result.contains("draw", ignoreCase = true)
            "Decisive" -> result.contains("wins", ignoreCase = true)
            else -> true
        }
    }
    val outcomes = remember(records) {
        records.mapNotNull { record ->
            val fields = record.split(",", limit = 5)
            if (fields.size >= 5) fields[3] else null
        }
    }
    val whiteWins = outcomes.count { it.equals("White wins", ignoreCase = true) }
    val blackWins = outcomes.count { it.equals("Black wins", ignoreCase = true) }
    val draws = outcomes.count { "draw" in it.lowercase() }
    val totalArchivedMoves = remember(records) {
        records.sumOf { record ->
            val fields = record.split(",", limit = 5)
            val moveText = if (fields.size >= 5) fields[4] else fields.getOrNull(2).orEmpty()
            moveText.split(Regex("\\s+")).count { it.isNotBlank() }
        }
    }
    val openingInsights = remember(records) {
        records.mapNotNull { record ->
            val fields = record.split(",", limit = 5)
            if (fields.size < 5) return@mapNotNull null
            val moves = fields[4].split(Regex("\\s+")).filter { it.isNotBlank() }
            val first = moves.firstOrNull() ?: return@mapNotNull null
            val family = when (first.take(4)) {
                "e2e4" -> "King's Pawn"
                "d2d4" -> "Queen's Pawn"
                "c2c4" -> "English Opening"
                "g1f3" -> "Réti / Flank"
                "b2b3" -> "Larsen's Opening"
                "f2f4" -> "Bird's Opening"
                else -> "Other first moves"
            }
            val result = fields[3]
            Triple(family, result, moves.size)
        }.groupBy { it.first }.mapValues { (_, games) ->
            val white = games.count { it.second.equals("White wins", true) }
            val black = games.count { it.second.equals("Black wins", true) }
            val drawsForOpening = games.count { "draw" in it.second.lowercase() }
            val decisive = white + black
            OpeningInsight(games.size, white, black, drawsForOpening, games.sumOf { it.third } / games.size,
                if (decisive == 0) 0 else white * 100 / decisive)
        }.toList().sortedByDescending { it.second.games }
    }

    Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Performance centre", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("YOUR TRAINING SCORECARD", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("OVERVIEW", "OPENINGS", "TACTICS", "STRATEGY").forEachIndexed { index, label ->
                Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(10.dp)) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(listOf("◉", "♙", "✦", "♜")[index], color = Forest, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(label, color = MutedText, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        Text("A clear view of your training habits, game outcomes and tactical consistency.", color = MutedText, fontSize = 13.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("7D", "30D", "90D", "1Y", "All").forEach { period ->
                FilterChip(
                    selected = statsPeriod == period,
                    onClick = { statsPeriod = period },
                    label = { Text(period, fontSize = 10.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Text(if (statsPeriod == "All") "ALL-TIME PERFORMANCE" else "PERFORMANCE • $statsPeriod", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        Text("Game results follow the selected period. Puzzle accuracy, streaks and opening mastery are all-time totals.", color = MutedText, fontSize = 10.sp)
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("OPENING COURSE COMPLETION", color = MutedText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("$masteredOpenings / ${academyLessons.size} • $openingCompletion%", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(progress = { openingCompletion / 100f }, modifier = Modifier.fillMaxWidth(), color = Forest, trackColor = DeepSurface)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProgressCard("Games", records.size, Modifier.weight(1f))
            ProgressCard("Lessons", lessons, Modifier.weight(1f))
            ProgressCard("Puzzles", puzzles, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProgressCard("Accuracy %", accuracy, Modifier.weight(1f))
            ProgressCard("Current streak", streak, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProgressCard("White wins", whiteWins, Modifier.weight(1f))
            ProgressCard("Black wins", blackWins, Modifier.weight(1f))
            ProgressCard("Draws", draws, Modifier.weight(1f))
        }
        Text("Results are shown by winning colour because games may be played with either side.", color = Color.DarkGray, fontSize = 10.sp)
        Text("Spaced review: successful puzzles return after 1, 3, 7 and then 14 days; missed puzzles return after 10 minutes.", color = Color.DarkGray, fontSize = 11.sp)
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ACHIEVEMENTS", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        val awards = listOf(Triple("First game", "Complete one game", displayedGames >= 1), Triple("Opening student", "Complete five lessons", lessons >= 5), Triple("Tactics starter", "Solve ten puzzles", puzzles >= 10), Triple("Puzzle streak", "Build a three-puzzle streak", streak >= 3), Triple("Regular player", "Archive five games", records.size >= 5))
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                awards.forEach { (name, description, unlocked) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (unlocked) "🏅" else "🔒", fontSize = 20.sp)
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(description, color = MutedText, fontSize = 10.sp)
                        }
                        Text(if (unlocked) "UNLOCKED" else "LOCKED", color = if (unlocked) Forest else MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Text("Training plan", color = Forest, fontWeight = FontWeight.Bold)
                Text("1. Study one opening lesson.", color = Ink)
                Text("2. Solve a few tactical exercises.", color = Ink)
                Text("3. Play a slow game and review your decisions.", color = Ink)
                Text("4. Repeat regularly and track your improvement.", color = Ink)
            }
        }
        Text("TACTICAL PERFORMANCE  /  BY THEME", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        Text("Accuracy is calculated separately for each puzzle theme. Unattempted themes are not graded.", color = MutedText, fontSize = 11.sp)
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                themeStats.forEach { (theme, tried, themeAccuracy) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(theme, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(if (tried == 0) "Not attempted" else "$themeAccuracy% • $tried tries", color = if (tried == 0) MutedText else Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        LinearProgressIndicator(progress = { if (tried == 0) 0f else themeAccuracy / 100f }, modifier = Modifier.fillMaxWidth(), color = Forest)
                    }
                }
            }
        }
        Text("OPENING PERFORMANCE  /  REPERTOIRE INSIGHTS", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        Text("Each card groups archived games by the first recorded White move. Use the sample size and result split as a starting point for reviewing your opening choices.", color = MutedText, fontSize = 11.sp)
        Text("Opening families are inferred from the first recorded White move. Results are reported by winning colour, not assumed to be your personal win rate.", color = MutedText, fontSize = 11.sp)
        if (openingInsights.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Your opening map is waiting", color = Ink, fontWeight = FontWeight.Bold)
                    Text("Finish and archive games to reveal your most-used first moves, result patterns and average game length.", color = MutedText, fontSize = 12.sp)
                }
            }
        } else {
            openingInsights.forEach { (family, insight) ->
                Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(family, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("${insight.games} archived game(s) • ${insight.averagePlies} half-moves average", color = MutedText, fontSize = 11.sp)
                            }
                            Text("${insight.whiteWinShare}% White wins*", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Row(Modifier.fillMaxWidth().height(9.dp).background(Color(0xFFE9EDE9), RoundedCornerShape(20.dp))) {
                            if (insight.whiteWins > 0) Box(Modifier.weight(insight.whiteWins.toFloat()).fillMaxHeight().background(Color(0xFF16845D)))
                            if (insight.draws > 0) Box(Modifier.weight(insight.draws.toFloat()).fillMaxHeight().background(AccentGold))
                            if (insight.blackWins > 0) Box(Modifier.weight(insight.blackWins.toFloat()).fillMaxHeight().background(Color(0xFFCB655C)))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("♙ ${insight.whiteWins} White", color = Forest, fontSize = 10.sp)
                            Text("½ ${insight.draws} Draws", color = Color(0xFF9A7429), fontSize = 10.sp)
                            Text("♟ ${insight.blackWins} Black", color = Color(0xFFB14E48), fontSize = 10.sp)
                        }
                    }
                }
            }
            Text("*White-win share is descriptive only; the app does not yet record which colour you played.", color = MutedText, fontSize = 10.sp)
        }

        Text("STRATEGY REVIEW  /  NEXT TRAINING PRIORITIES", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        Card(colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("YOUR POST-GAME CHECKLIST", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("1. Identify the first move where the evaluation or plan changed.", color = MutedText, fontSize = 11.sp)
                Text("2. Check whether you responded to your opponent’s threat before starting your own plan.", color = MutedText, fontSize = 11.sp)
                Text("3. Review king safety, loose pieces, pawn breaks and piece activity.", color = MutedText, fontSize = 11.sp)
                Text("4. Turn one recurring mistake into a focused lesson or puzzle theme.", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text("GAME HISTORY  /  RECENT", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
        if (records.isEmpty()) {
            Text("Completed games appear here when you start a new game.", color = Color.DarkGray, fontSize = 12.sp)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Decisive", "Draws").forEach { filter ->
                    FilterChip(selected = archiveResultFilter == filter, onClick = { archiveResultFilter = filter }, label = { Text(filter) })
                }
            }
            TextButton(onClick = { oldestFirst = !oldestFirst }) {
                Text(if (oldestFirst) "Showing oldest first • Change order" else "Showing newest first • Change order", color = Forest)
            }
            if (archiveQuery.isNotBlank() || archiveResultFilter != "All" || oldestFirst) {
                TextButton(onClick = {
                    archiveQuery = ""
                    archiveResultFilter = "All"
                    oldestFirst = false
                }) { Text("Clear archive filters and sorting", color = Forest) }
            }
            OutlinedTextField(
                value = archiveQuery,
                onValueChange = { archiveQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search archived games") },
                placeholder = { Text("Search result or move notation") }
            )
            if (filteredRecords.isEmpty()) {
                Text("No archived games match your search.", color = Color.DarkGray, fontSize = 12.sp)
            }
            filteredRecords.take(10).forEach { (originalIndex, record) ->
                val parts = record.split(",", limit = 5)
                val time = parts.getOrNull(0)?.toLongOrNull()
                val isV2 = parts.size >= 5
                val finalFen = if (isV2) parts.getOrNull(2).orEmpty() else parts.getOrNull(1).orEmpty()
                val result = if (isV2) parts.getOrNull(3).orEmpty() else "Legacy game"
                val moves = if (isV2) parts.getOrNull(4).orEmpty() else parts.getOrNull(2).orEmpty()
                Card(colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Game ${records.size - originalIndex}" + (time?.let { " • " + java.text.DateFormat.getDateTimeInstance().format(java.util.Date(it)) } ?: ""), color = Ink, fontWeight = FontWeight.Bold)
                        Text(result, color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (moves.isBlank()) "No moves recorded" else moves, color = Color.DarkGray, fontSize = 11.sp)
                        Text("Final FEN: " + finalFen.take(42) + "…", color = Color.Gray, fontSize = 9.sp)
                        TextButton(onClick = { onReplay(record) }) { Text("Replay game →", color = Forest) }
                    }
                }
            }
        }
    }
}

private data class OpeningInsight(
    val games: Int,
    val whiteWins: Int,
    val blackWins: Int,
    val draws: Int,
    val averagePlies: Int,
    val whiteWinShare: Int
)

@Composable
private fun ProgressCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value.toString(), color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = Color.DarkGray, fontSize = 11.sp)
        }
    }
}


@Composable
private fun GameReplayDialog(record: String, onDismiss: () -> Unit) {
    val parts = record.split(",", limit = 5)
    val isV2 = parts.size >= 5
    val startFen = if (isV2) parts.getOrNull(1).orEmpty() else com.github.bhlangonijr.chesslib.Constants.startStandardFENPosition
    val result = if (isV2) parts.getOrNull(3).orEmpty() else "Legacy game"
    val moveText = if (isV2) parts.getOrNull(4).orEmpty() else parts.getOrNull(2).orEmpty()
    val moveList = remember(record) { moveText.split(Regex("\\s+")).filter { it.isNotBlank() } }
    var ply by remember(record) { mutableIntStateOf(0) }
    val replayState = remember(record, ply) {
        val position = Board()
        var error: String? = null
        if (runCatching { position.loadFromFen(startFen) }.isFailure) {
            error = "The saved starting position is invalid."
        } else {
            for (uci in moveList.take(ply)) {
                val legal = position.legalMoves().firstOrNull { it.toString() == uci }
                if (legal == null) {
                    error = "Replay stopped: saved move $uci is not legal in this position."
                    break
                }
                position.doMove(legal, true)
            }
        }
        position to error
    }
    val replayBoard = replayState.first
    val replayError = replayState.second
    val date = parts.getOrNull(0)?.toLongOrNull()?.let {
        java.text.DateFormat.getDateTimeInstance().format(java.util.Date(it))
    } ?: "Saved game"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentFen = replayBoard.getFen()
    var analysisBusy by remember(record) { mutableStateOf(false) }
    var analysisText by remember(record) { mutableStateOf<String?>(null) }
    var analysisFen by remember(record) { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Game replay") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(date, color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(result, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Move $ply of ${moveList.size}", color = MutedText, fontSize = 12.sp)
                replayError?.let { Text(it, color = Color(0xFF9A5B16), fontSize = 11.sp) }
                Column(Modifier.fillMaxWidth().aspectRatio(1f)) {
                    repeat(8) { row ->
                        Row(Modifier.weight(1f)) {
                            repeat(8) { col ->
                                val square = "${'a' + col}${8 - row}"
                                val piece = replayBoard.getPiece(Square.valueOf(square.uppercase()))
                                Box(
                                    Modifier.weight(1f).fillMaxHeight()
                                        .background(if ((row + col) % 2 == 0) Cream else BoardDark),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (piece != Piece.NONE) Text(piece.getFanSymbol(), fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { ply = 0 }, enabled = ply > 0, modifier = Modifier.weight(1f)) { Text("Start") }
                    OutlinedButton(onClick = { ply = (ply - 1).coerceAtLeast(0) }, enabled = ply > 0, modifier = Modifier.weight(1f)) { Text("Previous") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { ply = (ply + 1).coerceAtMost(moveList.size) }, enabled = ply < moveList.size && replayError == null, modifier = Modifier.weight(1f)) { Text("Next") }
                    OutlinedButton(onClick = { ply = moveList.size }, enabled = ply < moveList.size && replayError == null, modifier = Modifier.weight(1f)) { Text("End") }
                }
                Text(if (ply == 0) "Starting position" else "Last move: ${moveList[ply - 1]}", color = MutedText, fontSize = 11.sp)
                Button(
                    onClick = {
                        analysisBusy = true
                        analysisText = null
                        analysisFen = currentFen
                        val positionFen = currentFen
                        scope.launch {
                            val resultAnalysis = withContext(Dispatchers.IO) {
                                StockfishEngine.analyze(context, positionFen, 900)
                            }
                            if (analysisFen == positionFen) {
                                analysisText = resultAnalysis?.let {
                                    "Evaluation: ${it.evaluation} • depth ${it.depth} • best move: ${it.bestMove ?: "none"}"
                                } ?: "Stockfish analysis is unavailable in this build."
                                analysisBusy = false
                            }
                        }
                    },
                    enabled = !analysisBusy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (analysisBusy) "Analysing position…" else "Analyse this position") }
                if (analysisFen == currentFen) {
                    analysisText?.let { Text(it, color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
