package com.sujoy.aashraysetusuperadmin.Presentation.Screens.CareHome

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
import androidx.compose.material3.Switch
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
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeType
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.CareHomeFormViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppChip
import com.sujoy.aashraysetusuperadmin.ui.components.AppScaffold
import com.sujoy.aashraysetusuperadmin.ui.components.AppTextField
import com.sujoy.aashraysetusuperadmin.ui.components.LoadingView
import com.sujoy.aashraysetusuperadmin.ui.components.PrimaryButton

@Composable
fun CareHomeFormScreen(
    viewModel: CareHomeFormViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val form = state.form

    LaunchedEffect(state.saved) {
        if (state.saved) {
            Toast.makeText(context, "Care home saved.", Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    AppScaffold(
        title = if (state.isEdit) "Edit care home" else "Add care home",
        onBack = onBack
    ) { innerPadding ->
        if (state.isLoadingHome) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                LoadingView(message = "Loading home...")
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
                    Text(
                        text = "Basic details",
                        style = MaterialTheme.typography.titleMedium
                    )

                    AppTextField(
                        value = form.name,
                        onValueChange = { value ->
                            viewModel.onFormChange { it.copy(name = value) }
                        },
                        label = "Home name",
                        enabled = !state.isSaving
                    )

                    Text(
                        text = "Type",
                        style = MaterialTheme.typography.labelLarge
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HomeType.ALL.forEach { type ->
                            AppChip(
                                label = HomeType.label(type),
                                selected = form.type == type,
                                onClick = {
                                    viewModel.onFormChange { it.copy(type = type) }
                                },
                                enabled = !state.isSaving
                            )
                        }
                    }

                    AppTextField(
                        value = form.address,
                        onValueChange = { value ->
                            viewModel.onFormChange { it.copy(address = value) }
                        },
                        label = "Full address",
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4,
                        enabled = !state.isSaving
                    )

                    AppTextField(
                        value = form.phone,
                        onValueChange = { value ->
                            viewModel.onFormChange { it.copy(phone = value) }
                        },
                        label = "Phone number",
                        enabled = !state.isSaving,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        )
                    )
                }

                AppCard(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Location",
                        style = MaterialTheme.typography.titleMedium
                    )

                    AppTextField(
                        value = form.location,
                        onValueChange = { value ->
                            viewModel.onFormChange { it.copy(location = value) }
                        },
                        label = "Latitude, longitude",
                        supportingText = "In Google Maps, long-press the main " +
                                "gate of the home, copy the numbers at the top " +
                                "and paste them here.",
                        enabled = !state.isSaving
                    )
                }

                AppCard(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Fee and facilities",
                        style = MaterialTheme.typography.titleMedium
                    )

                    AppTextField(
                        value = form.monthlyFee,
                        onValueChange = { value ->
                            viewModel.onFormChange {
                                it.copy(monthlyFee = value.filter { c -> c.isDigit() }.take(7))
                            }
                        },
                        label = "Monthly fee (empty = free)",
                        prefix = "₹ ",
                        enabled = !state.isSaving,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    AppTextField(
                        value = form.facilities,
                        onValueChange = { value ->
                            viewModel.onFormChange { it.copy(facilities = value) }
                        },
                        label = "Facilities",
                        supportingText = "Separate with commas, for example: " +
                                "Meals, Yoga, Medical Care",
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4,
                        enabled = !state.isSaving
                    )
                }

                AppCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Verified",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Approved by you. Families see the " +
                                        "Verified badge.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = form.verified,
                            onCheckedChange = { value ->
                                viewModel.onFormChange { it.copy(verified = value) }
                            },
                            enabled = !state.isSaving
                        )
                    }
                }

                Text(
                    text = "Beds are set up from rooms, and scores come from " +
                            "inspections and reviews. They cannot be edited here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (state.error.isNotBlank()) {
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                PrimaryButton(
                    text = if (state.isEdit) "Save changes" else "Add home",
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