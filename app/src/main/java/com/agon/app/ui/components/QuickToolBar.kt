package com.agon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.ui.theme.CharcoalDark
import com.agon.app.ui.theme.CharcoalPanel
import com.agon.app.ui.theme.SoftWhite
import com.agon.app.ui.theme.TerminalAmber
import com.agon.app.ui.theme.TerminalCyan
import com.agon.app.ui.theme.TerminalGreen

@Composable
fun QuickToolBar(
    onUpClick: () -> Unit,
    onDownClick: () -> Unit,
    onRunClick: () -> Unit,
    onClearClick: () -> Unit,
    onHelpClick: () -> Unit,
    onAppsClick: () -> Unit,
    onSysClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onDashClick: () -> Unit,
    onFocusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CharcoalDark)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ToolKey(label = "▲", color = TerminalCyan, onClick = onUpClick)
        ToolKey(label = "▼", color = TerminalCyan, onClick = onDownClick)
        ToolKey(label = "RUN ↵", color = TerminalGreen, onClick = onRunClick)
        ToolKey(label = "APPS", color = TerminalGreen, onClick = onAppsClick)
        ToolKey(label = "SYS", color = TerminalCyan, onClick = onSysClick)
        ToolKey(label = "WEATHER", color = TerminalCyan, onClick = onWeatherClick)
        ToolKey(label = "CLEAR", color = SoftWhite, onClick = onClearClick)
        ToolKey(label = "HELP", color = TerminalAmber, onClick = onHelpClick)
        ToolKey(label = "DASH", color = TerminalCyan, onClick = onDashClick)
        ToolKey(label = "FOCUS", color = TerminalAmber, onClick = onFocusClick)
    }
}

@Composable
private fun ToolKey(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(CharcoalPanel)
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = color
        )
    }
}
