package com.vibecode.app.ui.component.editor

import android.webkit.JavascriptInterface
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Bidirectional bridge between Kotlin and the Monaco Editor JavaScript.
 *
 * - Kotlin → JS: Use [evaluateJavascript] methods on the WebView
 * - JS → Kotlin: Monaco calls [onEditorEvent] via @JavascriptInterface
 *
 * Events are emitted as [EditorEvent] through the [events] SharedFlow.
 */
class MonacoBridge {

    private val _events = MutableSharedFlow<EditorEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<EditorEvent> = _events.asSharedFlow()

    /**
     * JavaScript interface method called by Monaco editor.
     * Receives events from the JS side and emits them as EditorEvents.
     *
     * @param event Event name (e.g., "contentChanged", "cursorChanged")
     * @param data JSON string with event data
     */
    @JavascriptInterface
    fun onEditorEvent(event: String, data: String) {
        val editorEvent = when (event) {
            "editorReady" -> EditorEvent.EditorReady
            "contentChanged" -> EditorEvent.ContentChanged(data)
            "cursorChanged" -> EditorEvent.CursorChanged(data)
            "selectionChanged" -> EditorEvent.SelectionChanged(data)
            "saveRequested" -> EditorEvent.SaveRequested(data)
            "autoSave" -> EditorEvent.AutoSave(data)
            "commandPalette" -> EditorEvent.CommandPaletteRequested
            "quickOpen" -> EditorEvent.QuickOpenRequested
            "editorFocused" -> EditorEvent.EditorFocused
            "editorBlurred" -> EditorEvent.EditorBlurred
            "scrollChanged" -> EditorEvent.ScrollChanged(data)
            else -> EditorEvent.Unknown(event, data)
        }
        _events.tryEmit(editorEvent)
    }
}

/**
 * Sealed class representing events from the Monaco Editor.
 */
sealed class EditorEvent {
    /** Editor has finished loading and is ready */
    data object EditorReady : EditorEvent()

    /** Editor content has changed */
    data class ContentChanged(val data: String) : EditorEvent()

    /** Cursor position has changed */
    data class CursorChanged(val data: String) : EditorEvent()

    /** Text selection has changed */
    data class SelectionChanged(val data: String) : EditorEvent()

    /** User triggered save (Ctrl+S) */
    data class SaveRequested(val data: String) : EditorEvent()

    /** Auto-save triggered after edit delay */
    data class AutoSave(val data: String) : EditorEvent()

    /** User triggered command palette (Ctrl+Shift+P) */
    data object CommandPaletteRequested : EditorEvent()

    /** User triggered quick open (Ctrl+P) */
    data object QuickOpenRequested : EditorEvent()

    /** Editor gained focus */
    data object EditorFocused : EditorEvent()

    /** Editor lost focus */
    data object EditorBlurred : EditorEvent()

    /** Scroll position changed */
    data class ScrollChanged(val data: String) : EditorEvent()

    /** Unknown event type */
    data class Unknown(val event: String, val data: String) : EditorEvent()
}
