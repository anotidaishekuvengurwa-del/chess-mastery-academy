package com.chessmastery.academy

import android.content.Context
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/** UCI bridge for the bundled Stockfish executable. Call from a worker thread. */
object StockfishEngine {
    fun bestMove(context: Context, fen: String, elo: Int, moveTimeMs: Int = 700): String? {
        val executable = File(context.applicationInfo.nativeLibraryDir, "libstockfish.so")
        if (!executable.exists()) return null
        return try {
            val process = ProcessBuilder(executable.absolutePath).redirectErrorStream(true).start()
            val writer = BufferedWriter(OutputStreamWriter(process.outputStream))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            fun send(command: String) { writer.write(command); writer.newLine(); writer.flush() }
            send("uci")
            while (reader.readLine()?.trim() != "uciok") { }
            send("setoption name Threads value 2")
            send("setoption name Hash value 48")
            send("setoption name UCI_LimitStrength value true")
            send("setoption name UCI_Elo value ${elo.coerceIn(1320, 3190)}")
            send("isready")
            while (reader.readLine()?.trim() != "readyok") { }
            send("position fen $fen")
            send("go movetime ${moveTimeMs.coerceIn(250, 2500)}")
            var best: String? = null
            while (true) {
                val line = reader.readLine() ?: break
                if (line.startsWith("bestmove ")) {
                    best = line.split(" ").getOrNull(1)?.takeIf { it != "(none)" && it != "0000" }
                    break
                }
            }
            send("quit")
            writer.close(); reader.close(); process.destroy()
            best
        } catch (_: Exception) { null }
    }
}
