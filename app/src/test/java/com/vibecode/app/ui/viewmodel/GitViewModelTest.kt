package com.vibecode.app.ui.viewmodel

import com.vibecode.app.domain.model.GitStatus
import com.vibecode.app.domain.repository.GitRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GitViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val gitRepository = mockk<GitRepository>(relaxed = true)

    private lateinit var viewModel: GitViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        
        // Stub Result-returning and Boolean methods to avoid ClassCastException with mockk relaxed = true
        coEvery { gitRepository.isRepository(any()) } returns true
        coEvery { gitRepository.checkoutBranch(any(), any()) } returns Result.success(Unit)
        coEvery { gitRepository.createBranch(any(), any()) } returns Result.success(Unit)
        coEvery { gitRepository.initRepository(any()) } returns Result.success(Unit)
        coEvery { gitRepository.getStatus(any()) } returns Result.success(GitStatus())
        coEvery { gitRepository.getBranches(any()) } returns Result.success(emptyList())

        viewModel = GitViewModel(gitRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialState() = runTest {
        assertFalse(viewModel.isLoading.first())
        assertNull(viewModel.error.first())
        assertFalse(viewModel.isCloning.first())
        assertTrue(viewModel.branches.first().isEmpty())
        assertNull(viewModel.cloneSuccess.first())
    }

    @Test
    fun testCloneRepositorySuccess() = runTest {
        coEvery { gitRepository.cloneRepository("https://github.com/user/repo.git", "/target/path") } coAnswers {
            delay(1000)
            Result.success(Unit)
        }
        
        var callbackCalled = false
        viewModel.cloneRepository("https://github.com/user/repo.git", "/target/path") {
            callbackCalled = true
        }
 
        // Run current coroutines to trigger loading state (stops at delay suspension)
        testDispatcher.scheduler.runCurrent()
        assertTrue(viewModel.isCloning.value)
        
        testDispatcher.scheduler.advanceUntilIdle()
 
        assertFalse(viewModel.isCloning.value)
        assertEquals("/target/path", viewModel.cloneSuccess.value)
        assertTrue(callbackCalled)
        assertNull(viewModel.error.value)
    }

    @Test
    fun testCloneRepositoryFailure() = runTest {
        coEvery { gitRepository.cloneRepository(any(), any()) } returns Result.failure(Exception("Network error"))
        
        viewModel.cloneRepository("https://github.com/user/repo.git", "/target/path") {}
 
        testDispatcher.scheduler.advanceUntilIdle()
 
        assertFalse(viewModel.isCloning.value)
        assertNull(viewModel.cloneSuccess.value)
        assertEquals("Clone failed: Network error", viewModel.error.value)
    }

    @Test
    fun testCheckoutBranch() = runTest {
        viewModel.setRepositoryPath("/repo/path")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.checkoutBranch("feature-branch")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { gitRepository.checkoutBranch("/repo/path", "feature-branch") }
    }

    @Test
    fun testCreateBranch() = runTest {
        viewModel.setRepositoryPath("/repo/path")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.createBranch("new-branch")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { gitRepository.createBranch("/repo/path", "new-branch") }
    }

    @Test
    fun testInitRepository() = runTest {
        viewModel.setRepositoryPath("/repo/path")
        testDispatcher.scheduler.advanceUntilIdle()

        coEvery { gitRepository.initRepository("/repo/path") } returns Result.success(Unit)
        
        viewModel.initRepository()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { gitRepository.initRepository("/repo/path") }
    }
}
