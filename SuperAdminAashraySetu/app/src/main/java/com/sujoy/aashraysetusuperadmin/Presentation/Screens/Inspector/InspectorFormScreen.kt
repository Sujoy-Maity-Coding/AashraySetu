package com.sujoy.aashraysetusuperadmin.Presentation.Screens.Inspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.InspectorFormViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppScaffold
import com.sujoy.aashraysetusuperadmin.ui.components.AppTextField
import com.sujoy.aashraysetusuperadmin.ui.components.CredentialsDialog
import com.sujoy.aashraysetusuperadmin.ui.components.PrimaryButton

@Composable
fun InspectorFormScreen(
    viewModel: InspectorFormViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    state.created?.let { created ->
        CredentialsDialog(
            title = "Inspector account created",
            email = created.email,
            password = created.password,
            extraLabel = "Homes",
            extraValue = created.homeNames.joinToString(", "),
            onDone = onDone
        )
    }

    AppScaffold(title = "Add inspector", onBack = onBack) { innerPadding ->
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
                    text = "Account details",
                    style = MaterialTheme.typography.titleMedium
                )

                AppTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = "Inspector's full name",
                    enabled = !state.isSaving
                )

                AppTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Email (used to log in)",
                    enabled = !state.isSaving,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                AppTextField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = "Temporary password",
                    enabled = !state.isSaving,
                    supportingText = "At least 8 characters. Tap Generate for " +
                            "a strong one.",
                    trailing = {
                        TextButton(
                            onClick = viewModel::onGeneratePassword,
                            enabled = !state.isSaving
                        ) {
                            Text("Generate")
                        }
                    }
                )
            }

            AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Homes this inspector will cover " +
                            "(${state.selectedHomeIds.size} selected)",
                    style = MaterialTheme.typography.titleMedium
                )

                HomeCheckList(
                    homes = state.homes,
                    selected = state.selectedHomeIds,
                    enabled = !state.isSaving,
                    onToggle = viewModel::onHomeToggled
                )
            }

            if (state.error.isNotBlank()) {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            PrimaryButton(
                text = "Create account",
                onClick = viewModel::save,
                loading = state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            )
        }
    }
}