package com.agon.app.data.models

data class TerminalConfig(
    val userName: String = "User",
    val developerName: String = "Mauwi Made",
    val systemVersion: String = "GuramaUI v1.0",
    val promptFormat: String = "GuramaUI\\User>",
    val accentColorTheme: String = "green", // green, cyan, amber, matrix, purple
    val showTimestamps: Boolean = true,
    val frictionEnabled: Boolean = true,
    val securityPin: String = "1234",
    val pinProtectionActive: Boolean = false
)
