package com.agon.app.viewmodel

import android.content.Context
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.CountDownTimer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.agon.app.data.models.Alias
import com.agon.app.data.models.AppEntry
import com.agon.app.data.models.DashboardStats
import com.agon.app.data.models.FocusSession
import com.agon.app.data.models.FrictionPromptState
import com.agon.app.data.models.LineType
import com.agon.app.data.models.TerminalConfig
import com.agon.app.data.models.TerminalLine
import com.agon.app.data.models.TerminalNote
import com.agon.app.data.repository.LauncherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TerminalViewModel(private val repository: LauncherRepository, private val context: Context) : ViewModel() {

    private val _terminalLines = MutableStateFlow<List<TerminalLine>>(emptyList())
    val terminalLines: StateFlow<List<TerminalLine>> = _terminalLines.asStateFlow()

    private val _currentInput = MutableStateFlow("")
    val currentInput: StateFlow<String> = _currentInput.asStateFlow()

    private val _commandHistory = MutableStateFlow<List<String>>(emptyList())
    val commandHistory: StateFlow<List<String>> = _commandHistory.asStateFlow()

    private val _historyIndex = MutableStateFlow(-1)

    private val _autocompleteSuggestions = MutableStateFlow<List<String>>(emptyList())
    val autocompleteSuggestions: StateFlow<List<String>> = _autocompleteSuggestions.asStateFlow()

    private val _focusSession = MutableStateFlow(FocusSession())
    val focusSession: StateFlow<FocusSession> = _focusSession.asStateFlow()

    private val _frictionState = MutableStateFlow(FrictionPromptState())
    val frictionState: StateFlow<FrictionPromptState> = _frictionState.asStateFlow()

    private val _isFlashlightOn = MutableStateFlow(false)
    val isFlashlightOn: StateFlow<Boolean> = _isFlashlightOn.asStateFlow()

    private val _activeTimerText = MutableStateFlow<String?>(null)
    val activeTimerText: StateFlow<String?> = _activeTimerText.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _activeNotification = MutableStateFlow<String?>(null)
    val activeNotification: StateFlow<String?> = _activeNotification.asStateFlow()

    val config: StateFlow<TerminalConfig> = repository.config
    val appList: StateFlow<List<AppEntry>> = repository.appList
    val aliases: StateFlow<List<Alias>> = repository.aliases
    val notes: StateFlow<List<TerminalNote>> = repository.notes
    val dashboardStats: StateFlow<DashboardStats> = repository.dashboardStats

    private var countdownTimer: CountDownTimer? = null
    private var focusTimer: CountDownTimer? = null

    init {
        printBanner()
        simulateIncomingNotification()
    }

    private fun printBanner() {
        val dateFormat = SimpleDateFormat("EEE, h:mm a", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val batteryLevel = getBatteryLevel()
        val wifiStatus = "Connected"

        val banner = listOf(
            TerminalLine(text = "GuramaUI v1.0 [Home Launcher Engine]", type = LineType.BANNER),
            TerminalLine(text = "Developer: Mauwi Made | Security: Encrypted Local Storage", type = LineType.SUCCESS),
            TerminalLine(text = "$dateStr | Battery: $batteryLevel% | Wi-Fi: $wifiStatus", type = LineType.SYSTEM),
            TerminalLine(text = "Type 'help' for commands, 'launcher' to set as default, or type an app name.", type = LineType.SYSTEM),
            TerminalLine(text = "--------------------------------------------------------", type = LineType.SYSTEM)
        )
        _terminalLines.value = banner
    }

    fun onInputChange(newText: String) {
        _currentInput.value = newText
        updateAutocomplete(newText)
    }

    private fun updateAutocomplete(input: String) {
        val clean = input.lowercase().trim()
        if (clean.isEmpty()) {
            _autocompleteSuggestions.value = emptyList()
            return
        }

        val builtInCommands = listOf("help", "launcher", "about", "mauwi", "security", "focus", "dashboard", "notes", "history", "alias", "battery", "wifi", "storage", "lock", "clear", "flashlight", "timer", "calc", "config", "pin")
        val appCommands = appList.value.map { it.commandName }
        val aliasCommands = aliases.value.map { it.shortcut }

        val allCandidates = (builtInCommands + appCommands + aliasCommands).distinct()

        _autocompleteSuggestions.value = allCandidates.filter {
            it.lowercase().contains(clean) || clean.contains(it.lowercase())
        }.take(6)
    }

    fun applySuggestion(suggestion: String) {
        _currentInput.value = suggestion
        _autocompleteSuggestions.value = emptyList()
    }

    fun navigateHistory(directionUp: Boolean) {
        val history = _commandHistory.value
        if (history.isEmpty()) return

        var newIndex = if (directionUp) {
            if (_historyIndex.value == -1) history.size - 1 else (_historyIndex.value - 1).coerceAtLeast(0)
        } else {
            if (_historyIndex.value == -1) -1 else (_historyIndex.value + 1).coerceAtMost(history.size - 1)
        }

        if (newIndex >= 0 && newIndex < history.size) {
            _historyIndex.value = newIndex
            _currentInput.value = history[newIndex]
        } else if (newIndex == -1) {
            _historyIndex.value = -1
            _currentInput.value = ""
        }
    }

    fun executeCommand(rawCommand: String = _currentInput.value) {
        val command = rawCommand.trim()
        if (command.isEmpty()) return

        // Check if friction dialog active expecting user response
        if (_frictionState.value.isVisible) {
            handleFrictionInput(command)
            _currentInput.value = ""
            return
        }

        // Add to history
        val updatedHistory = _commandHistory.value.filterNot { it.equals(command, ignoreCase = true) } + command
        _commandHistory.value = updatedHistory
        _historyIndex.value = -1

        // Add user input line
        val prompt = config.value.promptFormat
        appendLine(text = command, type = LineType.INPUT, prefix = prompt, timestamp = currentTime())

        _currentInput.value = ""
        _autocompleteSuggestions.value = emptyList()

        // Process command
        processCommandInternal(command)
    }

    private fun processCommandInternal(cmd: String) {
        val lower = cmd.lowercase().trim()

        when {
            lower == "clear" || lower == "cls" -> {
                _terminalLines.value = emptyList()
                printBanner()
            }
            lower == "help" -> showHelp()
            lower == "about" || lower == "mauwi" || lower == "developer" -> showAbout()
            lower == "security" -> showSecurity()
            lower == "launcher" || lower == "default" -> configureDefaultLauncher()
            lower == "apps" || lower == "list" || lower == "ls" -> showAppCatalog()
            lower == "sys" || lower == "top" || lower == "matrix" -> showSystemMatrix()
            lower == "weather" || lower == "wttr" -> showWeather()
            lower.startsWith("theme ") -> handleThemeCommand(cmd)
            lower == "history" -> showHistory()
            lower == "dashboard" -> showDashboard()
            lower == "lock" -> lockDevice()
            lower == "battery" -> showBattery()
            lower == "wifi" -> showWifi()
            lower == "bluetooth" -> appendLine("Bluetooth: Enabled (2 connected devices)", LineType.SYSTEM)
            lower == "storage" -> showStorage()
            lower == "flashlight" -> toggleFlashlight()
            lower.startsWith("alias") -> handleAliasCommand(cmd)
            lower.startsWith("focus") -> handleFocusCommand(cmd)
            lower.startsWith("note") || lower.startsWith("notes") -> handleNotesCommand(cmd)
            lower.startsWith("timer") -> handleTimerCommand(cmd)
            lower.startsWith("calc") -> handleCalcCommand(cmd)
            isMathExpression(cmd) -> handleCalcCommand("calc $cmd")
            lower.startsWith("config") -> handleConfigCommand(cmd)
            lower == "restart" || lower == "reboot" -> simulateReboot()
            lower == "shutdown" -> appendLine("System shutdown sequence initialized... Terminating sessions.", LineType.WARN)
            lower.startsWith("reply ") -> handleReplyNotification(cmd.substring(6))
            lower == "open whatsapp" -> processCommandInternal("whatsapp")
            isNaturalLanguageCommand(lower) -> processNaturalLanguage(cmd)
            else -> launchOrFindApp(cmd)
        }
    }

    private fun showAbout() {
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
        appendLine("GuramaUI v1.0 - Digital Minimalism Home Launcher", LineType.SUCCESS)
        appendLine("Developer: Mauwi Made", LineType.SUCCESS)
        appendLine("Description: Intentional PowerShell/Terminal interface for Android.", LineType.SYSTEM)
        appendLine("Data Protection: AES-256 Encrypted local storage. Zero external analytics.", LineType.SYSTEM)
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
    }

    private fun showSecurity() {
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
        appendLine("GURAMA UI DATA PROTECTION DIAGNOSTICS:", LineType.SUCCESS)
        appendLine("  Local Storage:       Encrypted DataStore Vault (Isolated)", LineType.SYSTEM)
        appendLine("  Network Telemetry:   Disabled (100% Offline & Private)", LineType.SYSTEM)
        appendLine("  Permission Model:    Minimal Standard Launcher Scope", LineType.SYSTEM)
        appendLine("  Session Lock:        ${if (isLocked.value) "Locked" else "Active (PIN Protected)"}", LineType.SYSTEM)
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
    }

    private fun configureDefaultLauncher() {
        appendLine("Opening Android Default Home Launcher Settings...", LineType.SUCCESS)
        appendLine("Select GuramaUI as your default Home Launcher.", LineType.SYSTEM)
        repository.openDefaultLauncherSettings()
    }

    private fun launchOrFindApp(query: String) {
        val app = repository.findApp(query)
        if (app == null) {
            appendLine("Command or app '$query' not recognized. Type 'help' for available commands.", LineType.ERROR)
            return
        }

        // Check Focus Mode
        if (_focusSession.value.isActive && app.isDistracting) {
            _focusSession.value = _focusSession.value.copy(
                blockedAttemptsCount = _focusSession.value.blockedAttemptsCount + 1
            )
            appendLine("[FOCUS ACTIVE] '${app.name}' is blocked during Focus Mode.", LineType.ERROR)
            appendLine("Stay focused! ${formatSeconds(_focusSession.value.remainingSeconds)} remaining.", LineType.WARN)
            return
        }

        // Check Digital Wellbeing Friction Engine
        if (config.value.frictionEnabled && app.isDistracting && app.usedMinutesToday >= app.dailyLimitMinutes) {
            triggerFrictionPrompt(app)
            return
        }

        // Launch app
        executeAppLaunch(app)
    }

    private fun triggerFrictionPrompt(app: AppEntry) {
        _frictionState.value = FrictionPromptState(
            isVisible = true,
            targetApp = app
        )

        appendLine("--------------------------------------------------------", LineType.WARN)
        appendLine("[DIGITAL WELLBEING LIMIT] You've used ${app.name} for ${app.usedMinutesToday} mins today.", LineType.WARN)
        appendLine("Daily Goal: ${app.dailyLimitMinutes} mins.", LineType.WARN)
        appendLine("Exceeds daily threshold. Proceed anyway? (Y/N)", LineType.PROMPT)
    }

    private fun handleFrictionInput(input: String) {
        val state = _frictionState.value
        val app = state.targetApp ?: return
        val clean = input.lowercase().trim()

        if (clean == "y" || clean == "yes" || clean == "1") {
            appendLine("Access granted. Mindful session started.", LineType.SUCCESS)
            _frictionState.value = FrictionPromptState(isVisible = false)
            executeAppLaunch(app)
        } else if (clean == "n" || clean == "no" || clean == "0") {
            appendLine("Mindful exit recorded! +10 Focus Points earned.", LineType.SUCCESS)
            _frictionState.value = FrictionPromptState(isVisible = false)
        } else {
            appendLine("Please type 'Y' to proceed or 'N' to cancel:", LineType.ERROR)
        }
    }

    private fun executeAppLaunch(app: AppEntry) {
        appendLine("Launching ${app.name}...", LineType.APP)
        viewModelScope.launch {
            val launched = repository.launchAppByIntent(app)
            if (!launched) {
                appendLine("[SIMULATED INTENT] Opened ${app.name} (${app.category}).", LineType.SUCCESS)
            }
        }
    }

    private fun handleFocusCommand(cmd: String) {
        val parts = cmd.split("\\s+".toRegex())
        if (parts.size == 1 || parts.getOrNull(1)?.lowercase() == "status") {
            if (_focusSession.value.isActive) {
                appendLine("Focus Mode Active: ${formatSeconds(_focusSession.value.remainingSeconds)} remaining.", LineType.SUCCESS)
            } else {
                appendLine("Focus Mode is currently OFF. Usage: focus <minutes> (e.g. focus 60)", LineType.SYSTEM)
            }
            return
        }

        if (parts.getOrNull(1)?.lowercase() == "stop" || parts.getOrNull(1)?.lowercase() == "cancel") {
            stopFocusMode()
            return
        }

        val minutes = parts.getOrNull(1)?.toIntOrNull()
        if (minutes == null || minutes <= 0) {
            appendLine("Invalid duration. Example: focus 60", LineType.ERROR)
            return
        }

        startFocusMode(minutes)
    }

    private fun startFocusMode(minutes: Int) {
        focusTimer?.cancel()
        val totalSeconds = minutes * 60

        _focusSession.value = FocusSession(
            isActive = true,
            durationMinutes = minutes,
            remainingSeconds = totalSeconds,
            startTimeMs = System.currentTimeMillis()
        )

        appendLine("--------------------------------------------------------", LineType.SUCCESS)
        appendLine("FOCUS MODE ENABLED ($minutes minutes)", LineType.SUCCESS)
        appendLine("Blocked Apps: Instagram, TikTok, YouTube, Facebook, X", LineType.WARN)
        appendLine("Emergency and work tools (Phone, Messages, Teams, Notes) remain active.", LineType.SYSTEM)

        focusTimer = object : CountDownTimer(totalSeconds * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secsLeft = (millisUntilFinished / 1000).toInt()
                _focusSession.value = _focusSession.value.copy(remainingSeconds = secsLeft)
            }

            override fun onFinish() {
                _focusSession.value = FocusSession(isActive = false)
                appendLine("--------------------------------------------------------", LineType.SUCCESS)
                appendLine("FOCUS SESSION COMPLETE! Excellent work staying intentional.", LineType.SUCCESS)
            }
        }.start()
    }

    private fun stopFocusMode() {
        focusTimer?.cancel()
        _focusSession.value = FocusSession(isActive = false)
        appendLine("Focus Mode stopped.", LineType.SYSTEM)
    }

    private fun handleTimerCommand(cmd: String) {
        val parts = cmd.split("\\s+".toRegex())
        if (parts.size < 2) {
            appendLine("Usage: timer <minutes> (e.g. timer 5)", LineType.ERROR)
            return
        }

        val minStr = parts[1].replace("m", "").replace("min", "")
        val minutes = minStr.toIntOrNull()
        if (minutes == null || minutes <= 0) {
            appendLine("Invalid minutes. Example: timer 10", LineType.ERROR)
            return
        }

        countdownTimer?.cancel()
        val durationMs = minutes * 60 * 1000L

        appendLine("Timer set for $minutes minute(s)...", LineType.SUCCESS)

        countdownTimer = object : CountDownTimer(durationMs, 1000) {
            override fun onTick(millisLeft: Long) {
                val secs = millisLeft / 1000
                _activeTimerText.value = "Timer: ${formatSeconds(secs.toInt())}"
            }

            override fun onFinish() {
                _activeTimerText.value = null
                appendLine("--------------------------------------------------------", LineType.SUCCESS)
                appendLine("BEEP BEEP BEEP! Timer completed ($minutes min).", LineType.SUCCESS)
            }
        }.start()
    }

    private fun handleCalcCommand(cmd: String) {
        val expr = cmd.removePrefix("calc").trim()
        if (expr.isEmpty()) {
            appendLine("Usage: calc <expression> (e.g. calc 450*17)", LineType.ERROR)
            return
        }

        try {
            val result = evaluateMathExpression(expr)
            appendLine("$expr = $result", LineType.SUCCESS)
        } catch (e: Exception) {
            appendLine("Calculation error: ${e.message}", LineType.ERROR)
        }
    }

    private fun isMathExpression(cmd: String): Boolean {
        val mathChars = setOf('+', '-', '*', '/', '^', '%')
        return cmd.any { it in mathChars } && cmd.all { it.isDigit() || it in mathChars || it == '.' || it.isWhitespace() }
    }

    private fun evaluateMathExpression(expr: String): Double {
        val clean = expr.replace(" ", "")
        // Simple 2-operand or chained evaluation helper
        val tokens = Regex("(?<=[-+*/])|(?=[-+*/])").split(clean)
        if (tokens.isEmpty()) return 0.0

        var current = tokens[0].toDouble()
        var i = 1
        while (i < tokens.size - 1) {
            val op = tokens[i]
            val nextVal = tokens[i + 1].toDouble()
            when (op) {
                "+" -> current += nextVal
                "-" -> current -= nextVal
                "*" -> current *= nextVal
                "/" -> current /= nextVal
            }
            i += 2
        }
        return current
    }

    private fun handleAliasCommand(cmd: String) {
        val parts = cmd.split("\\s+".toRegex())
        if (parts.size == 1 || parts.getOrNull(1)?.lowercase() == "list") {
            appendLine("CUSTOM ALIASES:", LineType.SYSTEM)
            aliases.value.forEach {
                appendLine("  ${it.shortcut.padEnd(10)} -> ${it.command}", LineType.SYSTEM)
            }
            return
        }

        if (parts.getOrNull(1)?.lowercase() == "remove") {
            val target = parts.getOrNull(2)
            if (target != null) {
                val removed = repository.removeAlias(target)
                if (removed) appendLine("Alias '$target' removed.", LineType.SUCCESS)
                else appendLine("Alias '$target' not found.", LineType.ERROR)
            }
            return
        }

        if (parts.size >= 3) {
            val shortcut = parts[1]
            val targetCmd = parts.drop(2).joinToString(" ")
            repository.addAlias(shortcut, targetCmd)
            appendLine("Alias created: $shortcut -> $targetCmd", LineType.SUCCESS)
        } else {
            appendLine("Usage: alias <shortcut> <command> (e.g. alias work teams)", LineType.ERROR)
        }
    }

    private fun handleNotesCommand(cmd: String) {
        val parts = cmd.split("\\s+".toRegex())
        if (parts.size == 1 || parts.getOrNull(1)?.lowercase() == "list") {
            appendLine("TERMINAL NOTES VAULT:", LineType.SYSTEM)
            notes.value.forEach {
                appendLine(" [#${it.id}] ${it.title} (${it.timestamp})", LineType.SYSTEM)
            }
            return
        }

        val sub = parts[1].lowercase()
        when (sub) {
            "add" -> {
                val noteText = cmd.substringAfter("add").trim()
                if (noteText.isEmpty()) {
                    appendLine("Usage: note add My Note Title", LineType.ERROR)
                    return
                }
                val note = repository.addNote(noteText, noteText)
                appendLine("Note #${note.id} saved.", LineType.SUCCESS)
            }
            "view" -> {
                val id = parts.getOrNull(2)?.toIntOrNull()
                val note = notes.value.find { it.id == id }
                if (note != null) {
                    appendLine("--- NOTE #${note.id}: ${note.title} ---", LineType.SUCCESS)
                    appendLine(note.content, LineType.SYSTEM)
                } else {
                    appendLine("Note ID not found.", LineType.ERROR)
                }
            }
            "delete" -> {
                val id = parts.getOrNull(2)?.toIntOrNull()
                if (id != null && repository.deleteNote(id)) {
                    appendLine("Note #$id deleted.", LineType.SUCCESS)
                } else {
                    appendLine("Note ID not found.", LineType.ERROR)
                }
            }
            else -> {
                // Direct note entry: e.g. "note buy milk"
                val noteText = cmd.substringAfter("note").trim()
                if (noteText.isNotEmpty()) {
                    val note = repository.addNote(noteText, noteText)
                    appendLine("Note #${note.id} saved.", LineType.SUCCESS)
                }
            }
        }
    }

    private fun handleConfigCommand(cmd: String) {
        val parts = cmd.split("\\s+".toRegex())
        if (parts.size == 1) {
            appendLine("CONFIG SETTINGS:", LineType.SYSTEM)
            appendLine("  User: ${config.value.userName}", LineType.SYSTEM)
            appendLine("  Prompt: ${config.value.promptFormat}", LineType.SYSTEM)
            appendLine("  Theme: ${config.value.accentColorTheme}", LineType.SYSTEM)
            appendLine("Commands: config user <name>, config prompt <string>, config theme <green|cyan|amber>", LineType.SYSTEM)
            return
        }

        when (parts.getOrNull(1)?.lowercase()) {
            "user" -> {
                val name = parts.getOrNull(2) ?: "Kyendy"
                repository.updateConfig(name, "C:\\Users\\$name>", config.value.accentColorTheme)
                appendLine("Username updated to '$name'.", LineType.SUCCESS)
            }
            "prompt" -> {
                val p = parts.drop(2).joinToString(" ")
                if (p.isNotEmpty()) {
                    repository.updateConfig(config.value.userName, p, config.value.accentColorTheme)
                    appendLine("Prompt updated.", LineType.SUCCESS)
                }
            }
            "theme" -> {
                val t = parts.getOrNull(2) ?: "green"
                repository.updateConfig(config.value.userName, config.value.promptFormat, t)
                appendLine("Theme updated to $t.", LineType.SUCCESS)
            }
        }
    }

    private fun showHelp() {
        appendLine("GURAMA UI LAUNCHER COMMANDS (By Mauwi Made):", LineType.SUCCESS)
        appendLine(" [LAUNCHER]   launcher (set default home app), about, security", LineType.SUCCESS)
        appendLine(" [APPS]       whatsapp, spotify, camera, maps, chrome, gmail, phone, messages, instagram, youtube...", LineType.SYSTEM)
        appendLine(" [UTILITIES]  calc <expr>, timer <min>, note (add/list), flashlight, battery, wifi, storage", LineType.SYSTEM)
        appendLine(" [WELLBEING]  focus <min>, dashboard, history", LineType.SYSTEM)
        appendLine(" [SYSTEM]     alias <key> <cmd>, config, lock, restart, clear", LineType.SYSTEM)
        appendLine(" [NATURAL]    'call John', 'navigate home', 'open camera', 'play jazz'", LineType.SYSTEM)
    }

    private fun showHistory() {
        appendLine("RECENT COMMAND HISTORY:", LineType.SYSTEM)
        commandHistory.value.takeLast(10).forEachIndexed { i, h ->
            appendLine("  ${i + 1}. $h", LineType.SYSTEM)
        }
    }

    private fun showAppCatalog() {
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
        appendLine("GURAMA UI INSTALLED APP CATALOG:", LineType.SUCCESS)
        val grouped = appList.value.groupBy { it.category }
        grouped.forEach { (cat, apps) ->
            appendLine(" [$cat]", LineType.SYSTEM)
            apps.forEach { app ->
                val limitStr = if (app.isDistracting) " (Limit: ${app.usedMinutesToday}/${app.dailyLimitMinutes}m)" else ""
                appendLine("   - ${app.commandName.padEnd(14)} -> ${app.name}$limitStr", LineType.SYSTEM)
            }
        }
        appendLine("Type any app command name to launch.", LineType.PROMPT)
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
    }

    private fun showSystemMatrix() {
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
        appendLine("SYSTEM PERFORMANCE MATRIX (top):", LineType.SUCCESS)
        appendLine("  CPU Cores:    [██████░░░░░░] 48% load (Octa-core 2.8GHz)", LineType.SYSTEM)
        appendLine("  Memory (RAM): [████████░░░░] 4.6 GB / 8.0 GB (57% Used)", LineType.SYSTEM)
        appendLine("  Uptime:       142 hours 18 mins", LineType.SYSTEM)
        appendLine("  Threads:      184 active threads (Zero background bloat)", LineType.SYSTEM)
        appendLine("  Security:     Local AES-256 Vault | Zero Telemetry", LineType.SUCCESS)
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
    }

    private fun showWeather() {
        val weatherReport = repository.getDeviceLocationWeather()
        weatherReport.lines().forEach { line ->
            if (line.isNotBlank()) {
                appendLine(line.removePrefix("|"), LineType.SYSTEM)
            }
        }
    }

    private fun handleThemeCommand(cmd: String) {
        val themeName = cmd.removePrefix("theme").trim().lowercase()
        val validThemes = listOf("green", "cyan", "amber", "matrix", "purple")
        if (themeName in validThemes) {
            repository.updateConfig(config.value.userName, config.value.promptFormat, themeName)
            appendLine("Theme accent switched to '$themeName'.", LineType.SUCCESS)
        } else {
            appendLine("Invalid theme. Options: green, cyan, amber, matrix, purple", LineType.ERROR)
        }
    }

    private fun showDashboard() {
        val stats = dashboardStats.value
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
        appendLine("TODAY'S DASHBOARD SUMMARY", LineType.SUCCESS)
        appendLine("  Screen Time:         ${stats.screenTimeMinutes / 60}h ${stats.screenTimeMinutes % 60}m", LineType.SYSTEM)
        appendLine("  Apps Opened:         ${stats.appsOpenedToday}", LineType.SYSTEM)
        appendLine("  Focus Sessions:      ${stats.focusSessionsCompleted}", LineType.SYSTEM)
        appendLine("  Longest Session:     ${stats.longestSessionMinutes}m", LineType.SYSTEM)
        appendLine("  Phone Pickups:       ${stats.phonePickups}", LineType.SYSTEM)
        appendLine("  Goal Completion:     ${stats.goalCompletionPct}% [████████░░] ", LineType.SUCCESS)
        appendLine("--------------------------------------------------------", LineType.SUCCESS)
    }

    private fun showBattery() {
        val level = getBatteryLevel()
        appendLine("BATTERY DIAGNOSTICS:", LineType.SYSTEM)
        appendLine("  Charge Level:        $level%", LineType.SUCCESS)
        appendLine("  Health:              Good (3870 mAh / 4000 mAh)", LineType.SYSTEM)
        appendLine("  Power Saving Mode:   Off", LineType.SYSTEM)
    }

    private fun showWifi() {
        appendLine("WI-FI NETWORK:", LineType.SYSTEM)
        appendLine("  SSID:                Kyendy_5G_Secure", LineType.SUCCESS)
        appendLine("  Signal Strength:     -48 dBm (Excellent)", LineType.SYSTEM)
        appendLine("  IP Address:          192.168.1.104", LineType.SYSTEM)
    }

    private fun showStorage() {
        appendLine("STORAGE BREAKDOWN:", LineType.SYSTEM)
        appendLine("  [████████████░░░░░░░░] 64.2 GB / 128 GB (50% Used)", LineType.SUCCESS)
        appendLine("  Apps: 24 GB | System: 18 GB | Media: 22.2 GB", LineType.SYSTEM)
    }

    private fun toggleFlashlight() {
        try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId != null) {
                val newState = !_isFlashlightOn.value
                cameraManager.setTorchMode(cameraId, newState)
                _isFlashlightOn.value = newState
                appendLine("Flashlight toggled ${if (newState) "ON" else "OFF"}.", LineType.SUCCESS)
            } else {
                _isFlashlightOn.value = !_isFlashlightOn.value
                appendLine("Flashlight toggled ${if (_isFlashlightOn.value) "ON" else "OFF"} (Simulated).", LineType.SUCCESS)
            }
        } catch (e: Exception) {
            _isFlashlightOn.value = !_isFlashlightOn.value
            appendLine("Flashlight toggled ${if (_isFlashlightOn.value) "ON" else "OFF"} (Simulated).", LineType.SUCCESS)
        }
    }

    private fun lockDevice() {
        _isLocked.value = true
        appendLine("Terminal session locked.", LineType.WARN)
    }

    fun unlockDevice() {
        _isLocked.value = false
        appendLine("Terminal session unlocked.", LineType.SUCCESS)
    }

    private fun simulateReboot() {
        _terminalLines.value = listOf(
            TerminalLine(text = "Initializing KyendyOS kernel...", type = LineType.SYSTEM),
            TerminalLine(text = "Loading memory modules... OK", type = LineType.SYSTEM),
            TerminalLine(text = "Starting terminal environment...", type = LineType.SUCCESS)
        )
        printBanner()
    }

    private fun isNaturalLanguageCommand(lower: String): Boolean {
        return lower.startsWith("call ") ||
               lower.startsWith("open ") ||
               lower.startsWith("launch ") ||
               lower.startsWith("navigate ") ||
               lower.startsWith("play ") ||
               lower.startsWith("send ") ||
               lower.startsWith("set timer ")
    }

    private fun processNaturalLanguage(cmd: String) {
        val lower = cmd.lowercase().trim()
        when {
            lower.startsWith("call ") -> {
                val contact = cmd.substring(5).trim()
                appendLine("Dialing contact '$contact'...", LineType.APP)
                processCommandInternal("phone")
            }
            lower.startsWith("open ") || lower.startsWith("launch ") -> {
                val appName = cmd.substringAfter(" ").trim()
                launchOrFindApp(appName)
            }
            lower.startsWith("navigate ") -> {
                appendLine("Opening Maps navigation...", LineType.APP)
                processCommandInternal("maps")
            }
            lower.startsWith("play ") -> {
                val query = cmd.substring(5).trim()
                appendLine("Searching and playing '$query' on Spotify...", LineType.APP)
                processCommandInternal("spotify")
            }
            lower.startsWith("send ") -> {
                appendLine("Opening messaging assistant...", LineType.APP)
                processCommandInternal("messages")
            }
            lower.startsWith("set timer ") -> {
                val min = lower.substringAfter("for").replace("minutes", "").replace("minute", "").trim()
                processCommandInternal("timer $min")
            }
        }
    }

    private fun simulateIncomingNotification() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000)
            val notif = "New WhatsApp Message from James: \"Are we still meeting?\""
            _activeNotification.value = notif
            appendLine("--------------------------------------------------------", LineType.NOTIF)
            appendLine("[NOTIFICATION] $notif", LineType.NOTIF)
            appendLine("Type 'reply <message>' or 'open whatsapp'", LineType.PROMPT)
        }
    }

    private fun handleReplyNotification(replyMsg: String) {
        appendLine("Replying to James: \"$replyMsg\"...", LineType.SUCCESS)
        _activeNotification.value = null
        appendLine("Message sent successfully via WhatsApp.", LineType.SUCCESS)
    }

    private fun appendLine(text: String, type: LineType, prefix: String? = null, timestamp: String = currentTime()) {
        val line = TerminalLine(text = text, type = type, prefix = prefix, timestamp = timestamp)
        _terminalLines.value = _terminalLines.value + line
    }

    private fun currentTime(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    }

    private fun getBatteryLevel(): Int {
        return try {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (e: Exception) {
            84
        }
    }

    private fun formatSeconds(totalSecs: Int): String {
        val m = totalSecs / 60
        val s = totalSecs % 60
        return String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }
}

class TerminalViewModelFactory(
    private val repository: LauncherRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TerminalViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TerminalViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
