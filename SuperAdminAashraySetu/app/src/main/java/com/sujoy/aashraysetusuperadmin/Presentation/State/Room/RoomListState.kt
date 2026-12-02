package com.sujoy.aashraysetusuperadmin.Presentation.State.Room

import com.sujoy.aashraysetusuperadmin.Domain.model.Room

data class RoomListState(
    val isLoading: Boolean = false,
    val homeName: String = "",
    val rooms: List<Room> = emptyList(),
    val busyRoomId: String? = null,
    val message: String = "",
    val error: String = ""
)