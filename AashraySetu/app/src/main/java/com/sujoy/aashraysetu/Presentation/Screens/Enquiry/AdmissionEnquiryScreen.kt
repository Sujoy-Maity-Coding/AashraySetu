package com.sujoy.aashraysetu.Presentation.Screens.Enquiry

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetu.Domain.model.CareNeed
import com.sujoy.aashraysetu.Presentation.ViewModel.AdmissionEnquiryViewModel
import com.sujoy.aashraysetu.ui.components.AppCard
import com.sujoy.aashraysetu.ui.components.AppChip
import com.sujoy.aashraysetu.ui.components.AppScaffold
import com.sujoy.aashraysetu.ui.components.AppTextField
import com.sujoy.aashraysetu.ui.components.PrimaryButton
import com.sujoy.aashraysetu.ui.components.StatusChip
import com.sujoy.aashraysetu.ui.components.Tone

@Composable
fun AdmissionEnquiryScreen(
    viewModel: AdmissionEnquiryViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onSubmitted: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.submitted) {
        if (state.submitted) {
            Toast.makeText(
                context,
                "Enquiry sent. The home will contact you.",
                Toast.LENGTH_LONG
            ).show()
            onSubmitted()
        }
    }

    AppScaffold(title = "Admission enquiry", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Home and steps
            AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = state.careHome?.name ?: "Loading home...",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "This is an enquiry, not a booking. The home will " +
                            "contact you, meet your parent, and confirm " +
                            "admission. Papers are completed at the home.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusChip(text = "1. Send enquiry", tone = Tone.INFO)
                    StatusChip(text = "2. Meeting at the home", tone = Tone.NEUTRAL)
                    StatusChip(text = "3. Admission", tone = Tone.NEUTRAL)
                }
            }

            // Form
            AppCard(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "About your parent",
                    style = MaterialTheme.typography.titleMedium
                )

                AppTextField(
                    value = state.parentName,
                    onValueChange = viewModel::onParentNameChange,
                    label = "Parent's name",
                    enabled = !state.isSubmitting
                )

                AppTextField(
                    value = state.parentAge,
                    onValueChange = viewModel::onParentAgeChange,
                    label = "Parent's age",
                    enabled = !state.isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                Text(
                    text = "Care needed",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CareNeed.ALL.forEach { need ->
                        AppChip(
                            label = CareNeed.label(need),
                            selected = state.careNeed == need,
                            onClick = { viewModel.onCareNeedChange(need) },
                            enabled = !state.isSubmitting
                        )
                    }
                }

                Text(
                    text = careNeedHint(state.careNeed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AppTextField(
                    value = state.monthlyBudget,
                    onValueChange = viewModel::onBudgetChange,
                    label = "Monthly budget (optional)",
                    prefix = "₹ ",
                    supportingText = "How much you can pay per month. " +
                            "Leave empty if you are not sure.",
                    enabled = !state.isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                AppTextField(
                    value = state.notes,
                    onValueChange = viewModel::onNotesChange,
                    label = "Health details or notes (optional)",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 5,
                    enabled = !state.isSubmitting
                )
            }

            // Consent
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(enabled = !state.isSubmitting) {
                        viewModel.onConsentChange(!state.consent)
                    },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = state.consent,
                        onCheckedChange = null,
                        enabled = !state.isSubmitting
                    )
                    Text(
                        text = "My parent knows about this enquiry and agrees to it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(start = 8.dp)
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
                text = "Send enquiry",
                onClick = viewModel::submit,
                loading = state.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            )
        }
    }
}

private fun careNeedHint(value: String): String = when (value) {
    CareNeed.INDEPENDENT -> "Can manage daily tasks without help."
    CareNeed.DAILY_HELP -> "Needs help with bathing, meals or moving around."
    CareNeed.MEDICAL_CARE -> "Needs regular nursing or medical attention."
    else -> ""
}