package com.sujoy.aashraysetuadmin.Presentation.Screens.Enquiry

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuadmin.Common.MEETING_HOURS
import com.sujoy.aashraysetuadmin.Common.formatDate
import com.sujoy.aashraysetuadmin.Common.formatDateTime
import com.sujoy.aashraysetuadmin.Common.formatFee
import com.sujoy.aashraysetuadmin.Common.formatHour
import com.sujoy.aashraysetuadmin.Common.nextDays
import com.sujoy.aashraysetuadmin.Domain.model.AdmissionEnquiry
import com.sujoy.aashraysetuadmin.Domain.model.CareNeed
import com.sujoy.aashraysetuadmin.Domain.model.EnquiryStatus
import com.sujoy.aashraysetuadmin.Presentation.ViewModel.EnquiryListViewModel
import com.sujoy.aashraysetuadmin.ui.components.AppCard
import com.sujoy.aashraysetuadmin.ui.components.AppChip
import com.sujoy.aashraysetuadmin.ui.components.AppScaffold
import com.sujoy.aashraysetuadmin.ui.components.AppTextField
import com.sujoy.aashraysetuadmin.ui.components.EmptyView
import com.sujoy.aashraysetuadmin.ui.components.ErrorView
import com.sujoy.aashraysetuadmin.ui.components.FormDialog
import com.sujoy.aashraysetuadmin.ui.components.InitialAvatar
import com.sujoy.aashraysetuadmin.ui.components.LoadingView
import com.sujoy.aashraysetuadmin.ui.components.MessageToast
import com.sujoy.aashraysetuadmin.ui.components.PrimaryButton
import com.sujoy.aashraysetuadmin.ui.components.SecondaryButton
import com.sujoy.aashraysetuadmin.ui.components.StatusChip
import com.sujoy.aashraysetuadmin.ui.components.Tone
import com.sujoy.aashraysetuadmin.ui.theme.WarningColor
import com.sujoy.aashraysetuadmin.ui.theme.WarningContainer

