package com.vibecode.app.util

/**
 * Application-wide constants for VibeCode.
 */
object Constants {

    // --- App Info ---
    const val APP_NAME = "VibeCode"
    const val APP_VERSION = "1.0.0"

    // --- Monaco Editor ---
    const val MONACO_EDITOR_HTML = "file:///android_asset/monaco/editor.html"
    const val MONACO_BRIDGE_NAME = "AndroidBridge"

    // --- Editor Defaults ---
    const val DEFAULT_FONT_SIZE = 14f
    const val MIN_FONT_SIZE = 8f
    const val MAX_FONT_SIZE = 32f
    const val DEFAULT_TAB_SIZE = 4
    const val DEFAULT_THEME = "vs-dark"

    // --- Editor Themes ---
    val EDITOR_THEMES = listOf(
        EditorTheme("vs-dark", "Dark+ (default dark)"),
        EditorTheme("vs", "Light+ (default light)"),
        EditorTheme("hc-black", "High Contrast Dark"),
        EditorTheme("hc-light", "High Contrast Light")
    )

    // --- Auto Save ---
    const val AUTO_SAVE_DELAY_MS = 2000L // 2 seconds after last edit

    // --- Terminal ---
    const val TERMINAL_MAX_HISTORY = 100
    const val TERMINAL_MAX_OUTPUT_LINES = 5000
    const val DEFAULT_SHELL = "sh"

    // --- File Explorer ---
    const val MAX_FILE_TREE_DEPTH = 20
    const val MAX_FILE_SIZE_FOR_EDITING = 10 * 1024 * 1024L // 10 MB

    // --- Command Palette ---
    const val MAX_COMMAND_PALETTE_RESULTS = 50

    // --- Sidebar ---
    const val SIDEBAR_WIDTH_DP = 280
    const val SIDEBAR_MIN_WIDTH_DP = 200
    const val SIDEBAR_MAX_WIDTH_DP = 400

    // --- Bottom Panel ---
    const val PANEL_HEIGHT_DP = 250
    const val PANEL_MIN_HEIGHT_DP = 100
    const val PANEL_MAX_HEIGHT_DP = 500

    // --- Status Bar ---
    const val STATUS_BAR_HEIGHT_DP = 24
}

/**
 * Editor theme definition.
 */
data class EditorTheme(
    val id: String,
    val displayName: String
)

/**
 * Command palette action definition.
 */
data class PaletteCommand(
    val id: String,
    val label: String,
    val category: String = "",
    val keybinding: String = "",
    val action: () -> Unit = {}
) {
    val displayLabel: String
        get() = if (category.isNotEmpty()) "$category: $label" else label
}
