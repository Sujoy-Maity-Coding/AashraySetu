package com.sujoy.aashraysetuadmin.Presentation.Screens.Resident

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuadmin.Common.formatDateTime
import com.sujoy.aashraysetuadmin.Domain.model.CareNeed
import com.sujoy.aashraysetuadmin.Domain.model.ResidentGender
import com.sujoy.aashraysetuadmin.Domain.model.RoomGender
import com.sujoy.aashraysetuadmin.Domain.model.freeBeds
import com.sujoy.aashraysetuadmin.Presentation.ViewModel.AdmitViewModel
import com.sujoy.aashraysetuadmin.ui.components.AppCard
import com.sujoy.aashraysetuadmin.ui.components.AppChip
import com.sujoy.aashraysetuadmin.ui.components.AppScaffold
import com.sujoy.aashraysetuadmin.ui.components.AppTextField
import com.sujoy.aashraysetuadmin.ui.components.LoadingView
import com.sujoy.aashraysetuadmin.ui.components.PrimaryButton
import com.sujoy.aashraysetuadmin.ui.components.SelectRow

@Composable
fun AdmitScreen(
    viewModel: AdmitViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.saved) {
        if (state.saved) {
            Toast.makeText(
                context,
                "Resident admitted and placed in the room.",
                Toast.LENGTH_LONG
            ).show()
            onDone()
        }
    }

    val rooms = state.availableRooms()

    AppScaffold(title = "Admit resident", onBack = onBack) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                LoadingView(message = "Loading rooms and enquiries...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // ---------------- From an enquiry ----------------
                AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "From an enquiry (optional)",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (state.enquiries.isEmpty()) {
                        Text(
                            text = "No enquiries with a scheduled meeting. You " +
                                    "can still add a resident directly below.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppChip(
                                label = "None (add directly)",
                                selected = state.selectedEnquiryId == null,
                                onClick = { viewModel.selectEnquiry(null) },
                                enabled = !state.isSaving
                            )
                            state.enquiries.forEach { enquiry ->
                                AppChip(
                                    label = enquiry.parentName,
                                    selected = state.selectedEnquiryId == enquiry.id,
                                    onClick = { viewModel.selectEnquiry(enquiry.id) },
                                    enabled = !state.isSaving
                                )
                            }
                        }

                        state.enquiries
                            .firstOrNull { it.id == state.selectedEnquiryId }
                            ?.let { enquiry ->
                                Text(
                                    text = "Family: ${enquiry.familyName}, " +
                                            "${enquiry.familyPhone}. Meeting: " +
                                            formatDateTime(enquiry.meetingAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                    }
                }

                // ---------------- Resident details ----------------
                AppCard(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Resident details",
                        style = MaterialTheme.typography.titleMedium
                    )

                    AppTextField(
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        label = "Resident's name",
                        enabled = !state.isSaving
                    )

                    AppTextField(
                        value = state.age,
                        onValueChange = viewModel::onAgeChange,
                        label = "Age",
                        enabled = !state.isSaving,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    Text(
                        text = "Gender",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ResidentGender.ALL.forEach { gender ->
                            AppChip(
                                label = ResidentGender.label(gender),
                                selected = state.gender == gender,
                                onClick = { viewModel.onGenderChange(gender) },
                                enabled = !state.isSaving
                            )
                        }
                    }

                    Text(
                        text = "Care needed",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CareNeed.ALL.forEach { need ->
                            AppChip(
                                label = CareNeed.label(need),
                                selected = state.careNeed == need,
                                onClick = { viewModel.onCareNeedChange(need) },
                                enabled = !state.isSaving
                            )
                        }
                    }

                    AppTextField(
                        value = state.notes,
                        onValueChange = viewModel::onNotesChange,
                        label = "Health notes (optional)",
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4,
                        enabled = !state.isSaving
                    )
                }

                // ---------------- Room ----------------
                AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Room",
                        style = MaterialTheme.typography.titleMedium
                    )

                    when {
                        state.gender.isBlank() ->
                            Text(
                                text = "Select the gender first to see matching rooms.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                        rooms.isEmpty() ->
                            Text(
                                text = "No free room matches. Ask the super admin " +
                                        "to add rooms, or discharge a resident to " +
                                        "free a bed.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )

                        else ->
                            rooms.forEach { room ->
                                SelectRow(
                                    title = "Room ${room.roomNumber}",
                                    subtitle = "Floor ${room.floor}, " +
                                            "${room.freeBeds()} of ${room.capacity} " +
                                            "beds free, ${RoomGender.label(room.gender)}",
                                    selected = state.roomId == room.id,
                                    multi = false,
                                    enabled = !state.isSaving,
                                    onClick = { viewModel.onRoomChange(room.id) }
                                )
                            }
                    }
                }

                if (state.error.isNotBlank()) {
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                PrimaryButton(
                    text = "Admit and place in room",
                    onClick = viewModel::save,
                    loading = state.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                )
            }
        }
    }
}