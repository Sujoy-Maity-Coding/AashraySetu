package com.sujoy.aashraysetusuperadmin.Domain.repo

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.Room
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomInput
import kotlinx.coroutines.flow.Flow

interface RoomRepo {

    /** Live list of the home's rooms. */
    fun getRooms(careHomeId: String): Flow<ResultState<List<Room>>>

    /** Saves all rooms together. Returns how many were added. */
    fun addRooms(
        careHomeId: String,
        rooms: List<RoomInput>
    ): Flow<ResultState<Int>>

    fun updateRoom(
        careHomeId: String,
        roomId: String,
        floor: Int,
        capacity: Int,
        gender: String
    ): Flow<ResultState<String>>

    fun deleteRoom(
        careHomeId: String,
        roomId: String
    ): Flow<ResultState<String>>
}