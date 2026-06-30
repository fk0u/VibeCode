package com.vibecode.app.ui.component.sidebar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Html
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.domain.model.FileNode
import com.vibecode.app.ui.theme.VSDarkColors

/**
 * Individual file/folder item in the file explorer tree.
 * Shows appropriate icon, name, and expand indicator for directories.
 * Supports long-press for context menu (rename/delete).
 *
 * @param node The FileNode to display
 * @param onClicked Callback when item is clicked
 * @param onLongClicked Callback when item is long-pressed
 * @param onDeleteClicked Callback for delete action
 * @param onRenameClicked Callback for rename action
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileTreeItem(
    node: FileNode,
    onClicked: () -> Unit,
    onLongClicked: () -> Unit = {},
    onDeleteClicked: () -> Unit = {},
    onRenameClicked: () -> Unit = {}
) {
    var showContextMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .combinedClickable(
                onClick = onClicked,
                onLongClick = { showContextMenu = true }
            )
            .padding(start = (node.depth * 16 + 4).dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Expand/collapse arrow for directories
        if (node.isDirectory) {
            Icon(
                imageVector = if (node.isExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                tint = VSDarkColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Spacer(modifier = Modifier.width(16.dp))
        }

        Spacer(modifier = Modifier.width(2.dp))

        // File/folder icon with appropriate color
        val (icon, iconColor) = getFileIcon(node)
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        // File/folder name
        Text(
            text = node.name,
            color = if (node.isHidden) VSDarkColors.TextMuted else VSDarkColors.TextPrimary,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        // Context menu
        DropdownMenu(
            expanded = showContextMenu,
            onDismissRequest = { showContextMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("Rename") },
                onClick = {
                    showContextMenu = false
                    onRenameClicked()
                }
            )
            DropdownMenuItem(
                text = { Text("Delete", color = VSDarkColors.Error) },
                onClick = {
                    showContextMenu = false
                    onDeleteClicked()
                }
            )
        }
    }
}

/**
 * Get the appropriate icon and color for a file/folder node.
 * Uses VS Code-style file icons based on extension.
 */
private fun getFileIcon(node: FileNode): Pair<ImageVector, Color> {
    if (node.isDirectory) {
        return if (node.isExpanded) {
            Icons.Default.FolderOpen to VSDarkColors.IconFolderOpen
        } else {
            Icons.Default.Folder to VSDarkColors.IconFolder
        }
    }

    return when (node.extension) {
        // Web
        "html", "htm", "xhtml" -> Icons.Default.Html to VSDarkColors.IconHtml
        "css", "scss", "sass", "less" -> Icons.Default.Code to VSDarkColors.IconCss
        "js", "jsx", "mjs" -> Icons.Default.Code to VSDarkColors.IconJavaScript
        "ts", "tsx", "mts" -> Icons.Default.Code to VSDarkColors.IconTypeScript

        // JVM
        "kt", "kts" -> Icons.Default.Code to VSDarkColors.IconKotlin
        "java" -> Icons.Default.Code to VSDarkColors.IconJava

        // Data
        "json", "jsonc" -> Icons.Default.DataObject to VSDarkColors.IconJson
        "xml", "xsd", "xsl" -> Icons.Default.Code to VSDarkColors.IconXml
        "yaml", "yml" -> Icons.Default.Settings to Color(0xFFCB171E)

        // Documentation
        "md", "markdown" -> Icons.Default.Description to VSDarkColors.IconMarkdown

        // Scripts
        "py" -> Icons.Default.Code to VSDarkColors.IconPython
        "sh", "bash", "zsh" -> Icons.Default.Terminal to Color(0xFF89E051)

        // Git
        "gitignore", "gitattributes" -> Icons.Default.Code to VSDarkColors.IconGit

        // Images
        "png", "jpg", "jpeg", "gif", "svg", "webp" -> Icons.Default.Image to Color(0xFF26A69A)

        // Default
        else -> Icons.AutoMirrored.Filled.InsertDriveFile to VSDarkColors.IconFile
    }
}
