package com.sujoy.aashraysetusuperadmin.Presentation.Screens.Room

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetusuperadmin.Domain.model.Room
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomGender
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.RoomListViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppFab
import com.sujoy.aashraysetusuperadmin.ui.components.AppScaffold
import com.sujoy.aashraysetusuperadmin.ui.components.ConfirmDialog
import com.sujoy.aashraysetusuperadmin.ui.components.ErrorView
import com.sujoy.aashraysetusuperadmin.ui.components.LoadingView
import com.sujoy.aashraysetusuperadmin.ui.components.MessageToast
import com.sujoy.aashraysetusuperadmin.ui.components.SecondaryButton
import com.sujoy.aashraysetusuperadmin.ui.components.StatTile
import com.sujoy.aashraysetusuperadmin.ui.components.StatusChip
import com.sujoy.aashraysetusuperadmin.ui.components.Tone

@Composable
fun RoomListScreen(
    viewModel: RoomListViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf<Room?>(null) }

    MessageToast(
        message = state.message,
        onShown = { viewModel.clearMessage() }
    )

    confirmDelete?.let { room ->
        ConfirmDialog(
            title = "Delete room ${room.roomNumber}?",
            message = "The ${room.capacity} beds of this room will be removed " +
                    "from the home's total.",
            confirmText = "Delete",
            destructive = true,
            onConfirm = {
                viewModel.deleteRoom(room.id)
                confirmDelete = null
            },
            onDismiss = { confirmDelete = null }
        )
    }

    val totalBeds = state.rooms.sumOf { it.capacity }
    val occupied = state.rooms.sumOf { it.occupied }
    val freeBeds = state.rooms.sumOf { (it.capacity - it.occupied).coerceAtLeast(0) }

    AppScaffold(
        title = if (state.homeName.isBlank()) "Rooms" else "Rooms: ${state.homeName}",
        onBack = onBack,
        floatingActionButton = { AppFab(text = "Add rooms", onClick = onAdd) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading && state.rooms.isEmpty() -> {
                    LoadingView(
                        modifier = Modifier.align(Alignment.Center),
                        message = "Loading rooms..."
                    )
                }

                state.error.isNotBlank() -> {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.load() },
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
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    StatTile(
                                        value = "${state.rooms.size}",
                                        label = "Rooms",
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatTile(
                                        value = "$totalBeds",
                                        label = "Total beds",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    StatTile(
                                        value = "$occupied",
                                        label = "Occupied",
                                        modifier = Modifier.weight(1f),
                                        tone = Tone.WARN
                                    )
                                    StatTile(
                                        value = "$freeBeds",
                                        label = "Free beds",
                                        modifier = Modifier.weight(1f),
                                        tone = Tone.GOOD
                                    )
                                }
                                Text(
                                    text = "The home's bed numbers in the Family App " +
                                            "update automatically from this.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (state.rooms.isEmpty()) {
                            item {
                                AppCard {
                                    Text(
                                        text = "No rooms yet. Tap Add rooms to " +
                                                "create them.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        items(items = state.rooms, key = { it.id }) { room ->
                            RoomCard(
                                room = room,
                                busy = state.busyRoomId == room.id,
                                anyBusy = state.busyRoomId != null,
                                onEdit = { onEdit(room.id) },
                                onDelete = { confirmDelete = room }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomCard(
    room: Room,
    busy: Boolean,
    anyBusy: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val fraction =
        if (room.capacity > 0) room.occupied.toFloat() / room.capacity else 0f

    AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Room ${room.roomNumber}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Floor ${room.floor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusChip(text = RoomGender.label(room.gender), tone = Tone.INFO)
        }

        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainer
        )

        Text(
            text = "${room.occupied} of ${room.capacity} beds occupied",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(
                text = "Edit",
                onClick = onEdit,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = if (busy) "Deleting..." else "Delete",
                onClick = onDelete,
                enabled = room.occupied == 0 && !anyBusy,
                modifier = Modifier.weight(1f)
            )
        }
    }
}