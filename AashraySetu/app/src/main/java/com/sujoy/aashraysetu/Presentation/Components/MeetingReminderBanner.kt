package com.sujoy.aashraysetu.Presentation.Components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetu.Common.formatDateTime
import com.sujoy.aashraysetu.Presentation.ViewModel.MeetingReminderViewModel
import kotlinx.coroutines.delay

private const val REMIND_BEFORE_MS = 30 * 60_000L
private const val SHOW_AFTER_MS = 15 * 60_000L

/** Shows from 30 minutes before a meeting until 15 minutes after it starts. */
@Composable
fun MeetingReminderBanner(
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MeetingReminderViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }

    val reminder = state.meetings
        .filter {
            val diff = it.meetingAt - now
            diff <= REMIND_BEFORE_MS && diff > -SHOW_AFTER_MS
        }
        .minByOrNull { it.meetingAt }
        ?: return

    val diff = reminder.meetingAt - now

    val whenText =
        if (diff > 0) {
            val minutes = ((diff + 59_999L) / 60_000L).toInt()
            if (minutes == 1) "starts in 1 minute" else "starts in $minutes minutes"
        } else {
            "is starting now"
        }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Meeting reminder",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "Your meeting at ${reminder.careHomeName} $whenText " +
                            "(${formatDateTime(reminder.meetingAt)}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )

                if (reminder.adminNote.isNotBlank()) {
                    Text(
                        text = "Message from the home: ${reminder.adminNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }

                Text(
                    text = "Please carry ID and medical papers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            TextButton(onClick = { onOpen(reminder.careHomeId) }) {
                Text("View")
            }
        }
    }
}