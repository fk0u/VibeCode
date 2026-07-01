package com.vibecode.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Top-level extension property for DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vibecode_preferences")

/**
 * Manages app preferences using Jetpack DataStore.
 * Stores user settings for editor, theme, and workspace configuration.
 */
@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    // --- Preference Keys ---
    private object Keys {
        val EDITOR_THEME = stringPreferencesKey("editor_theme")
        val EDITOR_FONT_SIZE = floatPreferencesKey("editor_font_size")
        val EDITOR_TAB_SIZE = intPreferencesKey("editor_tab_size")
        val EDITOR_WORD_WRAP = booleanPreferencesKey("editor_word_wrap")
        val EDITOR_MINIMAP = booleanPreferencesKey("editor_minimap")
        val EDITOR_LINE_NUMBERS = booleanPreferencesKey("editor_line_numbers")
        val EDITOR_BRACKET_MATCHING = booleanPreferencesKey("editor_bracket_matching")
        val EDITOR_AUTO_SAVE = booleanPreferencesKey("editor_auto_save")
        val LAST_OPENED_FOLDER_URI = stringPreferencesKey("last_opened_folder_uri")
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode") // "light", "dark", "system"
        val SHOW_HIDDEN_FILES = booleanPreferencesKey("show_hidden_files")
        val GIT_AUTHOR_NAME = stringPreferencesKey("git_author_name")
        val GIT_AUTHOR_EMAIL = stringPreferencesKey("git_author_email")
        val GIT_USERNAME = stringPreferencesKey("git_username")
        val GIT_TOKEN = stringPreferencesKey("git_token")
    }

    // --- Editor Theme ---
    val editorTheme: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.EDITOR_THEME] ?: "vs-dark"
    }

    suspend fun setEditorTheme(theme: String) {
        dataStore.edit { it[Keys.EDITOR_THEME] = theme }
    }

    // --- Font Size ---
    val editorFontSize: Flow<Float> = dataStore.data.map { prefs ->
        prefs[Keys.EDITOR_FONT_SIZE] ?: 14f
    }

    suspend fun setEditorFontSize(size: Float) {
        dataStore.edit { it[Keys.EDITOR_FONT_SIZE] = size.coerceIn(8f, 32f) }
    }

    // --- Tab Size ---
    val editorTabSize: Flow<Int> = dataStore.data.map { prefs ->
        prefs[Keys.EDITOR_TAB_SIZE] ?: 4
    }

    suspend fun setEditorTabSize(size: Int) {
        dataStore.edit { it[Keys.EDITOR_TAB_SIZE] = size.coerceIn(1, 8) }
    }

    // --- Word Wrap ---
    val editorWordWrap: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.EDITOR_WORD_WRAP] ?: false
    }

    suspend fun setEditorWordWrap(enabled: Boolean) {
        dataStore.edit { it[Keys.EDITOR_WORD_WRAP] = enabled }
    }

    // --- Minimap ---
    val editorMinimap: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.EDITOR_MINIMAP] ?: true
    }

    suspend fun setEditorMinimap(enabled: Boolean) {
        dataStore.edit { it[Keys.EDITOR_MINIMAP] = enabled }
    }

    // --- Line Numbers ---
    val editorLineNumbers: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.EDITOR_LINE_NUMBERS] ?: true
    }

    suspend fun setEditorLineNumbers(enabled: Boolean) {
        dataStore.edit { it[Keys.EDITOR_LINE_NUMBERS] = enabled }
    }

    // --- Bracket Matching ---
    val editorBracketMatching: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.EDITOR_BRACKET_MATCHING] ?: true
    }

    suspend fun setEditorBracketMatching(enabled: Boolean) {
        dataStore.edit { it[Keys.EDITOR_BRACKET_MATCHING] = enabled }
    }

    // --- Auto Save ---
    val editorAutoSave: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.EDITOR_AUTO_SAVE] ?: true
    }

    suspend fun setEditorAutoSave(enabled: Boolean) {
        dataStore.edit { it[Keys.EDITOR_AUTO_SAVE] = enabled }
    }

    // --- Last Opened Folder ---
    val lastOpenedFolderUri: Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.LAST_OPENED_FOLDER_URI]
    }

    suspend fun setLastOpenedFolderUri(uri: String) {
        dataStore.edit { it[Keys.LAST_OPENED_FOLDER_URI] = uri }
    }

    // --- App Theme Mode ---
    val appThemeMode: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.APP_THEME_MODE] ?: "dark"
    }

    suspend fun setAppThemeMode(mode: String) {
        dataStore.edit { it[Keys.APP_THEME_MODE] = mode }
    }

    // --- Show Hidden Files ---
    val showHiddenFiles: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.SHOW_HIDDEN_FILES] ?: false
    }

    suspend fun setShowHiddenFiles(show: Boolean) {
        dataStore.edit { it[Keys.SHOW_HIDDEN_FILES] = show }
    }

    // --- Git Author ---
    val gitAuthorName: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.GIT_AUTHOR_NAME] ?: "VibeCode User"
    }

    suspend fun setGitAuthorName(name: String) {
        dataStore.edit { it[Keys.GIT_AUTHOR_NAME] = name }
    }

    val gitAuthorEmail: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.GIT_AUTHOR_EMAIL] ?: "user@vibecode.app"
    }

    suspend fun setGitAuthorEmail(email: String) {
        dataStore.edit { it[Keys.GIT_AUTHOR_EMAIL] = email }
    }

    // --- Git Credentials ---
    val gitUsername: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.GIT_USERNAME] ?: ""
    }

    suspend fun setGitUsername(username: String) {
        dataStore.edit { it[Keys.GIT_USERNAME] = username }
    }

    val gitToken: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.GIT_TOKEN] ?: ""
    }

    suspend fun setGitToken(token: String) {
        dataStore.edit { it[Keys.GIT_TOKEN] = token }
    }
}

