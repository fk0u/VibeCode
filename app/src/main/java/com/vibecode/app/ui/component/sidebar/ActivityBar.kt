package com.vibecode.app.ui.component.sidebar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CopyAll
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.vibecode.app.ui.theme.VSDarkColors

/**
 * Vertical Activity Bar on the extreme left, mimicking VS Code's sidebar navigation.
 *
 * @param activeTab Index of the active bar item (0: Explorer, 1: Search, 2: Git, 3: Run, 4: Extensions)
 * @param onTabSelected Callback when an item is selected
 * @param onSettingsClick Callback when the bottom settings icon is clicked
 * @param modifier Compose modifier
 */
@Composable
fun ActivityBar(
    activeTab: Int,
    onTabSelected: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(48.dp)
            .fillMaxHeight()
            .background(VSDarkColors.ActivityBarBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top section: navigation icons
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            ActivityBarItem(
                icon = Icons.Default.CopyAll, // Represents Explorer
                contentDescription = "Explorer",
                isSelected = activeTab == 0,
                onClick = { onTabSelected(0) }
            )

            ActivityBarItem(
                icon = Icons.Default.Search,
                contentDescription = "Search",
                isSelected = activeTab == 1,
                onClick = { onTabSelected(1) }
            )

            // Custom Source Control (Git) representation
            ActivityBarItem(
                icon = Icons.Default.Folder, // Fallback/Git representation
                contentDescription = "Source Control",
                isSelected = activeTab == 2,
                onClick = { onTabSelected(2) }
            )

            ActivityBarItem(
                icon = Icons.Default.PlayArrow,
                contentDescription = "Run & Debug",
                isSelected = activeTab == 3,
                onClick = { onTabSelected(3) }
            )

            ActivityBarItem(
                icon = Icons.Default.Extension,
                contentDescription = "Extensions",
                isSelected = activeTab == 4,
                onClick = { onTabSelected(4) }
            )
        }

        // Bottom section: Settings
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            ActivityBarItem(
                icon = Icons.Default.Settings,
                contentDescription = "Settings",
                isSelected = false,
                onClick = onSettingsClick
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ActivityBarItem(
    icon: ImageVector,
    contentDescription: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Left active indicator border
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(2.dp)
                    .height(28.dp)
                    .background(VSDarkColors.FocusBorder)
            )
        }

        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) VSDarkColors.TextPrimary else VSDarkColors.TextSecondary,
            modifier = Modifier.size(24.dp)
        )
    }
}
