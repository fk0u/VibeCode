package com.vibecode.app.domain.model

import java.util.UUID

/**
 * Represents an open editor tab.
 * Each tab corresponds to a file being edited in the Monaco editor.
 *
 * @param id Unique identifier for the tab
 * @param fileName Display name of the file
 * @param filePath Absolute path or content URI string
 * @param content Current text content of the file
 * @param language Monaco language identifier (e.g., "kotlin", "javascript")
 * @param isModified Whether the content has unsaved changes
 * @param cursorLine Current cursor line position (1-based)
 * @param cursorColumn Current cursor column position (1-based)
 * @param scrollTop Scroll position for restoring view state
 * @param isActive Whether this is the currently visible tab
 */
data class EditorTab(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val filePath: String,
    val content: String = "",
    val language: String = "plaintext",
    val isModified: Boolean = false,
    val cursorLine: Int = 1,
    val cursorColumn: Int = 1,
    val scrollTop: Int = 0,
    val isActive: Boolean = false
) {
    /**
     * Display name with modification indicator
     */
    val displayName: String
        get() = if (isModified) "● $fileName" else fileName

    /**
     * File extension for language detection
     */
    val extension: String
        get() = fileName.substringAfterLast('.', "").lowercase()
}
