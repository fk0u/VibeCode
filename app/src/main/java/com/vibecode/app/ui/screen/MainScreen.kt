package com.vibecode.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import android.annotation.SuppressLint
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalContext
import java.io.File
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.domain.model.FileNode
import com.vibecode.app.ui.component.CommandPalette
import com.vibecode.app.ui.component.StatusBar
import com.vibecode.app.ui.component.editor.Breadcrumbs
import com.vibecode.app.ui.component.editor.EditorTabs
import com.vibecode.app.ui.component.editor.MonacoEditorView
import com.vibecode.app.ui.component.panel.BottomPanel
import com.vibecode.app.ui.component.sidebar.ActivityBar
import com.vibecode.app.ui.component.sidebar.FileExplorer
import com.vibecode.app.ui.theme.VSDarkColors
import com.vibecode.app.ui.viewmodel.EditorViewModel
import com.vibecode.app.ui.viewmodel.FileExplorerViewModel
import com.vibecode.app.ui.viewmodel.FileExplorerUiState
import com.vibecode.app.ui.viewmodel.GitViewModel
import com.vibecode.app.ui.viewmodel.TerminalViewModel
import kotlinx.coroutines.launch

/**
 * Main screen composable with adaptive layout.
 * Redesigned to support a vertical ActivityBar, Breadcrumbs, and active Git Source Control integration.
 */
