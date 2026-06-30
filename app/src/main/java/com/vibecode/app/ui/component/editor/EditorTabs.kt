package com.vibecode.app.ui.component.editor

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Html
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.domain.model.EditorTab
import com.vibecode.app.ui.theme.VSDarkColors

/**
 * Tab bar for open documents mimicking VS Code's style.
 * Displays tabs with thin borders, active highlights, file-type icons,
 * and modified state dots.
 *
 * @param tabs List of open documents
 * @param onTabSelected Callback when a tab is clicked
 * @param onTabClosed Callback when tab close is clicked
 * @param modifier Compose modifier
 */
@Composable
fun EditorTabs(
    tabs: List<EditorTab>,
    onTabSelected: (EditorTab) -> Unit,
    onTabClosed: (EditorTab) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return

    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(35.dp)
            .background(VSDarkColors.TabBorder)
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            EditorTabItem(
                tab = tab,
                onSelected = { onTabSelected(tab) },
                onClosed = { onTabClosed(tab) }
            )
            // Tab divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(VSDarkColors.Border.copy(alpha = 0.5f))
            )
        }
    }
}

@Composable
private fun EditorTabItem(
    tab: EditorTab,
    onSelected: () -> Unit,
    onClosed: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (tab.isActive) VSDarkColors.TabActiveBackground else VSDarkColors.TabBackground,
        label = "tabBg"
    )

    val textColor by animateColorAsState(
        targetValue = if (tab.isActive) VSDarkColors.TextPrimary else VSDarkColors.TextSecondary,
        label = "tabText"
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .background(backgroundColor)
            .clickable { onSelected() }
            .padding(horizontal = 12.dp)
            .widthIn(min = 100.dp, max = 220.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        // VS Code top active blue line indicator
        if (tab.isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(VSDarkColors.FocusBorder)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // File Icon
            val (icon, tint) = getTabFileIcon(tab.extension)
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            // File Name
            Text(
                text = tab.fileName,
                color = textColor,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Unsaved / modified dot OR close button
            if (tab.isModified) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(VSDarkColors.TextSecondary)
                        .clickable { onClosed() }
                )
            } else {
                IconButton(
                    onClick = onClosed,
                    modifier = Modifier.size(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close tab",
                        tint = VSDarkColors.TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

private fun getTabFileIcon(extension: String): Pair<ImageVector, Color> {
    return when (extension) {
        "html", "htm" -> Icons.Default.Html to VSDarkColors.IconHtml
        "css", "scss" -> Icons.Default.Code to VSDarkColors.IconCss
        "js", "jsx" -> Icons.Default.Code to VSDarkColors.IconJavaScript
        "ts", "tsx" -> Icons.Default.Code to VSDarkColors.IconTypeScript
        "kt", "kts" -> Icons.Default.Code to VSDarkColors.IconKotlin
        "java" -> Icons.Default.Code to VSDarkColors.IconJava
        "json" -> Icons.Default.DataObject to VSDarkColors.IconJson
        "xml" -> Icons.Default.Code to VSDarkColors.IconXml
        "yaml", "yml" -> Icons.Default.Settings to Color(0xFFCB171E)
        "png", "jpg", "jpeg", "gif", "svg" -> Icons.Default.Image to Color(0xFF26A69A)
        else -> Icons.Default.Description to VSDarkColors.IconFile
    }
}
