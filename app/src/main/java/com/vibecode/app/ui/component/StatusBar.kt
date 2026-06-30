package com.vibecode.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.ui.theme.VSDarkColors
import com.vibecode.app.util.LanguageDetector

/**
 * Status bar at the bottom of the editor matching the VS Code styling.
 * Displays branch sync info, diagnostic badges, active extensions, cursor line/col, spaces, encoding, EOL, and language.
 */
@Composable
fun StatusBar(
    language: String = "plaintext",
    cursorLine: Int = 1,
    cursorColumn: Int = 1,
    encoding: String = "UTF-8",
    gitBranch: String = "",
    errorCount: Int = 0,
    warningCount: Int = 0,
    onLanguageClick: () -> Unit = {},
    onEncodingClick: () -> Unit = {},
    onBranchClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .background(VSDarkColors.StatusBarBackground)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left section: git, sync, warnings, extensions
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            // Git branch
            if (gitBranch.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onBranchClick() }
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "⎇ $gitBranch",
                        color = VSDarkColors.StatusBarForeground,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Cached, // Sync representation
                        contentDescription = "Sync",
                        tint = VSDarkColors.StatusBarForeground,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Error count
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = VSDarkColors.StatusBarForeground,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "$errorCount",
                    color = VSDarkColors.StatusBarForeground,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = VSDarkColors.StatusBarForeground,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "$warningCount",
                    color = VSDarkColors.StatusBarForeground,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Live Share & Ext status
            Text(
                text = "Live Share",
                color = VSDarkColors.StatusBarForeground,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Activating Extensions...",
                color = VSDarkColors.StatusBarForeground,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Right section: line/col, spaces, encoding, EOL, language
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "Ln $cursorLine, Col $cursorColumn",
                color = VSDarkColors.StatusBarForeground,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            Text(
                text = "Spaces: 4",
                color = VSDarkColors.StatusBarForeground,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            Text(
                text = encoding,
                color = VSDarkColors.StatusBarForeground,
                fontSize = 11.sp,
                modifier = Modifier
                    .clickable { onEncodingClick() }
                    .padding(horizontal = 6.dp)
            )

            Text(
                text = "LF",
                color = VSDarkColors.StatusBarForeground,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            Text(
                text = "{} " + LanguageDetector.getLanguageDisplayName(language),
                color = VSDarkColors.StatusBarForeground,
                fontSize = 11.sp,
                modifier = Modifier
                    .clickable { onLanguageClick() }
                    .padding(horizontal = 6.dp)
            )
        }
    }
}