@Composable
fun MainScreen(
    windowSizeClass: WindowSizeClass,
    fileExplorerViewModel: FileExplorerViewModel,
    editorViewModel: EditorViewModel,
    terminalViewModel: TerminalViewModel,
    gitViewModel: GitViewModel,
    onOpenFolderRequest: () -> Unit
) {
    // Collect state from ViewModels
    val rootNode by fileExplorerViewModel.rootNode.collectAsState()
    val explorerUiState by fileExplorerViewModel.uiState.collectAsState()
    val tabs by editorViewModel.tabs.collectAsState()
    val activeTab by editorViewModel.activeTab.collectAsState()
    val editorState by editorViewModel.editorState.collectAsState()
    val terminalLines by terminalViewModel.terminalLines.collectAsState()
    val gitStatus by gitViewModel.gitStatus.collectAsState()
    val showCommandPalette by editorViewModel.showCommandPalette.collectAsState()

    val isMarkdownPreviewActive by editorViewModel.isMarkdownPreviewActive.collectAsState()
    val showLanguageSelector by editorViewModel.showLanguageSelector.collectAsState()
    val isDiffActive by editorViewModel.isDiffActive.collectAsState()
    val diffFilePath by editorViewModel.diffFilePath.collectAsState()
    val gitBranches by gitViewModel.branches.collectAsState()
    val isCloning by gitViewModel.isCloning.collectAsState()
    val cloneSuccess by gitViewModel.cloneSuccess.collectAsState()

    val editorWordWrap by editorViewModel.editorWordWrapFlow.collectAsState(initial = false)
    val editorMinimap by editorViewModel.editorMinimapFlow.collectAsState(initial = true)
    val editorAutoSave by editorViewModel.editorAutoSaveFlow.collectAsState(initial = true)
    val editorFontSize by editorViewModel.editorFontSizeFlow.collectAsState(initial = 14f)


    var showBottomPanel by remember { mutableStateOf(false) }
    var activeActivityTab by remember { mutableIntStateOf(0) } // 0: Explorer, 2: Git
    var resolvedWorkDir by remember { mutableStateOf("D:\\Project\\VibeCode") }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showCloneDialog by remember { mutableStateOf(false) }
    var showBranchDialog by remember { mutableStateOf(false) }
    var branchToCreate by remember { mutableStateOf("") }
    var showCreateBranchDialog by remember { mutableStateOf(false) }
    var isHtmlPreviewActive by remember { mutableStateOf(false) }
    var showCredentialsDialog by remember { mutableStateOf(false) }
    var showAddRemoteDialog by remember { mutableStateOf(false) }
    var remoteNameInput by remember { mutableStateOf("origin") }
    var remoteUriInput by remember { mutableStateOf("") }

    val drawerState = rememberDrawerState(DrawerValue.Closed)

    val scope = rememberCoroutineScope()

    // Update git status and terminal working directory when folder changes
    LaunchedEffect(rootNode) {
        rootNode?.let { node ->
            val filePath = fileExplorerViewModel.resolveToFilePath(node.path)
            if (filePath != null) {
                resolvedWorkDir = filePath
                gitViewModel.setRepositoryPath(filePath)
                terminalViewModel.setWorkingDirectory(filePath)
            }
        }
    }

    LaunchedEffect(cloneSuccess) {
        cloneSuccess?.let { path ->
            val fileUri = android.net.Uri.fromFile(java.io.File(path)).toString()
            fileExplorerViewModel.openDirectory(fileUri)
            gitViewModel.clearCloneSuccess()
        }
    }

    // Determine layout mode
    val isCompact = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact
    val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
    val sidebarWidth = when {
        isExpanded -> 280.dp
        !isCompact -> 240.dp
        else -> 280.dp
    }

    // Sidebar panels based on selected ActivityBar item
    val sidebarContent: @Composable () -> Unit = {
        Column(modifier = Modifier.width(sidebarWidth).fillMaxHeight()) {
            when (activeActivityTab) {
                0 -> {
                    FileExplorer(
                        rootNode = rootNode,
                        tabs = tabs,
                        activeTab = activeTab,
                        onFileSelected = { fileNode -> editorViewModel.openFile(fileNode) },
                        onToggleExpand = { fileNode -> fileExplorerViewModel.toggleExpand(fileNode) },
                        onOpenFolder = onOpenFolderRequest,
                        onCreateFile = { parentNode -> fileExplorerViewModel.setCreateFileDialogVisible(true, parentNode) },
                        onCreateFolder = { parentNode -> fileExplorerViewModel.setCreateFolderDialogVisible(true, parentNode) },
                        onDeleteNode = { node -> fileExplorerViewModel.setDeleteConfirmationVisible(true, node) },
                        onRenameNode = { node -> fileExplorerViewModel.setRenameDialogVisible(true, node) },
                        onRefresh = { fileExplorerViewModel.refreshCurrentDirectory() },
                        onTabSelected = { tab -> editorViewModel.switchToTab(tab) },
                        onTabClosed = { tab -> editorViewModel.closeTab(tab) }
                    )
                }
                1 -> {
                    SearchSidebarPanel(
                        uiState = explorerUiState,
                        onSearch = { query -> fileExplorerViewModel.searchInFiles(query) },
                        onResultSelected = { result ->
                            editorViewModel.openFileAtLine(result.filePath, result.fileName, result.lineNumber)
                        }
                    )
                }
                2 -> {
                    GitSourceControlPanel(
                        gitStatus = gitStatus,
                        onStageAll = { gitViewModel.stageAll() },
                        onStageFile = { file -> gitViewModel.stageFile(file) },
                        onUnstageFile = { file -> gitViewModel.unstageFile(file) },
                        onCommit = { message -> gitViewModel.commit(message) },
                        onInit = { gitViewModel.initRepository() },
                        onCloneClick = { showCloneDialog = true },
                        onFileClick = { file ->
                            val fullPath = if (resolvedWorkDir.endsWith(File.separator)) {
                                resolvedWorkDir + file
                            } else {
                                resolvedWorkDir + File.separator + file
                            }
                            
                            scope.launch {
                                editorViewModel.readFileContent(fullPath) { currentContent ->
                                    gitViewModel.getOriginalFileContent(file) { originalContent ->
                                        val lang = com.vibecode.app.util.LanguageDetector.detectLanguageFromFileName(file)
                                        editorViewModel.showVisualDiff(fullPath, originalContent, currentContent, lang)
                                    }
                                }
                            }
                        },
                        onPush = { gitViewModel.push() },
                        onPull = { gitViewModel.pull() },
                        onAddRemoteClick = { showAddRemoteDialog = true },
                        onCredentialsClick = { showCredentialsDialog = true }
                    )
                }

                else -> {
                    // Fallback empty view for Run / Extensions
                    Box(
                        modifier = Modifier.fillMaxSize().background(VSDarkColors.SidebarBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tab not implemented",
                            color = VSDarkColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

    // Editor content pane
    val editorContent: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier = modifier) {
            // Header for compact phone layout to open drawer
            if (isCompact) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(35.dp)
                        .background(VSDarkColors.TabBackground)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = VSDarkColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VibeCode",
                        color = VSDarkColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Tab bar and breadcrumbs (only when tabs are not empty)
            if (tabs.isNotEmpty()) {
                EditorTabs(
                    tabs = tabs,
                    onTabSelected = { tab -> editorViewModel.switchToTab(tab) },
                    onTabClosed = { tab -> editorViewModel.closeTab(tab) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth().background(VSDarkColors.EditorBackground),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        Breadcrumbs(activeTab = activeTab)
                    }
                    
                    if (activeTab?.language == "markdown") {
                        IconButton(
                            onClick = { editorViewModel.toggleMarkdownPreview() },
                            modifier = Modifier.size(24.dp).padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (isMarkdownPreviewActive) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Preview",
                                tint = if (isMarkdownPreviewActive) VSDarkColors.Primary else VSDarkColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    if (activeTab?.language == "html") {
                        IconButton(
                            onClick = { isHtmlPreviewActive = !isHtmlPreviewActive },
                            modifier = Modifier.size(24.dp).padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (isHtmlPreviewActive) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle HTML Preview",
                                tint = if (isHtmlPreviewActive) VSDarkColors.Primary else VSDarkColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Run / Play button for script files (python, js, sh, kt)
                    val isRunnable = remember(activeTab?.fileName) {
                        val name = activeTab?.fileName ?: ""
                        name.endsWith(".py", ignoreCase = true) ||
                        name.endsWith(".js", ignoreCase = true) ||
                        name.endsWith(".sh", ignoreCase = true) ||
                        name.endsWith(".kt", ignoreCase = true)
                    }

                    if (isRunnable) {
                        IconButton(
                            onClick = {
                                activeTab?.let { tab ->
                                    val runCmd = when {
                                        tab.fileName.endsWith(".py", ignoreCase = true) -> "python3 \"${tab.fileName}\""
                                        tab.fileName.endsWith(".js", ignoreCase = true) -> "node \"${tab.fileName}\""
                                        tab.fileName.endsWith(".sh", ignoreCase = true) -> "sh \"${tab.fileName}\""
                                        tab.fileName.endsWith(".kt", ignoreCase = true) -> "kotlinc \"${tab.fileName}\" -include-runtime -d \"${tab.fileName.substringBeforeLast(".")}.jar\" && java -jar \"${tab.fileName.substringBeforeLast(".")}.jar\""
                                        else -> null
                                    }
                                    if (runCmd != null) {
                                        showBottomPanel = true
                                        terminalViewModel.executeCommand(runCmd)
                                    }
                                }
                            },
                            modifier = Modifier.size(24.dp).padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Run in Terminal",
                                tint = VSDarkColors.Success,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    
                    if (isDiffActive) {
                        IconButton(
                            onClick = { editorViewModel.hideVisualDiff() },
                            modifier = Modifier.size(24.dp).padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Close,
                                contentDescription = "Close Diff View",
                                tint = VSDarkColors.Error,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Monaco Editor or Welcome Screen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (tabs.isEmpty()) {
                    WelcomeScreen(
                        onOpenFolder = onOpenFolderRequest,
                        onNewFile = { editorViewModel.createNewTempFile() },
                        onOpenDrawer = {
                            scope.launch { drawerState.open() }
                        },
                        onCloneRepo = { showCloneDialog = true }
                    )
                } else {
                    if (isMarkdownPreviewActive) {
                        val htmlContent = remember(activeTab?.content) {
                            com.vibecode.app.util.MarkdownParser.toHtml(activeTab?.content ?: "")
                        }
                        
                        Row(modifier = Modifier.fillMaxSize()) {
                            MonacoEditorView(
                                bridge = editorViewModel.bridge,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onWebViewReady = { webView ->
                                    editorViewModel.setWebView(webView)
                                }
                            )
                            
                            VerticalDivider(color = VSDarkColors.Border, thickness = 0.5.dp)
                            
                            MarkdownPreview(
                                htmlContent = htmlContent,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    } else if (isHtmlPreviewActive) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            MonacoEditorView(
                                bridge = editorViewModel.bridge,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onWebViewReady = { webView ->
                                    editorViewModel.setWebView(webView)
                                }
                            )
                            
                            VerticalDivider(color = VSDarkColors.Border, thickness = 0.5.dp)
                            
                            HtmlPreview(
                                htmlContent = activeTab?.content ?: "",
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    } else {
                        MonacoEditorView(
                            bridge = editorViewModel.bridge,
                            modifier = Modifier.fillMaxSize(),
                            onWebViewReady = { webView ->
                                editorViewModel.setWebView(webView)
                            }
                        )
                    }
                }
            }

            // Bottom panel
            BottomPanel(
                isVisible = showBottomPanel,
                terminalLines = terminalLines,
                workingDirectory = resolvedWorkDir,
                onCommandSubmitted = { command ->
                    terminalViewModel.executeCommand(command)
                },
                onClose = { showBottomPanel = false }
            )

            // Status bar
            StatusBar(
                language = activeTab?.language ?: "plaintext",
                cursorLine = editorState.cursorLine,
                cursorColumn = editorState.cursorColumn,
                gitBranch = if (gitStatus.isRepository) gitStatus.currentBranch else "",
                onLanguageClick = { editorViewModel.showLanguageSelector() },
                onBranchClick = { if (gitStatus.isRepository) showBranchDialog = true }
            )
        }
    }

    // Render adaptive layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VSDarkColors.Background)
            .safeDrawingPadding()
    ) {
        if (isCompact) {
            // Phone layout: Modal Drawer
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        Row(modifier = Modifier.fillMaxHeight()) {
                            ActivityBar(
                                activeTab = activeActivityTab,
                                onTabSelected = { activeActivityTab = it },
                                onSettingsClick = { showSettingsDialog = true }
                            )
                            VerticalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)
                            sidebarContent()
                        }
                    }
                }
            ) {
                editorContent(Modifier.fillMaxSize())
            }
        } else {
            // Tablet / Desktop layout: Side-by-side Columns
            Row(modifier = Modifier.fillMaxSize()) {
                // Activity Bar
                ActivityBar(
                    activeTab = activeActivityTab,
                    onTabSelected = { activeActivityTab = it },
                    onSettingsClick = { showSettingsDialog = true }
                )

                VerticalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)

                // Explorer Sidebar
                sidebarContent()

                VerticalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)

                // Code Editor
                editorContent(Modifier.weight(1f).fillMaxHeight())
            }
        }

        // Command Palette overlay
        CommandPalette(
            isVisible = showCommandPalette,
            commands = editorViewModel.getCommands() + listOf(
                com.vibecode.app.util.PaletteCommand(
                    "terminal.toggle", "Toggle Terminal", "View", "Ctrl+`"
                ) { showBottomPanel = !showBottomPanel }
            ),
            onCommandSelected = { command ->
                editorViewModel.executeCommand(command)
            },
            onDismiss = { editorViewModel.dismissCommandPalette() }
        )

        // --- Dialogs ---

        // Create File Dialog
        if (explorerUiState.showCreateFileDialog && explorerUiState.selectedNodeForAction != null) {
            var inputName by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { fileExplorerViewModel.setCreateFileDialogVisible(false) },
                title = { Text("Create File") },
                text = {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("File name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (inputName.isNotBlank()) {
                                fileExplorerViewModel.createFile(
                                    explorerUiState.selectedNodeForAction!!,
                                    inputName.trim()
                                )
                                fileExplorerViewModel.setCreateFileDialogVisible(false)
                            }
                        }
                    ) {
                        Text("Create")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { fileExplorerViewModel.setCreateFileDialogVisible(false) }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Create Folder Dialog
        if (explorerUiState.showCreateFolderDialog && explorerUiState.selectedNodeForAction != null) {
            var inputName by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { fileExplorerViewModel.setCreateFolderDialogVisible(false) },
                title = { Text("Create Folder") },
                text = {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("Folder name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (inputName.isNotBlank()) {
                                fileExplorerViewModel.createFolder(
                                    explorerUiState.selectedNodeForAction!!,
                                    inputName.trim()
                                )
                                fileExplorerViewModel.setCreateFolderDialogVisible(false)
                            }
                        }
                    ) {
                        Text("Create")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { fileExplorerViewModel.setCreateFolderDialogVisible(false) }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Rename Dialog
        if (explorerUiState.showRenameDialog && explorerUiState.selectedNodeForAction != null) {
            var inputName by remember { mutableStateOf(explorerUiState.selectedNodeForAction!!.name) }
            AlertDialog(
                onDismissRequest = { fileExplorerViewModel.setRenameDialogVisible(false) },
                title = { Text("Rename") },
                text = {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("New name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (inputName.isNotBlank() && inputName.trim() != explorerUiState.selectedNodeForAction!!.name) {
                                fileExplorerViewModel.renameNode(
                                    explorerUiState.selectedNodeForAction!!,
                                    inputName.trim()
                                )
                                fileExplorerViewModel.setRenameDialogVisible(false)
                            }
                        }
                    ) {
                        Text("Rename")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { fileExplorerViewModel.setRenameDialogVisible(false) }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        if (explorerUiState.showDeleteConfirmation && explorerUiState.selectedNodeForAction != null) {
            AlertDialog(
                onDismissRequest = { fileExplorerViewModel.setDeleteConfirmationVisible(false) },
                title = { Text("Delete Confirmation") },
                text = {
                    Text("Are you sure you want to delete \"${explorerUiState.selectedNodeForAction!!.name}\"? This action cannot be undone.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            fileExplorerViewModel.deleteNode(explorerUiState.selectedNodeForAction!!)
                            fileExplorerViewModel.setDeleteConfirmationVisible(false)
                        }
                    ) {
                        Text("Delete", color = VSDarkColors.Error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { fileExplorerViewModel.setDeleteConfirmationVisible(false) }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Editor Settings Dialog
        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = { showSettingsDialog = false },
                title = { Text("Editor Settings") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Word Wrap Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Word Wrap", color = VSDarkColors.TextPrimary, fontSize = 13.sp)
                            Switch(
                                checked = editorWordWrap,
                                onCheckedChange = { editorViewModel.setWordWrap(it) }
                            )
                        }
 
                        // Minimap Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Minimap", color = VSDarkColors.TextPrimary, fontSize = 13.sp)
                            Switch(
                                checked = editorMinimap,
                                onCheckedChange = { editorViewModel.setMinimap(it) }
                            )
                        }
 
                        // Auto Save Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Auto Save", color = VSDarkColors.TextPrimary, fontSize = 13.sp)
                            Switch(
                                checked = editorAutoSave,
                                onCheckedChange = { editorViewModel.setAutoSave(it) }
                            )
                        }
 
                        // Font Size Stepper
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Font Size: ${editorFontSize.toInt()}", color = VSDarkColors.TextPrimary, fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = {
                                        val newSize = (editorFontSize - 1f).coerceAtLeast(10f)
                                        editorViewModel.setFontSize(newSize)
                                    }
                                ) {
                                    Text("-", fontSize = 18.sp, color = VSDarkColors.Primary)
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                TextButton(
                                    onClick = {
                                        val newSize = (editorFontSize + 1f).coerceAtMost(30f)
                                        editorViewModel.setFontSize(newSize)
                                    }
                                ) {
                                    Text("+", fontSize = 18.sp, color = VSDarkColors.Primary)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSettingsDialog = false }) {
                        Text("Close", color = VSDarkColors.Primary)
                    }
                }
            )
        }

        // Language Override Dialog
        if (showLanguageSelector) {
            val languages = listOf(
                "plaintext", "kotlin", "java", "javascript", "typescript", "html", "css", 
                "markdown", "python", "rust", "go", "cpp", "csharp", "sql", "shell", "yaml", "xml", "json"
            )
            
            AlertDialog(
                onDismissRequest = { editorViewModel.dismissLanguageSelector() },
                title = { Text("Select Language Mode") },
                text = {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp)) {
                        items(languages) { lang ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editorViewModel.setLanguage(lang)
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = com.vibecode.app.util.LanguageDetector.getLanguageDisplayName(lang),
                                    color = VSDarkColors.TextPrimary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { editorViewModel.dismissLanguageSelector() }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Git Clone Dialog
        if (showCloneDialog) {
            val context = LocalContext.current
            var repoUri by remember { mutableStateOf("") }
            var folderName by remember { mutableStateOf("") }
            
            AlertDialog(
                onDismissRequest = { showCloneDialog = false },
                title = { Text("Clone Git Repository") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = repoUri,
                            onValueChange = { repoUri = it },
                            label = { Text("Repository URL") },
                            placeholder = { Text("https://github.com/user/repo.git") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = folderName,
                            onValueChange = { folderName = it },
                            label = { Text("Local Folder Name") },
                            placeholder = { Text("my-project") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (repoUri.isNotBlank() && folderName.isNotBlank()) {
                                scope.launch {
                                    rootNode?.let { node ->
                                        val parentPath = fileExplorerViewModel.resolveToFilePath(node.path)
                                        if (parentPath != null) {
                                            val parentDir = java.io.File(parentPath)
                                            val targetPath = (if (parentDir.isDirectory) parentDir else parentDir.parentFile).absolutePath + java.io.File.separator + folderName
                                            gitViewModel.cloneRepository(repoUri.trim(), targetPath) {
                                                showCloneDialog = false
                                            }
                                        }
                                    } ?: run {
                                        val filesDir = context.getExternalFilesDir(null) ?: context.filesDir
                                        val targetPath = java.io.File(filesDir, folderName).absolutePath
                                        gitViewModel.cloneRepository(repoUri.trim(), targetPath) {
                                            showCloneDialog = false
                                        }
                                    }
                                }
                            }
                        }
                    ) {
                        Text(if (isCloning) "Cloning..." else "Clone")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCloneDialog = false }, enabled = !isCloning) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Cloning Progress Overlay Dialog
        if (isCloning) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Cloning Repository") },
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = VSDarkColors.Primary)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Cloning remote Git repository, please wait...")
                    }
                },
                confirmButton = {}
            )
        }

        // Switch Branch Dialog
        if (showBranchDialog) {
            AlertDialog(
                onDismissRequest = { showBranchDialog = false },
                title = { Text("Switch Branch") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = {
                                showBranchDialog = false
                                showCreateBranchDialog = true
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Create New Branch...")
                        }
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = VSDarkColors.Border)
                        
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp)) {
                            items(gitBranches) { branch ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            gitViewModel.checkoutBranch(branch)
                                            showBranchDialog = false
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = branch,
                                        color = if (branch == gitStatus.currentBranch) VSDarkColors.Primary else VSDarkColors.TextPrimary,
                                        fontWeight = if (branch == gitStatus.currentBranch) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showBranchDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }

        // Create New Branch Dialog
        if (showCreateBranchDialog) {
            AlertDialog(
                onDismissRequest = { showCreateBranchDialog = false },
                title = { Text("Create Branch") },
                text = {
                    OutlinedTextField(
                        value = branchToCreate,
                        onValueChange = { branchToCreate = it },
                        label = { Text("Branch Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (branchToCreate.isNotBlank()) {
                                gitViewModel.createBranch(branchToCreate.trim())
                                branchToCreate = ""
                                showCreateBranchDialog = false
                            }
                        }
                    ) {
                        Text("Create")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            branchToCreate = ""
                            showCreateBranchDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Git Credentials Dialog
        if (showCredentialsDialog) {
            val usernameState = gitViewModel.gitUsername.collectAsState(initial = "")
            val tokenState = gitViewModel.gitToken.collectAsState(initial = "")
            var tempUsername by remember { mutableStateOf("") }
            var tempToken by remember { mutableStateOf("") }

            LaunchedEffect(usernameState.value, tokenState.value) {
                tempUsername = usernameState.value
                tempToken = tokenState.value
            }

            AlertDialog(
                onDismissRequest = { showCredentialsDialog = false },
                title = { Text("Git Credentials") },
                text = {
                    Column {
                        Text(
                            text = "Provide a username and Personal Access Token (PAT) for remote authentication (GitHub, GitLab, etc.).",
                            color = VSDarkColors.TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = tempUsername,
                            onValueChange = { tempUsername = it },
                            label = { Text("Username") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = tempToken,
                            onValueChange = { tempToken = it },
                            label = { Text("Personal Access Token") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            gitViewModel.saveCredentials(tempUsername.trim(), tempToken.trim())
                            showCredentialsDialog = false
                        }
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCredentialsDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Add Remote Dialog
        if (showAddRemoteDialog) {
            AlertDialog(
                onDismissRequest = { showAddRemoteDialog = false },
                title = { Text("Add Remote") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = remoteNameInput,
                            onValueChange = { remoteNameInput = it },
                            label = { Text("Remote Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = remoteUriInput,
                            onValueChange = { remoteUriInput = it },
                            label = { Text("Remote URL (HTTPS)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (remoteNameInput.isNotBlank() && remoteUriInput.isNotBlank()) {
                                gitViewModel.addRemote(remoteNameInput.trim(), remoteUriInput.trim())
                                remoteUriInput = ""
                                showAddRemoteDialog = false
                            }
                        }
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddRemoteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

/**
 * Git Source Control sidebar panel.
 * Provides unstaged/staged files view and commit message inputs.
 */
@Composable
fun GitSourceControlPanel(
    gitStatus: com.vibecode.app.domain.model.GitStatus,
    onStageAll: () -> Unit,
    onStageFile: (String) -> Unit,
    onUnstageFile: (String) -> Unit,
    onCommit: (String) -> Unit,
    onInit: () -> Unit,
    onCloneClick: () -> Unit,
    onFileClick: (String) -> Unit,
    onPush: () -> Unit,
    onPull: () -> Unit,
    onAddRemoteClick: () -> Unit,
    onCredentialsClick: () -> Unit
) {
    var commitMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VSDarkColors.SidebarBackground)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SOURCE CONTROL",
                color = VSDarkColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier.weight(1f)
            )

            if (gitStatus.isRepository) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onPull,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Pull",
                            tint = VSDarkColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onPush,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Push",
                            tint = VSDarkColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (!gitStatus.hasRemote) {
                        IconButton(
                            onClick = onAddRemoteClick,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = "Add Remote",
                                tint = VSDarkColors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onCredentialsClick,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Credentials",
                            tint = VSDarkColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!gitStatus.isRepository) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Folder is not a Git repo",
                        color = VSDarkColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onInit,
                        colors = ButtonDefaults.buttonColors(containerColor = VSDarkColors.Primary)
                    ) {
                        Text("Initialize Repository", fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onCloneClick,
                        colors = ButtonDefaults.buttonColors(containerColor = VSDarkColors.Primary.copy(alpha = 0.7f))
                    ) {
                        Text("Clone Repository", fontSize = 12.sp)
                    }
                }
            }
        } else {
            // Commit message box
            OutlinedTextField(
                value = commitMessage,
                onValueChange = { commitMessage = it },
                placeholder = { Text("Message (Ctrl+Enter to commit)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (commitMessage.isNotBlank()) {
                        onCommit(commitMessage)
                        commitMessage = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VSDarkColors.Primary)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Commit", fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Staged Changes Section
                if (gitStatus.stagedFiles.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Staged Changes (${gitStatus.stagedFiles.size})",
                                color = VSDarkColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    items(gitStatus.stagedFiles) { file ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onFileClick(file) }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = file,
                                color = VSDarkColors.TextPrimary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onUnstageFile(file) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Unstage",
                                    tint = VSDarkColors.TextSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                // Changes Section (Unstaged + Untracked)
                val changesCount = gitStatus.modifiedFiles.size + gitStatus.untrackedFiles.size
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Changes ($changesCount)",
                            color = VSDarkColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onStageAll,
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Stage All",
                                tint = VSDarkColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                items(gitStatus.modifiedFiles) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onFileClick(file) }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = file,
                            color = VSDarkColors.TextPrimary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onStageFile(file) },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Stage",
                                tint = VSDarkColors.TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                items(gitStatus.untrackedFiles) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onFileClick(file) }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$file (untracked)",
                            color = VSDarkColors.TextMuted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onStageFile(file) },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Stage",
                                tint = VSDarkColors.TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


/**
 * Global Search Sidebar Panel.
 * Allows users to search a query term inside all text files recursively.
 */
@Composable
fun SearchSidebarPanel(
    uiState: FileExplorerUiState,
    onSearch: (String) -> Unit,
    onResultSelected: (com.vibecode.app.domain.model.SearchResult) -> Unit
) {
    var queryInput by remember { mutableStateOf(uiState.searchQuery) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VSDarkColors.SidebarBackground)
            .padding(12.dp)
    ) {
        Text(
            text = "SEARCH",
            color = VSDarkColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Search text field
        OutlinedTextField(
            value = queryInput,
            onValueChange = {
                queryInput = it
                onSearch(it)
            },
            placeholder = { Text("Search files...", fontSize = 12.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isSearching) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = VSDarkColors.Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            Text(
                text = "Results (${uiState.searchResults.size})",
                color = VSDarkColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(uiState.searchResults) { result ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onResultSelected(result) }
                            .padding(vertical = 6.dp)
                    ) {
                        // File Name & Path
                        Text(
                            text = result.fileName,
                            color = VSDarkColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        // Line content with line number prefix
                        Text(
                            text = "Line ${result.lineNumber}: ${result.lineContent}",
                            color = VSDarkColors.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = VSDarkColors.Border.copy(alpha = 0.3f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Welcome / Get Started Screen displayed when no files/tabs are open.
 * Mimics the VS Code welcome panel.
 */
@Composable
fun WelcomeScreen(
    onOpenFolder: () -> Unit,
    onNewFile: () -> Unit,
    onOpenDrawer: () -> Unit,
    onCloneRepo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VSDarkColors.EditorBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Title
        Text(
            text = "VibeCode",
            color = VSDarkColors.Primary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = "Start coding offline, anywhere.",
            color = VSDarkColors.TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
        )

        // Actions Card
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .background(VSDarkColors.SidebarBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Start",
                color = VSDarkColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)

            WelcomeActionRow(
                title = "New File",
                description = "Create temporary file",
                onClick = onNewFile
            )

            WelcomeActionRow(
                title = "Open Folder",
                description = "Choose folder via SAF",
                onClick = onOpenFolder
            )

            WelcomeActionRow(
                title = "Clone Git Repository",
                description = "Clone a repository from GitHub",
                onClick = onCloneRepo
            )

            WelcomeActionRow(
                title = "Open Sidebar Menu",
                description = "View files & directories",
                onClick = onOpenDrawer
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Quick tip
        Text(
            text = "Tip: Tap the Settings icon (gigi roda) at the bottom left of the Activity Bar to toggle word wrap or change font sizes.",
            color = VSDarkColors.TextMuted,
            fontSize = 11.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )
    }
}

@Composable
private fun WelcomeActionRow(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = VSDarkColors.Primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = description,
                color = VSDarkColors.TextMuted,
                fontSize = 11.sp
            )
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = VSDarkColors.TextMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * Offline Markdown Live Preview component.
 * Uses a WebView loading local assets to render parsed Markdown HTML.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MarkdownPreview(
    htmlContent: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isLoaded by remember { mutableStateOf(false) }

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    isLoaded = true
                    // Initial rendering
                    val escaped = htmlContent.replace("'", "\\'").replace("\n", "\\n").replace("\r", "")
                    evaluateJavascript("updateMarkdown('$escaped')", null)
                }
            }
            loadUrl("file:///android_asset/markdown/preview.html")
        }
    }

    // React to HTML content changes
    LaunchedEffect(htmlContent, isLoaded) {
        if (isLoaded) {
            val escaped = htmlContent.replace("'", "\\'").replace("\n", "\\n").replace("\r", "")
            webView.evaluateJavascript("updateMarkdown('$escaped')", null)
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier
    )
}

/**
 * Offline HTML Live Preview component.
 * Uses a WebView loading local assets or string content to render hot-reloaded HTML.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HtmlPreview(
    htmlContent: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            webViewClient = WebViewClient()
        }
    }

    LaunchedEffect(htmlContent) {
        webView.loadDataWithBaseURL("file:///", htmlContent, "text/html", "UTF-8", null)
    }

    AndroidView(
        factory = { webView },
        modifier = modifier
    )
}



