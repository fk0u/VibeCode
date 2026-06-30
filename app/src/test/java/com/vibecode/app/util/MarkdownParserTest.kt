package com.vibecode.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParserTest {

    @Test
    fun testHeaders() {
        val markdown = "# Hello World\n## Subheader"
        val html = MarkdownParser.toHtml(markdown)
        assertTrue(html.contains("<h1>Hello World</h1>"))
        assertTrue(html.contains("<h2>Subheader</h2>"))
    }

    @Test
    fun testBoldAndItalic() {
        val markdown = "This is **bold** and this is *italic* text."
        val html = MarkdownParser.toHtml(markdown)
        assertTrue(html.contains("<strong>bold</strong>"))
        assertTrue(html.contains("<em>italic</em>"))
    }

    @Test
    fun testCodeBlock() {
        val markdown = "```kotlin\nval x = 42\n```"
        val html = MarkdownParser.toHtml(markdown)
        assertTrue(html.contains("<pre><code class=\"language-kotlin\">val x = 42</code></pre>"))
    }

    @Test
    fun testInlineCode() {
        val markdown = "Use `val` to declare constants."
        val html = MarkdownParser.toHtml(markdown)
        assertTrue(html.contains("<code>val</code>"))
    }

    @Test
    fun testUnorderedList() {
        val markdown = "- Apple\n- Banana\n- Orange"
        val html = MarkdownParser.toHtml(markdown)
        assertTrue(html.contains("<ul>"))
        assertTrue(html.contains("<li>Apple</li>"))
        assertTrue(html.contains("<li>Banana</li>"))
        assertTrue(html.contains("<li>Orange</li>"))
    }
}
