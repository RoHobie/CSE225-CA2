package com.studytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studytracker.ui.MainViewModel
import com.studytracker.ui.StatsData
import com.studytracker.ui.theme.AccentGreen
import com.studytracker.ui.theme.AccentOrange
import com.studytracker.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    stats: StatsData,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val totalSessions = stats.totalAttended + stats.totalMissed
    val attendRate = if (totalSessions > 0) stats.totalAttended.toFloat() / totalSessions else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Statistics", fontWeight = FontWeight.Bold) },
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
                .padding(20.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Summary header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Primary)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Overall Performance", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    // Custom Rating Bar (Unit 1)
                    AttendanceRatingBar(
                        rating = attendRate * 5f,
                        modifier = Modifier
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${(attendRate * 100).toInt()}% attendance",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                    Text(
                        "$totalSessions total sessions scheduled",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }
            }

            // Stats grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CheckCircle,
                    value = stats.totalAttended.toString(),
                    label = "Attended",
                    color = AccentGreen
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Cancel,
                    value = stats.totalMissed.toString(),
                    label = "Missed",
                    color = Color(0xFFE53935)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.AccessTime,
                    value = formatDuration(stats.totalDurationMs),
                    label = "Total Time",
                    color = Primary
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Timelapse,
                    value = formatDuration(stats.avgDurationMs.toLong()),
                    label = "Avg Session",
                    color = AccentOrange
                )
            }

            // Attendance progress bar (Unit 1)
            if (totalSessions > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Attendance Breakdown", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Attended", fontSize = 13.sp, color = AccentGreen)
                            Text("${stats.totalAttended}/${totalSessions}", fontSize = 13.sp, color = Color.Gray)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = attendRate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = AccentGreen,
                            trackColor = Color(0xFFE0E0E0)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Missed", fontSize = 13.sp, color = Color(0xFFE53935))
                            Text("${stats.totalMissed}/${totalSessions}", fontSize = 13.sp, color = Color.Gray)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = if (totalSessions > 0) stats.totalMissed.toFloat() / totalSessions else 0f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFE53935),
                            trackColor = Color(0xFFE0E0E0)
                        )
                    }
                }
            }

            if (totalSessions == 0) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.BarChart,
                            null,
                            modifier = Modifier.size(64.dp),
                            tint = Primary.copy(alpha = 0.3f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No study data yet.\nComplete sessions to see stats!",
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// Custom Rating Bar (Unit 1: Custom Rating Bar)
@Composable
fun AttendanceRatingBar(rating: Float, modifier: Modifier = Modifier) {
    val maxStars = 5
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (i in 1..maxStars) {
            val fraction = (rating - (i - 1)).coerceIn(0f, 1f)
            Icon(
                imageVector = when {
                    fraction >= 1f -> Icons.Default.Star
                    fraction > 0f -> Icons.Default.StarHalf
                    else -> Icons.Default.StarOutline
                },
                contentDescription = null,
                tint = Color(0xFFFFD700),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = MaterialTheme.colorScheme.onBackground)
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

fun formatDuration(ms: Long): String {
    val totalMinutes = ms / 60000
    return when {
        totalMinutes >= 60 -> "${totalMinutes / 60}h ${totalMinutes % 60}m"
        else -> "${totalMinutes}m"
    }
}