@Composable
fun EnquiryListScreen(
    viewModel: EnquiryListViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var scheduleFor by remember { mutableStateOf<AdmissionEnquiry?>(null) }
    var declineFor by remember { mutableStateOf<AdmissionEnquiry?>(null) }

    MessageToast(
        message = state.message,
        onShown = { viewModel.clearMessage() }
    )

    scheduleFor?.let { enquiry ->
        ScheduleDialog(
            enquiry = enquiry,
            onDismiss = { scheduleFor = null },
            onConfirm = { meetingAt, note ->
                viewModel.scheduleMeeting(enquiry.id, meetingAt, note)
                scheduleFor = null
            }
        )
    }

    declineFor?.let { enquiry ->
        DeclineDialog(
            enquiry = enquiry,
            onDismiss = { declineFor = null },
            onConfirm = { reason ->
                viewModel.decline(enquiry.id, reason)
                declineFor = null
            }
        )
    }

    val shown = state.enquiries
        .filter { (it.status in EnquiryStatus.ACTIVE) != state.showClosed }
        .let { list ->
            if (state.showClosed) {
                list.sortedByDescending { it.updatedAt }
            } else {
                list.sortedWith(
                    compareBy<AdmissionEnquiry>(
                        { it.status != EnquiryStatus.PENDING },
                        { it.createdAt }
                    )
                )
            }
        }

    val activeCount = state.enquiries.count { it.status in EnquiryStatus.ACTIVE }
    val closedCount = state.enquiries.size - activeCount

    AppScaffold(title = "Admission enquiries", onBack = onBack) { innerPadding ->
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
                    label = "Active ($activeCount)",
                    selected = !state.showClosed,
                    onClick = { viewModel.setShowClosed(false) }
                )
                AppChip(
                    label = "Closed ($closedCount)",
                    selected = state.showClosed,
                    onClick = { viewModel.setShowClosed(true) }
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
                            message = "Loading enquiries..."
                        )
                    }

                    shown.isEmpty() -> {
                        EmptyView(
                            title = if (state.showClosed) "No closed enquiries yet"
                            else "No active enquiries",
                            message = if (state.showClosed) null
                            else "New enquiries from families will appear here.",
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
                            items(items = shown, key = { it.id }) { enquiry ->
                                EnquiryCard(
                                    enquiry = enquiry,
                                    busy = state.busyId == enquiry.id,
                                    anyBusy = state.busyId != null,
                                    onCall = { dial(context, enquiry.familyPhone) },
                                    onSchedule = { scheduleFor = enquiry },
                                    onDecline = { declineFor = enquiry }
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
private fun EnquiryCard(
    enquiry: AdmissionEnquiry,
    busy: Boolean,
    anyBusy: Boolean,
    onCall: () -> Unit,
    onSchedule: () -> Unit,
    onDecline: () -> Unit
) {
    val active = enquiry.status in EnquiryStatus.ACTIVE

    AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            InitialAvatar(name = enquiry.parentName, diameter = 48.dp)

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${enquiry.parentName}, ${enquiry.parentAge}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Family: ${enquiry.familyName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusChip(
                text = EnquiryStatus.label(enquiry.status),
                tone = enquiryTone(enquiry.status)
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusChip(text = CareNeed.label(enquiry.careNeed), tone = Tone.INFO)
            StatusChip(
                text = if (enquiry.monthlyBudget > 0.0) {
                    "Budget ${formatFee(enquiry.monthlyBudget)}"
                } else {
                    "Budget not given"
                },
                tone = Tone.NEUTRAL
            )
        }

        if (enquiry.notes.isNotBlank()) {
            Text(
                text = "Notes: ${enquiry.notes}",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = "Contact: ${enquiry.familyName}, ${enquiry.familyPhone}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Sent on ${formatDate(enquiry.createdAt)}. The parent has " +
                    "agreed to this enquiry.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (enquiry.status == EnquiryStatus.MEETING_SCHEDULED) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = WarningContainer
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Meeting: ${formatDateTime(enquiry.meetingAt)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarningColor
                    )
                    if (enquiry.adminNote.isNotBlank()) {
                        Text(
                            text = "Your message: ${enquiry.adminNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningColor
                        )
                    }
                }
            }
        }

        if (enquiry.status == EnquiryStatus.DECLINED &&
            enquiry.adminNote.isNotBlank()
        ) {
            Text(
                text = "Reason given: ${enquiry.adminNote}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (active) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "Call family",
                    onClick = onCall,
                    enabled = enquiry.familyPhone.isNotBlank(),
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Decline",
                    onClick = onDecline,
                    enabled = !anyBusy,
                    modifier = Modifier.weight(1f)
                )
            }

            PrimaryButton(
                text = if (enquiry.status == EnquiryStatus.MEETING_SCHEDULED) {
                    "Change meeting"
                } else {
                    "Schedule meeting"
                },
                onClick = onSchedule,
                enabled = !anyBusy,
                loading = busy,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ScheduleDialog(
    enquiry: AdmissionEnquiry,
    onDismiss: () -> Unit,
    onConfirm: (Long, String) -> Unit
) {
    val days = remember { nextDays() }
    var dayIndex by rememberSaveable { mutableIntStateOf(1) }
    var hour by rememberSaveable { mutableIntStateOf(11) }
    var note by rememberSaveable { mutableStateOf("") }

    FormDialog(
        title = "Meeting with ${enquiry.familyName}",
        confirmText = "Schedule",
        onConfirm = {
            onConfirm(days[dayIndex].startMillis + hour * 3_600_000L, note)
        },
        onDismiss = onDismiss
    ) {
        Text(
            text = "Choose the day",
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.forEachIndexed { index, day ->
                AppChip(
                    label = day.label,
                    selected = dayIndex == index,
                    onClick = { dayIndex = index }
                )
            }
        }

        Text(
            text = "Choose the time",
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MEETING_HOURS.forEach { option ->
                AppChip(
                    label = formatHour(option),
                    selected = hour == option,
                    onClick = { hour = option }
                )
            }
        }

        AppTextField(
            value = note,
            onValueChange = { note = it.take(300) },
            label = "Message to the family (optional)",
            supportingText = "For example: please bring ID and medical papers.",
            singleLine = false,
            minLines = 2,
            maxLines = 4
        )
    }
}

@Composable
private fun DeclineDialog(
    enquiry: AdmissionEnquiry,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by rememberSaveable { mutableStateOf("") }

    FormDialog(
        title = "Decline ${enquiry.parentName}'s enquiry?",
        confirmText = "Decline",
        onConfirm = { onConfirm(reason) },
        onDismiss = onDismiss
    ) {
        Text(
            text = "The family will see your reason and can send a new " +
                    "enquiry later.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AppTextField(
            value = reason,
            onValueChange = { reason = it.take(300) },
            label = "Reason",
            supportingText = "For example: no free bed at the moment.",
            singleLine = false,
            minLines = 2,
            maxLines = 4
        )
    }
}

private fun enquiryTone(status: String): Tone = when (status) {
    EnquiryStatus.PENDING -> Tone.INFO
    EnquiryStatus.MEETING_SCHEDULED -> Tone.WARN
    EnquiryStatus.ADMITTED -> Tone.GOOD
    EnquiryStatus.DECLINED -> Tone.BAD
    else -> Tone.NEUTRAL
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