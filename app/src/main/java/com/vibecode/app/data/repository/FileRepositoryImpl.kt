package com.vibecode.app.data.repository

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.vibecode.app.data.preferences.AppPreferences
import com.vibecode.app.domain.model.FileNode
import com.vibecode.app.domain.repository.FileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [FileRepository] using Android's Storage Access Framework (SAF).
 * Handles all file I/O operations through content URIs for scoped storage compatibility.
 */
@Singleton
class FileRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: AppPreferences
) : FileRepository {

    private val contentResolver get() = context.contentResolver

    override suspend fun openDirectory(treeUriString: String): Result<FileNode> =
        withContext(Dispatchers.IO) {
            try {
                val treeUri = Uri.parse(treeUriString)
                val documentFile = DocumentFile.fromTreeUri(context, treeUri)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("Cannot open directory: $treeUriString")
                    )

                val rootNode = buildFileTree(documentFile, depth = 0)
                Result.success(rootNode)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun loadChildren(directoryPath: String, depth: Int): Result<List<FileNode>> =
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(directoryPath)
                val documentFile = DocumentFile.fromTreeUri(context, uri)
                    ?: DocumentFile.fromSingleUri(context, uri)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("Cannot access: $directoryPath")
                    )

                val children = documentFile.listFiles()
                    .sortedWith(compareBy<DocumentFile> { !it.isDirectory }.thenBy { it.name?.lowercase() })
                    .mapNotNull { child ->
                        child.name?.let { name ->
                            FileNode(
                                name = name,
                                path = child.uri.toString(),
                                isDirectory = child.isDirectory,
                                depth = depth,
                                size = if (child.isFile) child.length() else null,
                                lastModified = child.lastModified()
                            )
                        }
                    }

                Result.success(children)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun readFile(filePath: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val inputStream = if (filePath.startsWith("content://")) {
                    contentResolver.openInputStream(Uri.parse(filePath))
                } else {
                    java.io.FileInputStream(java.io.File(filePath))
                } ?: return@withContext Result.failure(
                    IllegalStateException("Cannot read file: $filePath")
                )

                val content = inputStream.use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                        reader.readText()
                    }
                }

                Result.success(content)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun writeFile(filePath: String, content: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val outputStream = if (filePath.startsWith("content://")) {
                    contentResolver.openOutputStream(Uri.parse(filePath), "wt")
                } else {
                    java.io.FileOutputStream(java.io.File(filePath))
                } ?: return@withContext Result.failure(
                    IllegalStateException("Cannot write to file: $filePath")
                )

                outputStream.use { stream ->
                    OutputStreamWriter(stream, Charsets.UTF_8).use { writer ->
                        writer.write(content)
                        writer.flush()
                    }
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun createFile(parentPath: String, fileName: String): Result<FileNode> =
        withContext(Dispatchers.IO) {
            try {
                val parentUri = Uri.parse(parentPath)
                val parentDoc = DocumentFile.fromTreeUri(context, parentUri)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("Parent directory not found: $parentPath")
                    )

                // Determine MIME type from extension
                val mimeType = getMimeTypeFromFileName(fileName)

                val newFile = parentDoc.createFile(mimeType, fileName)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Failed to create file: $fileName")
                    )

                Result.success(
                    FileNode(
                        name = newFile.name ?: fileName,
                        path = newFile.uri.toString(),
                        isDirectory = false,
                        size = 0L,
                        lastModified = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun createDirectory(parentPath: String, dirName: String): Result<FileNode> =
        withContext(Dispatchers.IO) {
            try {
                val parentUri = Uri.parse(parentPath)
                val parentDoc = DocumentFile.fromTreeUri(context, parentUri)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("Parent directory not found: $parentPath")
                    )

                val newDir = parentDoc.createDirectory(dirName)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Failed to create directory: $dirName")
                    )

                Result.success(
                    FileNode(
                        name = newDir.name ?: dirName,
                        path = newDir.uri.toString(),
                        isDirectory = true,
                        lastModified = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun deleteFile(path: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(path)
                val documentFile = DocumentFile.fromSingleUri(context, uri)
                    ?: DocumentFile.fromTreeUri(context, uri)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("File not found: $path")
                    )

                if (documentFile.delete()) {
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalStateException("Failed to delete: $path"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun renameFile(path: String, newName: String): Result<FileNode> =
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(path)
                val documentFile = DocumentFile.fromSingleUri(context, uri)
                    ?: DocumentFile.fromTreeUri(context, uri)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("File not found: $path")
                    )

                if (documentFile.renameTo(newName)) {
                    Result.success(
                        FileNode(
                            name = newName,
                            path = documentFile.uri.toString(),
                            isDirectory = documentFile.isDirectory,
                            size = if (documentFile.isFile) documentFile.length() else null,
                            lastModified = documentFile.lastModified()
                        )
                    )
                } else {
                    Result.failure(IllegalStateException("Failed to rename: $path"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override fun getPersistedTreeUri(): Flow<String?> = preferences.lastOpenedFolderUri

    override suspend fun persistTreeUri(uriString: String) {
        preferences.setLastOpenedFolderUri(uriString)
    }

    override suspend fun resolveToFilePath(uriString: String): String? {
        return try {
            val uri = Uri.parse(uriString)
            // Try to extract actual file path from the content URI
            // This works for document providers that expose file:// paths
            uri.path?.let { path ->
                // SAF URIs often contain the path after /document/
                val decodedPath = Uri.decode(path)
                if (decodedPath.contains(":")) {
                    val parts = decodedPath.split(":")
                    if (parts.size >= 2) {
                        val storagePart = parts[0].substringAfterLast("/")
                        val relativePath = parts[1]
                        if (storagePart == "primary") {
                            "/storage/emulated/0/$relativePath"
                        } else {
                            "/storage/$storagePart/$relativePath"
                        }
                    } else null
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }

    // --- Private helpers ---

    /**
     * Recursively build a file tree from a DocumentFile.
     * Only loads one level deep for performance; deeper levels are loaded lazily.
     */
    private fun buildFileTree(documentFile: DocumentFile, depth: Int): FileNode {
        val children = if (documentFile.isDirectory) {
            documentFile.listFiles()
                .sortedWith(
                    compareBy<DocumentFile> { !it.isDirectory }
                        .thenBy { it.name?.lowercase() }
                )
                .mapNotNull { child ->
                    child.name?.let { name ->
                        FileNode(
                            name = name,
                            path = child.uri.toString(),
                            isDirectory = child.isDirectory,
                            depth = depth + 1,
                            size = if (child.isFile) child.length() else null,
                            lastModified = child.lastModified()
                        )
                    }
                }
        } else {
            emptyList()
        }

        return FileNode(
            name = documentFile.name ?: "Unknown",
            path = documentFile.uri.toString(),
            isDirectory = documentFile.isDirectory,
            children = children,
            isExpanded = depth == 0, // Expand root by default
            depth = depth,
            size = if (documentFile.isFile) documentFile.length() else null,
            lastModified = documentFile.lastModified()
        )
    }

    /**
     * Get MIME type from file name for SAF createFile.
     * Defaults to "application/octet-stream" for unknown types.
     */
    private fun getMimeTypeFromFileName(fileName: String): String {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return when (extension) {
            "txt", "text" -> "text/plain"
            "html", "htm" -> "text/html"
            "css" -> "text/css"
            "js", "mjs" -> "text/javascript"
            "ts" -> "text/typescript"
            "json" -> "application/json"
            "xml" -> "text/xml"
            "md", "markdown" -> "text/markdown"
            "kt", "kts" -> "text/x-kotlin"
            "java" -> "text/x-java-source"
            "py" -> "text/x-python"
            "rb" -> "text/x-ruby"
            "rs" -> "text/x-rust"
            "go" -> "text/x-go"
            "c", "h" -> "text/x-c"
            "cpp", "cc", "cxx", "hpp" -> "text/x-c++src"
            "cs" -> "text/x-csharp"
            "swift" -> "text/x-swift"
            "yaml", "yml" -> "text/yaml"
            "toml" -> "text/toml"
            "sh", "bash" -> "text/x-shellscript"
            "sql" -> "text/x-sql"
            "svg" -> "image/svg+xml"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "gif" -> "image/gif"
            "pdf" -> "application/pdf"
            "zip" -> "application/zip"
            else -> "application/octet-stream"
        }
    }

    override suspend fun searchFiles(
        rootUriString: String,
        query: String
    ): Result<List<com.vibecode.app.domain.model.SearchResult>> =
        withContext(Dispatchers.IO) {
            try {
                val results = mutableListOf<com.vibecode.app.domain.model.SearchResult>()
                val rootUri = Uri.parse(rootUriString)
                val rootDoc = DocumentFile.fromTreeUri(context, rootUri)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("Invalid root directory: $rootUriString")
                    )

                fun search(doc: DocumentFile) {
                    if (doc.isDirectory) {
                        doc.listFiles().forEach { child ->
                            search(child)
                        }
                    } else if (doc.isFile) {
                        val fileName = doc.name ?: "Unknown"
                        if (com.vibecode.app.util.FileUtils.isTextFile(fileName)) {
                            try {
                                context.contentResolver.openInputStream(doc.uri)?.use { stream ->
                                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                                        var lineNum = 1
                                        var line = reader.readLine()
                                        while (line != null) {
                                            if (line.contains(query, ignoreCase = true)) {
                                                results.add(
                                                    com.vibecode.app.domain.model.SearchResult(
                                                        fileName = fileName,
                                                        filePath = doc.uri.toString(),
                                                        lineNumber = lineNum,
                                                        lineContent = line.trim()
                                                    )
                                                )
                                            }
                                            lineNum++
                                            line = reader.readLine()
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                // Skip files that failed to read
                            }
                        }
                    }
                }

                search(rootDoc)
                Result.success(results)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}

