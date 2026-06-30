package com.vibecode.app.ui.component.panel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.domain.model.TerminalLine
import com.vibecode.app.ui.theme.CodeFontFamily
import com.vibecode.app.ui.theme.VSDarkColors

/**
 * Terminal panel with command input and scrollable output.
 * Renders a PowerShell-style directory path prompt: PS D:\Project\VibeCode>
 *
 * @param lines List of output lines
 * @param onCommandSubmitted Command submit trigger
 * @param workingDirectory Active terminal path
 * @param modifier Compose modifier
 */
@Composable
fun TerminalPanel(
    lines: List<TerminalLine>,
    onCommandSubmitted: (String) -> Unit,
    workingDirectory: String = "D:\\Project\\VibeCode",
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var commandInput by remember { mutableStateOf("") }

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VSDarkColors.EditorBackground)
    ) {
        // Output area
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            items(lines) { line ->
                val textColor = when {
                    line.isCommand -> VSDarkColors.Success
                    line.isError -> VSDarkColors.Error
                    line.isSystem -> VSDarkColors.Info
                    else -> VSDarkColors.TextPrimary
                }

                // If it is a command, prefix with the prompt styling
                val displayText = if (line.isCommand) {
                    "PS $workingDirectory> ${line.text}"
                } else {
                    line.text
                }

                Text(
                    text = displayText,
                    color = textColor,
                    fontFamily = CodeFontFamily,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(vertical = 1.dp)
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = VSDarkColors.Border)

        // Command Input row with PS Prompt
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(VSDarkColors.EditorBackground)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PS $workingDirectory> ",
                color = VSDarkColors.Success,
                fontFamily = CodeFontFamily,
                fontSize = 12.sp
            )

            BasicTextField(
                value = commandInput,
                onValueChange = { commandInput = it },
                textStyle = TextStyle(
                    color = VSDarkColors.TextPrimary,
                    fontFamily = CodeFontFamily,
                    fontSize = 12.sp
                ),
                cursorBrush = SolidColor(VSDarkColors.TextPrimary),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (commandInput.isNotBlank()) {
                            onCommandSubmitted(commandInput.trim())
                            commandInput = ""
                        }
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (commandInput.isEmpty()) {
                            Text(
                                text = "",
                                color = VSDarkColors.TextMuted,
                                fontFamily = CodeFontFamily,
                                fontSize = 12.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}
