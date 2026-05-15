package com.studytracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.studytracker.ui.theme.StudyTrackerTheme

class MainActivity : ComponentActivity() {
    private val _launchIntent = mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create notification channel (Unit 2/3)
        NotificationHelper.createNotificationChannel(this)
        _launchIntent.value = intent

        setContent {
            StudyTrackerTheme {
                val launchIntent by _launchIntent
                val sessionId = launchIntent?.getIntExtra(NotificationHelper.EXTRA_SESSION_ID, -1) ?: -1
                val sessionName = launchIntent?.getStringExtra(NotificationHelper.EXTRA_SESSION_NAME) ?: ""
                
                StudyTrackerApp(
                    launchSessionId = sessionId,
                    launchSessionName = sessionName,
                    skipSplash = !isTaskRoot
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        _launchIntent.value = intent
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyTrackerApp(
    launchSessionId: Int = -1,
    launchSessionName: String = "",
    skipSplash: Boolean = false
) {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current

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

    // Handle deep link when app is already running
    LaunchedEffect(launchSessionId) {
        if (launchSessionId != -1) {
            navController.navigate(Screen.Pomodoro.createRoute(launchSessionId, launchSessionName))
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = if (skipSplash) Screen.Dashboard.route else Screen.Splash.route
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
                    onOpenPomodoro = { id, name, duration ->
                        navController.navigate(Screen.Pomodoro.createRoute(id, name, duration))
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
                    navArgument("sessionId") { type = NavType.IntType; defaultValue = -1 },
                    navArgument("sessionName") { type = NavType.StringType; defaultValue = "" },
                    navArgument("durationMinutes") { type = NavType.IntType; defaultValue = 25 }
                )
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getInt("sessionId") ?: -1
                val sessionName = backStackEntry.arguments?.getString("sessionName") ?: ""
                val durationMinutes = backStackEntry.arguments?.getInt("durationMinutes") ?: 25
                PomodoroScreen(
                    sessionId = sessionId,
                    sessionName = sessionName,
                    durationMinutes = durationMinutes,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(0)
                            }
                        }
                    },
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
