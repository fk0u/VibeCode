package com.vibecode.app.domain.repository

import com.vibecode.app.domain.model.GitCommit
import com.vibecode.app.domain.model.GitStatus

/**
 * Repository interface for Git operations.
 * Uses JGit for local git operations without requiring a git binary.
 */
interface GitRepository {

    /**
     * Initialize a new git repository in the specified directory.
     *
     * @param directoryPath Absolute path to the directory
     */
    suspend fun initRepository(directoryPath: String): Result<Unit>

    /**
     * Get the current status of the repository.
     *
     * @param directoryPath Absolute path to the repository root
     * @return Current GitStatus
     */
    suspend fun getStatus(directoryPath: String): Result<GitStatus>

    /**
     * Stage a file for commit (git add).
     *
     * @param directoryPath Repository root path
     * @param filePath Relative path of the file to stage
     */
    suspend fun stageFile(directoryPath: String, filePath: String): Result<Unit>

    /**
     * Stage all changes (git add -A).
     *
     * @param directoryPath Repository root path
     */
    suspend fun stageAll(directoryPath: String): Result<Unit>

    /**
     * Unstage a file (git reset HEAD).
     *
     * @param directoryPath Repository root path
     * @param filePath Relative path of the file to unstage
     */
    suspend fun unstageFile(directoryPath: String, filePath: String): Result<Unit>

    /**
     * Commit staged changes.
     *
     * @param directoryPath Repository root path
     * @param message Commit message
     * @param authorName Author name
     * @param authorEmail Author email
     */
    suspend fun commit(
        directoryPath: String,
        message: String,
        authorName: String = "VibeCode User",
        authorEmail: String = "user@vibecode.app"
    ): Result<Unit>

    /**
     * Get commit history (git log).
     *
     * @param directoryPath Repository root path
     * @param maxCount Maximum number of commits to return
     * @return List of GitCommit entries
     */
    suspend fun getLog(directoryPath: String, maxCount: Int = 50): Result<List<GitCommit>>

    /**
     * Get diff for a specific file.
     *
     * @param directoryPath Repository root path
     * @param filePath Relative path of the file
     * @return Diff text
     */
    suspend fun getDiff(directoryPath: String, filePath: String): Result<String>

    /**
     * Check if a directory is a git repository.
     *
     * @param directoryPath Path to check
     */
    suspend fun isRepository(directoryPath: String): Boolean

    /**
     * Get current branch name.
     *
     * @param directoryPath Repository root path
     */
    suspend fun getCurrentBranch(directoryPath: String): Result<String>

    /**
     * Clone a remote git repository to the specified local path.
     */
    suspend fun cloneRepository(uri: String, directoryPath: String): Result<Unit>

    /**
     * Get list of local branch names.
     */
    suspend fun getBranches(directoryPath: String): Result<List<String>>

    /**
     * Checkout an existing local branch.
     */
    suspend fun checkoutBranch(directoryPath: String, branchName: String): Result<Unit>

    /**
     * Create and switch to a new local branch.
     */
    suspend fun createBranch(directoryPath: String, branchName: String): Result<Unit>

    /**
     * Read the content of a file at a specific commit (e.g. "HEAD" or index).
     * Used for diffing.
     */
    suspend fun getFileContentAtCommit(directoryPath: String, filePath: String, commitRef: String = "HEAD"): Result<String>

    /**
     * Push changes to remote.
     */
    suspend fun push(directoryPath: String, username: String?, token: String?): Result<Unit>

    /**
     * Pull changes from remote.
     */
    suspend fun pull(directoryPath: String, username: String?, token: String?): Result<Unit>

    /**
     * Add a remote URL to the git configuration.
     */
    suspend fun addRemote(directoryPath: String, name: String, uri: String): Result<Unit>
}

