package com.studytracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.studytracker.notifications.NotificationHelper
import com.studytracker.ui.MainViewModel
import com.studytracker.ui.navigation.Screen
import com.studytracker.ui.screens.*
import com.studytracker.ui.theme.Primary
import com.studytracker.ui.theme.StudyTrackerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create notification channel (Unit 2/3)
        NotificationHelper.createNotificationChannel(this)

        val launchSessionId = intent?.getIntExtra(NotificationHelper.EXTRA_SESSION_ID, -1) ?: -1
        val launchSessionName = intent?.getStringExtra(NotificationHelper.EXTRA_SESSION_NAME) ?: ""

        setContent {
            StudyTrackerTheme {
                StudyTrackerApp(
                    launchSessionId = launchSessionId,
                    launchSessionName = launchSessionName
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyTrackerApp(
    launchSessionId: Int = -1,
    launchSessionName: String = ""
) {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Show toast messages
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    // Runtime permission for notifications (Unit 5)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "Notifications disabled. Enable in settings.", Toast.LENGTH_LONG).show()
        }
    }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // ModalNavigationDrawer (Unit 6)
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Study Tracker",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Primary
                )
                Divider()
                Spacer(Modifier.height(8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Dashboard") },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Add, null) },
                    label = { Text("Create Session") },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(Screen.CreateSession.route)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Edit, null) },
                    label = { Text("Edit Sessions") },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(Screen.EditSessions.route)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Timer, null) },
                    label = { Text("Pomodoro Timer") },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(Screen.Pomodoro.createRoute())
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.BarChart, null) },
                    label = { Text("Statistics") },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(Screen.Stats.route)
                    }
                )
            }
        }
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route
            ) {
                composable(Screen.Splash.route) {
                    SplashScreen(
                        onSplashComplete = {
                            val dest = if (launchSessionId != -1)
                                Screen.Pomodoro.createRoute(launchSessionId, launchSessionName)
                            else Screen.Dashboard.route
                            navController.navigate(dest) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        sessions = sessions,
                        onCreateSession = { navController.navigate(Screen.CreateSession.route) },
                        onEditSessions = { navController.navigate(Screen.EditSessions.route) },
                        onOpenPomodoro = { id, name ->
                            navController.navigate(Screen.Pomodoro.createRoute(id, name))
                        },
                        onOpenStats = { navController.navigate(Screen.Stats.route) }
                    )
                }

                composable(Screen.CreateSession.route) {
                    CreateSessionScreen(
                        onSave = { session ->
                            viewModel.createSession(session)
                            navController.popBackStack()
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.EditSessions.route) {
                    EditSessionsScreen(
                        sessions = sessions,
                        onDelete = { viewModel.deleteSession(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.Pomodoro.route,
                    arguments = listOf(
                        navArgument("sessionId") {
                            type = NavType.IntType; defaultValue = -1
                        },
                        navArgument("sessionName") {
                            type = NavType.StringType; defaultValue = ""
                        }
                    )
                ) { backStackEntry ->
                    val sessionId = backStackEntry.arguments?.getInt("sessionId") ?: -1
                    val sessionName = backStackEntry.arguments?.getString("sessionName") ?: ""
                    PomodoroScreen(
                        sessionId = sessionId,
                        sessionName = sessionName,
                        onBack = { navController.popBackStack() },
                        onSessionComplete = { id, name, startTime, duration, status ->
                            viewModel.saveStudyRecord(id, name, startTime, duration, status)
                        }
                    )
                }

                composable(Screen.Stats.route) {
                    StatsScreen(
                        stats = stats,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
