package com.studytracker.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studytracker.data.model.Session
import com.studytracker.ui.theme.Primary
import java.util.*

data class DayChip(val label: String, val key: String)

val DAY_CHIPS = listOf(
    DayChip("S", "SUN"),
    DayChip("M", "MON"),
    DayChip("T", "TUE"),
    DayChip("W", "WED"),
    DayChip("T", "THU"),
    DayChip("F", "FRI"),
    DayChip("S", "SAT")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSessionScreen(
    onSave: (Session) -> Unit,
    onBack: () -> Unit
) {
    var sessionName by remember { mutableStateOf("") }
    var selectedDays by remember { mutableStateOf(setOf<String>()) }
    var notificationTime by remember { mutableStateOf("08:00") }
    var duration by remember { mutableStateOf("25") }
    var nameError by remember { mutableStateOf(false) }
    var daysError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Session", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(Modifier.height(24.dp))

            // Custom TextField (Unit 4: Custom UI Components)
            StudyTextField(
                value = sessionName,
                onValueChange = { sessionName = it; nameError = false },
                label = "Session Name",
                placeholder = "e.g. Mathematics, Physics",
                isError = nameError,
                errorMessage = "Please enter a session name",
                leadingIcon = {
                    Icon(Icons.Default.MenuBook, null, tint = Primary)
                }
            )

            Spacer(Modifier.height(24.dp))

            // Repeat Days Section
            SectionLabel(text = "Repeat Days", icon = Icons.Default.Repeat)
            Spacer(Modifier.height(8.dp))

            // Day chips (alarm-app style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DAY_CHIPS.forEachIndexed { index, day ->
                    val selected = day.key in selectedDays
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) Primary else Color.Transparent)
                            .border(
                                width = 1.5.dp,
                                color = if (selected) Primary else Primary.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable {
                                selectedDays = if (selected) selectedDays - day.key
                                else selectedDays + day.key
                                daysError = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            day.label,
                            color = if (selected) Color.White else Primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (daysError) {
                Spacer(Modifier.height(4.dp))
                Text("Select at least one day", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Spacer(Modifier.height(24.dp))

            // Notification Time (Time Picker, Unit 3)
            SectionLabel(text = "Notification Time", icon = Icons.Default.Schedule)
            Spacer(Modifier.height(8.dp))

            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val parts = notificationTime.split(":")
                        val h = parts[0].toIntOrNull() ?: 8
                        val m = parts[1].toIntOrNull() ?: 0
                        TimePickerDialog(context, { _, hour, minute ->
                            notificationTime = String.format("%02d:%02d", hour, minute)
                        }, h, m, false).show()
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Schedule, null, tint = Primary)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        notificationTime,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Light,
                        color = Primary
                    )
                    Spacer(Modifier.weight(1f))
                    Text("Tap to change", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(Modifier.height(24.dp))

            // Duration
            SectionLabel(text = "Session Duration (minutes)", icon = Icons.Default.Timer)
            Spacer(Modifier.height(8.dp))

            StudyTextField(
                value = duration,
                onValueChange = { if (it.length <= 3) duration = it },
                label = "Duration",
                placeholder = "25",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(Icons.Default.Timer, null, tint = Primary)
                }
            )

            // Duration quick select
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("25", "45", "60", "90").forEach { d ->
                    FilterChip(
                        selected = duration == d,
                        onClick = { duration = d },
                        label = { Text("${d}m") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(Modifier.height(36.dp))

            // Custom Save Button (Unit 4)
            StudyButton(
                text = "Create Session",
                onClick = {
                    nameError = sessionName.isBlank()
                    daysError = selectedDays.isEmpty()
                    if (!nameError && !daysError) {
                        onSave(
                            Session(
                                name = sessionName.trim(),
                                repeatDays = selectedDays.joinToString(","),
                                notificationTime = notificationTime,
                                defaultDuration = duration.toIntOrNull() ?: 25
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

// Unit 4: Custom composable Text, TextField, Button

@Composable
fun StudyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    isError: Boolean = false,
    errorMessage: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder, color = Color.Gray) },
            isError = isError,
            keyboardOptions = keyboardOptions,
            leadingIcon = leadingIcon,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Primary,
                focusedLabelColor = Primary,
                cursorColor = Primary,
                errorBorderColor = Color.Red
            )
        )
        if (isError && errorMessage.isNotBlank()) {
            Text(errorMessage, color = Color.Red, fontSize = 12.sp)
        }
    }
}

@Composable
fun StudyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Primary,
    contentColor: Color = Color.White,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.4f)
        ),
        elevation = ButtonDefaults.buttonElevation(4.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
fun SectionLabel(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
    }
}
