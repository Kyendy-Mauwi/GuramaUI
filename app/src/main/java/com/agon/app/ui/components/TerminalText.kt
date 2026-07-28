package com.agon.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.models.LineType
import com.agon.app.data.models.TerminalLine
import com.agon.app.ui.theme.SoftWhite
import com.agon.app.ui.theme.TerminalAmber
import com.agon.app.ui.theme.TerminalCyan
import com.agon.app.ui.theme.TerminalGreen
import com.agon.app.ui.theme.TerminalPurple
import com.agon.app.ui.theme.TerminalRed
import com.agon.app.ui.theme.TextDim
import com.agon.app.ui.theme.TextMuted

@Composable
fun TerminalLineItem(
    line: TerminalLine,
    modifier: Modifier = Modifier
) {
    val color = when (line.type) {
        LineType.BANNER -> TerminalGreen
        LineType.SYSTEM -> TerminalCyan
        LineType.SUCCESS -> TerminalGreen
        LineType.WARN -> TerminalAmber
        LineType.ERROR -> TerminalRed
        LineType.APP -> TerminalCyan
        LineType.PROMPT -> TerminalAmber
        LineType.INPUT -> SoftWhite
        LineType.ASCII -> TerminalGreen
        LineType.NOTIF -> TerminalPurple
    }

    Row(
        modifier = modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (line.timestamp.isNotEmpty() && line.type != LineType.BANNER) {
            Text(
                text = "[${line.timestamp}] ",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = TextDim
            )
        }

        if (line.prefix != null) {
            Text(
                text = "${line.prefix} ",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TerminalCyan
            )
        }

        Text(
            text = line.text,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = if (line.type == LineType.BANNER || line.type == LineType.PROMPT) FontWeight.Bold else FontWeight.Normal,
            color = color,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun BlinkingCursor(
    color: Color = TerminalGreen,
    modifier: Modifier = Modifier
) {
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 500),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    Box(
        modifier = modifier
            .size(width = 8.dp, height = 16.dp)
            .background(color.copy(alpha = alpha.value))
    )
}
