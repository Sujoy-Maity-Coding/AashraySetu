package com.sujoy.aashraysetuinspector.Presentation.Screens.Inspection

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuinspector.Common.formatDateTime
import com.sujoy.aashraysetuinspector.Domain.model.InspectionChecklist
import com.sujoy.aashraysetuinspector.Domain.model.InspectionRecord
import com.sujoy.aashraysetuinspector.Presentation.ViewModel.InspectionHistoryViewModel
import com.sujoy.aashraysetuinspector.ui.components.AppCard
import com.sujoy.aashraysetuinspector.ui.components.AppScaffold
import com.sujoy.aashraysetuinspector.ui.components.EmptyView
import com.sujoy.aashraysetuinspector.ui.components.ErrorView
import com.sujoy.aashraysetuinspector.ui.components.LoadingView
import com.sujoy.aashraysetuinspector.ui.components.ScoreRing
import com.sujoy.aashraysetuinspector.ui.components.StatusChip
import com.sujoy.aashraysetuinspector.ui.components.Tone

@Composable
fun InspectionHistoryScreen(
    viewModel: InspectionHistoryViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val homeName = state.records.firstOrNull()?.careHomeName.orEmpty()

    AppScaffold(
        title = if (homeName.isBlank()) "Inspection history" else "History: $homeName",
        onBack = onBack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.error.isNotBlank() -> {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.load() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.isLoading -> {
                    LoadingView(
                        modifier = Modifier.align(Alignment.Center),
                        message = "Loading history..."
                    )
                }

                state.records.isEmpty() -> {
                    EmptyView(
                        title = "No inspections yet",
                        message = "Inspections of this home will appear here.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = state.records, key = { it.id }) { record ->
                            RecordCard(record)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordCard(record: InspectionRecord) {
    var expanded by rememberSaveable(record.id) { mutableStateOf(false) }

    val lowLimit = InspectionChecklist.LOW_SCORE.toLong()
    val lowAreas = InspectionChecklist.CATEGORIES.filter { category ->
        (record.scores[category.code] ?: 5L) <= lowLimit
    }

    AppCard(
        onClick = { expanded = !expanded },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ScoreRing(
                score = record.totalScore,
                diameter = 60.dp,
                strokeWidth = 7.dp
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatDateTime(record.submittedAt),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "By ${record.inspectorName.ifBlank { "Inspector" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (expanded) "Hide" else "Details",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (lowAreas.isEmpty()) {
            StatusChip(text = "All areas scored 3 or above", tone = Tone.GOOD)
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                lowAreas.forEach { category ->
                    StatusChip(
                        text = "${category.title} ${record.scores[category.code]}",
                        tone = Tone.BAD
                    )
                }
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                InspectionChecklist.CATEGORIES.forEach { category ->
                    val score = record.scores[category.code]?.toInt()
                    val comment = record.comments[category.code].orEmpty()

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            StatusChip(
                                text = if (score == null) "-" else "$score / 5",
                                tone = when {
                                    score == null -> Tone.NEUTRAL
                                    score <= InspectionChecklist.LOW_SCORE -> Tone.BAD
                                    score == 3 -> Tone.WARN
                                    else -> Tone.GOOD
                                }
                            )
                        }

                        if (comment.isNotBlank()) {
                            Text(
                                text = comment,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (record.remarks.isNotBlank()) {
                    Text(
                        text = "Remarks: ${record.remarks}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Text(
                    text = "Checked in ${record.distanceMeters} m from the " +
                            "home (GPS accuracy ${record.gpsAccuracy.toInt()} m).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}