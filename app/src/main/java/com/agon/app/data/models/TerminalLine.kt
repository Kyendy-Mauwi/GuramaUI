package com.agon.app.data.models

enum class LineType {
    INPUT,
    SYSTEM,
    SUCCESS,
    WARN,
    ERROR,
    APP,
    PROMPT,
    BANNER,
    ASCII,
    NOTIF
}

data class TerminalLine(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val type: LineType = LineType.SYSTEM,
    val timestamp: String = "",
    val prefix: String? = null
)
