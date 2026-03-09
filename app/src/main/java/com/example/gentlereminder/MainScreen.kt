package com.example.gentlereminder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import com.example.gentlereminder.ui.FrontScreen
import com.example.gentlereminder.ui.Reminder

@Composable
fun GENTLEReminderApp() {
    val reminders = remember {
        mutableStateListOf(
            Reminder(1, "Buy groceries", "Monday", "10:00 AM"),
            Reminder(2, "Doctor appointment", "Wednesday", "2:30 PM"),
            Reminder(3, "Team meeting", "Friday", "9:00 AM")
        )
    }

    FrontScreen(
        reminders = reminders,
        onAddClick = { /* TODO: Navigate to add screen */ },
        onEditClick = { /* TODO: Navigate to edit screen */ }
    )
}