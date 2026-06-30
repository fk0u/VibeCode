package com.vibecode.app.data.repository

import com.vibecode.app.domain.model.TerminalOutput
import com.vibecode.app.domain.repository.TerminalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [TerminalRepository] using ProcessBuilder.
 * Executes shell commands and captures stdout/stderr output.
 */
@Singleton
class TerminalRepositoryImpl @Inject constructor() : TerminalRepository {

    @Volatile
    private var currentProcess: Process? = null

    override suspend fun executeCommand(
        command: String,
        workingDirectory: String
    ): Result<TerminalOutput> = withContext(Dispatchers.IO) {
        try {
            val workDir = File(workingDirectory)
            if (!workDir.exists() || !workDir.isDirectory) {
                return@withContext Result.failure(
                    IllegalArgumentException("Invalid working directory: $workingDirectory")
                )
            }

            val processBuilder = ProcessBuilder()
                .command("sh", "-c", command)
                .directory(workDir)
                .redirectErrorStream(false)

            // Set up environment
            processBuilder.environment().apply {
                put("HOME", workingDirectory)
                put("TERM", "xterm-256color")
                // Add common binary paths
                val existingPath = get("PATH") ?: ""
                put("PATH", "$existingPath:/system/bin:/system/xbin:/vendor/bin")
            }

            val process = processBuilder.start()
            currentProcess = process

            // Read stdout and stderr concurrently
            val stdout = StringBuilder()
            val stderr = StringBuilder()

            val stdoutReader = BufferedReader(InputStreamReader(process.inputStream))
            val stderrReader = BufferedReader(InputStreamReader(process.errorStream))

            // Read stdout
            var line: String?
            while (stdoutReader.readLine().also { line = it } != null) {
                stdout.appendLine(line)
            }

            // Read stderr
            while (stderrReader.readLine().also { line = it } != null) {
                stderr.appendLine(line)
            }

            val exitCode = process.waitFor()
            currentProcess = null

            Result.success(
                TerminalOutput(
                    command = command,
                    stdout = stdout.toString().trimEnd(),
                    stderr = stderr.toString().trimEnd(),
                    exitCode = exitCode,
                    workingDirectory = workingDirectory
                )
            )
        } catch (e: Exception) {
            currentProcess = null
            Result.failure(e)
        }
    }

    override fun executeCommandStreaming(
        command: String,
        workingDirectory: String
    ): Flow<String> = callbackFlow {
        val workDir = File(workingDirectory)

        val processBuilder = ProcessBuilder()
            .command("sh", "-c", command)
            .directory(workDir)
            .redirectErrorStream(true)

        processBuilder.environment().apply {
            put("TERM", "xterm-256color")
            val existingPath = get("PATH") ?: ""
            put("PATH", "$existingPath:/system/bin:/system/xbin:/vendor/bin")
        }

        val process = processBuilder.start()
        currentProcess = process

        val reader = BufferedReader(InputStreamReader(process.inputStream))

        try {
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                trySend(line!!)
            }
            // Send exit code
            val exitCode = process.waitFor()
            trySend("[Process exited with code $exitCode]")
        } catch (e: Exception) {
            trySend("[Error: ${e.message}]")
        } finally {
            currentProcess = null
            reader.close()
        }

        awaitClose {
            process.destroy()
            currentProcess = null
        }
    }

    override fun cancelCurrentCommand() {
        currentProcess?.let { process ->
            process.destroy()
            currentProcess = null
        }
    }

    override fun isCommandRunning(): Boolean = currentProcess != null

    override suspend fun getAvailableCommands(): List<String> =
        withContext(Dispatchers.IO) {
            val commands = mutableListOf<String>()

            // Common Android shell commands
            val commonDirs = listOf(
                "/system/bin",
                "/system/xbin",
                "/vendor/bin"
            )

            for (dir in commonDirs) {
                val binDir = File(dir)
                if (binDir.exists() && binDir.isDirectory) {
                    binDir.listFiles()?.forEach { file ->
                        if (file.canExecute()) {
                            commands.add(file.name)
                        }
                    }
                }
            }

            commands.distinct().sorted()
        }
}
