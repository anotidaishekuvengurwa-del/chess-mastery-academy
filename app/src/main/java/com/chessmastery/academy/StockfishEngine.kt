package com.chessmastery.academy

import android.content.Context
import java.io.BufferedWriter
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/** Bounded UCI bridge. Invoke from a worker thread; never blocks the UI indefinitely. */
object StockfishEngine {
    data class Analysis(val bestMove: String?, val evaluation: String, val depth: Int)

    private fun executable(context: Context): File =
        File(context.applicationInfo.nativeLibraryDir, "libstockfish.so")

    fun bestMove(context: Context, fen: String, elo: Int, moveTimeMs: Int = 700): String? {
        return runEngine(context, fen, elo, moveTimeMs)?.bestMove
    }

    fun analyze(context: Context, fen: String, moveTimeMs: Int = 1800): Analysis? =
        runEngine(context, fen, 3190, moveTimeMs)

    private fun runEngine(context: Context, fen: String, elo: Int, moveTimeMs: Int): Analysis? {
        val binary = executable(context)
        if (!binary.isFile || !binary.canExecute()) return null
        var process: Process? = null
        try {
            process = ProcessBuilder(binary.absolutePath).redirectErrorStream(true).start()
            val active = process
            val lines = LinkedBlockingQueue<String>()
            Thread({
                runCatching {
                    InputStreamReader(active.inputStream).buffered().useLines { stream ->
                        stream.forEach { lines.offer(it) }
                    }
                }
                lines.offer("__EOF__")
            }, "stockfish-output").apply { isDaemon = true; start() }
            val writer = BufferedWriter(OutputStreamWriter(active.outputStream))
            fun send(command: String) {
                writer.write(command)
                writer.newLine()
                writer.flush()
            }
            fun awaitLine(timeoutMs: Long, predicate: (String) -> Boolean): String? {
                val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs)
                while (true) {
                    val remaining = deadline - System.nanoTime()
                    if (remaining <= 0) return null
                    val line = lines.poll(remaining, TimeUnit.NANOSECONDS) ?: return null
                    if (line == "__EOF__") return null
                    if (predicate(line)) return line
                }
            }
            send("uci")
            if (awaitLine(5000) { it.trim() == "uciok" } == null) return null
            send("setoption name Threads value 2")
            send("setoption name Hash value 48")
            send("setoption name UCI_LimitStrength value ${if (elo < 3190) "true" else "false"}")
            if (elo < 3190) send("setoption name UCI_Elo value ${elo.coerceIn(1320, 3190)}")
            send("isready")
            if (awaitLine(5000) { it.trim() == "readyok" } == null) return null
            send("position fen $fen")
            val thinkMs = moveTimeMs.coerceIn(250, 5000)
            send("go movetime $thinkMs")
            var score = "Evaluation unavailable"
            var depth = 0
            var best: String? = null
            val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos((thinkMs + 8000).toLong())
            while (System.nanoTime() < deadline) {
                val remaining = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime()).coerceAtLeast(1)
                val line = lines.poll(remaining, TimeUnit.MILLISECONDS) ?: break
                if (line == "__EOF__") break
                if (line.startsWith("info ")) {
                    Regex("""\bdepth (\d+)""").find(line)?.groupValues?.get(1)?.toIntOrNull()?.let { depth = maxOf(depth, it) }
                    val cp = Regex("""\bscore cp (-?\d+)""").find(line)?.groupValues?.get(1)?.toIntOrNull()
                    val mate = Regex("""\bscore mate (-?\d+)""").find(line)?.groupValues?.get(1)?.toIntOrNull()
                    if (mate != null) score = if (mate > 0) "Mate in $mate" else "Mated in ${-mate}"
                    else if (cp != null) score = String.format(java.util.Locale.US, "%+.2f pawns", cp / 100.0)
                }
                if (line.startsWith("bestmove ")) {
                    best = line.split(Regex("\\s+")).getOrNull(1)?.takeIf { it != "(none)" && it != "0000" }
                    break
                }
            }
            runCatching { send("quit") }
            return Analysis(best, score, depth)
        } catch (_: Exception) {
            return null
        } finally {
            runCatching { process?.outputStream?.close() }
            process?.destroy()
            if (process?.isAlive == true) process.destroyForcibly()
        }
    }
}
