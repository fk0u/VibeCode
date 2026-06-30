package com.vibecode.app.domain.model

/**
 * Represents a node in the file system tree.
 * Used by the file explorer sidebar to display the folder structure.
 *
 * @param name Display name of the file/folder
 * @param path Absolute path or content URI string
 * @param isDirectory Whether this node is a directory
 * @param children Child nodes (empty for files)
 * @param isExpanded Whether the directory is expanded in the tree view
 * @param depth Nesting depth for indentation
 * @param size File size in bytes (null for directories)
 * @param lastModified Last modification timestamp
 */
data class FileNode(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val children: List<FileNode> = emptyList(),
    val isExpanded: Boolean = false,
    val depth: Int = 0,
    val size: Long? = null,
    val lastModified: Long? = null
) {
    /**
     * File extension (lowercase), or empty string for directories/extensionless files
     */
    val extension: String
        get() = if (isDirectory) "" else name.substringAfterLast('.', "").lowercase()

    /**
     * Whether this is a hidden file (starts with dot)
     */
    val isHidden: Boolean
        get() = name.startsWith(".")

    companion object {
        /**
         * Create a root node from a directory path
         */
        fun createRoot(name: String, path: String): FileNode {
            return FileNode(
                name = name,
                path = path,
                isDirectory = true,
                isExpanded = true,
                depth = 0
            )
        }
    }
}
