package com.vibecode.app.ui.component.panel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.domain.model.TerminalLine
import com.vibecode.app.ui.theme.VSDarkColors

/**
 * Bottom panel mimicking VS Code's console panel.
 * Includes accent underlines for active tabs.
 *
 * @param isVisible Panel visibility
 * @param panelHeight Panel height
 * @param terminalLines Output lines of the terminal
 * @param problemsCount Problem badges count
 * @param onCommandSubmitted Callback when command runs
 * @param onClose Panel close click
 * @param modifier Compose modifier
 */
@Composable
fun BottomPanel(
    isVisible: Boolean,
    panelHeight: Dp = 240.dp,
    terminalLines: List<TerminalLine> = emptyList(),
    problemsCount: Int = 0,
    workingDirectory: String = "D:\\Project\\VibeCode",
    onCommandSubmitted: (String) -> Unit = {},
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .height(panelHeight)
                .background(VSDarkColors.PanelBackground)
        ) {
            HorizontalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)

            var selectedTab by remember { mutableIntStateOf(0) }
            val tabs = listOf(
                PanelTab("TERMINAL", 0),
                PanelTab("PROBLEMS", problemsCount),
                PanelTab("OUTPUT", 0)
            )

            // Panel Header / Tab bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(VSDarkColors.PanelBackground),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == selectedTab
                    Box(
                        modifier = Modifier
                            .clickable { selectedTab = index }
                            .padding(horizontal = 14.dp)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.title,
                            color = if (isSelected) VSDarkColors.TextPrimary else VSDarkColors.TextSecondary,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.5.sp
                        )

                        // Problem Badge
                        if (tab.badgeCount > 0) {
                            Text(
                                text = " ${tab.badgeCount}",
                                color = VSDarkColors.Warning,
                                fontSize = 10.5.sp
                            )
                        }

                        // VS Code Tab underline active indicator
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(VSDarkColors.TextPrimary)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f))

                // Actions close button
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = VSDarkColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)

            // Content Area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VSDarkColors.EditorBackground)
            ) {
                when (selectedTab) {
                    0 -> TerminalPanel(
                        lines = terminalLines,
                        onCommandSubmitted = onCommandSubmitted,
                        workingDirectory = workingDirectory
                    )

                    1 -> ProblemsPanel()
                    2 -> OutputPanel()
                }
            }
        }
    }
}

@Composable
private fun OutputPanel() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No output to display",
            color = VSDarkColors.TextMuted,
            fontSize = 11.sp
        )
    }
}

private data class PanelTab(val title: String, val badgeCount: Int)
