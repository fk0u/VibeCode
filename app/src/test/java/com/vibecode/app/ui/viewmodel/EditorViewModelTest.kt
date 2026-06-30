package com.vibecode.app.ui.viewmodel

import com.vibecode.app.data.preferences.AppPreferences
import com.vibecode.app.domain.model.EditorTab
import com.vibecode.app.domain.model.FileNode
import com.vibecode.app.domain.repository.FileRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fileRepository = mockk<FileRepository>(relaxed = true)
    private val preferences = mockk<AppPreferences>(relaxed = true)

    private lateinit var viewModel: EditorViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        
        // Mock preference flows
        coEvery { preferences.editorWordWrap } returns flowOf(false)
        coEvery { preferences.editorMinimap } returns flowOf(true)
        coEvery { preferences.editorAutoSave } returns flowOf(true)
        coEvery { preferences.editorFontSize } returns flowOf(14f)
        coEvery { preferences.editorTheme } returns flowOf("vs-dark")

        viewModel = EditorViewModel(fileRepository, preferences)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialState() = runTest {
        // Assert initial flow values
        assertFalse(viewModel.isMarkdownPreviewActive.first())
        assertFalse(viewModel.showLanguageSelector.first())
        assertFalse(viewModel.isDiffActive.first())
    }

    @Test
    fun testMarkdownPreviewToggle() = runTest {
        assertFalse(viewModel.isMarkdownPreviewActive.value)
        viewModel.toggleMarkdownPreview()
        assertTrue(viewModel.isMarkdownPreviewActive.value)
        viewModel.toggleMarkdownPreview()
        assertFalse(viewModel.isMarkdownPreviewActive.value)
    }

    @Test
    fun testLanguageSelection() = runTest {
        // Create an active tab
        val tab = EditorTab(
            id = "1",
            fileName = "notes.txt",
            filePath = "notes.txt",
            content = "Hello",
            language = "plaintext"
        )
        
        // Force inject a tab in private list or via public methods
        // Since EditorViewModel opens a file using fileRepository, let's mock fileRepository.readFile
        coEvery { fileRepository.readFile("notes.txt") } returns Result.success("Hello")
        
        val fileNode = FileNode(
            name = "notes.txt",
            path = "notes.txt",
            isDirectory = false
        )
        viewModel.openFile(fileNode)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("plaintext", viewModel.activeTab.value?.language)
        
        // Change language
        viewModel.setLanguage("kotlin")
        assertEquals("kotlin", viewModel.activeTab.value?.language)
    }

    @Test
    fun testShowVisualDiff() = runTest {
        viewModel.showVisualDiff("main.kt", "fun main() {}", "fun main(args: Array<String>) {}", "kotlin")
        
        assertTrue(viewModel.isDiffActive.value)
        assertEquals("main.kt", viewModel.diffFilePath.value)
        assertEquals("fun main() {}", viewModel.diffOriginalContent.value)
        assertEquals("fun main(args: Array<String>) {}", viewModel.diffModifiedContent.value)
        
        viewModel.hideVisualDiff()
        assertFalse(viewModel.isDiffActive.value)
    }
}
