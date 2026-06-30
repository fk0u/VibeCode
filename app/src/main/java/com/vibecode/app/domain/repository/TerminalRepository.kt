package com.vibecode.app.domain.repository

import com.vibecode.app.domain.model.TerminalOutput
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for terminal/shell operations.
 * Executes commands via ProcessBuilder and streams output.
 */
interface TerminalRepository {

    /**
     * Execute a shell command and return the output.
     *
     * @param command The command string to execute
     * @param workingDirectory The working directory for execution
     * @return TerminalOutput with stdout, stderr, and exit code
     */
    suspend fun executeCommand(command: String, workingDirectory: String): Result<TerminalOutput>

    /**
     * Execute a shell command and stream output line by line.
     *
     * @param command The command string to execute
     * @param workingDirectory The working directory for execution
     * @return Flow of output strings as they are produced
     */
    fun executeCommandStreaming(command: String, workingDirectory: String): Flow<String>

    /**
     * Cancel a running command.
     */
    fun cancelCurrentCommand()

    /**
     * Check if a command is currently running.
     */
    fun isCommandRunning(): Boolean

    /**
     * Get available shell commands on the device.
     * Useful for auto-completion suggestions.
     *
     * @return List of available command names
     */
    suspend fun getAvailableCommands(): List<String>
}
