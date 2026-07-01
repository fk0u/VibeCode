package com.vibecode.app.data.repository

import com.vibecode.app.domain.model.GitCommit
import com.vibecode.app.domain.model.GitStatus
import com.vibecode.app.domain.repository.GitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.api.errors.GitAPIException
import org.eclipse.jgit.lib.Repository
import org.eclipse.jgit.revwalk.RevWalk
import org.eclipse.jgit.storage.file.FileRepositoryBuilder
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [GitRepository] using JGit for local git operations.
 * Provides native Java-based git without requiring a git binary on the device.
 */
@Singleton
class GitRepositoryImpl @Inject constructor() : GitRepository {

    override suspend fun initRepository(directoryPath: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                Git.init()
                    .setDirectory(File(directoryPath))
                    .call()
                    .close()
                Result.success(Unit)
            } catch (e: GitAPIException) {
                Result.failure(e)
            }
        }

    override suspend fun getStatus(directoryPath: String): Result<GitStatus> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    val status = git.status().call()
                    val branch = git.repository.branch ?: "unknown"

                    // Collect modified, staged and untracked files
                    val modified = (status.modified + status.missing).toList().sorted()
                    val staged = (status.added + status.changed + status.removed).toList().sorted()
                    val untracked = status.untracked.toList().sorted()


                    // Check for remote
                    val remotes = git.remoteList().call()
                    val hasRemote = remotes.isNotEmpty()
                    val remoteName = remotes.firstOrNull()?.name ?: ""

                    // Get recent commits
                    val commits = try {
                        git.log()
                            .setMaxCount(20)
                            .call()
                            .map { revCommit ->
                                GitCommit(
                                    hash = revCommit.name,
                                    shortHash = revCommit.abbreviate(7).name(),
                                    message = revCommit.shortMessage,
                                    author = revCommit.authorIdent.name,
                                    timestamp = revCommit.commitTime.toLong() * 1000L,
                                    isMerge = revCommit.parentCount > 1
                                )
                            }
                    } catch (e: Exception) {
                        // No commits yet
                        emptyList()
                    }

                    Result.success(
                        GitStatus(
                            isRepository = true,
                            currentBranch = branch,
                            modifiedFiles = modified,
                            stagedFiles = staged,
                            untrackedFiles = untracked,
                            commitLog = commits,
                            hasRemote = hasRemote,
                            remoteName = remoteName
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun stageFile(directoryPath: String, filePath: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    git.add()
                        .addFilepattern(filePath)
                        .call()
                }
                Result.success(Unit)
            } catch (e: GitAPIException) {
                Result.failure(e)
            }
        }

    override suspend fun stageAll(directoryPath: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    git.add()
                        .addFilepattern(".")
                        .call()
                    // Also stage deletions
                    git.add()
                        .addFilepattern(".")
                        .setUpdate(true)
                        .call()
                }
                Result.success(Unit)
            } catch (e: GitAPIException) {
                Result.failure(e)
            }
        }

    override suspend fun unstageFile(directoryPath: String, filePath: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    git.reset()
                        .addPath(filePath)
                        .call()
                }
                Result.success(Unit)
            } catch (e: GitAPIException) {
                Result.failure(e)
            }
        }

    override suspend fun commit(
        directoryPath: String,
        message: String,
        authorName: String,
        authorEmail: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            openGit(directoryPath).use { git ->
                git.commit()
                    .setMessage(message)
                    .setAuthor(authorName, authorEmail)
                    .call()
            }
            Result.success(Unit)
        } catch (e: GitAPIException) {
            Result.failure(e)
        }
    }

    override suspend fun getLog(directoryPath: String, maxCount: Int): Result<List<GitCommit>> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    val commits = git.log()
                        .setMaxCount(maxCount)
                        .call()
                        .map { revCommit ->
                            GitCommit(
                                hash = revCommit.name,
                                shortHash = revCommit.abbreviate(7).name(),
                                message = revCommit.shortMessage,
                                author = revCommit.authorIdent.name,
                                timestamp = revCommit.commitTime.toLong() * 1000L,
                                isMerge = revCommit.parentCount > 1
                            )
                        }
                    Result.success(commits)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun getDiff(directoryPath: String, filePath: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    val outputStream = ByteArrayOutputStream()
                    git.diff()
                        .setPathFilter(org.eclipse.jgit.treewalk.filter.PathFilter.create(filePath))
                        .setOutputStream(outputStream)
                        .call()
                    Result.success(outputStream.toString(Charsets.UTF_8.name()))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun isRepository(directoryPath: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val gitDir = File(directoryPath, ".git")
                if (!gitDir.exists()) return@withContext false

                FileRepositoryBuilder()
                    .setGitDir(gitDir)
                    .readEnvironment()
                    .build()
                    .use { repo ->
                        repo.objectDatabase.exists()
                    }
            } catch (e: Exception) {
                false
            }
        }

    override suspend fun getCurrentBranch(directoryPath: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    Result.success(git.repository.branch ?: "unknown")
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun cloneRepository(uri: String, directoryPath: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                // Ensure directory path parent exists, and directory itself is created if needed
                val targetDir = File(directoryPath)
                if (targetDir.exists() && targetDir.list()?.isNotEmpty() == true) {
                    return@withContext Result.failure(Exception("Target directory exists and is not empty"))
                }
                
                Git.cloneRepository()
                    .setURI(uri)
                    .setDirectory(targetDir)
                    .setCloneAllBranches(true)
                    .call()
                    .close()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun getBranches(directoryPath: String): Result<List<String>> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    val branchList = git.branchList().call().map { ref ->
                        org.eclipse.jgit.lib.Repository.shortenRefName(ref.name)
                    }
                    Result.success(branchList)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun checkoutBranch(directoryPath: String, branchName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    git.checkout()
                        .setName(branchName)
                        .call()
                    Result.success(Unit)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun createBranch(directoryPath: String, branchName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                openGit(directoryPath).use { git ->
                    git.checkout()
                        .setCreateBranch(true)
                        .setName(branchName)
                        .call()
                    Result.success(Unit)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun getFileContentAtCommit(
        directoryPath: String,
        filePath: String,
        commitRef: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            openGit(directoryPath).use { git ->
                val repository = git.repository
                val lastCommitId = repository.resolve(commitRef) ?: return@withContext Result.failure(
                    Exception("Could not resolve commit ref $commitRef")
                )

                RevWalk(repository).use { revWalk ->
                    val commit = revWalk.parseCommit(lastCommitId)
                    val tree = commit.tree
                    
                    org.eclipse.jgit.treewalk.TreeWalk.forPath(repository, filePath, tree).use { treeWalk ->
                        if (treeWalk == null) {
                            return@withContext Result.success("") // File didn't exist in that commit
                        }
                        val objectId = treeWalk.getObjectId(0)
                        val loader = repository.open(objectId)
                        val bytes = loader.bytes
                        Result.success(String(bytes, Charsets.UTF_8))
                    }
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun push(
        directoryPath: String,
        username: String?,
        token: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            openGit(directoryPath).use { git ->
                val pushCmd = git.push()
                if (!username.isNullOrBlank() && !token.isNullOrBlank()) {
                    pushCmd.setCredentialsProvider(
                        org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider(username, token)
                    )
                }
                pushCmd.call()
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun pull(
        directoryPath: String,
        username: String?,
        token: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            openGit(directoryPath).use { git ->
                val pullCmd = git.pull()
                if (!username.isNullOrBlank() && !token.isNullOrBlank()) {
                    pullCmd.setCredentialsProvider(
                        org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider(username, token)
                    )
                }
                val pullResult = pullCmd.call()
                if (pullResult.isSuccessful) {
                    Result.success(Unit)
                } else {
                    val mergeResult = pullResult.mergeResult
                    val mergeStatus = mergeResult?.mergeStatus?.name ?: "UNKNOWN_FAILURE"
                    Result.failure(Exception("Pull failed with status: $mergeStatus"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addRemote(
        directoryPath: String,
        name: String,
        uri: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            openGit(directoryPath).use { git ->
                val config = git.repository.config
                config.setString("remote", name, "url", uri)
                config.setString("remote", name, "fetch", "+refs/heads/*:refs/remotes/$name/*")
                config.save()
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Private helpers ---

    /**
     * Open a JGit Git instance from a directory path.
     * The caller is responsible for closing it.
     */
    private fun openGit(directoryPath: String): Git {
        val repository: Repository = FileRepositoryBuilder()
            .setGitDir(File(directoryPath, ".git"))
            .readEnvironment()
            .findGitDir()
            .build()
        return Git(repository)
    }
}

