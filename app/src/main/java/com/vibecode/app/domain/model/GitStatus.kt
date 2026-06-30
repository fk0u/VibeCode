package com.vibecode.app.domain.model

/**
 * Represents the git status of a repository.
 *
 * @param isRepository Whether the current folder is a git repository
 * @param currentBranch Current branch name
 * @param modifiedFiles Files with unstaged modifications
 * @param stagedFiles Files staged for commit
 * @param untrackedFiles Untracked files
 * @param commitLog Recent commit history
 * @param hasRemote Whether a remote is configured
 * @param remoteName Name of the remote (e.g., "origin")
 */
data class GitStatus(
    val isRepository: Boolean = false,
    val currentBranch: String = "",
    val modifiedFiles: List<String> = emptyList(),
    val stagedFiles: List<String> = emptyList(),
    val untrackedFiles: List<String> = emptyList(),
    val commitLog: List<GitCommit> = emptyList(),
    val hasRemote: Boolean = false,
    val remoteName: String = ""
) {
    /**
     * Total number of changed files (modified + staged + untracked)
     */
    val totalChanges: Int
        get() = modifiedFiles.size + stagedFiles.size + untrackedFiles.size

    /**
     * Whether there are any uncommitted changes
     */
    val hasChanges: Boolean
        get() = totalChanges > 0

    /**
     * Whether there are staged files ready to commit
     */
    val readyToCommit: Boolean
        get() = stagedFiles.isNotEmpty()
}

/**
 * Represents a single git commit entry.
 */
data class GitCommit(
    val hash: String,
    val shortHash: String,
    val message: String,
    val author: String,
    val timestamp: Long,
    val isMerge: Boolean = false
)
