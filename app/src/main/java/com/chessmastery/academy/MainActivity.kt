package com.chessmastery.academy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF527A63)
private val Cream = Color(0xFFE9DDC8)
private val Ink = Color(0xFF18241E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AcademyScreen() } }
    }
}

private fun startingBoard() = listOf(
    "♜","♞","♝","♛","♚","♝","♞","♜",
    "♟","♟","♟","♟","♟","♟","♟","♟",
    "","","","","","","","",
    "","","","","","","","",
    "","","","","","","","",
    "","","","","","","","",
    "♙","♙","♙","♙","♙","♙","♙","♙",
    "♖","♘","♗","♕","♔","♗","♘","♖"
)

@Composable
private fun AcademyScreen() {
    var board by remember { mutableStateOf(startingBoard()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var moveCount by remember { mutableIntStateOf(0) }
    var whiteTurn by remember { mutableStateOf(true) }

    Column(
        Modifier.fillMaxSize().background(Color(0xFFF5F3ED)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("CHESS MASTERY", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Academy", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("♟", fontSize = 38.sp, color = Forest)
        }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("YOUR TRAINING STARTS HERE", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Play. Learn. Improve.", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("A personal home for your chess development.", color = Color.DarkGray, fontSize = 13.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Practice board", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(if (whiteTurn) "White to move" else "Black to move", color = Forest)
            }
            Text("Moves: $moveCount", color = Color.DarkGray)
        }
        Column(Modifier.fillMaxWidth()) {
            repeat(8) { rank ->
                Row(Modifier.fillMaxWidth()) {
                    repeat(8) { file ->
                        val index = rank * 8 + file
                        val piece = board[index]
                        Box(
                            Modifier.weight(1f).aspectRatio(1f)
                                .background(if (selected == index) Color(0xFFE6C45D) else if ((rank + file) % 2 == 0) Cream else Forest)
                                .border(0.4.dp, Color(0x33202A24))
                                .clickable {
                                    if (selected == null) {
                                        val isWhitePiece = piece in listOf("♙","♘","♗","♖","♕","♔")
                                        if (piece.isNotEmpty() && isWhitePiece == whiteTurn) selected = index
                                    } else {
                                        val from = selected!!
                                        if (from != index && board[index].isEmpty()) {
                                            val next = board.toMutableList()
                                            next[index] = next[from]
                                            next[from] = ""
                                            board = next
                                            moveCount++
                                            whiteTurn = !whiteTurn
                                        }
                                        selected = null
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(piece, fontSize = 27.sp, color = if (piece in listOf("♙","♘","♗","♖","♕","♔")) Color.White else Ink)
                        }
                    }
                }
            }
        }
        Text(
            "Early prototype: this board demonstrates the interface and piece selection. Legal chess rules and computer play are not implemented yet.",
            color = Color(0xFF6B6258), fontSize = 11.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { board = startingBoard(); selected = null; moveCount = 0; whiteTurn = true }, modifier = Modifier.weight(1f)) {
                Text("Reset board")
            }
            OutlinedButton(onClick = { selected = null }, modifier = Modifier.weight(1f)) {
                Text("Cancel")
            }
        }
    }
}
