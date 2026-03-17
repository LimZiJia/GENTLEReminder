package com.example.gentlereminder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gentlereminder.alarm.AndroidAlarmScheduler
import com.example.gentlereminder.data.ReminderRepository
import com.example.gentlereminder.ui.EditScreen
import com.example.gentlereminder.ui.FrontScreen
import com.example.gentlereminder.ui.Reminder
import com.example.gentlereminder.ui.ReminderMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun GENTLEReminderApp() {
    val context = LocalContext.current
    val repository = remember { ReminderRepository(context) }
    val alarmScheduler = remember { AndroidAlarmScheduler(context) }
    val reminders by repository.reminders.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    // Startup cleanup: remove past reminders
    LaunchedEffect(Unit) {
        val allReminders = repository.reminders.first()
        val now = LocalDateTime.now()
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        val activeReminders = allReminders.filter {
            try {
                val d = LocalDate.parse(it.day, dateFormatter)
                val t = LocalTime.parse(it.time, timeFormatter)
                LocalDateTime.of(d, t).isAfter(now)
            } catch (e: Exception) {
                true // Keep if parsing fails
            }
        }

        if (activeReminders.size != allReminders.size) {
            repository.saveReminders(activeReminders)
        }
    }

    NavHost(navController = navController, startDestination = "front") {
        composable("front") {
            FrontScreen(
                reminders = reminders,
                onAddClick = { navController.navigate("edit/-1") },
                onEditClick = { reminder -> navController.navigate("edit/${reminder.id}") }
            )
        }

        composable(
            route = "edit/{reminderId}",
            arguments = listOf(navArgument("reminderId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reminderId = backStackEntry.arguments?.getInt("reminderId") ?: -1
            val existingReminder = reminders.find { it.id == reminderId }

            EditScreen(
                initialTitle = existingReminder?.name ?: "",
                initialDescription = existingReminder?.description ?: "",
                initialDate = existingReminder?.day ?: "",
                initialTime = existingReminder?.time ?: "",
                initialMode = existingReminder?.mode ?: ReminderMode.NORMAL,
                onSaveClick = { title, description, date, time, mode ->
                    scope.launch {
                        val newReminders = reminders.toMutableList()
                        if (existingReminder != null) {
                            val index = newReminders.indexOf(existingReminder)
                            if (index != -1) {
                                val updatedReminder = existingReminder.copy(
                                    name = title,
                                    description = description,
                                    day = date,
                                    time = time,
                                    mode = mode
                                )
                                newReminders[index] = updatedReminder
                                alarmScheduler.schedule(updatedReminder)
                            }
                        } else {
                            val newId = (newReminders.maxOfOrNull { it.id } ?: 0) + 1
                            val newReminder = Reminder(newId, title, description, date, time, mode)
                            newReminders.add(newReminder)
                            alarmScheduler.schedule(newReminder)
                        }
                        repository.saveReminders(newReminders)
                        navController.popBackStack()
                    }
                },
                onDeleteClick = {
                    scope.launch {
                        if (existingReminder != null) {
                            val currentList = reminders.toMutableList()
                            currentList.remove(existingReminder)
                            repository.saveReminders(currentList)
                            alarmScheduler.cancel(existingReminder)
                        }
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}