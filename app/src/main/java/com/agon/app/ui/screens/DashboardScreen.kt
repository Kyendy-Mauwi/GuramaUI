package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.agon.app.ui.theme.TextMuted
import com.agon.app.viewmodel.TerminalViewModel

@Composable
fun DashboardScreen(
    viewModel: TerminalViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.dashboardStats.collectAsState()
    val appList by viewModel.appList.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
            .padding(12.dp)
    ) {
        Text(
            text = "GuramaUI\\User> dashboard",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TerminalCyan
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ASCII Header Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalDark, RoundedCornerShape(6.dp))
                .border(1.dp, TerminalGreen, RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = "=========================================",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = TerminalGreen
                )
                Text(
                    text = " DIGITAL WELLBEING & INTENT DASHBOARD",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TerminalGreen
                )
                Text(
                    text = "=========================================",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = TerminalGreen
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricBox(label = "Screen Time", value = "${stats.screenTimeMinutes / 60}h ${stats.screenTimeMinutes % 60}m", color = TerminalCyan)
                    MetricBox(label = "Apps Opened", value = "${stats.appsOpenedToday}", color = TerminalGreen)
                    MetricBox(label = "Pickups", value = "${stats.phonePickups}", color = TerminalAmber)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricBox(label = "Focus Sessions", value = "${stats.focusSessionsCompleted}", color = TerminalGreen)
                    MetricBox(label = "Longest Focus", value = "${stats.longestSessionMinutes}m", color = TerminalCyan)
                    MetricBox(label = "Goal Completion", value = "${stats.goalCompletionPct}%", color = TerminalAmber)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "WEEKLY TREND (HOURS):",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = TerminalCyan
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Mon [██████░░░░] 3.2h\nTue [█████░░░░░] 2.8h\nWed [████████░░] 4.1h\nThu [████░░░░░░] 2.1h\nFri [█████░░░░░] 2.5h\nSat [███░░░░░░░] 1.8h\nSun [████░░░░░░] 2.2h",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = SoftWhite,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "APP USAGE & FRICTION LIMITS:",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TerminalAmber
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(appList) { app ->
                val ratio = if (app.dailyLimitMinutes > 0) app.usedMinutesToday.toFloat() / app.dailyLimitMinutes else 0f
                val isExceeded = app.usedMinutesToday >= app.dailyLimitMinutes

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CharcoalDark, RoundedCornerShape(4.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${app.name} [${app.commandName}]",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = SoftWhite
                        )

                        Text(
                            text = "${app.usedMinutesToday}m / ${app.dailyLimitMinutes}m",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = if (isExceeded && app.isDistracting) TerminalRed else TerminalGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(CharcoalPanel)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio.coerceAtMost(1.0f))
                                .height(6.dp)
                                .background(if (isExceeded && app.isDistracting) TerminalRed else TerminalGreen)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = TextMuted
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = color
        )
    }
}
