@file:SuppressLint("SetJavaScriptEnabled")

package com.vibecode.app.ui.component.editor

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.vibecode.app.util.Constants

/**
 * Composable wrapper for the Monaco Editor WebView.
 *
 * Hosts a WebView that loads the Monaco Editor HTML from local assets.
 * Provides bidirectional communication via [MonacoBridge].
 *
 * @param bridge MonacoBridge instance for Kotlin ↔ JS communication
 * @param modifier Compose modifier
 * @param onWebViewReady Callback when WebView is configured and ready
 */
@Composable
fun MonacoEditorView(
    bridge: MonacoBridge,
    modifier: Modifier = Modifier,
    onWebViewReady: (WebView) -> Unit = {}
) {
    val context = LocalContext.current

    // Remember WebView instance to avoid recreation
    val webView = remember {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            // Configure WebView settings for Monaco
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = true

                // Performance optimizations
                cacheMode = WebSettings.LOAD_NO_CACHE
                setRenderPriority(WebSettings.RenderPriority.HIGH)

                // Text & layout
                defaultTextEncodingName = "UTF-8"
                loadWithOverviewMode = true
                useWideViewPort = true

                // Disable zoom (handled by Monaco)
                builtInZoomControls = false
                displayZoomControls = false
                setSupportZoom(false)

                // Allow local file access for assets
                @Suppress("DEPRECATION")
                allowFileAccessFromFileURLs = true
                @Suppress("DEPRECATION")
                allowUniversalAccessFromFileURLs = true
            }

            // Add JavaScript interface for Kotlin communication
            addJavascriptInterface(bridge, Constants.MONACO_BRIDGE_NAME)

            // Set up WebView clients
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    // Page loaded, Monaco will initialize itself
                }
            }

            webChromeClient = WebChromeClient()

            // Set background color to match editor
            setBackgroundColor(android.graphics.Color.parseColor("#1E1E1E"))

            // Load the Monaco editor HTML
            loadUrl(Constants.MONACO_EDITOR_HTML)
        }
    }

    // Notify parent when WebView is ready
    LaunchedEffect(webView) {
        onWebViewReady(webView)
    }

    // Clean up WebView on dispose
    DisposableEffect(Unit) {
        onDispose {
            webView.apply {
                removeJavascriptInterface(Constants.MONACO_BRIDGE_NAME)
                stopLoading()
                loadUrl("about:blank")
                clearHistory()
                clearCache(true)
                destroy()
            }
        }
    }

    // Embed WebView in Compose
    AndroidView(
        factory = { webView },
        modifier = modifier
    )
}

/**
 * Extension functions for WebView to call Monaco editor JavaScript functions.
 * Each function corresponds to a function defined in editor.html.
 */

/** Set editor content and language */
fun WebView.setEditorContent(text: String, language: String) {
    val escapedText = escapeForJs(text)
    evaluateJavascript("setContent('$escapedText', '$language')", null)
}

/** Get current editor content */
fun WebView.getEditorContent(callback: (String) -> Unit) {
    evaluateJavascript("getContent()") { result ->
        // Remove surrounding quotes from JS string result
        val content = result?.removeSurrounding("\"")?.unescapeJs() ?: ""
        callback(content)
    }
}

/** Set editor theme */
fun WebView.setEditorTheme(theme: String) {
    evaluateJavascript("setTheme('$theme')", null)
}

/** Set editor language */
fun WebView.setEditorLanguage(language: String) {
    evaluateJavascript("setLanguage('$language')", null)
}

/** Set cursor position */
fun WebView.setEditorCursorPosition(line: Int, column: Int) {
    evaluateJavascript("setCursorPosition($line, $column)", null)
}

/** Set font size */
fun WebView.setEditorFontSize(size: Float) {
    evaluateJavascript("setFontSize($size)", null)
}

/** Set tab size */
fun WebView.setEditorTabSize(size: Int) {
    evaluateJavascript("setTabSize($size)", null)
}

/** Toggle word wrap */
fun WebView.setEditorWordWrap(enabled: Boolean) {
    evaluateJavascript("setWordWrap($enabled)", null)
}

/** Toggle minimap */
fun WebView.setEditorMinimap(enabled: Boolean) {
    evaluateJavascript("setMinimap($enabled)", null)
}

/** Toggle line numbers */
fun WebView.setEditorLineNumbers(enabled: Boolean) {
    evaluateJavascript("setLineNumbers($enabled)", null)
}

/** Set read-only mode */
fun WebView.setEditorReadOnly(readOnly: Boolean) {
    evaluateJavascript("setReadOnly($readOnly)", null)
}

/** Focus the editor */
fun WebView.focusEditor() {
    evaluateJavascript("focusEditor()", null)
}

/** Execute an editor action */
fun WebView.executeEditorAction(actionId: String) {
    evaluateJavascript("executeAction('$actionId')", null)
}

/** Undo */
fun WebView.editorUndo() {
    evaluateJavascript("undo()", null)
}

/** Redo */
fun WebView.editorRedo() {
    evaluateJavascript("redo()", null)
}

/** Format document */
fun WebView.formatEditorDocument() {
    evaluateJavascript("formatDocument()", null)
}

/** Go to line */
fun WebView.goToEditorLine(lineNumber: Int) {
    evaluateJavascript("goToLine($lineNumber)", null)
}

/** Set scroll position */
fun WebView.setEditorScrollPosition(scrollTop: Int, scrollLeft: Int = 0) {
    evaluateJavascript("setScrollPosition($scrollTop, $scrollLeft)", null)
}

/** Show side-by-side git diff */
fun WebView.showEditorDiff(original: String, modified: String, language: String) {
    val escapedOriginal = escapeForJs(original)
    val escapedModified = escapeForJs(modified)
    evaluateJavascript("showDiff('$escapedOriginal', '$escapedModified', '$language')", null)
}

/** Hide git diff and return to single editor */
fun WebView.hideEditorDiff() {
    evaluateJavascript("hideDiff()", null)
}

// --- Utility functions ---

/**
 * Escape a string for safe injection into JavaScript.
 * Handles newlines, quotes, backslashes, and unicode.
 */
private fun escapeForJs(text: String): String {
    return text
        .replace("\\", "\\\\")
        .replace("'", "\\'")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
        .replace("\u0000", "")
}

/**
 * Unescape a JavaScript string result.
 */
private fun String.unescapeJs(): String {
    return this
        .replace("\\n", "\n")
        .replace("\\r", "\r")
        .replace("\\t", "\t")
        .replace("\\'", "'")
        .replace("\\\"", "\"")
        .replace("\\\\", "\\")
}
