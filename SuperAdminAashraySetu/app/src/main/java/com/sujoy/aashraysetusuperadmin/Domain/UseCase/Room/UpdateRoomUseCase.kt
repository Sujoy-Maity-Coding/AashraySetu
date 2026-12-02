package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomForm
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomGender
import com.sujoy.aashraysetusuperadmin.Domain.repo.RoomRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class UpdateRoomUseCase @Inject constructor(
    private val repo: RoomRepo
) {
    operator fun invoke(
        careHomeId: String,
        roomId: String,
        form: RoomForm,
        occupied: Int
    ): Flow<ResultState<String>> {

        val floor = form.floor.toIntOrNull()
        val capacity = form.capacity.toIntOrNull()

        if (floor == null || floor !in 0..20) {
            return fail("Floor must be between 0 (ground) and 20.")
        }

        if (capacity == null || capacity !in 1..10) {
            return fail("Beds per room must be between 1 and 10.")
        }

        if (capacity < occupied) {
            return fail(
                "This room already has $occupied residents, so it needs " +
                        "at least $occupied beds."
            )
        }

        if (form.gender !in RoomGender.ALL) {
            return fail("Select who the room is for.")
        }

        return repo.updateRoom(
            careHomeId = careHomeId,
            roomId = roomId,
            floor = floor,
            capacity = capacity,
            gender = form.gender
        )
    }

    private fun fail(message: String): Flow<ResultState<String>> =
        flowOf(ResultState.Error(message))
}