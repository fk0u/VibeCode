package com.vibecode.app.domain.repository

import com.vibecode.app.domain.model.FileNode
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for file system operations.
 * Abstracts SAF (Storage Access Framework) and traditional file operations.
 */
interface FileRepository {

    /**
     * Open a directory and return its tree structure.
     * Uses SAF tree URI for scoped storage access.
     *
     * @param treeUriString The content URI string of the directory
     * @return Root FileNode with populated children
     */
    suspend fun openDirectory(treeUriString: String): Result<FileNode>

    /**
     * Load the children of a directory node.
     * Used for lazy loading in the file explorer tree.
     *
     * @param directoryPath The path/URI of the directory
     * @param depth The depth level for indentation
     * @return List of child FileNodes
     */
    suspend fun loadChildren(directoryPath: String, depth: Int): Result<List<FileNode>>

    /**
     * Read the text content of a file.
     *
     * @param filePath The path/URI of the file
     * @return File content as string
     */
    suspend fun readFile(filePath: String): Result<String>

    /**
     * Write text content to a file.
     *
     * @param filePath The path/URI of the file
     * @param content The text content to write
     */
    suspend fun writeFile(filePath: String, content: String): Result<Unit>

    /**
     * Create a new file in the specified directory.
     *
     * @param parentPath Parent directory path/URI
     * @param fileName Name of the new file
     * @return The created FileNode
     */
    suspend fun createFile(parentPath: String, fileName: String): Result<FileNode>

    /**
     * Create a new directory in the specified parent directory.
     *
     * @param parentPath Parent directory path/URI
     * @param dirName Name of the new directory
     * @return The created FileNode
     */
    suspend fun createDirectory(parentPath: String, dirName: String): Result<FileNode>

    /**
     * Delete a file or directory.
     *
     * @param path The path/URI of the file/directory to delete
     */
    suspend fun deleteFile(path: String): Result<Unit>

    /**
     * Rename a file or directory.
     *
     * @param path The path/URI of the file/directory
     * @param newName The new name
     * @return Updated FileNode
     */
    suspend fun renameFile(path: String, newName: String): Result<FileNode>

    /**
     * Get the persisted tree URI of the last opened directory.
     */
    fun getPersistedTreeUri(): Flow<String?>

    /**
     * Persist a tree URI for future access.
     */
    suspend fun persistTreeUri(uriString: String)

    /**
     * Get the real file path from a content URI (for git operations).
     * Returns null if path cannot be resolved.
     */
    suspend fun resolveToFilePath(uriString: String): String?

    /**
     * Search for a query term inside all text files recursively.
     *
     * @param rootUriString The parent folder Uri
     * @param query Search query text
     * @return List of SearchResult matching lines
     */
    suspend fun searchFiles(rootUriString: String, query: String): Result<List<com.vibecode.app.domain.model.SearchResult>>
}
