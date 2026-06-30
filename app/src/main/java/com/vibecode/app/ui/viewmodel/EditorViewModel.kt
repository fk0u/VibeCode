package com.vibecode.app.ui.viewmodel

import android.webkit.WebView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecode.app.data.preferences.AppPreferences
import com.vibecode.app.domain.model.EditorTab
import com.vibecode.app.domain.model.FileNode
import com.vibecode.app.domain.repository.FileRepository
import com.vibecode.app.ui.component.editor.EditorEvent
import com.vibecode.app.ui.component.editor.MonacoBridge
import com.vibecode.app.ui.component.editor.setEditorContent
import com.vibecode.app.ui.component.editor.setEditorFontSize
import com.vibecode.app.ui.component.editor.setEditorMinimap
import com.vibecode.app.ui.component.editor.setEditorTheme
import com.vibecode.app.ui.component.editor.setEditorWordWrap
import com.vibecode.app.ui.component.editor.setEditorCursorPosition
import com.vibecode.app.ui.component.editor.setEditorLanguage
import com.vibecode.app.ui.component.editor.showEditorDiff
import com.vibecode.app.ui.component.editor.hideEditorDiff
import com.vibecode.app.util.Constants
import com.vibecode.app.util.LanguageDetector
import com.vibecode.app.util.PaletteCommand
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

/**
 * ViewModel for the Monaco Editor.
 * Manages tab state, content synchronization, save/load operations,
 * and bidirectional communication with the Monaco WebView.
 */
