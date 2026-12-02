package com.sujoy.aashraysetu.Presentation.Screens.Activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetu.Common.formatDate
import com.sujoy.aashraysetu.Domain.model.CareNeed
import com.sujoy.aashraysetu.Domain.model.EngagementLevel
import com.sujoy.aashraysetu.Domain.model.EnquiryStatus
import com.sujoy.aashraysetu.Presentation.ViewModel.MyActivityViewModel
import com.sujoy.aashraysetu.ui.components.AppCard
import com.sujoy.aashraysetu.ui.components.AppScaffold
import com.sujoy.aashraysetu.ui.components.ErrorView
import com.sujoy.aashraysetu.ui.components.IconBadge
import com.sujoy.aashraysetu.ui.components.LoadingView
import com.sujoy.aashraysetu.ui.components.ScoreRing
import com.sujoy.aashraysetu.ui.components.StatTile
import com.sujoy.aashraysetu.ui.components.StatusChip
import com.sujoy.aashraysetu.ui.components.Tone

@Composable
fun MyActivityScreen(
    viewModel: MyActivityViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val engagement = state.engagement

    AppScaffold(title = "My activity", onBack = onBack) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading -> {
                    LoadingView(
                        modifier = Modifier.align(Alignment.Center),
                        message = "Loading your activity..."
                    )
                }

                state.error.isNotBlank() -> {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.load() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        // ---------------- Engagement ----------------
                        AppCard(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SectionHeader(
                                icon = Icons.Default.Favorite,
                                title = "Family Engagement Score",
                                subtitle = "Your involvement in your parent's care"
                            )

                            if (engagement != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ScoreRing(
                                        score = engagement.score,
                                        diameter = 112.dp,
                                        strokeWidth = 12.dp,
                                        caption = "of 5",
                                        unrated = engagement.level == EngagementLevel.NOT_STARTED
                                    )

                                    Spacer(Modifier.width(16.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatusChip(
                                            text = engagement.level.label,
                                            tone = levelTone(engagement.level)
                                        )
                                        Text(
                                            text = engagement.message,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }

                                if (engagement.daysSinceLastVisit != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        StatTile(
                                            value = "${engagement.visitsInWindow}",
                                            label = "Visits in ${engagement.windowWeeks} weeks",
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatTile(
                                            value = "${engagement.activeWeeks}/${engagement.windowWeeks}",
                                            label = "Weeks with a visit",
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatTile(
                                            value = "${engagement.daysSinceLastVisit}d",
                                            label = "Since last visit",
                                            modifier = Modifier.weight(1f),
                                            tone = if (engagement.daysSinceLastVisit > 14) Tone.WARN
                                            else Tone.GOOD
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "This score is private. Only you can " +
                                            "see it. It is meant to encourage " +
                                            "you, not to judge you. Right now it " +
                                            "uses your visits only. Calls, " +
                                            "support and events will be added " +
                                            "when homes record them.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // ---------------- Visits ----------------
                        AppCard(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader(
                                icon = Icons.Default.DateRange,
                                title = "Your visits",
                                subtitle = if (state.visits.isEmpty()) null
                                else "Latest ${minOf(state.visits.size, 10)} shown"
                            )

                            if (state.visits.isEmpty()) {
                                Text(
                                    text = "No visits logged yet. Visit a home " +
                                            "and enter its daily code to log it.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                state.visits.take(10).forEach { visit ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.primary,
                                                    CircleShape
                                                )
                                        )

                                        Spacer(Modifier.width(12.dp))

                                        Text(
                                            text = visit.careHomeName.ifBlank { "Care home" },
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Text(
                                            text = formatDate(visit.visitedAt),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // ---------------- Enquiries ----------------
                        AppCard(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SectionHeader(
                                icon = Icons.Default.Email,
                                title = "Your admission enquiries"
                            )

                            if (state.enquiries.isEmpty()) {
                                Text(
                                    text = "No enquiries sent yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                state.enquiries.forEach { enquiry ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = enquiry.parentName,
                                                style = MaterialTheme.typography.titleSmall,
                                                modifier = Modifier.weight(1f)
                                            )
                                            StatusChip(
                                                text = EnquiryStatus.label(enquiry.status),
                                                tone = enquiryTone(enquiry.status)
                                            )
                                        }

                                        Text(
                                            text = "${enquiry.careHomeName}. " +
                                                    "${CareNeed.label(enquiry.careNeed)}. " +
                                                    "Sent ${formatDate(enquiry.createdAt)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.navigationBarsPadding())
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon = icon, diameter = 40.dp)

        Spacer(Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun levelTone(level: EngagementLevel): Tone = when (level) {
    EngagementLevel.HIGH -> Tone.GOOD
    EngagementLevel.OCCASIONAL -> Tone.WARN
    EngagementLevel.NEEDS_REMINDER -> Tone.BAD
    EngagementLevel.NOT_STARTED -> Tone.NEUTRAL
}

private fun enquiryTone(status: String): Tone = when (status) {
    EnquiryStatus.PENDING -> Tone.INFO
    EnquiryStatus.MEETING_SCHEDULED -> Tone.WARN
    EnquiryStatus.ADMITTED -> Tone.GOOD
    EnquiryStatus.DECLINED -> Tone.BAD
    else -> Tone.NEUTRAL
}