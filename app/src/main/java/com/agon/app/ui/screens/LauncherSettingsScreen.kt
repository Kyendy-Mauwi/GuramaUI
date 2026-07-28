package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.ui.theme.CharcoalDark
import com.agon.app.ui.theme.MatteBlack
import com.agon.app.ui.theme.SoftWhite
import com.agon.app.ui.theme.TerminalAmber
import com.agon.app.ui.theme.TerminalCyan
import com.agon.app.ui.theme.TerminalGreen
import com.agon.app.ui.theme.TextMuted
import com.agon.app.viewmodel.TerminalViewModel

@Composable
fun LauncherSettingsScreen(
    viewModel: TerminalViewModel,
    modifier: Modifier = Modifier
) {
    val config by viewModel.config.collectAsState()
    val aliases by viewModel.aliases.collectAsState()

    var userNameInput by remember { mutableStateOf(config.userName) }
    var aliasKeyInput by remember { mutableStateOf("") }
    var aliasValInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
            .imePadding()
            .navigationBarsPadding()
            .padding(12.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "GuramaUI\\User> config",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TerminalCyan
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Default Launcher Setup Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalDark, RoundedCornerShape(6.dp))
                .border(1.dp, TerminalAmber, RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "DEFAULT HOME SCREEN LAUNCHER",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TerminalAmber
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Configure GuramaUI as your default Android phone home launcher to start every interaction mindfully.",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = SoftWhite
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { viewModel.executeCommand("launcher") },
                colors = ButtonDefaults.buttonColors(containerColor = TerminalAmber),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SET GURAMA UI AS DEFAULT LAUNCHER", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MatteBlack)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Username Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalDark, RoundedCornerShape(6.dp))
                .border(1.dp, TerminalGreen, RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "USER & PROMPT CONFIGURATION",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TerminalGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = userNameInput,
                onValueChange = { userNameInput = it },
                label = { Text("Username", fontFamily = FontFamily.Monospace) },
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = SoftWhite),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.executeCommand("config user $userNameInput") },
                colors = ButtonDefaults.buttonColors(containerColor = TerminalGreen)
            ) {
                Text("SAVE PROMPT SETTINGS", fontFamily = FontFamily.Monospace, color = MatteBlack)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Aliases Manager
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalDark, RoundedCornerShape(6.dp))
                .border(1.dp, TerminalCyan, RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "CUSTOM COMMAND ALIASES",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TerminalCyan
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = aliasKeyInput,
                    onValueChange = { aliasKeyInput = it },
                    placeholder = { Text("shortcut", fontFamily = FontFamily.Monospace, color = TextMuted) },
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = SoftWhite),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.padding(4.dp))

                OutlinedTextField(
                    value = aliasValInput,
                    onValueChange = { aliasValInput = it },
                    placeholder = { Text("command", fontFamily = FontFamily.Monospace, color = TextMuted) },
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = SoftWhite),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.padding(4.dp))

                Button(
                    onClick = {
                        if (aliasKeyInput.isNotBlank() && aliasValInput.isNotBlank()) {
                            viewModel.executeCommand("alias $aliasKeyInput $aliasValInput")
                            aliasKeyInput = ""
                            aliasValInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TerminalCyan)
                ) {
                    Text("ADD", fontFamily = FontFamily.Monospace, color = MatteBlack)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            aliases.forEach { alias ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "  ${alias.shortcut.padEnd(10)} -> ${alias.command}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = SoftWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Developer & Security Info Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalDark, RoundedCornerShape(6.dp))
                .border(1.dp, TerminalGreen.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "MAUWI MADE | DEVELOPER & SECURITY CREDENTIALS",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = TerminalGreen
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "• System Name: GuramaUI v1.0\n• Created By: Mauwi Made\n• Data Encryption: Local Isolated DataStore Vault\n• Zero Analytics / Zero Telemetry\n• System Scope: Native Android Home Launcher",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = TextMuted,
                lineHeight = 16.sp
            )
        }
    }
}
