package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.agon.app.ui.theme.TerminalCyan
import com.agon.app.ui.theme.TerminalGreen
import com.agon.app.ui.theme.TerminalRed
import com.agon.app.ui.theme.TextMuted
import com.agon.app.viewmodel.TerminalViewModel

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun NotesScreen(
    viewModel: TerminalViewModel,
    modifier: Modifier = Modifier
) {
    val notes by viewModel.notes.collectAsState()
    var newNoteText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
            .imePadding()
            .navigationBarsPadding()
            .padding(12.dp)
    ) {
        Text(
            text = "GuramaUI\\User> note",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TerminalCyan
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick add input
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newNoteText,
                onValueChange = { newNoteText = it },
                placeholder = { Text("type quick note...", fontFamily = FontFamily.Monospace, color = TextMuted) },
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = SoftWhite),
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            Spacer(modifier = Modifier.padding(4.dp))

            Button(
                onClick = {
                    if (newNoteText.isNotBlank()) {
                        viewModel.executeCommand("note add $newNoteText")
                        newNoteText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TerminalGreen)
            ) {
                Text("ADD", fontFamily = FontFamily.Monospace, color = MatteBlack)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "TERMINAL NOTES VAULT (${notes.size}):",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TerminalGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(notes) { note ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CharcoalDark, RoundedCornerShape(6.dp))
                        .border(1.dp, TerminalCyan.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${note.id} - ${note.title}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TerminalCyan
                        )

                        Text(
                            text = note.timestamp,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = note.content,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = SoftWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { viewModel.executeCommand("note delete ${note.id}") },
                            colors = ButtonDefaults.buttonColors(containerColor = MatteBlack),
                            modifier = Modifier.border(1.dp, TerminalRed, RoundedCornerShape(4.dp))
                        ) {
                            Text(
                                text = "DELETE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = TerminalRed
                            )
                        }
                    }
                }
            }
        }
    }
}
