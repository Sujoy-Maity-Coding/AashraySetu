package com.sujoy.aashraysetuadmin.Presentation.State.Resident

import com.sujoy.aashraysetuadmin.Domain.model.AdmissionEnquiry
import com.sujoy.aashraysetuadmin.Domain.model.CareNeed
import com.sujoy.aashraysetuadmin.Domain.model.Room
import com.sujoy.aashraysetuadmin.Domain.model.RoomGender
import com.sujoy.aashraysetuadmin.Domain.model.freeBeds

data class AdmitState(
    val isLoading: Boolean = true,
    val rooms: List<Room> = emptyList(),
    val enquiries: List<AdmissionEnquiry> = emptyList(),
    val selectedEnquiryId: String? = null,
    val name: String = "",
    val age: String = "",
    val gender: String = "",
    val careNeed: String = CareNeed.INDEPENDENT,
    val roomId: String = "",
    val notes: String = "",
    val isSaving: Boolean = false,
    val error: String = "",
    val saved: Boolean = false
) {
    /** Rooms with a free bed that also accept this resident's gender. */
    fun availableRooms(): List<Room> =
        if (gender.isBlank()) {
            emptyList()
        } else {
            rooms.filter { room ->
                room.freeBeds() > 0 &&
                        (room.gender == RoomGender.ANY || room.gender == gender)
            }
        }
}