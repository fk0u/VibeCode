package com.vibecode.app.domain.model

/**
 * Represents a search result match for global search.
 *
 * @param fileName Name of the file containing the match
 * @param filePath Absolute path or content URI string
 * @param lineNumber 1-indexed line number of the match
 * @param lineContent The text content of the matching line
 */
data class SearchResult(
    val fileName: String,
    val filePath: String,
    val lineNumber: Int,
    val lineContent: String
)
