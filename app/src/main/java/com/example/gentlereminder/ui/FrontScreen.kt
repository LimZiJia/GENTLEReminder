package com.example.gentlereminder.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gentlereminder.ui.theme.GENTLEReminderTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrontScreen(
    reminders: List<Reminder>,
    onAddClick: () -> Unit,
    onEditClick: (Reminder) -> Unit,
    onTaskClick: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    // Separate active (past due & not completed) and upcoming reminders
    val (activeTasks, upcomingReminders) = remember(reminders) {
        val now = LocalDateTime.now()
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        reminders.partition { r ->
            try {
                val d = LocalDate.parse(r.day, dateFormatter)
                val t = LocalTime.parse(r.time, timeFormatter)
                val dt = LocalDateTime.of(d, t)
                // Active if it's in the past and NOT completed
                dt.isBefore(now) && !r.isCompleted
            } catch (e: Exception) {
                false
            }
        }
    }

    val sortedUpcoming = remember(upcomingReminders) {
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        upcomingReminders.sortedWith { r1, r2 ->
            try {
                val d1 = LocalDate.parse(r1.day, dateFormatter)
                val d2 = LocalDate.parse(r2.day, dateFormatter)
                val dateComparison = d1.compareTo(d2)

                if (dateComparison != 0) {
                    dateComparison
                } else {
                    val t1 = LocalTime.parse(r1.time, timeFormatter)
                    val t2 = LocalTime.parse(r2.time, timeFormatter)
                    t1.compareTo(t2)
                }
            } catch (e: Exception) {
                0
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reminders",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add reminder"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // "Active Tasks" Popup / Banner
            if (activeTasks.isNotEmpty()) {
                Surface(
                    color = Color(0xFF2D2D2D),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = CardDefaults.shape,
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Color(0xFFFF5252),
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = "Active Tasks (${activeTasks.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        activeTasks.forEach { task ->
                            val taskColor = when (task.mode) {
                                ReminderMode.AGGRESSIVE -> Color(0xFFFF5252)
                                ReminderMode.NORMAL -> Color(0xFF3A86FF)
                                ReminderMode.GENTLE -> Color(0xFF66BB6A)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .clickable { onTaskClick(task) }
                                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = task.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = taskColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Go to task",
                                    tint = taskColor.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sortedUpcoming, key = { it.id }) { reminder ->
                    ReminderCard(
                        reminder = reminder,
                        onEditClick = onEditClick
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewFrontScreenWithActiveTasks() {
    GENTLEReminderTheme {
        FrontScreen(
            reminders = listOf(
                // Active Tasks (Past date, not completed)
                Reminder(
                    id = 1,
                    name = "Missed Alarm",
                    description = "Wake up!",
                    day = "01/01/2024",
                    time = "08:00",
                    mode = ReminderMode.AGGRESSIVE
                ),
                Reminder(
                    id = 2,
                    name = "Submit Report",
                    description = "End of day report",
                    day = "01/01/2024",
                    time = "17:00",
                    mode = ReminderMode.NORMAL
                ),
                Reminder(
                    id = 4,
                    name = "Water Plants",
                    description = "They look thirsty.",
                    day = "01/01/2024",
                    time = "10:00",
                    mode = ReminderMode.GENTLE
                ),

                // Upcoming Reminders
                Reminder(
                    id = 3,
                    name = "Future Event",
                    description = "Planning",
                    day = "01/01/2099",
                    time = "12:00",
                    mode = ReminderMode.GENTLE
                ),
                Reminder(
                    id = 5,
                    name = "Tax Deadline",
                    description = "**Urgent** payment required.",
                    day = "15/04/2099",
                    time = "23:59",
                    mode = ReminderMode.AGGRESSIVE
                ),
                Reminder(
                    id = 6,
                    name = "Grocery Run",
                    description = "- Milk\n- Eggs\n- Bread",
                    day = "02/01/2099",
                    time = "18:00",
                    mode = ReminderMode.NORMAL
                )
            ),
            onAddClick = {},
            onEditClick = {},
            onTaskClick = {}
        )
    }
}
