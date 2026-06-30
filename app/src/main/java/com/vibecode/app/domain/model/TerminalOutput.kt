package com.vibecode.app.domain.model

/**
 * Represents the output from a terminal command execution.
 *
 * @param id Unique identifier for this output entry
 * @param command The command that was executed
 * @param stdout Standard output text
 * @param stderr Standard error text
 * @param exitCode Process exit code (0 = success)
 * @param timestamp When the command was executed
 * @param isRunning Whether the command is still executing
 * @param workingDirectory Working directory where the command was run
 */
data class TerminalOutput(
    val id: Long = System.currentTimeMillis(),
    val command: String,
    val stdout: String = "",
    val stderr: String = "",
    val exitCode: Int? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRunning: Boolean = false,
    val workingDirectory: String = ""
) {
    /**
     * Whether the command completed successfully
     */
    val isSuccess: Boolean
        get() = exitCode == 0

    /**
     * Whether the command has finished (regardless of exit code)
     */
    val isCompleted: Boolean
        get() = !isRunning && exitCode != null

    /**
     * Combined output (stdout + stderr) for display
     */
    val combinedOutput: String
        get() = buildString {
            if (stdout.isNotBlank()) append(stdout)
            if (stderr.isNotBlank()) {
                if (isNotBlank()) append("\n")
                append(stderr)
            }
        }
}

/**
 * Represents a line in the terminal display with optional ANSI color info.
 */
data class TerminalLine(
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false,
    val isSystem: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
