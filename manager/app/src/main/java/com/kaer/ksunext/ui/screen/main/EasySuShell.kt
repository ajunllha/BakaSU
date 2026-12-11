package com.kaer.ksunext.ui.screen.main

import android.content.Context
import com.topjohnwu.superuser.Shell
import java.io.File

/** EasySU shell helper: root via ksud debug su / su, plain sh fallback. */
object EasySuShell {
    @Volatile private var cachedRoot: Boolean? = null

    fun quote(value: String): String = "'" + value.replace("'", "'\"'\"'") + "'"

    private fun ksudPath(context: Context): String? {
        val f = File(context.applicationInfo.nativeLibraryDir, "libksud.so")
        return if (f.isFile) f.absolutePath else null
    }

    fun isRoot(context: Context): Boolean {
        cachedRoot?.let { return it }
        val result = runCatching {
            val ksud = ksudPath(context)
            val shell = try {
                if (ksud != null) Shell.Builder.create().build(ksud, "debug", "su")
                else Shell.Builder.create().build("su")
            } catch (e: Throwable) {
                try {
                    Shell.Builder.create().build("su")
                } catch (e2: Throwable) {
                    Shell.Builder.create().build("sh")
                }
            }
            shell.use { it.isRoot }
        }.getOrDefault(false)
        cachedRoot = result
        return result
    }

    /** Start an interactive shell process (root if available, else sh). */
    fun startInteractive(context: Context): Process {
        val candidates = mutableListOf<List<String>>()
        if (isRoot(context)) {
            ksudPath(context)?.let { candidates.add(listOf(it, "debug", "su")) }
            candidates.add(listOf("su"))
        }
        candidates.add(listOf("sh"))
        var last: Throwable? = null
        for (cmd in candidates) {
            try {
                return ProcessBuilder(cmd).redirectErrorStream(true).start()
            } catch (e: Throwable) {
                last = e
            }
        }
        throw last ?: IllegalStateException("no shell")
    }

    /** Run one command, return exit code to merged output. */
    fun exec(context: Context, command: String): Pair<Int, String> {
        val cmd: List<String> = if (isRoot(context)) {
            val ksud = ksudPath(context)
            if (ksud != null) listOf(ksud, "debug", "su", "-c", command) else listOf("su", "-c", command)
        } else {
            listOf("sh", "-c", command)
        }
        return try {
            val process = ProcessBuilder(cmd).redirectErrorStream(true).start()
            val output = process.inputStream.bufferedReader().readText()
            process.waitFor() to output
        } catch (e: Throwable) {
            // root wrapper failed; retry as plain shell so browsing still works
            runCatching {
                val process = ProcessBuilder("sh", "-c", command).redirectErrorStream(true).start()
                val output = process.inputStream.bufferedReader().readText()
                process.waitFor() to output
            }.getOrDefault(-1 to (e.message ?: "exec failed"))
        }
    }
}
