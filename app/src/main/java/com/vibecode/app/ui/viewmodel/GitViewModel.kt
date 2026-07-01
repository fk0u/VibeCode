package com.vibecode.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecode.app.domain.model.GitStatus
import com.vibecode.app.domain.repository.GitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.vibecode.app.data.preferences.AppPreferences

/**
 * ViewModel for Git operations.
 * Manages repository status, staging, committing, and log display.
 */
@HiltViewModel
class GitViewModel @Inject constructor(
    private val gitRepository: GitRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    val gitUsername = appPreferences.gitUsername
    val gitToken = appPreferences.gitToken

    private val _gitStatus = MutableStateFlow(GitStatus())
    val gitStatus: StateFlow<GitStatus> = _gitStatus.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // --- Remote Git Clone & Branches ---
    private val _isCloning = MutableStateFlow(false)
    val isCloning: StateFlow<Boolean> = _isCloning.asStateFlow()

    private val _branches = MutableStateFlow<List<String>>(emptyList())
    val branches: StateFlow<List<String>> = _branches.asStateFlow()

    private val _cloneSuccess = MutableStateFlow<String?>(null)
    val cloneSuccess: StateFlow<String?> = _cloneSuccess.asStateFlow()

    private var currentRepoPath: String? = null

    /**
     * Set the repository directory and refresh status.
     */
    fun setRepositoryPath(path: String) {
        currentRepoPath = path
        refreshStatus()
    }

    /**
     * Refresh git status for the current repository.
     */
    fun refreshStatus() {
        val repoPath = currentRepoPath ?: return

        viewModelScope.launch {
            _isLoading.value = true

            // First check if it's a git repo
            if (!gitRepository.isRepository(repoPath)) {
                _gitStatus.value = GitStatus(isRepository = false)
                _isLoading.value = false
                return@launch
            }

            gitRepository.getStatus(repoPath)
                .onSuccess { status ->
                    _gitStatus.value = status
                    refreshBranches()
                }
                .onFailure { error ->
                    _error.value = "Git status failed: ${error.message}"
                }

            _isLoading.value = false
        }
    }

    /**
     * Initialize a new git repository.
     */
    fun initRepository() {
        val repoPath = currentRepoPath ?: return

        viewModelScope.launch {
            _isLoading.value = true
            gitRepository.initRepository(repoPath)
                .onSuccess {
                    refreshStatus()
                }
                .onFailure { error ->
                    _error.value = "Git init failed: ${error.message}"
                }
            _isLoading.value = false
        }
    }

    /**
     * Stage a specific file.
     */
    fun stageFile(filePath: String) {
        val repoPath = currentRepoPath ?: return

        viewModelScope.launch {
            gitRepository.stageFile(repoPath, filePath)
                .onSuccess { refreshStatus() }
                .onFailure { error ->
                    _error.value = "Stage failed: ${error.message}"
                }
        }
    }

    /**
     * Stage all changes.
     */
    fun stageAll() {
        val repoPath = currentRepoPath ?: return

        viewModelScope.launch {
            gitRepository.stageAll(repoPath)
                .onSuccess { refreshStatus() }
                .onFailure { error ->
                    _error.value = "Stage all failed: ${error.message}"
                }
        }
    }

    /**
     * Unstage a specific file.
     */
    fun unstageFile(filePath: String) {
        val repoPath = currentRepoPath ?: return

        viewModelScope.launch {
            gitRepository.unstageFile(repoPath, filePath)
                .onSuccess { refreshStatus() }
                .onFailure { error ->
                    _error.value = "Unstage failed: ${error.message}"
                }
        }
    }

    /**
     * Commit staged changes.
     */
    fun commit(message: String, authorName: String = "VibeCode User", authorEmail: String = "user@vibecode.app") {
        val repoPath = currentRepoPath ?: return

        if (message.isBlank()) {
            _error.value = "Commit message cannot be empty"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            gitRepository.commit(repoPath, message, authorName, authorEmail)
                .onSuccess { refreshStatus() }
                .onFailure { error ->
                    _error.value = "Commit failed: ${error.message}"
                }
            _isLoading.value = false
        }
    }

    /**
     * Get diff for a file.
     */
    fun getDiff(filePath: String, onResult: (String) -> Unit) {
        val repoPath = currentRepoPath ?: return

        viewModelScope.launch {
            gitRepository.getDiff(repoPath, filePath)
                .onSuccess { diff ->
                    onResult(diff)
                }
                .onFailure { error ->
                    _error.value = "Diff failed: ${error.message}"
                }
        }
    }

    /**
     * Refresh the list of local branches.
     */
    fun refreshBranches() {
        val repoPath = currentRepoPath ?: return
        viewModelScope.launch {
            gitRepository.getBranches(repoPath)
                .onSuccess { list ->
                    _branches.value = list
                }
                .onFailure {
                    // Ignore or clear
                    _branches.value = emptyList()
                }
        }
    }

    /**
     * Switch to an existing branch.
     */
    fun checkoutBranch(branchName: String) {
        val repoPath = currentRepoPath ?: return
        viewModelScope.launch {
            _isLoading.value = true
            gitRepository.checkoutBranch(repoPath, branchName)
                .onSuccess {
                    refreshStatus()
                }
                .onFailure { error ->
                    _error.value = "Checkout failed: ${error.message}"
                }
            _isLoading.value = false
        }
    }

    /**
     * Create a new branch and switch to it.
     */
    fun createBranch(branchName: String) {
        val repoPath = currentRepoPath ?: return
        viewModelScope.launch {
            _isLoading.value = true
            gitRepository.createBranch(repoPath, branchName)
                .onSuccess {
                    refreshStatus()
                }
                .onFailure { error ->
                    _error.value = "Branch creation failed: ${error.message}"
                }
            _isLoading.value = false
        }
    }

    /**
     * Clone a remote Git repository.
     */
    fun cloneRepository(uri: String, targetPath: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isCloning.value = true
            _error.value = null
            gitRepository.cloneRepository(uri, targetPath)
                .onSuccess {
                    _cloneSuccess.value = targetPath
                    onSuccess()
                }
                .onFailure { error ->
                    _error.value = "Clone failed: ${error.message}"
                }
            _isCloning.value = false
        }
    }

    /**
     * Clear the clone success state.
     */
    fun clearCloneSuccess() {
        _cloneSuccess.value = null
    }

    /**
     * Get file content at commit HEAD (original content for diffing).
     */
    fun getOriginalFileContent(filePath: String, onResult: (String) -> Unit) {
        val repoPath = currentRepoPath ?: return
        viewModelScope.launch {
            gitRepository.getFileContentAtCommit(repoPath, filePath, "HEAD")
                .onSuccess { content ->
                    onResult(content)
                }
                .onFailure {
                    onResult("") // Fallback
                }
        }
    }

    /**
     * Clear error state.
     */
    fun clearError() {
        _error.value = null
    }

    /**
     * Push current branch to remote.
     */
    fun push(onSuccess: () -> Unit = {}) {
        val repoPath = currentRepoPath ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val user = appPreferences.gitUsername.first()
            val token = appPreferences.gitToken.first()
            gitRepository.push(repoPath, user, token)
                .onSuccess {
                    refreshStatus()
                    onSuccess()
                }
                .onFailure { error ->
                    _error.value = "Push failed: ${error.message}"
                }
            _isLoading.value = false
        }
    }

    /**
     * Pull updates from remote.
     */
    fun pull(onSuccess: () -> Unit = {}) {
        val repoPath = currentRepoPath ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val user = appPreferences.gitUsername.first()
            val token = appPreferences.gitToken.first()
            gitRepository.pull(repoPath, user, token)
                .onSuccess {
                    refreshStatus()
                    onSuccess()
                }
                .onFailure { error ->
                    _error.value = "Pull failed: ${error.message}"
                }
            _isLoading.value = false
        }
    }

    /**
     * Add a remote repository url.
     */
    fun addRemote(name: String, uri: String) {
        val repoPath = currentRepoPath ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            gitRepository.addRemote(repoPath, name, uri)
                .onSuccess {
                    refreshStatus()
                }
                .onFailure { error ->
                    _error.value = "Failed to add remote: ${error.message}"
                }
            _isLoading.value = false
        }
    }

    /**
     * Save Git credentials to app preferences.
     */
    fun saveCredentials(username: String, token: String) {
        viewModelScope.launch {
            appPreferences.setGitUsername(username)
            appPreferences.setGitToken(token)
        }
    }
}

