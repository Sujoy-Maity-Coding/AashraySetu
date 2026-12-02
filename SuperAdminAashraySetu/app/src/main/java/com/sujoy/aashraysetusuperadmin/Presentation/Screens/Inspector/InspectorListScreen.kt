package com.sujoy.aashraysetusuperadmin.Presentation.Screens.Inspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.InspectorListViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppFab
import com.sujoy.aashraysetusuperadmin.ui.components.AppScaffold
import com.sujoy.aashraysetusuperadmin.ui.components.ConfirmDialog
import com.sujoy.aashraysetusuperadmin.ui.components.EmptyView
import com.sujoy.aashraysetusuperadmin.ui.components.ErrorView
import com.sujoy.aashraysetusuperadmin.ui.components.InitialAvatar
import com.sujoy.aashraysetusuperadmin.ui.components.LoadingView
import com.sujoy.aashraysetusuperadmin.ui.components.MessageToast
import com.sujoy.aashraysetusuperadmin.ui.components.SecondaryButton
import com.sujoy.aashraysetusuperadmin.ui.components.StatusChip
import com.sujoy.aashraysetusuperadmin.ui.components.Tone

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InspectorListScreen(
    viewModel: InspectorListViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onAdd: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var toggleFor by remember { mutableStateOf<StaffUser?>(null) }
    var homesFor by remember { mutableStateOf<StaffUser?>(null) }
    var picked by remember { mutableStateOf<Set<String>>(emptySet()) }

    MessageToast(
        message = state.message,
        onShown = { viewModel.clearMessage() }
    )

    toggleFor?.let { inspector ->
        ConfirmDialog(
            title = if (inspector.active) "Disable account?" else "Enable account?",
            message = if (inspector.active) {
                "${inspector.name} will be signed out and will not be able " +
                        "to log in until you enable the account again."
            } else {
                "${inspector.name} will be able to log in again."
            },
            confirmText = if (inspector.active) "Disable" else "Enable",
            destructive = inspector.active,
            onConfirm = {
                viewModel.setActive(inspector.uid, !inspector.active)
                toggleFor = null
            },
            onDismiss = { toggleFor = null }
        )
    }

    homesFor?.let { inspector ->
        AlertDialog(
            onDismissRequest = { homesFor = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Homes for ${inspector.name}",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    HomeCheckList(
                        homes = state.homes,
                        selected = picked,
                        enabled = true,
                        onToggle = { id ->
                            picked = if (id in picked) picked - id else picked + id
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateHomes(inspector.uid, picked.toList())
                        homesFor = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { homesFor = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    val homeNames = state.homes.associate { it.id to it.name }

    AppScaffold(
        title = "Inspectors (${state.inspectors.size})",
        onBack = onBack,
        floatingActionButton = { AppFab(text = "Add inspector", onClick = onAdd) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading && state.inspectors.isEmpty() -> {
                    LoadingView(
                        modifier = Modifier.align(Alignment.Center),
                        message = "Loading inspectors..."
                    )
                }

                state.error.isNotBlank() -> {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.load() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.inspectors.isEmpty() -> {
                    EmptyView(
                        title = "No inspectors yet",
                        message = "Tap Add inspector to create the first one.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = state.inspectors, key = { it.uid }) { inspector ->
                            AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    InitialAvatar(name = inspector.name, diameter = 48.dp)

                                    Spacer(Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = inspector.name.ifBlank { "Unnamed" },
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = inspector.email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    StatusChip(
                                        text = if (inspector.active) "Active" else "Disabled",
                                        tone = if (inspector.active) Tone.GOOD else Tone.BAD
                                    )
                                }

                                if (inspector.assignedHomeIds.isEmpty()) {
                                    StatusChip(text = "No homes assigned", tone = Tone.BAD)
                                } else {
                                    Text(
                                        text = "Homes (${inspector.assignedHomeIds.size})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        inspector.assignedHomeIds.forEach { id ->
                                            StatusChip(
                                                text = homeNames[id] ?: "Unknown home",
                                                tone = Tone.INFO
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SecondaryButton(
                                        text = "Change homes",
                                        onClick = {
                                            picked = inspector.assignedHomeIds.toSet()
                                            homesFor = inspector
                                        },
                                        enabled = state.busyUid == null,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SecondaryButton(
                                        text = when {
                                            state.busyUid == inspector.uid -> "Please wait..."
                                            inspector.active -> "Disable"
                                            else -> "Enable"
                                        },
                                        onClick = { toggleFor = inspector },
                                        enabled = state.busyUid == null,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}