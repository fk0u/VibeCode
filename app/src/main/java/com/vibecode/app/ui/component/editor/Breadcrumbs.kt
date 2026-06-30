package com.vibecode.app.ui.component.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.domain.model.EditorTab
import com.vibecode.app.ui.theme.VSDarkColors
import com.vibecode.app.util.FileUtils

/**
 * Breadcrumbs navigation bar displaying the hierarchical folder path of the active file.
 * e.g., fundy > routes > web.php
 *
 * @param activeTab Current active editor tab
 * @param modifier Compose modifier
 */
@Composable
fun Breadcrumbs(
    activeTab: EditorTab?,
    modifier: Modifier = Modifier
) {
    if (activeTab == null) return

    // Simple path parsing: split Uri or file path
    // For Content URIs we can try to extract parts from relative path
    val pathSegments = remember(activeTab.filePath) {
        val decodedPath = android.net.Uri.decode(activeTab.filePath)
        val relativePart = if (decodedPath.contains(":")) {
            decodedPath.substringAfterLast(":")
        } else {
            decodedPath.substringAfterLast("/document/")
        }
        
        relativePart.split('/')
            .filter { it.isNotBlank() }
            .dropLast(1) // Keep only parent folders
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .background(VSDarkColors.EditorBackground)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Parent folder segments
        pathSegments.takeLast(3).forEach { segment ->
            Text(
                text = segment,
                color = VSDarkColors.TextSecondary,
                fontSize = 11.sp
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = VSDarkColors.TextMuted,
                modifier = Modifier.size(12.dp)
            )
        }

        // Active file icon
        Icon(
            imageVector = Icons.Default.Description, // Standard file icon
            contentDescription = null,
            tint = VSDarkColors.TextSecondary,
            modifier = Modifier.size(12.dp)
        )

        Spacer(modifier = Modifier.width(4.dp))

        // Active file name
        Text(
            text = activeTab.fileName,
            color = VSDarkColors.TextSecondary,
            fontSize = 11.sp
        )
    }
}
