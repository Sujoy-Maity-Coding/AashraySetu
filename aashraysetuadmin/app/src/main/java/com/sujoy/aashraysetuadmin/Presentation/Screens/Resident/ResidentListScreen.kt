package com.sujoy.aashraysetuadmin.Presentation.Screens.Resident

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuadmin.Common.formatDate
import com.sujoy.aashraysetuadmin.Domain.model.CareNeed
import com.sujoy.aashraysetuadmin.Domain.model.Resident
import com.sujoy.aashraysetuadmin.Domain.model.ResidentGender
import com.sujoy.aashraysetuadmin.Domain.model.ResidentStatus
import com.sujoy.aashraysetuadmin.Presentation.ViewModel.ResidentListViewModel
import com.sujoy.aashraysetuadmin.ui.components.AppCard
import com.sujoy.aashraysetuadmin.ui.components.AppChip
import com.sujoy.aashraysetuadmin.ui.components.AppFab
import com.sujoy.aashraysetuadmin.ui.components.AppScaffold
import com.sujoy.aashraysetuadmin.ui.components.AppTextField
import com.sujoy.aashraysetuadmin.ui.components.EmptyView
import com.sujoy.aashraysetuadmin.ui.components.ErrorView
import com.sujoy.aashraysetuadmin.ui.components.FormDialog
import com.sujoy.aashraysetuadmin.ui.components.InitialAvatar
import com.sujoy.aashraysetuadmin.ui.components.LoadingView
import com.sujoy.aashraysetuadmin.ui.components.MessageToast
import com.sujoy.aashraysetuadmin.ui.components.SecondaryButton
import com.sujoy.aashraysetuadmin.ui.components.StatusChip
import com.sujoy.aashraysetuadmin.ui.components.Tone

@Composable
fun ResidentListScreen(
    viewModel: ResidentListViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onAdmit: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var dischargeFor by remember { mutableStateOf<Resident?>(null) }

    MessageToast(
        message = state.message,
        onShown = { viewModel.clearMessage() }
    )

    dischargeFor?.let { resident ->
        DischargeDialog(
            resident = resident,
            onDismiss = { dischargeFor = null },
            onConfirm = { note ->
                viewModel.discharge(resident.id, note)
                dischargeFor = null
            }
        )
    }

    val activeCount = state.residents.count { it.status == ResidentStatus.ACTIVE }
    val leftCount = state.residents.size - activeCount

    val shown = state.residents
        .filter { (it.status == ResidentStatus.ACTIVE) != state.showDischarged }
        .let { list ->
            if (state.showDischarged) {
                list.sortedByDescending { it.dischargedAt }
            } else {
                list
            }
        }

    AppScaffold(
        title = "Residents",
        onBack = onBack,
        floatingActionButton = { AppFab(text = "Admit resident", onClick = onAdmit) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppChip(
                    label = "Living here ($activeCount)",
                    selected = !state.showDischarged,
                    onClick = { viewModel.setShowDischarged(false) }
                )
                AppChip(
                    label = "Left ($leftCount)",
                    selected = state.showDischarged,
                    onClick = { viewModel.setShowDischarged(true) }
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
                            message = "Loading residents..."
                        )
                    }

                    shown.isEmpty() -> {
                        EmptyView(
                            title = if (state.showDischarged) "Nobody has left yet"
                            else "No residents yet",
                            message = if (state.showDischarged) null
                            else "Tap Admit resident to place someone in a room.",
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
                                bottom = 100.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(items = shown, key = { it.id }) { resident ->
                                ResidentCard(
                                    resident = resident,
                                    busy = state.busyId == resident.id,
                                    anyBusy = state.busyId != null,
                                    onCall = { dial(context, resident.familyPhone) },
                                    onDischarge = { dischargeFor = resident }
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
private fun ResidentCard(
    resident: Resident,
    busy: Boolean,
    anyBusy: Boolean,
    onCall: () -> Unit,
    onDischarge: () -> Unit
) {
    val active = resident.status == ResidentStatus.ACTIVE

    AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            InitialAvatar(name = resident.name, diameter = 48.dp)

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${resident.name}, ${resident.age}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${ResidentGender.label(resident.gender)}, " +
                            CareNeed.label(resident.careNeed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusChip(text = "Room ${resident.roomId}", tone = Tone.INFO)
        }

        Text(
            text = "Admitted on ${formatDate(resident.admittedAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (resident.familyName.isNotBlank()) {
            Text(
                text = "Family: ${resident.familyName}, ${resident.familyPhone}",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Text(
                text = "No family contact linked.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (resident.notes.isNotBlank()) {
            Text(
                text = "Notes: ${resident.notes}",
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (!active) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Text(
                    text = "Left on ${formatDate(resident.dischargedAt)}: " +
                            resident.dischargeNote,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (active) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "Call family",
                    onClick = onCall,
                    enabled = resident.familyPhone.isNotBlank(),
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = if (busy) "Please wait..." else "Discharge",
                    onClick = onDischarge,
                    enabled = !anyBusy,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DischargeDialog(
    resident: Resident,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by rememberSaveable { mutableStateOf("") }

    FormDialog(
        title = "Discharge ${resident.name}?",
        confirmText = "Discharge",
        onConfirm = { onConfirm(note) },
        onDismiss = onDismiss
    ) {
        Text(
            text = "The bed in room ${resident.roomId} becomes free again. " +
                    "The record is kept under Left.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AppTextField(
            value = note,
            onValueChange = { note = it.take(300) },
            label = "Reason for leaving",
            supportingText = "For example: went home with family.",
            singleLine = false,
            minLines = 2,
            maxLines = 4
        )
    }
}

private fun dial(context: Context, phone: String) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}"))
        )
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No phone app found.", Toast.LENGTH_SHORT).show()
    }
}