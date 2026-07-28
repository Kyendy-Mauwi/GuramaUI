package com.agon.app.data.models

data class AppEntry(
    val id: String,
    val name: String,
    val commandName: String,
    val category: String,
    val packageName: String,
    val isDistracting: Boolean = false,
    val dailyLimitMinutes: Int = 30,
    var usedMinutesToday: Int = 0,
    var launchCountToday: Int = 0
)
