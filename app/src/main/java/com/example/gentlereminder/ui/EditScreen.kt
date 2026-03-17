package com.example.gentlereminder.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import java.util.Calendar



@Composable
fun EditScreen(
    modifier: Modifier = Modifier,
    initialTitle: String = "",
    initialDescription: String = "",
    initialDate: String = "",
    initialTime: String = "",
    initialMode: ReminderMode = ReminderMode.NORMAL,
    onSaveClick: (title: String, description: String, date: String, time: String, mode: ReminderMode) -> Unit = { _, _, _, _, _ -> },
    onDeleteClick: () -> Unit = {}
) {
    var title by remember { mutableStateOf(initialTitle) }
    var description by remember { mutableStateOf(initialDescription) }
    var date by remember { mutableStateOf(initialDate) }
    var time by remember { mutableStateOf(initialTime) }
    var selectedMode by remember { mutableStateOf(initialMode) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMarkdownPreview by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }

    LaunchedEffect(initialDate, initialTime) {
        // Keep calendar in sync if an initial value is provided as DD/MM/YYYY.
        val parts = initialDate.split("/")
        if (parts.size == 3) {
            val day = parts[0].toIntOrNull()
            val month = parts[1].toIntOrNull()?.minus(1)
            val year = parts[2].toIntOrNull()
            if (day != null && month != null && year != null) {
                calendar.set(year, month, day)
            }
        }

        // Sync time if provided
        if (initialTime.contains(":")) {
            val timeParts = initialTime.split(":")
            if (timeParts.size == 2) {
                val calHour = timeParts[0].toIntOrNull()
                val calMin = timeParts[1].toIntOrNull()
                if (calHour != null && calMin != null) {
                    calendar.set(Calendar.HOUR_OF_DAY, calHour)
                    calendar.set(Calendar.MINUTE, calMin)
                }
            }
        }
    }

    val openDatePicker: () -> Unit = {
        val datePickerDialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                date = "%02d/%02d/%04d".format(dayOfMonth, month + 1, year)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        // Prevent selecting past dates
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.show()
    }

    val openTimePicker: () -> Unit = {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val tempCalendar = calendar.clone() as Calendar
                tempCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                tempCalendar.set(Calendar.MINUTE, minute)

                if (tempCalendar.timeInMillis < System.currentTimeMillis()) {
                    Toast.makeText(context, "Cannot select a time in the past", Toast.LENGTH_SHORT).show()
                } else {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)
                    time = "%02d:%02d".format(hourOfDay, minute)
                }
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true // is24HourView
        ).show()
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Reminder") },
            text = { Text("Are you sure you want to delete this reminder?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Surface(
        modifier = modifier
            .fillMaxSize(),
        color = Color.Black
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit Reminder",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Reminder",
                            tint = Color.Red
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 70.dp),
                    label = { Text("Title", fontSize = 18.sp) },
                    textStyle = TextStyle(fontSize = 20.sp),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = darkTextFieldColors()
                )

                // Description with Markdown Preview Toggle
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Description",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Preview",
                                color = if (showMarkdownPreview) Color(0xFF3A86FF) else Color.Gray,
                                fontSize = 14.sp
                            )
                            Switch(
                                checked = showMarkdownPreview,
                                onCheckedChange = { showMarkdownPreview = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF3A86FF),
                                    uncheckedThumbColor = Color.Gray,
                                    uncheckedTrackColor = Color(0xFF252525)
                                )
                            )
                        }
                    }

                    if (showMarkdownPreview) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .background(Color(0xFF252525), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            if (description.isBlank()) {
                                Text(
                                    text = "No description provided",
                                    color = Color.Gray,
                                    fontSize = 16.sp
                                )
                            } else {
                                Markdown(
                                    content = description,
                                    colors = markdownColor(text = Color.White)
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            placeholder = { Text("Description...", fontSize = 18.sp) },
                            textStyle = TextStyle(fontSize = 20.sp),
                            shape = RoundedCornerShape(16.dp),
                            colors = darkTextFieldColors()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Clickable date field that uses Android's default DatePickerDialog.
                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = date,
                            onValueChange = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 70.dp),
                            label = { Text("Date", fontSize = 18.sp) },
                            placeholder = { Text("DD/MM/YYYY", fontSize = 16.sp) },
                            textStyle = TextStyle(fontSize = 18.sp),
                            singleLine = true,
                            readOnly = true,
                            enabled = false,
                            shape = RoundedCornerShape(16.dp),
                            colors = darkTextFieldColors()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .defaultMinSize(minHeight = 70.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button,
                                    onClick = openDatePicker
                                )
                        )
                    }

                    // Clickable time field that uses Android's default TimePickerDialog.
                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = time,
                            onValueChange = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 70.dp),
                            label = { Text("Time", fontSize = 18.sp) },
                            placeholder = { Text("HH:MM", fontSize = 16.sp) },
                            textStyle = TextStyle(fontSize = 18.sp),
                            singleLine = true,
                            readOnly = true,
                            enabled = false,
                            shape = RoundedCornerShape(16.dp),
                            colors = darkTextFieldColors()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .defaultMinSize(minHeight = 70.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button,
                                    onClick = openTimePicker
                                )
                        )
                    }
                }

                Text(
                    text = "Mode",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModeChip(
                        text = "Aggressive",
                        selected = selectedMode == ReminderMode.AGGRESSIVE,
                        onClick = { selectedMode = ReminderMode.AGGRESSIVE },
                        modifier = Modifier.weight(1f),
                        selectedColor = Color(0xFFFF5252) // Red
                    )
                    ModeChip(
                        text = "Normal",
                        selected = selectedMode == ReminderMode.NORMAL,
                        onClick = { selectedMode = ReminderMode.NORMAL },
                        modifier = Modifier.weight(1f),
                        selectedColor = Color(0xFF3A86FF) // Blue
                    )
                    ModeChip(
                        text = "Gentle",
                        selected = selectedMode == ReminderMode.GENTLE,
                        onClick = { selectedMode = ReminderMode.GENTLE },
                        modifier = Modifier.weight(1f),
                        selectedColor = Color(0xFF66BB6A) // Green
                    )
                }
            }

            // Button docked at the bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Button(
                    onClick = {
                        if (date.isBlank() || time.isBlank()) {
                            Toast.makeText(context, "Please select both date and time", Toast.LENGTH_SHORT).show()
                        } else {
                            onSaveClick(title, description, date, time, selectedMode)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3A86FF),
                        contentColor = Color.White
                    )
                ) {
                    Text("Save", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun ModeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = Color(0xFF3A86FF)
) {
    val bg = if (selected) selectedColor else Color(0xFF1F1F1F)
    val fg = Color.White

    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
    }
}

@Composable
private fun darkTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = Color(0xFF252525), // Lightened from 0xFF151515
    unfocusedContainerColor = Color(0xFF252525), // Lightened from 0xFF151515
    focusedBorderColor = Color(0xFF3A86FF),
    unfocusedBorderColor = Color(0xFF4A4A4A), // Lightened from 0xFF3A3A3A
    focusedLabelColor = Color(0xFFBDBDBD),
    unfocusedLabelColor = Color(0xFFAAAAAA),
    cursorColor = Color.White
)

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun EditScreenPreview() {
    EditScreen(
        initialTitle = "Drink Water",
        initialDescription = "Have one glass every 2 hours.",
        initialDate = "17/03/2026",
        initialTime = "09:00",
        initialMode = ReminderMode.GENTLE
    )
}
