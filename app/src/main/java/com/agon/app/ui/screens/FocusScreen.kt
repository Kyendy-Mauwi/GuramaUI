package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.ui.theme.CharcoalDark
import com.agon.app.ui.theme.CharcoalPanel
import com.agon.app.ui.theme.MatteBlack
import com.agon.app.ui.theme.SoftWhite
import com.agon.app.ui.theme.TerminalAmber
import com.agon.app.ui.theme.TerminalCyan
import com.agon.app.ui.theme.TerminalGreen
import com.agon.app.ui.theme.TerminalRed
import com.agon.app.viewmodel.TerminalViewModel

@Composable
fun FocusScreen(
    viewModel: TerminalViewModel,
    modifier: Modifier = Modifier
) {
    val session by viewModel.focusSession.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
            .padding(12.dp)
    ) {
        Text(
            text = "GuramaUI\\User> focus",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TerminalCyan
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Focus State Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalDark, RoundedCornerShape(8.dp))
                .border(1.dp, if (session.isActive) TerminalAmber else TerminalGreen, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (session.isActive) "FOCUS SESSION IN PROGRESS" else "INTENTIONAL FOCUS ENGINE",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (session.isActive) TerminalAmber else TerminalGreen
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (session.isActive) {
                    val m = session.remainingSeconds / 60
                    val s = session.remainingSeconds % 60
                    Text(
                        text = String.format("%02d:%02d", m, s),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = TerminalAmber
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Blocked attempts: ${session.blockedAttemptsCount}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = SoftWhite
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.executeCommand("focus stop") },
                        colors = ButtonDefaults.buttonColors(containerColor = TerminalRed)
                    ) {
                        Text("STOP FOCUS SESSION", fontFamily = FontFamily.Monospace, color = MatteBlack)
                    }
                } else {
                    Text(
                        text = "Select session duration to block distracting apps and maintain deep work flow.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = SoftWhite
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PresetChip("15m", onClick = { viewModel.executeCommand("focus 15") })
                        PresetChip("30m", onClick = { viewModel.executeCommand("focus 30") })
                        PresetChip("45m", onClick = { viewModel.executeCommand("focus 45") })
                        PresetChip("60m", onClick = { viewModel.executeCommand("focus 60") })
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "RESTRICTED DURING FOCUS:",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TerminalRed
        )

        Spacer(modifier = Modifier.height(8.dp))

        listOf("Instagram", "TikTok", "YouTube", "Facebook", "X / Twitter", "Reddit").forEach { app ->
            Text(
                text = " [BLOCKED] $app",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = SoftWhite.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "ALWAYS ALLOWED WORK TOOLS:",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TerminalGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        listOf("Phone", "Messages", "Microsoft Teams", "Outlook", "Google Maps", "Terminal Notes", "Calculator").forEach { app ->
            Text(
                text = " [ALLOWED] $app",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = TerminalGreen,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun PresetChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(CharcoalPanel)
            .border(1.dp, TerminalGreen, RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TerminalGreen
        )
    }
}
