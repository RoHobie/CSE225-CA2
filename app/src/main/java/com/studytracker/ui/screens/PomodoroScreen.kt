package com.studytracker.ui.screens

import android.app.Activity
import android.view.View
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studytracker.data.model.SessionStatus
import com.studytracker.ui.theme.Primary
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(
    sessionId: Int,
    sessionName: String,
    durationMinutes: Int = 25,
    onBack: () -> Unit,
    onSessionComplete: (Int, String, Long, Long, SessionStatus) -> Unit
) {
    val isFreeSession = sessionId == -1
    val context = LocalContext.current
    val activity = context as? Activity

    var totalSeconds by remember {
        mutableIntStateOf(if (isFreeSession) 25 * 60 else durationMinutes * 60)
    }
    var remainingSeconds by remember { mutableIntStateOf(totalSeconds) }
    var isRunning by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }
    var customMinutes by remember { mutableStateOf(if (isFreeSession) "25" else durationMinutes.toString()) }
    var sessionStartTime by remember { mutableLongStateOf(0L) }
    var showFinishDialog by remember { mutableStateOf(false) }

    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "timer_progress"
    )

    val timerColor by animateColorAsState(
        targetValue = when {
            isFinished -> Color(0xFF4CAF50)
            progress < 0.25f -> Color(0xFFE53935)
            progress < 0.5f -> Color(0xFFFF9800)
            else -> Primary
        },
        label = "timer_color"
    )

    // Keep screen awake and immersive while running (Unit 1/6)
    DisposableEffect(isRunning) {
        if (isRunning && !isFreeSession) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            @Suppress("DEPRECATION")
            activity?.window?.decorView?.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            )
        } else if (isRunning) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            @Suppress("DEPRECATION")
            activity?.window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            @Suppress("DEPRECATION")
            activity?.window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }

    // Timer countdown
    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (isRunning && remainingSeconds == 0) {
            isRunning = false
            isFinished = true
            showFinishDialog = true
        }
    }

    // Finish dialog
    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Session Complete! 🎉") },
            text = { Text("Great work on \"${if (isFreeSession) "Free Session" else sessionName}\"!\nMark this session?") },
            confirmButton = {
                TextButton(onClick = {
                    val elapsed = (totalSeconds - remainingSeconds) * 1000L
                    onSessionComplete(sessionId, sessionName, sessionStartTime, elapsed, SessionStatus.ATTENDED)
                    showFinishDialog = false
                    onBack()
                }) {
                    Text("Save & Exit", fontWeight = FontWeight.Bold, color = Primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false; onBack() }) {
                    Text("Dismiss")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isFreeSession) "Free Session" else sessionName,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {

            // Session label
            if (!isFreeSession) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        sessionName,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        color = Primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Circular timer (dynamic dial)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(260.dp)
            ) {
                // Background circle
                CircularProgressIndicator(
                    progress = 1f,
                    modifier = Modifier.size(260.dp),
                    strokeWidth = 16.dp,
                    color = timerColor.copy(alpha = 0.12f),
                    strokeCap = StrokeCap.Round
                )
                // Progress arc
                CircularProgressIndicator(
                    progress = animatedProgress,
                    modifier = Modifier.size(260.dp),
                    strokeWidth = 16.dp,
                    color = timerColor,
                    strokeCap = StrokeCap.Round
                )
                // Time display
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        formatTime(remainingSeconds),
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Light,
                        color = timerColor
                    )
                    Text(
                        if (isRunning) "Focus time" else if (isFinished) "Done!" else "Ready",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            // Free session custom time input
            if (isFreeSession && !isRunning && !isFinished) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Set duration (minutes)", color = Color.Gray, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customMinutes,
                            onValueChange = { v ->
                                if (v.length <= 3) {
                                    customMinutes = v
                                    v.toIntOrNull()?.let { m ->
                                        totalSeconds = m * 60
                                        remainingSeconds = totalSeconds
                                    }
                                }
                            },
                            modifier = Modifier.width(100.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                cursorColor = Primary
                            ),
                            singleLine = true
                        )
                        Text("min", color = Color.Gray)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 15, 25, 45).forEach { m ->
                            FilterChip(
                                selected = customMinutes == m.toString(),
                                onClick = {
                                    customMinutes = m.toString()
                                    totalSeconds = m * 60
                                    remainingSeconds = totalSeconds
                                },
                                label = { Text("${m}m") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset button
                OutlinedIconButton(
                    onClick = {
                        isRunning = false
                        isFinished = false
                        remainingSeconds = totalSeconds
                    },
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Refresh, "Reset", tint = Primary)
                }

                // Start / Pause button
                Button(
                    onClick = {
                        if (!isFinished) {
                            if (!isRunning && sessionStartTime == 0L) {
                                sessionStartTime = System.currentTimeMillis()
                            }
                            isRunning = !isRunning
                        } else {
                            isFinished = false
                            remainingSeconds = totalSeconds
                        }
                    },
                    modifier = Modifier
                        .height(56.dp)
                        .width(140.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) Color(0xFFE53935) else Primary)
                ) {
                    Icon(
                        if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isFinished) "Restart" else if (isRunning) "Pause" else "Start",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Save partial button (only when running or paused mid-session)
                if (sessionId != -1 && (isRunning || (sessionStartTime > 0 && !isFinished))) {
                    OutlinedIconButton(
                        onClick = {
                            isRunning = false
                            val elapsed = (totalSeconds - remainingSeconds) * 1000L
                            if (elapsed > 0) {
                                onSessionComplete(sessionId, sessionName, sessionStartTime, elapsed, SessionStatus.PARTIAL)
                            }
                            onBack()
                        },
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Save, "Save Partial", tint = Color.Gray)
                    }
                }
            }

            // Progress bar (Unit 1)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Progress", fontSize = 12.sp, color = Color.Gray)
                    Text("${((1f - progress) * 100).toInt()}% done", fontSize = 12.sp, color = Primary)
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = 1f - animatedProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = timerColor,
                    trackColor = timerColor.copy(alpha = 0.15f)
                )
            }
        }
    }
}

fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
