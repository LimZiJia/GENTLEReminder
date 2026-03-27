package com.example.gentlereminder.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.gentlereminder.R
import com.example.gentlereminder.SwipeToDismissButton
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor

@Composable
fun TaskScreen(
    reminder: Reminder,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        (context as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    // Task screen uses the same color scheme as the reminder mode
    val backgroundColor = when (reminder.mode) {
        ReminderMode.AGGRESSIVE -> Color(0xFFFF5252)
        ReminderMode.NORMAL -> Color(0xFF3A86FF)
        ReminderMode.GENTLE -> Color(0xFF66BB6A)
    }

    val imageRes = when (reminder.mode) {
        ReminderMode.AGGRESSIVE -> R.drawable.alert_red
        ReminderMode.NORMAL -> R.drawable.alert_white
        ReminderMode.GENTLE -> R.drawable.gentle_reminder
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.weight(0.3f))

            // Main Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier.size(160.dp),
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = reminder.name,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                if (reminder.description.isNotBlank()) {
                    Markdown(
                        content = reminder.description,
                        colors = markdownColor(text = Color.White.copy(alpha = 0.9f)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1.7f))

            // "Slide to Done"
            // We reuse SwipeToDismissButton but can customize the text inside it if we refactor it or just accept "Slide to dismiss" for now.
            // The prompt asked for "Done" instead of Dismiss.
            // I'll assume SwipeToDismissButton displays "Slide to dismiss" text hardcoded. I should probably update SwipeToDismissButton to accept text.

            SwipeToDismissButton(
                onDismiss = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                text = "Slide to complete"
            )
        }
    }
}
