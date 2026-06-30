package com.vibecode.app.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vibecode.app.ui.theme.VSDarkColors
import com.vibecode.app.util.PaletteCommand

/**
 * Command Palette — VS Code-style quick command search overlay.
 * Provides fuzzy-filtered access to editor commands, file opening, and settings.
 *
 * Triggered by Ctrl+Shift+P in the editor or the menu.
 *
 * @param isVisible Whether the palette is visible
 * @param commands Available commands to search through
 * @param onCommandSelected Callback when a command is selected
 * @param onDismiss Callback to close the palette
 */
@Composable
fun CommandPalette(
    isVisible: Boolean,
    commands: List<PaletteCommand>,
    onCommandSelected: (PaletteCommand) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isVisible) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VSDarkColors.Background.copy(alpha = 0.6f))
                .clickable(indication = null, interactionSource = remember {
                    androidx.compose.foundation.interaction.MutableInteractionSource()
                }) { onDismiss() },
            contentAlignment = Alignment.TopCenter
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(top = 60.dp)
                    .clickable(indication = null, interactionSource = remember {
                        androidx.compose.foundation.interaction.MutableInteractionSource()
                    }) { /* Prevent click-through */ },
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = VSDarkColors.SurfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                CommandPaletteContent(
                    commands = commands,
                    onCommandSelected = {
                        onCommandSelected(it)
                        onDismiss()
                    }
                )
            }
        }
    }
}

/**
 * Inner content of the command palette.
 */
@Composable
private fun CommandPaletteContent(
    commands: List<PaletteCommand>,
    onCommandSelected: (PaletteCommand) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    // Auto-focus the search input
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Filter commands based on search query
    val filteredCommands = remember(searchQuery, commands) {
        if (searchQuery.isBlank()) {
            commands
        } else {
            val query = searchQuery.lowercase()
            commands.filter { cmd ->
                cmd.label.lowercase().contains(query) ||
                        cmd.category.lowercase().contains(query) ||
                        cmd.displayLabel.lowercase().contains(query)
            }
        }
    }

    Column {
        // Search input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = VSDarkColors.TextSecondary,
                modifier = Modifier.height(18.dp).width(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            BasicTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                textStyle = TextStyle(
                    color = VSDarkColors.TextPrimary,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(VSDarkColors.TextPrimary),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Type a command...",
                                color = VSDarkColors.TextMuted,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        // Results list
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height((filteredCommands.size.coerceAtMost(10) * 36).dp)
        ) {
            items(filteredCommands.take(50)) { command ->
                CommandPaletteItem(
                    command = command,
                    onClick = { onCommandSelected(command) }
                )
            }
        }

        // Empty state
        if (filteredCommands.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No commands found",
                    color = VSDarkColors.TextMuted,
                    fontSize = 13.sp
                )
            }
        }
    }
}

/**
 * Individual command item in the palette results.
 */
@Composable
private fun CommandPaletteItem(
    command: PaletteCommand,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Category badge (if present)
        if (command.category.isNotEmpty()) {
            Text(
                text = command.category,
                color = VSDarkColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = ": ",
                color = VSDarkColors.TextMuted,
                fontSize = 12.sp
            )
        }

        // Command label
        Text(
            text = command.label,
            color = VSDarkColors.TextPrimary,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        // Keybinding hint
        if (command.keybinding.isNotEmpty()) {
            Text(
                text = command.keybinding,
                color = VSDarkColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }
}
