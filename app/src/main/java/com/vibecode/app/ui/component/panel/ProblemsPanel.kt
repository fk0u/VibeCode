package com.vibecode.app.ui.component.panel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibecode.app.ui.theme.VSDarkColors

/**
 * Problems panel showing diagnostic messages (errors, warnings, info).
 * In MVP, this displays a placeholder. Future versions will integrate
 * with language servers for real-time diagnostics.
 */
@Composable
fun ProblemsPanel(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No problems detected",
            color = VSDarkColors.TextMuted,
            fontSize = 12.sp
        )
    }
}
