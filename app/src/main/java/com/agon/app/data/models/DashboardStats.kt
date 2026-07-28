package com.agon.app.data.models

data class DashboardStats(
    val screenTimeMinutes: Int = 132, // 2h 12m
    val appsOpenedToday: Int = 14,
    val focusSessionsCompleted: Int = 3,
    val longestSessionMinutes: Int = 42,
    val phonePickups: Int = 31,
    val goalCompletionPct: Int = 87
)
