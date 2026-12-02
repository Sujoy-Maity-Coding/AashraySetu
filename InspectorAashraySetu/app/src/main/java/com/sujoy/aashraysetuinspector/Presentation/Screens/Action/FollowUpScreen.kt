package com.sujoy.aashraysetuinspector.Presentation.Screens.Action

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuinspector.Common.deadlineText
import com.sujoy.aashraysetuinspector.Common.formatDate
import com.sujoy.aashraysetuinspector.Common.isOverdue
import com.sujoy.aashraysetuinspector.Domain.model.ActionStatus
import com.sujoy.aashraysetuinspector.Domain.model.CorrectiveAction
import com.sujoy.aashraysetuinspector.Presentation.State.Action.FollowUpFilter
import com.sujoy.aashraysetuinspector.Presentation.ViewModel.FollowUpViewModel
import com.sujoy.aashraysetuinspector.ui.components.AppCard
import com.sujoy.aashraysetuinspector.ui.components.AppChip
import com.sujoy.aashraysetuinspector.ui.components.AppScaffold
import com.sujoy.aashraysetuinspector.ui.components.AppTextField
import com.sujoy.aashraysetuinspector.ui.components.EmptyView
import com.sujoy.aashraysetuinspector.ui.components.ErrorView
import com.sujoy.aashraysetuinspector.ui.components.FormDialog
import com.sujoy.aashraysetuinspector.ui.components.LoadingView
import com.sujoy.aashraysetuinspector.ui.components.MessageToast
import com.sujoy.aashraysetuinspector.ui.components.PrimaryButton
import com.sujoy.aashraysetuinspector.ui.components.SecondaryButton
import com.sujoy.aashraysetuinspector.ui.components.StatusChip
import com.sujoy.aashraysetuinspector.ui.components.Tone
import com.sujoy.aashraysetuinspector.ui.theme.WarningColor
import com.sujoy.aashraysetuinspector.ui.theme.WarningContainer

@Composable
fun FollowUpScreen(
    viewModel: FollowUpViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var confirmFor by remember { mutableStateOf<CorrectiveAction?>(null) }
    var sendBackFor by remember { mutableStateOf<CorrectiveAction?>(null) }

    MessageToast(
        message = state.message,
        onShown = { viewModel.clearMessage() }
    )

    confirmFor?.let { action ->
        VerifyDialog(
            action = action,
            onDismiss = { confirmFor = null },
            onConfirm = { note ->
                viewModel.verify(action.id, note)
                confirmFor = null
            }
        )
    }

    sendBackFor?.let { action ->
        SendBackDialog(
            action = action,
            onDismiss = { sendBackFor = null },
            onConfirm = { note, days ->
                viewModel.sendBack(action.id, note, days)
                sendBackFor = null
            }
        )
    }

    val toVerify = state.actions.filter { it.status == ActionStatus.RESPONDED }
    val open = state.actions.filter { it.status == ActionStatus.OPEN }
    val done = state.actions.filter { it.status == ActionStatus.VERIFIED }

    val shown = when (state.filter) {
        FollowUpFilter.TO_VERIFY -> toVerify.sortedBy { it.respondedAt }
        FollowUpFilter.OPEN -> open.sortedBy { it.deadlineAt }
        FollowUpFilter.DONE -> done.sortedByDescending { it.verifiedAt }
    }

    AppScaffold(title = "Follow-ups", onBack = onBack) { innerPadding ->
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
                    label = "To verify (${toVerify.size})",
                    selected = state.filter == FollowUpFilter.TO_VERIFY,
                    onClick = { viewModel.setFilter(FollowUpFilter.TO_VERIFY) }
                )
                AppChip(
                    label = "Open (${open.size})",
                    selected = state.filter == FollowUpFilter.OPEN,
                    onClick = { viewModel.setFilter(FollowUpFilter.OPEN) }
                )
                AppChip(
                    label = "Done (${done.size})",
                    selected = state.filter == FollowUpFilter.DONE,
                    onClick = { viewModel.setFilter(FollowUpFilter.DONE) }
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
                            message = "Loading follow-ups..."
                        )
                    }

                    shown.isEmpty() -> {
                        EmptyView(
                            title = when (state.filter) {
                                FollowUpFilter.TO_VERIFY -> "Nothing to verify"
                                FollowUpFilter.OPEN -> "No open issues"
                                FollowUpFilter.DONE -> "No confirmed fixes yet"
                            },
                            message = when (state.filter) {
                                FollowUpFilter.TO_VERIFY ->
                                    "No fixes are waiting for your check."
                                FollowUpFilter.OPEN ->
                                    "Issues you find stay here until the home responds."
                                FollowUpFilter.DONE -> null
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
                                    onConfirm = { confirmFor = action },
                                    onSendBack = { sendBackFor = action }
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
    onConfirm: () -> Unit,
    onSendBack: () -> Unit
) {
    val overdue = action.status == ActionStatus.OPEN &&
            isOverdue(action.deadlineAt)

    AppCard(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = action.careHomeName.ifBlank { "Care home" },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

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
            text = "Issue: ${action.issue}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Found on ${formatDate(action.createdAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (action.status == ActionStatus.OPEN) {
            StatusChip(
                text = deadlineText(action.deadlineAt),
                tone = if (overdue) Tone.BAD else Tone.INFO
            )

            if (action.inspectorNote.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = WarningContainer
                ) {
                    Text(
                        text = "Your earlier note: ${action.inspectorNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarningColor,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Text(
                text = "Waiting for the home admin to respond.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (action.status == ActionStatus.RESPONDED ||
            action.status == ActionStatus.VERIFIED
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Home admin (${formatDate(action.respondedAt)}): " +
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

            if (action.inspectorNote.isNotBlank()) {
                Text(
                    text = "Your note: ${action.inspectorNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (action.status == ActionStatus.RESPONDED) {
            Text(
                text = "Check this at the home before you confirm.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "Send back",
                    onClick = onSendBack,
                    enabled = !anyBusy,
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = "Confirm fixed",
                    onClick = onConfirm,
                    enabled = !anyBusy,
                    loading = busy,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun VerifyDialog(
    action: CorrectiveAction,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by rememberSaveable { mutableStateOf("") }

    FormDialog(
        title = "Confirm: ${action.categoryTitle}",
        confirmText = "Confirm fixed",
        onConfirm = { onConfirm(note) },
        onDismiss = onDismiss
    ) {
        Text(
            text = "Confirm only if you have seen at the home that the " +
                    "problem is fixed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AppTextField(
            value = note,
            onValueChange = { note = it.take(300) },
            label = "Note (optional)",
            singleLine = false,
            minLines = 2,
            maxLines = 4
        )
    }
}

@Composable
private fun SendBackDialog(
    action: CorrectiveAction,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var note by rememberSaveable { mutableStateOf("") }
    var days by rememberSaveable { mutableIntStateOf(7) }

    FormDialog(
        title = "Send back: ${action.categoryTitle}",
        confirmText = "Send back",
        onConfirm = { onConfirm(note, days) },
        onDismiss = onDismiss
    ) {
        AppTextField(
            value = note,
            onValueChange = { note = it.take(300) },
            label = "What is still wrong? (required)",
            singleLine = false,
            minLines = 2,
            maxLines = 4
        )

        Text(
            text = "New deadline",
            style = MaterialTheme.typography.labelLarge
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3, 7, 14).forEach { option ->
                AppChip(
                    label = "$option days",
                    selected = days == option,
                    onClick = { days = option }
                )
            }
        }
    }
}