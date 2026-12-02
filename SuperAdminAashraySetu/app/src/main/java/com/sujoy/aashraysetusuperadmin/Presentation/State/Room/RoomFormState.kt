package com.sujoy.aashraysetusuperadmin.Presentation.State.Room

import com.sujoy.aashraysetusuperadmin.Domain.model.RoomForm

data class RoomFormState(
    val isEdit: Boolean = false,
    val isLoadingRoom: Boolean = false,
    val form: RoomForm = RoomForm(),
    val existingNumbers: Set<String> = emptySet(),
    val isSaving: Boolean = false,
    val error: String = "",
    val saved: Boolean = false
)