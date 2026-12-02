package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomForm
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomGender
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomInput
import com.sujoy.aashraysetusuperadmin.Domain.repo.RoomRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class AddRoomsUseCase @Inject constructor(
    private val repo: RoomRepo
) {
    private val numberRegex = Regex("^[A-Za-z0-9-]{1,10}$")

    operator fun invoke(
        careHomeId: String,
        form: RoomForm,
        existingNumbers: Set<String>
    ): Flow<ResultState<Int>> {

        val first = form.roomNumber.trim()
        val count = form.count.toIntOrNull() ?: 0
        val floor = form.floor.toIntOrNull()
        val capacity = form.capacity.toIntOrNull()

        if (!numberRegex.matches(first)) {
            return fail(
                "Enter the room number using letters, digits or a hyphen " +
                        "(up to 10 characters)."
            )
        }

        if (count !in 1..30) {
            return fail("You can add 1 to 30 rooms at a time.")
        }

        if (floor == null || floor !in 0..20) {
            return fail("Floor must be between 0 (ground) and 20.")
        }

        if (capacity == null || capacity !in 1..10) {
            return fail("Beds per room must be between 1 and 10.")
        }

        if (form.gender !in RoomGender.ALL) {
            return fail("Select who the room is for.")
        }

        val numbers: List<String> =
            if (count == 1) {
                listOf(first)
            } else {
                if (!first.all { it.isDigit() } || first.length > 6) {
                    return fail(
                        "To add several rooms, the first room number must be " +
                                "a number, for example 101."
                    )
                }

                val start = first.toInt()

                (0 until count).map { index ->
                    (start + index).toString().padStart(first.length, '0')
                }
            }

        val taken = existingNumbers.map { it.lowercase() }.toSet()
        val duplicate = numbers.firstOrNull { it.lowercase() in taken }

        if (duplicate != null) {
            return fail("Room $duplicate already exists in this home.")
        }

        return repo.addRooms(
            careHomeId = careHomeId,
            rooms = numbers.map { number ->
                RoomInput(
                    roomNumber = number,
                    floor = floor,
                    capacity = capacity,
                    gender = form.gender
                )
            }
        )
    }

    private fun fail(message: String): Flow<ResultState<Int>> =
        flowOf(ResultState.Error(message))
}