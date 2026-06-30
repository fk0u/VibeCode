package com.vibecode.app.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * File utility functions for size formatting, extension handling, and path operations.
 */
object FileUtils {

    private val sizeFormat = DecimalFormat("#.##")
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    /**
     * Format file size to human-readable string.
     * e.g., 1024 → "1 KB", 1048576 → "1 MB"
     */
    fun formatFileSize(sizeInBytes: Long): String {
        return when {
            sizeInBytes < 1024 -> "$sizeInBytes B"
            sizeInBytes < 1024 * 1024 -> "${sizeFormat.format(sizeInBytes / 1024.0)} KB"
            sizeInBytes < 1024 * 1024 * 1024 -> "${sizeFormat.format(sizeInBytes / (1024.0 * 1024))} MB"
            else -> "${sizeFormat.format(sizeInBytes / (1024.0 * 1024 * 1024))} GB"
        }
    }

    /**
     * Format timestamp to readable date string.
     */
    fun formatDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    /**
     * Format time ago (relative time).
     * e.g., "2 minutes ago", "1 hour ago", "3 days ago"
     */
    fun formatTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24
        val weeks = days / 7
        val months = days / 30

        return when {
            seconds < 60 -> "just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            weeks < 4 -> "${weeks}w ago"
            months < 12 -> "${months}mo ago"
            else -> "${days / 365}y ago"
        }
    }

    /**
     * Get file extension from path.
     */
    fun getExtension(path: String): String {
        return path.substringAfterLast('.', "").lowercase()
    }

    /**
     * Get file name from path.
     */
    fun getFileName(path: String): String {
        return path.substringAfterLast('/').substringAfterLast('\\')
    }

    /**
     * Get parent directory path.
     */
    fun getParentPath(path: String): String {
        val separator = if (path.contains('\\')) '\\' else '/'
        return path.substringBeforeLast(separator, "")
    }

    /**
     * Check if a file is a text file (based on extension).
     */
    fun isTextFile(fileName: String): Boolean {
        val ext = getExtension(fileName)
        return ext in textExtensions || ext.isEmpty()
    }

    /**
     * Check if a file is an image file.
     */
    fun isImageFile(fileName: String): Boolean {
        return getExtension(fileName) in imageExtensions
    }

    /**
     * Check if a file is a binary file (non-text).
     */
    fun isBinaryFile(fileName: String): Boolean {
        return getExtension(fileName) in binaryExtensions
    }

    private val textExtensions = setOf(
        "txt", "text", "md", "markdown", "mdx",
        "html", "htm", "xhtml", "css", "scss", "sass", "less",
        "js", "jsx", "mjs", "cjs", "ts", "tsx", "mts", "cts",
        "json", "jsonc", "json5", "xml", "xsd", "xsl", "xslt", "svg",
        "yaml", "yml", "toml", "ini", "cfg", "conf", "properties",
        "java", "kt", "kts", "groovy", "gradle", "scala",
        "py", "pyw", "rb", "php", "pl", "pm", "lua", "r",
        "c", "h", "cpp", "cc", "cxx", "hpp", "hxx", "cs",
        "rs", "go", "swift", "m", "mm", "dart",
        "sh", "bash", "zsh", "fish", "ps1", "psm1", "bat", "cmd",
        "sql", "mysql", "pgsql", "graphql", "gql",
        "dockerfile", "tf", "hcl", "proto",
        "diff", "patch", "log", "env",
        "gitignore", "gitattributes", "editorconfig",
        "ex", "exs", "erl", "hrl", "clj", "cljs",
        "hs", "lhs", "fs", "fsx", "ml", "mli",
        "vue", "svelte", "astro", "zig", "nim", "v",
        "tex", "latex", "rst", "adoc", "asciidoc",
        "csv", "tsv"
    )

    private val imageExtensions = setOf(
        "png", "jpg", "jpeg", "gif", "webp", "bmp", "ico", "svg", "tiff", "tif"
    )

    private val binaryExtensions = setOf(
        "zip", "tar", "gz", "bz2", "7z", "rar",
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
        "exe", "dll", "so", "dylib", "a", "o",
        "class", "jar", "war", "ear",
        "apk", "aab", "dex",
        "wasm", "woff", "woff2", "ttf", "otf", "eot",
        "mp3", "wav", "ogg", "flac", "aac", "m4a",
        "mp4", "avi", "mkv", "mov", "webm",
        "png", "jpg", "jpeg", "gif", "webp", "bmp", "ico", "tiff",
        "db", "sqlite", "sqlite3"
    )
}
