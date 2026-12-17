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
    fun bestMove(context: Context, fen: String, elo: Int, moveTimeMs: Int = 700): String? {
        val executable = File(context.applicationInfo.nativeLibraryDir, "libstockfish.so")
        if (!executable.isFile || !executable.canExecute()) return null
        var process: Process? = null
        try {
            process = ProcessBuilder(executable.absolutePath).redirectErrorStream(true).start()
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
            send("setoption name UCI_LimitStrength value true")
            send("setoption name UCI_Elo value ${elo.coerceIn(1320, 3190)}")
            send("isready")
            if (awaitLine(5000) { it.trim() == "readyok" } == null) return null
            send("position fen $fen")
            val thinkMs = moveTimeMs.coerceIn(250, 2500)
            send("go movetime $thinkMs")
            val best = awaitLine((thinkMs + 8000).toLong()) { it.startsWith("bestmove ") }
                ?.split(Regex("\\s+"))?.getOrNull(1)
                ?.takeIf { it != "(none)" && it != "0000" }
            runCatching { send("quit") }
            return best
        } catch (_: Exception) {
            return null
        } finally {
            runCatching { process?.outputStream?.close() }
            process?.destroy()
            if (process?.isAlive == true) process.destroyForcibly()
        }
    }
}
