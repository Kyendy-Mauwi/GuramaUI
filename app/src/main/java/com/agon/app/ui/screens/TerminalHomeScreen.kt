package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.ui.components.AutocompleteBar
import com.agon.app.ui.components.BlinkingCursor
import com.agon.app.ui.components.FrictionDialog
import com.agon.app.ui.components.QuickToolBar
import com.agon.app.ui.components.TerminalLineItem
import com.agon.app.ui.theme.CharcoalDark
import com.agon.app.ui.theme.CharcoalPanel
import com.agon.app.ui.theme.MatteBlack
import com.agon.app.ui.theme.SoftWhite
import com.agon.app.ui.theme.TerminalAmber
import com.agon.app.ui.theme.TerminalCyan
import com.agon.app.ui.theme.TerminalGreen
import com.agon.app.viewmodel.TerminalViewModel

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun TerminalHomeScreen(
    viewModel: TerminalViewModel,
    onNavigateToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lines by viewModel.terminalLines.collectAsState()
    val input by viewModel.currentInput.collectAsState()
    val suggestions by viewModel.autocompleteSuggestions.collectAsState()
    val focusSession by viewModel.focusSession.collectAsState()
    val frictionState by viewModel.frictionState.collectAsState()
    val activeTimerText by viewModel.activeTimerText.collectAsState()
    val config by viewModel.config.collectAsState()

    val listState = rememberLazyListState()

    // Auto-scroll to bottom on line append or when typing
    LaunchedEffect(lines.size, input) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
            .imePadding()
            .navigationBarsPadding()
            .padding(8.dp)
    ) {
        // Status Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalDark)
                .border(1.dp, CharcoalPanel)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${config.systemVersion} | ",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = TerminalGreen
            )

            if (focusSession.isActive) {
                Text(
                    text = "[FOCUS ACTIVE] ",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = TerminalAmber
                )
            }

            if (activeTimerText != null) {
                Text(
                    text = "[$activeTimerText] ",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = TerminalCyan
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "INTENTIONAL MODE",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = SoftWhite.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Terminal Log Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MatteBlack)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize()
            ) {
                items(lines, key = { it.id }) { line ->
                    TerminalLineItem(line = line)
                }
            }
        }

        // Digital Wellbeing Friction Prompt Card if active
        if (frictionState.isVisible) {
            FrictionDialog(
                state = frictionState,
                onOptionSelected = { opt -> viewModel.executeCommand(opt) },
                onDismiss = {}
            )
        }

        // Smart Autocomplete Suggestions
        AutocompleteBar(
            suggestions = suggestions,
            onSelectSuggestion = { sug -> viewModel.applySuggestion(sug) }
        )

        // Quick Tool Bar for mobile interaction
        QuickToolBar(
            onUpClick = { viewModel.navigateHistory(true) },
            onDownClick = { viewModel.navigateHistory(false) },
            onRunClick = { viewModel.executeCommand() },
            onAppsClick = { viewModel.executeCommand("apps") },
            onSysClick = { viewModel.executeCommand("sys") },
            onWeatherClick = { viewModel.executeCommand("weather") },
            onClearClick = { viewModel.executeCommand("clear") },
            onHelpClick = { viewModel.executeCommand("help") },
            onDashClick = onNavigateToDashboard,
            onFocusClick = { viewModel.executeCommand("focus 30") }
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Prompt Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalDark, RoundedCornerShape(4.dp))
                .border(1.dp, TerminalGreen.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${config.promptFormat} ",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TerminalCyan
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = { viewModel.onInputChange(it) },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        color = SoftWhite
                    ),
                    cursorBrush = SolidColor(TerminalGreen),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { viewModel.executeCommand() }),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (input.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BlinkingCursor(color = TerminalGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "type app or command...",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = SoftWhite.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    }
}