@HiltViewModel
class EditorViewModel @Inject constructor(
    private val fileRepository: FileRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    // Monaco bridge for JS communication
    val bridge = MonacoBridge()

    // WebView reference (set when WebView is created)
    private var webView: WebView? = null

    private val _tabs = MutableStateFlow<List<EditorTab>>(emptyList())
    val tabs: StateFlow<List<EditorTab>> = _tabs.asStateFlow()

    private val _activeTab = MutableStateFlow<EditorTab?>(null)
    val activeTab: StateFlow<EditorTab?> = _activeTab.asStateFlow()

    private val _editorState = MutableStateFlow(EditorUiState())
    val editorState: StateFlow<EditorUiState> = _editorState.asStateFlow()

    private val _showCommandPalette = MutableStateFlow(false)
    val showCommandPalette: StateFlow<Boolean> = _showCommandPalette.asStateFlow()

    // --- Advanced Features State ---
    private val _isMarkdownPreviewActive = MutableStateFlow(false)
    val isMarkdownPreviewActive: StateFlow<Boolean> = _isMarkdownPreviewActive.asStateFlow()

    private val _showLanguageSelector = MutableStateFlow(false)
    val showLanguageSelector: StateFlow<Boolean> = _showLanguageSelector.asStateFlow()

    private val _isDiffActive = MutableStateFlow(false)
    val isDiffActive: StateFlow<Boolean> = _isDiffActive.asStateFlow()

    private val _diffOriginalContent = MutableStateFlow("")
    val diffOriginalContent: StateFlow<String> = _diffOriginalContent.asStateFlow()

    private val _diffModifiedContent = MutableStateFlow("")
    val diffModifiedContent: StateFlow<String> = _diffModifiedContent.asStateFlow()

    private val _diffFilePath = MutableStateFlow("")
    val diffFilePath: StateFlow<String> = _diffFilePath.asStateFlow()

    private var autoSaveJob: Job? = null
    private var isEditorReady = false

    init {
        // Listen for Monaco editor events
        viewModelScope.launch {
            bridge.events.collect { event ->
                handleEditorEvent(event)
            }
        }

        // Observe preference changes
        viewModelScope.launch {
            preferences.editorTheme.collect { theme ->
                if (isEditorReady) {
                    webView?.setEditorTheme(theme)
                }
                _editorState.value = _editorState.value.copy(currentTheme = theme)
            }
        }
    }

    val editorThemeFlow = preferences.editorTheme
    val editorFontSizeFlow = preferences.editorFontSize
    val editorWordWrapFlow = preferences.editorWordWrap
    val editorMinimapFlow = preferences.editorMinimap
    val editorAutoSaveFlow = preferences.editorAutoSave

    fun setWordWrap(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setEditorWordWrap(enabled)
            webView?.setEditorWordWrap(enabled)
        }
    }

    fun setMinimap(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setEditorMinimap(enabled)
            webView?.setEditorMinimap(enabled)
        }
    }

    fun setAutoSave(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setEditorAutoSave(enabled)
        }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch {
            preferences.setEditorFontSize(size)
            webView?.setEditorFontSize(size)
        }
    }

    /**
     * Set the WebView reference and apply stored preferences.
     */
    fun setWebView(view: WebView) {
        webView = view
    }

    /**
     * Open a file in a new tab or switch to existing tab.
     */
    fun openFile(fileNode: FileNode) {
        if (fileNode.isDirectory) return

        // Check if file is already open
        val existingTab = _tabs.value.find { it.filePath == fileNode.path }
        if (existingTab != null) {
            switchToTab(existingTab)
            return
        }

        // Load file content and create new tab
        viewModelScope.launch {
            fileRepository.readFile(fileNode.path)
                .onSuccess { content ->
                    val language = LanguageDetector.detectLanguageFromFileName(fileNode.name)
                    val newTab = EditorTab(
                        fileName = fileNode.name,
                        filePath = fileNode.path,
                        content = content,
                        language = language,
                        isActive = true
                    )

                    // Deactivate all existing tabs and add the new one
                    val updatedTabs = _tabs.value.map { it.copy(isActive = false) } + newTab
                    _tabs.value = updatedTabs
                    _activeTab.value = newTab

                    // Update Monaco editor
                    loadContentInEditor(content, language)
                }
                .onFailure { error ->
                    _editorState.value = _editorState.value.copy(
                        error = "Failed to open file: ${error.message}"
                    )
                }
        }
    }

    /**
     * Open a file by path and position the cursor on a specific line.
     */
    fun openFileAtLine(filePath: String, fileName: String, line: Int) {
        // Check if file is already open
        val existingTab = _tabs.value.find { it.filePath == filePath }
        if (existingTab != null) {
            switchToTab(existingTab)
            webView?.setEditorCursorPosition(line, 1)
            return
        }

        viewModelScope.launch {
            fileRepository.readFile(filePath)
                .onSuccess { content ->
                    val language = LanguageDetector.detectLanguageFromFileName(fileName)
                    val newTab = EditorTab(
                        fileName = fileName,
                        filePath = filePath,
                        content = content,
                        language = language,
                        isActive = true,
                        cursorLine = line,
                        cursorColumn = 1
                    )

                    // Deactivate all existing tabs and add the new one
                    val updatedTabs = _tabs.value.map { it.copy(isActive = false) } + newTab
                    _tabs.value = updatedTabs
                    _activeTab.value = newTab

                    // Update Monaco editor content & cursor position
                    if (isEditorReady) {
                        webView?.setEditorContent(content, language)
                        delay(200) // Allow WebView/Monaco to render content
                        webView?.setEditorCursorPosition(line, 1)
                    }
                }
                .onFailure { error ->
                    _editorState.value = _editorState.value.copy(
                        error = "Failed to open file: ${error.message}"
                    )
                }
        }
    }

    /**
     * Create a new temporary file tab (Untitled-1.txt).
     */
    fun createNewTempFile() {
        val newTab = EditorTab(
            fileName = "Untitled-1.txt",
            filePath = "temp:///Untitled-1.txt",
            content = "",
            language = "plaintext",
            isActive = true
        )
        val updatedTabs = _tabs.value.map { it.copy(isActive = false) } + newTab
        _tabs.value = updatedTabs
        _activeTab.value = newTab
        if (isEditorReady) {
            webView?.setEditorContent("", "plaintext")
        }
    }

    /**
     * Switch to an existing tab.
     */
    fun switchToTab(tab: EditorTab) {
        // Save current tab's state first
        val currentActive = _activeTab.value
        if (currentActive != null && currentActive.id != tab.id) {
            // The content is already tracked via contentChanged events
        }

        // Reset diff and preview states for safety
        hideVisualDiff()
        if (tab.language != "markdown") {
            disableMarkdownPreview()
        }

        // Update tab states
        _tabs.value = _tabs.value.map {
            it.copy(isActive = it.id == tab.id)
        }
        _activeTab.value = _tabs.value.find { it.id == tab.id }

        // Load this tab's content in the editor
        _activeTab.value?.let { activeTab ->
            loadContentInEditor(activeTab.content, activeTab.language)
        }
    }

    /**
     * Close a tab.
     */
    fun closeTab(tab: EditorTab) {
        val currentTabs = _tabs.value.toMutableList()
        val tabIndex = currentTabs.indexOfFirst { it.id == tab.id }

        if (tabIndex == -1) return

        // TODO: Prompt to save if modified
        currentTabs.removeAt(tabIndex)

        hideVisualDiff()
        disableMarkdownPreview()

        // If the closed tab was active, switch to an adjacent tab
        if (tab.isActive && currentTabs.isNotEmpty()) {
            val newActiveIndex = tabIndex.coerceAtMost(currentTabs.size - 1)
            currentTabs[newActiveIndex] = currentTabs[newActiveIndex].copy(isActive = true)
            _activeTab.value = currentTabs[newActiveIndex]

            // Load new active tab content
            _activeTab.value?.let { activeTab ->
                loadContentInEditor(activeTab.content, activeTab.language)
            }
        } else if (currentTabs.isEmpty()) {
            _activeTab.value = null
            // Clear editor
            webView?.setEditorContent("", "plaintext")
        }

        _tabs.value = currentTabs
    }

    /**
     * Save the current active file.
     */
    fun saveActiveFile() {
        val activeTab = _activeTab.value ?: return

        viewModelScope.launch {
            fileRepository.writeFile(activeTab.filePath, activeTab.content)
                .onSuccess {
                    // Mark tab as saved
                    _tabs.value = _tabs.value.map {
                        if (it.id == activeTab.id) it.copy(isModified = false) else it
                    }
                    _activeTab.value = _activeTab.value?.copy(isModified = false)
                }
                .onFailure { error ->
                    _editorState.value = _editorState.value.copy(
                        error = "Failed to save: ${error.message}"
                    )
                }
        }
    }

    /**
     * Toggle command palette visibility.
     */
    fun toggleCommandPalette() {
        _showCommandPalette.value = !_showCommandPalette.value
    }

    fun dismissCommandPalette() {
        _showCommandPalette.value = false
    }

    // --- Markdown Preview Methods ---
    fun readFileContent(filePath: String, callback: (String) -> Unit) {
        viewModelScope.launch {
            fileRepository.readFile(filePath)
                .onSuccess { content -> callback(content) }
                .onFailure { callback("") }
        }
    }

    fun toggleMarkdownPreview() {
        _isMarkdownPreviewActive.value = !_isMarkdownPreviewActive.value
    }

    fun disableMarkdownPreview() {
        _isMarkdownPreviewActive.value = false
    }

    // --- Language Selector Methods ---
    fun showLanguageSelector() {
        _showLanguageSelector.value = true
    }

    fun dismissLanguageSelector() {
        _showLanguageSelector.value = false
    }

    fun setLanguage(language: String) {
        val currentTab = _activeTab.value ?: return
        val updatedTab = currentTab.copy(language = language)
        _activeTab.value = updatedTab
        _tabs.value = _tabs.value.map {
            if (it.id == currentTab.id) updatedTab else it
        }
        if (isEditorReady) {
            webView?.setEditorLanguage(language)
        }
        dismissLanguageSelector()
    }

    // --- Visual Git Diff Methods ---
    fun showVisualDiff(filePath: String, original: String, modified: String, language: String) {
        _diffOriginalContent.value = original
        _diffModifiedContent.value = modified
        _diffFilePath.value = filePath
        _isDiffActive.value = true
        if (isEditorReady) {
            webView?.showEditorDiff(original, modified, language)
        }
    }

    fun hideVisualDiff() {
        if (_isDiffActive.value) {
            _isDiffActive.value = false
            if (isEditorReady) {
                webView?.hideEditorDiff()
                // Restore active tab's content
                _activeTab.value?.let { activeTab ->
                    loadContentInEditor(activeTab.content, activeTab.language)
                }
            }
        }
    }

    /**
     * Get available palette commands.
     */
    fun getCommands(): List<PaletteCommand> {
        return listOf(
            PaletteCommand("editor.changeLanguage", "Change Language Mode", "Developer") {
                showLanguageSelector()
            },
            PaletteCommand("markdown.togglePreview", "Toggle Markdown Live Preview", "View") {
                toggleMarkdownPreview()
            },
            PaletteCommand("save", "Save File", "File", "Ctrl+S") { saveActiveFile() },
            PaletteCommand("saveAll", "Save All Files", "File"),
            PaletteCommand("closeTab", "Close Tab", "File", "Ctrl+W") {
                _activeTab.value?.let { closeTab(it) }
            },
            PaletteCommand("closeAllTabs", "Close All Tabs", "File"),
            PaletteCommand("theme.dark", "Dark+ (default dark)", "Theme") {
                viewModelScope.launch { preferences.setEditorTheme("vs-dark") }
            },
            PaletteCommand("theme.light", "Light+ (default light)", "Theme") {
                viewModelScope.launch { preferences.setEditorTheme("vs") }
            },
            PaletteCommand("theme.hcDark", "High Contrast Dark", "Theme") {
                viewModelScope.launch { preferences.setEditorTheme("hc-black") }
            },
            PaletteCommand("theme.hcLight", "High Contrast Light", "Theme") {
                viewModelScope.launch { preferences.setEditorTheme("hc-light") }
            },
            PaletteCommand("editor.wordWrap", "Toggle Word Wrap", "View") {
                viewModelScope.launch {
                    val current = preferences.editorWordWrap.first()
                    preferences.setEditorWordWrap(!current)
                    webView?.setEditorWordWrap(!current)
                }
            },
            PaletteCommand("editor.minimap", "Toggle Minimap", "View") {
                viewModelScope.launch {
                    val current = preferences.editorMinimap.first()
                    preferences.setEditorMinimap(!current)
                    webView?.setEditorMinimap(!current)
                }
            },
            PaletteCommand("editor.fontIncrease", "Increase Font Size", "View") {
                viewModelScope.launch {
                    val current = preferences.editorFontSize.first()
                    val newSize = (current + 1f).coerceAtMost(Constants.MAX_FONT_SIZE)
                    preferences.setEditorFontSize(newSize)
                    webView?.setEditorFontSize(newSize)
                }
            },
            PaletteCommand("editor.fontDecrease", "Decrease Font Size", "View") {
                viewModelScope.launch {
                    val current = preferences.editorFontSize.first()
                    val newSize = (current - 1f).coerceAtLeast(Constants.MIN_FONT_SIZE)
                    preferences.setEditorFontSize(newSize)
                    webView?.setEditorFontSize(newSize)
                }
            },
            PaletteCommand("editor.undo", "Undo", "Edit", "Ctrl+Z"),
            PaletteCommand("editor.redo", "Redo", "Edit", "Ctrl+Y"),
            PaletteCommand("editor.find", "Find", "Edit", "Ctrl+F"),
            PaletteCommand("editor.replace", "Replace", "Edit", "Ctrl+H"),
            PaletteCommand("editor.format", "Format Document", "Edit", "Shift+Alt+F"),
            PaletteCommand("editor.foldAll", "Fold All", "Edit"),
            PaletteCommand("editor.unfoldAll", "Unfold All", "Edit"),
            PaletteCommand("terminal.toggle", "Toggle Terminal", "View", "Ctrl+`"),
        )
    }

    /**
     * Execute a palette command by ID.
     */
    fun executeCommand(command: PaletteCommand) {
        command.action()
        dismissCommandPalette()
    }

    /**
     * Clear error state.
     */
    fun clearError() {
        _editorState.value = _editorState.value.copy(error = null)
    }

    // --- Private helpers ---

    /**
     * Load content into the Monaco editor WebView.
     */
    private fun loadContentInEditor(content: String, language: String) {
        if (!isEditorReady) return
        webView?.setEditorContent(content, language)
    }

    /**
     * Handle events from the Monaco editor JavaScript bridge.
     */
    private fun handleEditorEvent(event: EditorEvent) {
        when (event) {
            is EditorEvent.EditorReady -> {
                isEditorReady = true
                // Apply stored preferences
                viewModelScope.launch {
                    val theme = preferences.editorTheme.first()
                    val fontSize = preferences.editorFontSize.first()
                    val wordWrap = preferences.editorWordWrap.first()
                    val minimap = preferences.editorMinimap.first()

                    webView?.apply {
                        setEditorTheme(theme)
                        setEditorFontSize(fontSize)
                        setEditorWordWrap(wordWrap)
                        setEditorMinimap(minimap)
                    }

                    // Load active tab content if any
                    _activeTab.value?.let { tab ->
                        loadContentInEditor(tab.content, tab.language)
                    }
                }
            }

            is EditorEvent.ContentChanged -> {
                try {
                    val json = Json.parseToJsonElement(event.data).jsonObject
                    val content = json["content"]?.jsonPrimitive?.content ?: return

                    // Update active tab content
                    _activeTab.value?.let { tab ->
                        val updatedTab = tab.copy(content = content, isModified = true)
                        _activeTab.value = updatedTab
                        _tabs.value = _tabs.value.map {
                            if (it.id == tab.id) updatedTab else it
                        }
                    }
                } catch (e: Exception) {
                    // Ignore parse errors
                }
            }

            is EditorEvent.CursorChanged -> {
                try {
                    val json = Json.parseToJsonElement(event.data).jsonObject
                    val line = json["line"]?.jsonPrimitive?.int ?: 1
                    val column = json["column"]?.jsonPrimitive?.int ?: 1

                    _editorState.value = _editorState.value.copy(
                        cursorLine = line,
                        cursorColumn = column
                    )

                    // Update active tab cursor
                    _activeTab.value?.let { tab ->
                        _activeTab.value = tab.copy(cursorLine = line, cursorColumn = column)
                    }
                } catch (e: Exception) {
                    // Ignore parse errors
                }
            }

            is EditorEvent.SaveRequested -> {
                saveActiveFile()
            }

            is EditorEvent.AutoSave -> {
                viewModelScope.launch {
                    val autoSaveEnabled = preferences.editorAutoSave.first()
                    if (autoSaveEnabled) {
                        saveActiveFile()
                    }
                }
            }

            is EditorEvent.CommandPaletteRequested -> {
                toggleCommandPalette()
            }

            is EditorEvent.ScrollChanged -> {
                try {
                    val json = Json.parseToJsonElement(event.data).jsonObject
                    val scrollTop = json["scrollTop"]?.jsonPrimitive?.int ?: 0

                    _activeTab.value?.let { tab ->
                        _activeTab.value = tab.copy(scrollTop = scrollTop)
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }

            else -> {
                // Handle other events as needed
            }
        }
    }
}

/**
 * UI state for the editor.
 */
data class EditorUiState(
    val cursorLine: Int = 1,
    val cursorColumn: Int = 1,
    val currentTheme: String = Constants.DEFAULT_THEME,
    val error: String? = null,
    val isEditorReady: Boolean = false
)
