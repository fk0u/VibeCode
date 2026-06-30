package com.vibecode.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecode.app.domain.model.TerminalLine
import com.vibecode.app.domain.repository.TerminalRepository
import com.vibecode.app.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the terminal panel.
 * Manages command execution, history, and output streaming.
 */
@HiltViewModel
class TerminalViewModel @Inject constructor(
    private val terminalRepository: TerminalRepository
) : ViewModel() {

    private val _terminalLines = MutableStateFlow<List<TerminalLine>>(emptyList())
    val terminalLines: StateFlow<List<TerminalLine>> = _terminalLines.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _commandHistory = MutableStateFlow<List<String>>(emptyList())
    val commandHistory: StateFlow<List<String>> = _commandHistory.asStateFlow()

    private var workingDirectory: String = "/data/data"

    init {
        // Add welcome message
        addSystemLine("VibeCode Terminal v${Constants.APP_VERSION}")
        addSystemLine("Type a command and press Enter to execute.")
        addSystemLine("")
    }

    /**
     * Set the working directory for command execution.
     * Usually set to the project root when a folder is opened.
     */
    fun setWorkingDirectory(path: String) {
        workingDirectory = path
        addSystemLine("Working directory: $path")
    }

    /**
     * Execute a shell command.
     */
    fun executeCommand(command: String) {
        if (command.isBlank()) return

        // Add command to history
        val history = _commandHistory.value.toMutableList()
        history.add(0, command)
        if (history.size > Constants.TERMINAL_MAX_HISTORY) {
            history.removeAt(history.size - 1)
        }
        _commandHistory.value = history

        // Display the command
        addLine(TerminalLine(text = command, isCommand = true))

        // Handle built-in commands
        when {
            command.trim() == "clear" -> {
                _terminalLines.value = emptyList()
                return
            }
            command.trim().startsWith("cd ") -> {
                val newDir = command.trim().removePrefix("cd ").trim()
                handleCd(newDir)
                return
            }
            command.trim() == "pwd" -> {
                addLine(TerminalLine(text = workingDirectory))
                return
            }
        }

        // Execute external command
        _isRunning.value = true

        viewModelScope.launch {
            terminalRepository.executeCommand(command, workingDirectory)
                .onSuccess { output ->
                    if (output.stdout.isNotBlank()) {
                        output.stdout.lines().forEach { line ->
                            addLine(TerminalLine(text = line))
                        }
                    }
                    if (output.stderr.isNotBlank()) {
                        output.stderr.lines().forEach { line ->
                            addLine(TerminalLine(text = line, isError = true))
                        }
                    }
                    if (output.exitCode != 0) {
                        addLine(TerminalLine(
                            text = "[Process exited with code ${output.exitCode}]",
                            isSystem = true
                        ))
                    }
                }
                .onFailure { error ->
                    addLine(TerminalLine(
                        text = "Error: ${error.message ?: "Unknown error"}",
                        isError = true
                    ))
                }

            _isRunning.value = false
        }
    }

    /**
     * Cancel the currently running command.
     */
    fun cancelCommand() {
        terminalRepository.cancelCurrentCommand()
        _isRunning.value = false
        addLine(TerminalLine(text = "^C", isSystem = true))
    }

    /**
     * Clear all terminal output.
     */
    fun clearTerminal() {
        _terminalLines.value = emptyList()
    }

    // --- Private helpers ---

    private fun handleCd(path: String) {
        val newPath = if (path.startsWith("/")) {
            path
        } else {
            "$workingDirectory/$path"
        }

        // Simple path resolution
        val resolvedPath = java.io.File(newPath).canonicalPath
        val dir = java.io.File(resolvedPath)

        if (dir.exists() && dir.isDirectory) {
            workingDirectory = resolvedPath
            addLine(TerminalLine(text = resolvedPath))
        } else {
            addLine(TerminalLine(
                text = "cd: no such directory: $path",
                isError = true
            ))
        }
    }

    private fun addLine(line: TerminalLine) {
        val lines = _terminalLines.value.toMutableList()
        lines.add(line)
        // Trim to max output lines
        while (lines.size > Constants.TERMINAL_MAX_OUTPUT_LINES) {
            lines.removeAt(0)
        }
        _terminalLines.value = lines
    }

    private fun addSystemLine(text: String) {
        addLine(TerminalLine(text = text, isSystem = true))
    }
}
