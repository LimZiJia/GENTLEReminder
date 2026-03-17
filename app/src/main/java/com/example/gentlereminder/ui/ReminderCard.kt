package com.example.gentlereminder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gentlereminder.ui.theme.GENTLEReminderTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.serialization.Serializable

@Serializable
data class Reminder(
    val id: Int,
    val name: String,
    val description: String = "",
    val day: String,
    val time: String,
    val mode: ReminderMode = ReminderMode.NORMAL,
    val isCompleted: Boolean = false
)

@Serializable
enum class ReminderMode {
    AGGRESSIVE,
    NORMAL,
    GENTLE
}

@Composable
fun ReminderCard(
    reminder: Reminder,
    onEditClick: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val modeColor = when (reminder.mode) {
        ReminderMode.AGGRESSIVE -> Color(0xFFFF5252)
        ReminderMode.NORMAL -> Color(0xFF3A86FF)
        ReminderMode.GENTLE -> Color(0xFF66BB6A)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1C1C1C)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Name on the left
            Text(
                text = reminder.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = modeColor,
                modifier = Modifier.weight(1f)
            )

            // Day & time on the right
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = getDisplayDate(reminder.day),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = reminder.time,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            // Pen/edit icon
            IconButton(onClick = { onEditClick(reminder) }) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit reminder",
                    tint = Color.White
                )
            }
        }
    }
}

private fun getDisplayDate(dateString: String): String {
    return try {
        if (!dateString.matches(Regex("\\d{2}/\\d{2}/\\d{4}"))) return dateString

        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val inputDate = LocalDate.parse(dateString, formatter)
        val today = LocalDate.now()
        val daysBetween = ChronoUnit.DAYS.between(today, inputDate)

        when {
            daysBetween == 0L -> "Today"
            daysBetween == 1L -> "Tomorrow"
            daysBetween in 2..6 -> inputDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
            else -> inputDate.format(DateTimeFormatter.ofPattern("dd/MM"))
        }
    } catch (e: Exception) {
        dateString
    }
}

@Preview(showBackground = true)
@Composable
private fun ReminderCardPreview() {
    GENTLEReminderTheme {
        ReminderCard(
            reminder = Reminder(
                id = 1,
                name = "Buy groceries",
                description = "Milk, Eggs, Bread",
                day = "Monday",
                time = "10:00 AM",
                mode = ReminderMode.NORMAL
            ),
            onEditClick = {}
        )
    }
}
