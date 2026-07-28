package com.agon.app.data.models

data class FocusSession(
    val isActive: Boolean = false,
    val durationMinutes: Int = 30,
    val remainingSeconds: Int = 0,
    val startTimeMs: Long = 0L,
    val blockedAttemptsCount: Int = 0
)
