package com.vibecode.app.ui.component.sidebar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.domain.model.EditorTab
import com.vibecode.app.domain.model.FileNode
import com.vibecode.app.ui.theme.VSDarkColors

/**
 * File Explorer sidebar component with collapsible accordion sections:
 * - OPEN EDITORS
 * - FOLDER TREE
 * - OUTLINE
 *
 * @param rootNode Root directory node
 * @param tabs List of currently open editor tabs
 * @param activeTab The currently active editor tab
 * @param onFileSelected Callback when a file node in the tree is clicked
 * @param onToggleExpand Callback to toggle folder expansion
 * @param onOpenFolder Callback to launch SAF folder picker
 * @param onCreateFile Callback to create new file
 * @param onCreateFolder Callback to create new folder
 * @param onDeleteNode Callback to delete a node
 * @param onRenameNode Callback to rename a node
 * @param onRefresh Callback to refresh tree
 * @param onTabSelected Callback when an open editor tab is clicked
 * @param onTabClosed Callback when an open editor close button is clicked
 * @param modifier Compose modifier
 */
@Composable
fun FileExplorer(
    rootNode: FileNode?,
    tabs: List<EditorTab>,
    activeTab: EditorTab?,
    onFileSelected: (FileNode) -> Unit,
    onToggleExpand: (FileNode) -> Unit,
    onOpenFolder: () -> Unit,
    onCreateFile: (FileNode) -> Unit,
    onCreateFolder: (FileNode) -> Unit,
    onDeleteNode: (FileNode) -> Unit,
    onRenameNode: (FileNode) -> Unit,
    onRefresh: () -> Unit,
    onTabSelected: (EditorTab) -> Unit,
    onTabClosed: (EditorTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var openEditorsExpanded by remember { mutableStateOf(true) }
    var folderTreeExpanded by remember { mutableStateOf(true) }
    var outlineExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(VSDarkColors.SidebarBackground)
    ) {
        // Global header (e.g. "EXPLORER")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EXPLORER",
                color = VSDarkColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Section 1: OPEN EDITORS
        AccordionHeader(
            title = "OPEN EDITORS",
            isExpanded = openEditorsExpanded,
            onToggle = { openEditorsExpanded = !openEditorsExpanded }
        )
        AnimatedVisibility(visible = openEditorsExpanded) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (tabs.isEmpty()) {
                    Text(
                        text = "No open editors",
                        color = VSDarkColors.TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                    )
                } else {
                    tabs.forEach { tab ->
                        OpenEditorItem(
                            tab = tab,
                            isActive = tab.id == activeTab?.id,
                            onClick = { onTabSelected(tab) },
                            onClose = { onTabClosed(tab) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)

        // Section 2: FOLDER TREE
        val folderTitle = rootNode?.name ?: "NO FOLDER OPENED"
        AccordionHeader(
            title = folderTitle.uppercase(),
            isExpanded = folderTreeExpanded,
            onToggle = { folderTreeExpanded = !folderTreeExpanded },
            actions = {
                if (rootNode != null) {
                    IconButton(
                        onClick = { onCreateFile(rootNode) },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NoteAdd,
                            contentDescription = "New File",
                            tint = VSDarkColors.TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = { onCreateFolder(rootNode) },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CreateNewFolder,
                            contentDescription = "New Folder",
                            tint = VSDarkColors.TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = VSDarkColors.TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        )

        AnimatedVisibility(visible = folderTreeExpanded) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (rootNode != null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val flattenedNodes = flattenFileTree(rootNode)
                        items(
                            items = flattenedNodes,
                            key = { it.path }
                        ) { node ->
                            FileTreeItem(
                                node = node,
                                onClicked = {
                                    if (node.isDirectory) {
                                        onToggleExpand(node)
                                    } else {
                                        onFileSelected(node)
                                    }
                                },
                                onDeleteClicked = { onDeleteNode(node) },
                                onRenameClicked = { onRenameNode(node) }
                            )
                        }
                    }
                } else {
                    EmptyExplorerState(onOpenFolder = onOpenFolder)
                }
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)

        // Section 3: OUTLINE
        AccordionHeader(
            title = "OUTLINE",
            isExpanded = outlineExpanded,
            onToggle = { outlineExpanded = !outlineExpanded }
        )
        AnimatedVisibility(visible = outlineExpanded) {
            Text(
                text = "Outline not active",
                color = VSDarkColors.TextMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun AccordionHeader(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    actions: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clickable { onToggle() }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                contentDescription = null,
                tint = VSDarkColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                color = VSDarkColors.TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            actions()
        }
    }
}

@Composable
private fun OpenEditorItem(
    tab: EditorTab,
    isActive: Boolean,
    onClick: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .background(if (isActive) VSDarkColors.HoverBackground else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = VSDarkColors.TextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tab.fileName,
                color = if (isActive) VSDarkColors.TextPrimary else VSDarkColors.TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Tab",
                tint = VSDarkColors.TextMuted,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun EmptyExplorerState(onOpenFolder: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No Folder Opened",
            color = VSDarkColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(12.dp))
        androidx.compose.material3.OutlinedButton(
            onClick = onOpenFolder
        ) {
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Open Folder", fontSize = 12.sp)
        }
    }
}

private fun flattenFileTree(node: FileNode): List<FileNode> {
    val result = mutableListOf<FileNode>()
    fun traverse(current: FileNode) {
        if (current.depth > 0) {
            result.add(current)
        }
        if (current.isDirectory && current.isExpanded) {
            current.children
                .sortedWith(compareBy<FileNode> { !it.isDirectory }.thenBy { it.name.lowercase() })
                .forEach { child ->
                    traverse(child.copy(depth = if (current.depth == 0) 1 else current.depth + 1))
                }
        }
    }
    traverse(node)
    return result
}
