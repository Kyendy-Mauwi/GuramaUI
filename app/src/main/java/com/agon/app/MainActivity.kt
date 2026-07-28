package com.agon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.agon.app.data.repository.LauncherRepository
import com.agon.app.ui.screens.DashboardScreen
import com.agon.app.ui.screens.FocusScreen
import com.agon.app.ui.screens.LauncherSettingsScreen
import com.agon.app.ui.screens.LockScreenOverlay
import com.agon.app.ui.screens.NotesScreen
import com.agon.app.ui.screens.TerminalHomeScreen
import com.agon.app.ui.theme.AgonAppTheme
import com.agon.app.ui.theme.CharcoalDark
import com.agon.app.ui.theme.CharcoalPanel
import com.agon.app.ui.theme.MatteBlack
import com.agon.app.ui.theme.TerminalCyan
import com.agon.app.ui.theme.TerminalGreen
import com.agon.app.ui.theme.TextMuted
import com.agon.app.viewmodel.TerminalViewModel
import com.agon.app.viewmodel.TerminalViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        
        val repository = LauncherRepository(applicationContext)
        val factory = TerminalViewModelFactory(repository, applicationContext)

        setContent {
            AgonAppTheme {
                MainApp(factory = factory)
            }
        }
    }
}

@Composable
fun MainApp(factory: TerminalViewModelFactory) {
    val navController = rememberNavController()
    val viewModel: TerminalViewModel = viewModel(factory = factory)
    val isLocked by viewModel.isLocked.collectAsState()

    if (isLocked) {
        LockScreenOverlay(
            viewModel = viewModel,
            onUnlock = { viewModel.unlockDevice() }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = { TerminalBottomNav(navController = navController) },
            containerColor = MatteBlack
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "terminal",
                modifier = Modifier.padding(innerPadding),
            ) {
                composable("terminal") {
                    TerminalHomeScreen(
                        viewModel = viewModel,
                        onNavigateToDashboard = {
                            navController.navigate("dashboard") {
                                popUpTo("terminal")
                            }
                        }
                    )
                }
                composable("dashboard") {
                    DashboardScreen(viewModel = viewModel)
                }
                composable("focus") {
                    FocusScreen(viewModel = viewModel)
                }
                composable("notes") {
                    NotesScreen(viewModel = viewModel)
                }
                composable("settings") {
                    LauncherSettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun TerminalBottomNav(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = CharcoalDark,
        contentColor = TerminalGreen,
        modifier = Modifier.border(1.dp, CharcoalPanel)
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Terminal, contentDescription = "Terminal", modifier = Modifier.size(20.dp)) },
            label = {
                Text(
                    text = "TERMINAL",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = if (currentRoute == "terminal") FontWeight.Bold else FontWeight.Normal
                )
            },
            selected = currentRoute == "terminal",
            onClick = {
                navController.navigate("terminal") {
                    popUpTo("terminal") { inclusive = true }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TerminalGreen,
                selectedTextColor = TerminalGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = MatteBlack
            )
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.BarChart, contentDescription = "Dashboard", modifier = Modifier.size(20.dp)) },
            label = {
                Text(
                    text = "DASHBOARD",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = if (currentRoute == "dashboard") FontWeight.Bold else FontWeight.Normal
                )
            },
            selected = currentRoute == "dashboard",
            onClick = {
                navController.navigate("dashboard") {
                    popUpTo("terminal")
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TerminalCyan,
                selectedTextColor = TerminalCyan,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = MatteBlack
            )
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.Timer, contentDescription = "Focus", modifier = Modifier.size(20.dp)) },
            label = {
                Text(
                    text = "FOCUS",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = if (currentRoute == "focus") FontWeight.Bold else FontWeight.Normal
                )
            },
            selected = currentRoute == "focus",
            onClick = {
                navController.navigate("focus") {
                    popUpTo("terminal")
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TerminalGreen,
                selectedTextColor = TerminalGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = MatteBlack
            )
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.EditNote, contentDescription = "Notes", modifier = Modifier.size(20.dp)) },
            label = {
                Text(
                    text = "NOTES",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = if (currentRoute == "notes") FontWeight.Bold else FontWeight.Normal
                )
            },
            selected = currentRoute == "notes",
            onClick = {
                navController.navigate("notes") {
                    popUpTo("terminal")
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TerminalCyan,
                selectedTextColor = TerminalCyan,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = MatteBlack
            )
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = "Config", modifier = Modifier.size(20.dp)) },
            label = {
                Text(
                    text = "CONFIG",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = if (currentRoute == "settings") FontWeight.Bold else FontWeight.Normal
                )
            },
            selected = currentRoute == "settings",
            onClick = {
                navController.navigate("settings") {
                    popUpTo("terminal")
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TerminalGreen,
                selectedTextColor = TerminalGreen,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = MatteBlack
            )
        )
    }
}
