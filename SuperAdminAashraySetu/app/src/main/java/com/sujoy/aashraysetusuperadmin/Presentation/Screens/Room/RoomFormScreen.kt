package com.sujoy.aashraysetusuperadmin.Presentation.Screens.Room

import android.widget.Toast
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
import androidx.compose.material3.Surface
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
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomGender
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.RoomFormViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppChip
import com.sujoy.aashraysetusuperadmin.ui.components.AppScaffold
import com.sujoy.aashraysetusuperadmin.ui.components.AppTextField
import com.sujoy.aashraysetusuperadmin.ui.components.LoadingView
import com.sujoy.aashraysetusuperadmin.ui.components.PrimaryButton

@Composable
fun RoomFormScreen(
    viewModel: RoomFormViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val form = state.form

    LaunchedEffect(state.saved) {
        if (state.saved) {
            Toast.makeText(context, "Saved.", Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    val countInt = form.count.toIntOrNull() ?: 0
    val capacityInt = form.capacity.toIntOrNull() ?: 0
    val startNumber = form.roomNumber.toIntOrNull()

    val preview: String? = when {
        state.isEdit -> null
        form.roomNumber.isBlank() || countInt < 1 || capacityInt < 1 -> null
        countInt == 1 ->
            "Creates room ${form.roomNumber} with $capacityInt beds."
        startNumber != null ->
            "Creates rooms $startNumber to ${startNumber + countInt - 1} " +
                    "with ${countInt * capacityInt} beds in total."
        else ->
            "To add several rooms, the first room number must be a number " +
                    "such as 101."
    }

    AppScaffold(
        title = if (state.isEdit) "Edit room" else "Add rooms",
        onBack = onBack
    ) { innerPadding ->
        if (state.isLoadingRoom) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                LoadingView(message = "Loading room...")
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
                AppCard(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (state.isEdit) {
                        Text(
                            text = "Room ${form.roomNumber}",
                            style = MaterialTheme.typography.titleLarge
                        )
                    } else {
                        AppTextField(
                            value = form.roomNumber,
                            onValueChange = { value ->
                                viewModel.onFormChange {
                                    it.copy(roomNumber = value.take(10))
                                }
                            },
                            label = "First room number",
                            supportingText = "For example 101. To add several " +
                                    "rooms use a number.",
                            enabled = !state.isSaving
                        )

                        AppTextField(
                            value = form.count,
                            onValueChange = { value ->
                                viewModel.onFormChange {
                                    it.copy(count = value.filter { c -> c.isDigit() }.take(2))
                                }
                            },
                            label = "Number of rooms",
                            supportingText = "Rooms are numbered one after " +
                                    "another (101, 102, 103...).",
                            enabled = !state.isSaving,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            )
                        )
                    }

                    AppTextField(
                        value = form.floor,
                        onValueChange = { value ->
                            viewModel.onFormChange {
                                it.copy(floor = value.filter { c -> c.isDigit() }.take(2))
                            }
                        },
                        label = "Floor (0 = ground floor)",
                        enabled = !state.isSaving,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    AppTextField(
                        value = form.capacity,
                        onValueChange = { value ->
                            viewModel.onFormChange {
                                it.copy(capacity = value.filter { c -> c.isDigit() }.take(2))
                            }
                        },
                        label = "Beds per room (1 to 10)",
                        enabled = !state.isSaving,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    Text(
                        text = "Room is for",
                        style = MaterialTheme.typography.labelLarge
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoomGender.ALL.forEach { gender ->
                            AppChip(
                                label = RoomGender.label(gender),
                                selected = form.gender == gender,
                                onClick = {
                                    viewModel.onFormChange { it.copy(gender = gender) }
                                },
                                enabled = !state.isSaving
                            )
                        }
                    }
                }

                if (preview != null) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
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
                    text = if (state.isEdit) "Save changes" else "Add rooms",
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