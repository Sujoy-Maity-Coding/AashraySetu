package com.sujoy.aashraysetusuperadmin.Domain.model

/** Raw text exactly as typed on the form. */
data class RoomForm(
    val roomNumber: String = "",
    val count: String = "1",
    val floor: String = "1",
    val capacity: String = "2",
    val gender: String = RoomGender.ANY
)

/** Checked values for one room, ready to save. */
data class RoomInput(
    val roomNumber: String,
    val floor: Int,
    val capacity: Int,
    val gender: String
)