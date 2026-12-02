package com.sujoy.aashraysetuadmin.Domain.model

object RoomGender {
    const val ANY = "ANY"
    const val MALE = "MALE"
    const val FEMALE = "FEMALE"

    fun label(value: String): String = when (value) {
        MALE -> "Men only"
        FEMALE -> "Women only"
        else -> "Any"
    }
}

data class Room(
    val id: String = "",
    val roomNumber: String = "",
    val floor: Int = 0,
    val capacity: Int = 0,
    val occupied: Int = 0,
    val gender: String = RoomGender.ANY,
    val createdAt: Long = 0L
)

fun Room.freeBeds(): Int = (capacity - occupied).coerceAtLeast(0)