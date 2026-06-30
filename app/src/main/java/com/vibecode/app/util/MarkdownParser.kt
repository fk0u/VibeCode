package com.vibecode.app.util

import java.util.regex.Pattern

/**
 * A Kotlin-native Markdown-to-HTML converter.
 * Fully offline, lightweight, and custom-tailored for rendering READMEs and documentation.
 */
object MarkdownParser {

    /**
     * Convert markdown string into structured HTML.
     */
    fun toHtml(markdown: String?): String {
        if (markdown.isNullOrEmpty()) return ""

        val lines = markdown.split("\n")
        val html = StringBuilder()
        var inList = false
        var inOrderedList = false
        var inCodeBlock = false
        var codeBlockLang = ""
        val codeContent = StringBuilder()

        for (line in lines) {
            val trimmed = line.trim()

            // Handle code block
            if (trimmed.startsWith("```")) {
                if (inCodeBlock) {
                    html.append("<pre><code class=\"language-").append(codeBlockLang).append("\">")
                    html.append(escapeHtml(codeContent.toString().trimEnd()))
                    html.append("</code></pre>\n")
                    codeContent.clear()
                    inCodeBlock = false
                } else {
                    codeBlockLang = trimmed.substring(3).trim()
                    inCodeBlock = true
                }
                continue
            }

            if (inCodeBlock) {
                codeContent.append(line).append("\n")
                continue
            }

            // Close lists if we hit empty line
            if (trimmed.isEmpty()) {
                if (inList) {
                    html.append("</ul>\n")
                    inList = false
                }
                if (inOrderedList) {
                    html.append("</ol>\n")
                    inOrderedList = false
                }
                html.append("<br/>\n")
                continue
            }

            // Headings
            if (trimmed.startsWith("#")) {
                val level = trimmed.takeWhile { it == '#' }.length
                if (level in 1..6 && trimmed.length > level && trimmed[level] == ' ') {
                    if (inList) { html.append("</ul>\n"); inList = false }
                    if (inOrderedList) { html.append("</ol>\n"); inOrderedList = false }
                    val content = trimmed.substring(level + 1)
                    html.append("<h").append(level).append(">")
                        .append(parseInline(content))
                        .append("</h").append(level).append(">\n")
                    continue
                }
            }

            // Blockquotes
            if (trimmed.startsWith(">")) {
                if (inList) { html.append("</ul>\n"); inList = false }
                if (inOrderedList) { html.append("</ol>\n"); inOrderedList = false }
                val content = trimmed.substring(1).trim()
                html.append("<blockquote>").append(parseInline(content)).append("</blockquote>\n")
                continue
            }

            // Unordered lists
            if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                if (inOrderedList) { html.append("</ol>\n"); inOrderedList = false }
                if (!inList) {
                    html.append("<ul>\n")
                    inList = true
                }
                val content = trimmed.substring(2)
                html.append("<li>").append(parseInline(content)).append("</li>\n")
                continue
            }

            // Ordered lists
            val olMatch = trimmed.matchOrderedList()
            if (olMatch != null) {
                if (inList) { html.append("</ul>\n"); inList = false }
                if (!inOrderedList) {
                    html.append("<ol>\n")
                    inOrderedList = true
                }
                html.append("<li>").append(parseInline(olMatch)).append("</li>\n")
                continue
            }

            // Regular paragraph/line
            if (inList) { html.append("</ul>\n"); inList = false }
            if (inOrderedList) { html.append("</ol>\n"); inOrderedList = false }
            html.append("<p>").append(parseInline(line)).append("</p>\n")
        }

        // Close any dangling lists or blocks
        if (inList) html.append("</ul>\n")
        if (inOrderedList) html.append("</ol>\n")
        if (inCodeBlock) {
            html.append("<pre><code>").append(escapeHtml(codeContent.toString().trimEnd())).append("</code></pre>\n")
        }

        return html.toString()
    }

    private fun String.matchOrderedList(): String? {
        val pattern = Pattern.compile("^\\d+\\.\\s+(.*)")
        val matcher = pattern.matcher(this)
        return if (matcher.matches()) matcher.group(1) else null
    }

    private fun parseInline(text: String): String {
        var parsed = escapeHtml(text)

        // Bold (**text** or __text__)
        parsed = parsed.replace(Regex("\\*\\*(.*?)\\*\\*"), "<strong>$1</strong>")
        parsed = parsed.replace(Regex("__(.*?)__"), "<strong>$1</strong>")

        // Italic (*text* or _text_)
        parsed = parsed.replace(Regex("\\*(.*?)\\*"), "<em>$1</em>")
        parsed = parsed.replace(Regex("_(.*?)_"), "<em>$1</em>")

        // Inline Code (`code`)
        parsed = parsed.replace(Regex("`(.*?)`"), "<code>$1</code>")

        // Images (![alt](url))
        parsed = parsed.replace(Regex("!\\[(.*?)\\]\\((.*?)\\)"), "<img src=\"$2\" alt=\"$1\"/>")

        // Links ([text](url))
        parsed = parsed.replace(Regex("\\[(.*?)\\]\\((.*?)\\)"), "<a href=\"$2\" target=\"_blank\">$1</a>")

        return parsed
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
    }
}
