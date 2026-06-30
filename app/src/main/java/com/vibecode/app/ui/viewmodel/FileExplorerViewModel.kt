package com.vibecode.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecode.app.domain.model.FileNode
import com.vibecode.app.domain.repository.FileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the file explorer sidebar.
 * Manages the file tree state, CRUD operations, and SAF folder integration.
 */
@HiltViewModel
class FileExplorerViewModel @Inject constructor(
    private val fileRepository: FileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FileExplorerUiState())
    val uiState: StateFlow<FileExplorerUiState> = _uiState.asStateFlow()

    private val _rootNode = MutableStateFlow<FileNode?>(null)
    val rootNode: StateFlow<FileNode?> = _rootNode.asStateFlow()

    init {
        // Try to restore last opened folder
        viewModelScope.launch {
            fileRepository.getPersistedTreeUri().collect { uri ->
                if (uri != null && _rootNode.value == null) {
                    openDirectory(uri)
                }
            }
        }
    }

    /**
     * Open a directory from a SAF tree URI.
     */
    fun openDirectory(treeUriString: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            fileRepository.openDirectory(treeUriString)
                .onSuccess { root ->
                    _rootNode.value = root
                    fileRepository.persistTreeUri(treeUriString)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        currentDirectoryUri = treeUriString
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to open directory"
                    )
                }
        }
    }

    /**
     * Toggle expand/collapse for a directory node.
     */
    fun toggleExpand(node: FileNode) {
        if (!node.isDirectory) return

        viewModelScope.launch {
            val currentRoot = _rootNode.value ?: return@launch

            if (node.isExpanded) {
                // Collapse: just toggle the flag
                _rootNode.value = toggleNodeExpanded(currentRoot, node.path, false)
            } else {
                // Expand: load children if not yet loaded
                if (node.children.isEmpty()) {
                    fileRepository.loadChildren(node.path, node.depth + 1)
                        .onSuccess { children ->
                            val updatedRoot = updateNodeChildren(currentRoot, node.path, children)
                            _rootNode.value = toggleNodeExpanded(updatedRoot, node.path, true)
                        }
                        .onFailure {
                            _rootNode.value = toggleNodeExpanded(currentRoot, node.path, true)
                        }
                } else {
                    _rootNode.value = toggleNodeExpanded(currentRoot, node.path, true)
                }
            }
        }
    }

    /**
     * Create a new file in the specified parent directory.
     */
    fun createFile(parentNode: FileNode, fileName: String) {
        viewModelScope.launch {
            fileRepository.createFile(parentNode.path, fileName)
                .onSuccess { refreshCurrentDirectory() }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to create file: ${error.message}"
                    )
                }
        }
    }

    /**
     * Create a new folder in the specified parent directory.
     */
    fun createFolder(parentNode: FileNode, folderName: String) {
        viewModelScope.launch {
            fileRepository.createDirectory(parentNode.path, folderName)
                .onSuccess { refreshCurrentDirectory() }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to create folder: ${error.message}"
                    )
                }
        }
    }

    /**
     * Delete a file or folder.
     */
    fun deleteNode(node: FileNode) {
        viewModelScope.launch {
            fileRepository.deleteFile(node.path)
                .onSuccess { refreshCurrentDirectory() }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to delete: ${error.message}"
                    )
                }
        }
    }

    /**
     * Rename a file or folder.
     */
    fun renameNode(node: FileNode, newName: String) {
        viewModelScope.launch {
            fileRepository.renameFile(node.path, newName)
                .onSuccess { refreshCurrentDirectory() }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to rename: ${error.message}"
                    )
                }
        }
    }

    /**
     * Refresh the current directory tree.
     */
    fun refreshCurrentDirectory() {
        val currentUri = _uiState.value.currentDirectoryUri ?: return
        openDirectory(currentUri)
    }

    /**
     * Clear error state.
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Set visibility of the Create File dialog.
     */
    fun setCreateFileDialogVisible(visible: Boolean, parentNode: FileNode? = null) {
        _uiState.value = _uiState.value.copy(
            showCreateFileDialog = visible,
            selectedNodeForAction = parentNode
        )
    }

    /**
     * Set visibility of the Create Folder dialog.
     */
    fun setCreateFolderDialogVisible(visible: Boolean, parentNode: FileNode? = null) {
        _uiState.value = _uiState.value.copy(
            showCreateFolderDialog = visible,
            selectedNodeForAction = parentNode
        )
    }

    /**
     * Set visibility of the Rename dialog.
     */
    fun setRenameDialogVisible(visible: Boolean, node: FileNode? = null) {
        _uiState.value = _uiState.value.copy(
            showRenameDialog = visible,
            selectedNodeForAction = node
        )
    }

    /**
     * Set visibility of the Delete Confirmation dialog.
     */
    fun setDeleteConfirmationVisible(visible: Boolean, node: FileNode? = null) {
        _uiState.value = _uiState.value.copy(
            showDeleteConfirmation = visible,
            selectedNodeForAction = node
        )
    }


    /**
     * Resolve a content URI to a real file path (for git operations).
     */
    suspend fun resolveToFilePath(uriString: String): String? {
        return fileRepository.resolveToFilePath(uriString)
    }

    // --- Private helpers for immutable tree updates ---

    /**
     * Search query matching lines inside the opened workspace directory.
     */
    fun searchInFiles(query: String) {
        val rootUri = _uiState.value.currentDirectoryUri
        if (rootUri == null) {
            _uiState.value = _uiState.value.copy(error = "No workspace directory is opened")
            return
        }

        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            isSearching = true
        )

        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                searchResults = emptyList(),
                isSearching = false
            )
            return
        }

        viewModelScope.launch {
            fileRepository.searchFiles(rootUri, query)
                .onSuccess { results ->
                    _uiState.value = _uiState.value.copy(
                        searchResults = results,
                        isSearching = false
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        searchResults = emptyList(),
                        isSearching = false,
                        error = "Search failed: ${error.message}"
                    )
                }
        }
    }

    private fun toggleNodeExpanded(
        node: FileNode,
        targetPath: String,
        expanded: Boolean
    ): FileNode {
        if (node.path == targetPath) {
            return node.copy(isExpanded = expanded)
        }
        if (node.isDirectory && node.children.isNotEmpty()) {
            return node.copy(
                children = node.children.map { child ->
                    toggleNodeExpanded(child, targetPath, expanded)
                }
            )
        }
        return node
    }

    private fun updateNodeChildren(
        node: FileNode,
        targetPath: String,
        newChildren: List<FileNode>
    ): FileNode {
        if (node.path == targetPath) {
            return node.copy(children = newChildren)
        }
        if (node.isDirectory && node.children.isNotEmpty()) {
            return node.copy(
                children = node.children.map { child ->
                    updateNodeChildren(child, targetPath, newChildren)
                }
            )
        }
        return node
    }
}

/**
 * UI state for the file explorer.
 */
data class FileExplorerUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentDirectoryUri: String? = null,
    val showCreateFileDialog: Boolean = false,
    val showCreateFolderDialog: Boolean = false,
    val showRenameDialog: Boolean = false,
    val showDeleteConfirmation: Boolean = false,
    val selectedNodeForAction: FileNode? = null,
    val searchQuery: String = "",
    val searchResults: List<com.vibecode.app.domain.model.SearchResult> = emptyList(),
    val isSearching: Boolean = false
)

