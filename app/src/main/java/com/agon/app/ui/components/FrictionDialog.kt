package com.agon.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.models.FrictionPromptState
import com.agon.app.ui.theme.CharcoalDark
import com.agon.app.ui.theme.MatteBlack
import com.agon.app.ui.theme.SoftWhite
import com.agon.app.ui.theme.TerminalAmber
import com.agon.app.ui.theme.TerminalGreen
import com.agon.app.ui.theme.TerminalRed

@Composable
fun FrictionDialog(
    state: FrictionPromptState,
    onOptionSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val app = state.targetApp ?: return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp)
            .background(CharcoalDark, RoundedCornerShape(8.dp))
            .border(1.dp, TerminalAmber, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "DIGITAL WELLBEING LIMIT EXCEEDED",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TerminalAmber
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "You've used ${app.name} for ${app.usedMinutesToday} mins today (Goal: ${app.dailyLimitMinutes} mins).",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = SoftWhite
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { onOptionSelected("y") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = TerminalAmber)
        ) {
            Text("PROCEED ANYWAY (Y)", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MatteBlack)
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            onClick = { onOptionSelected("n") },
            modifier = Modifier.fillMaxWidth(),
            border = androidx.compose.foundation.BorderStroke(1.dp, TerminalGreen)
        ) {
            Text("MINDFUL EXIT (N)", fontFamily = FontFamily.Monospace, color = TerminalGreen)
        }
    }
}
