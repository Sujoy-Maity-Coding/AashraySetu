package com.sujoy.aashraysetusuperadmin.Presentation.Screens.CareHome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetusuperadmin.Common.formatFee
import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeType
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.CareHomeListViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppFab
import com.sujoy.aashraysetusuperadmin.ui.components.AppScaffold
import com.sujoy.aashraysetusuperadmin.ui.components.EmptyView
import com.sujoy.aashraysetusuperadmin.ui.components.ErrorView
import com.sujoy.aashraysetusuperadmin.ui.components.InitialAvatar
import com.sujoy.aashraysetusuperadmin.ui.components.LoadingView
import com.sujoy.aashraysetusuperadmin.ui.components.PrimaryButton
import com.sujoy.aashraysetusuperadmin.ui.components.SecondaryButton
import com.sujoy.aashraysetusuperadmin.ui.components.StatusChip
import com.sujoy.aashraysetusuperadmin.ui.components.Tone
import java.util.Locale

@Composable
fun CareHomeListScreen(
    viewModel: CareHomeListViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onRooms: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AppScaffold(
        title = "Care homes (${state.homes.size})",
        onBack = onBack,
        floatingActionButton = { AppFab(text = "Add home", onClick = onAdd) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading && state.homes.isEmpty() -> {
                    LoadingView(
                        modifier = Modifier.align(Alignment.Center),
                        message = "Loading care homes..."
                    )
                }

                state.error.isNotBlank() -> {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.load() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.homes.isEmpty() -> {
                    EmptyView(
                        title = "No care homes yet",
                        message = "Tap Add home to create the first one.",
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
                        items(items = state.homes, key = { it.id }) { home ->
                            HomeCard(
                                home = home,
                                onEdit = { onEdit(home.id) },
                                onRooms = { onRooms(home.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeCard(
    home: CareHome,
    onEdit: () -> Unit,
    onRooms: () -> Unit
) {
    AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            InitialAvatar(name = home.name, diameter = 48.dp)

            Spacer(Modifier.width(12.dp))

            androidx.compose.foundation.layout.Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = home.name.ifBlank { "Unnamed home" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${HomeType.label(home.type)}, ${home.address}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Phone: ${home.phone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusChip(
                text = if (home.verified) "Verified" else "Not verified",
                tone = if (home.verified) Tone.GOOD else Tone.BAD
            )
            StatusChip(text = formatFee(home.monthlyFee), tone = Tone.INFO)
            StatusChip(
                text = "${home.availableBeds} free of ${home.totalBeds} beds",
                tone = when {
                    home.totalBeds <= 0 -> Tone.WARN
                    home.availableBeds > 0 -> Tone.GOOD
                    else -> Tone.BAD
                }
            )
            StatusChip(
                text = if (home.trustScore <= 0.0) "Not rated yet"
                else "Trust ${String.format(Locale.US, "%.1f", home.trustScore)} / 5",
                tone = Tone.NEUTRAL
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(
                text = "Edit",
                onClick = onEdit,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                text = "Rooms and beds",
                onClick = onRooms,
                modifier = Modifier.weight(1f)
            )
        }
    }
}