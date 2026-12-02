package com.sujoy.aashraysetusuperadmin.Presentation.Screens.HomeAdmin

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
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.HomeAdminFormViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppScaffold
import com.sujoy.aashraysetusuperadmin.ui.components.AppTextField
import com.sujoy.aashraysetusuperadmin.ui.components.CredentialsDialog
import com.sujoy.aashraysetusuperadmin.ui.components.PrimaryButton
import com.sujoy.aashraysetusuperadmin.ui.components.SelectRow

@Composable
fun HomeAdminFormScreen(
    viewModel: HomeAdminFormViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    state.created?.let { created ->
        CredentialsDialog(
            title = "Home admin account created",
            email = created.email,
            password = created.password,
            extraLabel = "Home",
            extraValue = created.homeName,
            onDone = onDone
        )
    }

    AppScaffold(title = "Add home admin", onBack = onBack) { innerPadding ->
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
                    label = "Admin's full name",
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
                    text = "Care home this admin will manage",
                    style = MaterialTheme.typography.titleMedium
                )

                if (state.homes.isEmpty()) {
                    Text(
                        text = "No care homes yet. Add a home first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                state.homes.forEach { home ->
                    SelectRow(
                        title = home.name.ifBlank { "Unnamed home" },
                        subtitle = home.address,
                        selected = state.careHomeId == home.id,
                        multi = false,
                        enabled = !state.isSaving,
                        onClick = { viewModel.onHomeSelected(home.id) }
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