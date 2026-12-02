package com.sujoy.aashraysetuadmin.Presentation.Screens.Action

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuadmin.Common.deadlineText
import com.sujoy.aashraysetuadmin.Common.formatDate
import com.sujoy.aashraysetuadmin.Common.isOverdue
import com.sujoy.aashraysetuadmin.Domain.model.ActionStatus
import com.sujoy.aashraysetuadmin.Domain.model.CorrectiveAction
import com.sujoy.aashraysetuadmin.Presentation.State.Action.ActionFilter
import com.sujoy.aashraysetuadmin.Presentation.ViewModel.ActionListViewModel
import com.sujoy.aashraysetuadmin.ui.components.AppCard
import com.sujoy.aashraysetuadmin.ui.components.AppChip
import com.sujoy.aashraysetuadmin.ui.components.AppScaffold
import com.sujoy.aashraysetuadmin.ui.components.AppTextField
import com.sujoy.aashraysetuadmin.ui.components.EmptyView
import com.sujoy.aashraysetuadmin.ui.components.ErrorView
import com.sujoy.aashraysetuadmin.ui.components.FormDialog
import com.sujoy.aashraysetuadmin.ui.components.LoadingView
import com.sujoy.aashraysetuadmin.ui.components.MessageToast
import com.sujoy.aashraysetuadmin.ui.components.PrimaryButton
import com.sujoy.aashraysetuadmin.ui.components.StatusChip
import com.sujoy.aashraysetuadmin.ui.components.Tone
import com.sujoy.aashraysetuadmin.ui.theme.WarningColor
import com.sujoy.aashraysetuadmin.ui.theme.WarningContainer

@Composable
fun ActionListScreen(
    viewModel: ActionListViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var respondTo by remember { mutableStateOf<CorrectiveAction?>(null) }

    MessageToast(
        message = state.message,
        onShown = { viewModel.clearMessage() }
    )

    respondTo?.let { action ->
        RespondDialog(
            action = action,
            onDismiss = { respondTo = null },
            onConfirm = { text ->
                viewModel.respond(action.id, text)
                respondTo = null
            }
        )
    }

    val todo = state.actions.filter { it.status == ActionStatus.OPEN }
    val waiting = state.actions.filter { it.status == ActionStatus.RESPONDED }
    val done = state.actions.filter { it.status == ActionStatus.VERIFIED }

    val shown = when (state.filter) {
        ActionFilter.TODO -> todo.sortedBy { it.deadlineAt }
        ActionFilter.WAITING -> waiting.sortedBy { it.respondedAt }
        ActionFilter.DONE -> done.sortedByDescending { it.verifiedAt }
    }

    AppScaffold(title = "Corrective actions", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppChip(
                    label = "To do (${todo.size})",
                    selected = state.filter == ActionFilter.TODO,
                    onClick = { viewModel.setFilter(ActionFilter.TODO) }
                )
                AppChip(
                    label = "Waiting for inspector (${waiting.size})",
                    selected = state.filter == ActionFilter.WAITING,
                    onClick = { viewModel.setFilter(ActionFilter.WAITING) }
                )
                AppChip(
                    label = "Done (${done.size})",
                    selected = state.filter == ActionFilter.DONE,
                    onClick = { viewModel.setFilter(ActionFilter.DONE) }
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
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
                            message = "Loading issues..."
                        )
                    }

                    shown.isEmpty() -> {
                        EmptyView(
                            title = when (state.filter) {
                                ActionFilter.TODO -> "Nothing to fix right now"
                                ActionFilter.WAITING -> "Nothing is waiting"
                                ActionFilter.DONE -> "No fixed issues yet"
                            },
                            message = when (state.filter) {
                                ActionFilter.TODO ->
                                    "Issues found by inspectors will appear here."
                                ActionFilter.WAITING ->
                                    "Your responses wait here until the inspector checks them."
                                ActionFilter.DONE -> null
                            },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 32.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(items = shown, key = { it.id }) { action ->
                                ActionCard(
                                    action = action,
                                    busy = state.busyId == action.id,
                                    anyBusy = state.busyId != null,
                                    onRespond = { respondTo = action }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionCard(
    action: CorrectiveAction,
    busy: Boolean,
    anyBusy: Boolean,
    onRespond: () -> Unit
) {
    val overdue = action.status == ActionStatus.OPEN &&
            isOverdue(action.deadlineAt)

    AppCard(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = action.categoryTitle.ifBlank { action.category },
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            StatusChip(text = "Scored ${action.score} / 5", tone = Tone.BAD)
        }

        Text(
            text = action.issue,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = "Found by ${action.createdByName} on " +
                    formatDate(action.createdAt),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (action.status == ActionStatus.OPEN) {
            StatusChip(
                text = deadlineText(action.deadlineAt),
                tone = if (overdue) Tone.BAD else Tone.INFO
            )
        }

        if (action.inspectorNote.isNotBlank() &&
            action.status != ActionStatus.VERIFIED
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = WarningContainer
            ) {
                Text(
                    text = "Inspector says: ${action.inspectorNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarningColor,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (action.homeResponse.isNotBlank() &&
            action.status != ActionStatus.OPEN
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Your response (${formatDate(action.respondedAt)}): " +
                            action.homeResponse,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (action.status == ActionStatus.VERIFIED) {
            StatusChip(
                text = "Confirmed fixed on ${formatDate(action.verifiedAt)}",
                tone = Tone.GOOD
            )
        }

        if (action.status == ActionStatus.OPEN) {
            PrimaryButton(
                text = "Respond",
                onClick = onRespond,
                enabled = !anyBusy,
                loading = busy,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RespondDialog(
    action: CorrectiveAction,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by rememberSaveable { mutableStateOf("") }

    FormDialog(
        title = "Respond: ${action.categoryTitle}",
        confirmText = "Send response",
        onConfirm = { onConfirm(text) },
        onDismiss = onDismiss
    ) {
        Text(
            text = "Issue: ${action.issue}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AppTextField(
            value = text,
            onValueChange = { text = it.take(500) },
            label = "What did you do to fix it?",
            supportingText = "The inspector will check this on the next visit.",
            singleLine = false,
            minLines = 3,
            maxLines = 6
        )
    }
}