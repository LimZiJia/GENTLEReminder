package com.example.gentlereminder

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import kotlinx.coroutines.delay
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

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (!isGranted) {
                Toast.makeText(context, "Notifications are needed for reminders to show", Toast.LENGTH_LONG).show()
            }
        }
    )

    // Function to clean up past reminders
    fun checkAndRemoveExpiredReminders() {
        scope.launch {
            val allReminders = repository.reminders.first()
            val now = LocalDateTime.now()
            val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

            val activeReminders = allReminders.filter {
                try {
                    val d = LocalDate.parse(it.day, dateFormatter)
                    val t = LocalTime.parse(it.time, timeFormatter)
                    // Keep the reminder until 1 minute has passed
                    LocalDateTime.of(d, t).isAfter(now.minusMinutes(1))
                } catch (e: Exception) {
                    true // Keep if parsing fails
                }
            }

            if (activeReminders.size != allReminders.size) {
                Log.d("GENTLEReminder", "Removing expired reminders. Old size: ${allReminders.size}, New size: ${activeReminders.size}")
                repository.saveReminders(activeReminders)
            }
        }
    }

    // Permission checks
    LaunchedEffect(Unit) {
        // 1. Notification Permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // 2. Exact Alarms (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                context.startActivity(intent)
                Toast.makeText(context, "Please allow 'Alarms & Reminders' permission", Toast.LENGTH_LONG).show()
            }
        }

        // 3. Display Over Other Apps (Android 10+) - Required for background activity starts
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            context.startActivity(intent)
            Toast.makeText(context, "Please allow 'Display over other apps' to show full screen reminders", Toast.LENGTH_LONG).show()
        }
    }

    NavHost(navController = navController, startDestination = "front") {
        composable("front") {
            // Check for expired reminders every time we visit the front screen
            LaunchedEffect(Unit) {
                while(true) {
                    checkAndRemoveExpiredReminders()
                    delay(60000) // Check every 1 minute
                }
            }

            // Also re-check when returning from lifecycle changes (e.g. app backgrounded)
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        checkAndRemoveExpiredReminders()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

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