package com.sujoy.aashraysetusuperadmin.Presentation.Screens.HomeAdmin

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.HomeAdminListViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppFab
import com.sujoy.aashraysetusuperadmin.ui.components.AppScaffold
import com.sujoy.aashraysetusuperadmin.ui.components.ConfirmDialog
import com.sujoy.aashraysetusuperadmin.ui.components.EmptyView
import com.sujoy.aashraysetusuperadmin.ui.components.ErrorView
import com.sujoy.aashraysetusuperadmin.ui.components.InitialAvatar
import com.sujoy.aashraysetusuperadmin.ui.components.LoadingView
import com.sujoy.aashraysetusuperadmin.ui.components.MessageToast
import com.sujoy.aashraysetusuperadmin.ui.components.SecondaryButton
import com.sujoy.aashraysetusuperadmin.ui.components.StatusChip
import com.sujoy.aashraysetusuperadmin.ui.components.Tone

@Composable
fun HomeAdminListScreen(
    viewModel: HomeAdminListViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onAdd: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmFor by remember { mutableStateOf<StaffUser?>(null) }

    MessageToast(
        message = state.actionMessage,
        onShown = { viewModel.clearMessage() }
    )

    confirmFor?.let { admin ->
        ConfirmDialog(
            title = if (admin.active) "Disable account?" else "Enable account?",
            message = if (admin.active) {
                "${admin.name} will be signed out and will not be able to " +
                        "log in until you enable the account again."
            } else {
                "${admin.name} will be able to log in again."
            },
            confirmText = if (admin.active) "Disable" else "Enable",
            destructive = admin.active,
            onConfirm = {
                viewModel.setActive(admin.uid, !admin.active)
                confirmFor = null
            },
            onDismiss = { confirmFor = null }
        )
    }

    AppScaffold(
        title = "Home admins (${state.admins.size})",
        onBack = onBack,
        floatingActionButton = { AppFab(text = "Add admin", onClick = onAdd) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading && state.admins.isEmpty() -> {
                    LoadingView(
                        modifier = Modifier.align(Alignment.Center),
                        message = "Loading home admins..."
                    )
                }

                state.error.isNotBlank() -> {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.load() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.admins.isEmpty() -> {
                    EmptyView(
                        title = "No home admins yet",
                        message = "Tap Add admin to create the first account.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = state.admins, key = { it.uid }) { admin ->
                            AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    InitialAvatar(name = admin.name, diameter = 48.dp)

                                    Spacer(Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = admin.name.ifBlank { "Unnamed" },
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = admin.email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    StatusChip(
                                        text = if (admin.active) "Active" else "Disabled",
                                        tone = if (admin.active) Tone.GOOD else Tone.BAD
                                    )
                                }

                                StatusChip(
                                    text = "Home: " + (state.homeNames[admin.careHomeId]
                                        ?: "Unknown home"),
                                    tone = Tone.INFO
                                )

                                SecondaryButton(
                                    text = when {
                                        state.busyUid == admin.uid -> "Please wait..."
                                        admin.active -> "Disable account"
                                        else -> "Enable account"
                                    },
                                    onClick = { confirmFor = admin },
                                    enabled = state.busyUid == null,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}