package com.vibecode.app.di

import com.vibecode.app.data.repository.FileRepositoryImpl
import com.vibecode.app.data.repository.GitRepositoryImpl
import com.vibecode.app.data.repository.TerminalRepositoryImpl
import com.vibecode.app.domain.repository.FileRepository
import com.vibecode.app.domain.repository.GitRepository
import com.vibecode.app.domain.repository.TerminalRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing repository bindings.
 * Maps interface types to their concrete implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindFileRepository(impl: FileRepositoryImpl): FileRepository

    @Binds
    @Singleton
    abstract fun bindGitRepository(impl: GitRepositoryImpl): GitRepository

    @Binds
    @Singleton
    abstract fun bindTerminalRepository(impl: TerminalRepositoryImpl): TerminalRepository
}
