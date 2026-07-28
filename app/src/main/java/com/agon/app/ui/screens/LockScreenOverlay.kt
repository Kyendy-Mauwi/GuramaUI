package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.ui.theme.CharcoalDark
import com.agon.app.ui.theme.MatteBlack
import com.agon.app.ui.theme.TerminalCyan
import com.agon.app.ui.theme.TerminalGreen
import com.agon.app.viewmodel.TerminalViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreenOverlay(
    viewModel: TerminalViewModel,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    val dateStr = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault()).format(Date())

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "GuramaUI v1.0",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TerminalGreen
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Mauwi Made | Security Encrypted",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = TerminalCyan
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = timeStr,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 64.sp,
                color = TerminalCyan
            )

            Text(
                text = dateStr,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                color = TerminalGreen
            )

            Spacer(modifier = Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(CharcoalDark)
                    .border(1.dp, TerminalGreen, CircleShape)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = "Fingerprint Sensor",
                    tint = TerminalGreen,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Touch Fingerprint Sensor or Tap to Unlock",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = TerminalCyan
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onUnlock,
                colors = ButtonDefaults.buttonColors(containerColor = CharcoalDark),
                modifier = Modifier
                    .border(1.dp, TerminalGreen, RoundedCornerShape(4.dp))
            ) {
                Text(
                    text = "> UNLOCK TERMINAL",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TerminalGreen
                )
            }
        }
    }
}
