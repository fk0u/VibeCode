package com.vibecode.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibecode.app.ui.screen.MainScreen
import com.vibecode.app.ui.theme.VibeCodeTheme
import com.vibecode.app.ui.viewmodel.EditorViewModel
import com.vibecode.app.ui.viewmodel.FileExplorerViewModel
import com.vibecode.app.ui.viewmodel.GitViewModel
import com.vibecode.app.ui.viewmodel.TerminalViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry point for VibeCode.
 *
 * Handles:
 * - Edge-to-edge display setup
 * - Window size class calculation for adaptive layout
 * - SAF folder picker launch and result handling
 * - Compose content hosting with Hilt-injected ViewModels
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /**
     * SAF folder picker launcher.
     * Opens the system folder picker and persists access to the selected directory.
     */
    private val folderPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { selectedUri ->
            // Persist access across app restarts
            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            contentResolver.takePersistableUriPermission(selectedUri, takeFlags)

            // Notify the file explorer ViewModel
            fileExplorerViewModel?.openDirectory(selectedUri.toString())
        }
    }

    // ViewModel references for SAF callback
    private var fileExplorerViewModel: FileExplorerViewModel? = null

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Calculate adaptive window size class
            val windowSizeClass = calculateWindowSizeClass(this)

            // Get Hilt-injected ViewModels
            val fileExplorerVM: FileExplorerViewModel = hiltViewModel()
            val editorVM: EditorViewModel = hiltViewModel()
            val terminalVM: TerminalViewModel = hiltViewModel()
            val gitVM: GitViewModel = hiltViewModel()

            // Store reference for SAF callback
            fileExplorerViewModel = fileExplorerVM

            VibeCodeTheme(themeMode = "dark") {
                MainScreen(
                    windowSizeClass = windowSizeClass,
                    fileExplorerViewModel = fileExplorerVM,
                    editorViewModel = editorVM,
                    terminalViewModel = terminalVM,
                    gitViewModel = gitVM,
                    onOpenFolderRequest = {
                        folderPickerLauncher.launch(null)
                    }
                )
            }
        }
    }
}
