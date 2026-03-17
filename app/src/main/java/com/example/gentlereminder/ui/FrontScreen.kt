package com.example.gentlereminder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gentlereminder.ui.theme.GENTLEReminderTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrontScreen(
    reminders: List<Reminder>,
    onAddClick: () -> Unit,
    onEditClick: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val sortedReminders = remember(reminders) {
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        reminders.sortedWith { r1, r2 ->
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
                // If parsing fails (e.g. legacy data), keep original relative order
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sortedReminders, key = { it.id }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onEditClick = onEditClick
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FrontScreenPreview() {
    GENTLEReminderTheme {
        FrontScreen(
            reminders = listOf(
                Reminder(1, "Buy groceries", "Milk, eggs", "Monday", "10:00 AM"),
                Reminder(2, "Doctor appointment", "Checkup", "Wednesday", "2:30 PM"),
                Reminder(3, "Team meeting", "Project updates", "Friday", "9:00 AM")
            ),
            onAddClick = {},
            onEditClick = {}
        )
    }
}
