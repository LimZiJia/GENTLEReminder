package com.example.gentlereminder.ui

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gentlereminder.R
import com.example.gentlereminder.ui.theme.GENTLEReminderTheme
import kotlin.math.roundToInt

@Composable
fun ReminderScreen(
    reminder: Reminder,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (reminder.mode) {
        ReminderMode.AGGRESSIVE -> {
            val infiniteTransition = rememberInfiniteTransition(label = "flash")
            val color by infiniteTransition.animateColor(
                initialValue = Color(0xFFFF5252), // Red
                targetValue = Color.Black,
                animationSpec = infiniteRepeatable(
                    animation = tween(500),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "color"
            )
            color
        }
        ReminderMode.NORMAL -> Color(0xFF3A86FF) // Blue
        ReminderMode.GENTLE -> Color(0xFF66BB6A) // Green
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
            Spacer(modifier = Modifier.weight(1f))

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
                    Text(
                        text = reminder.description,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }

                // Show due info if relevant
                Text(
                    text = "${reminder.day} at ${reminder.time}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Slider to dismiss
            SwipeToDismissButton(
                onDismiss = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
        }
    }
}

@Composable
fun SwipeToDismissButton(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val height = 64.dp
    val thumbSize = 56.dp
    val padding = 4.dp

    BoxWithConstraints(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(height / 2))
            .padding(padding)
    ) {
        val density = LocalDensity.current
        val containerWidth = maxWidth

        var offsetX by remember { mutableStateOf(0f) }
        val maxDragPx = with(density) { (containerWidth - thumbSize - (padding * 2)).toPx() }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .size(thumbSize)
                .background(Color.White, CircleShape)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        val newOffset = offsetX + delta
                        offsetX = newOffset.coerceIn(0f, maxDragPx)
                    },
                    onDragStopped = {
                        if (offsetX > maxDragPx * 0.75f) {
                            // Threshold passed
                            offsetX = maxDragPx
                            onDismiss()
                        } else {
                            // Snap back
                            offsetX = 0f
                        }
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(32.dp)
            )
        }

        // Hint Text placed behind the thumb
        if (offsetX < maxDragPx * 0.1f) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Slide to dismiss",
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

// Previews

@Preview(showBackground = true)
@Composable
fun PreviewAggressiveReminder() {
    GENTLEReminderTheme {
        ReminderScreen(
            reminder = Reminder(
                id = 1,
                name = "Fire Alarm",
                description = "Evacuate immediately!",
                day = "17/10/2026",
                time = "14:30",
                mode = ReminderMode.AGGRESSIVE
            ),
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNormalReminder() {
    GENTLEReminderTheme {
        ReminderScreen(
            reminder = Reminder(
                id = 2,
                name = "Meeting",
                description = "Weekly Sync",
                day = "17/10/2026",
                time = "10:00",
                mode = ReminderMode.NORMAL
            ),
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewGentleReminder() {
    GENTLEReminderTheme {
        ReminderScreen(
            reminder = Reminder(
                id = 3,
                name = "Drink Water",
                description = "Stay hydrated",
                day = "17/10/2026",
                time = "11:00",
                mode = ReminderMode.GENTLE
            ),
            onDismiss = {}
        )
    }
}
