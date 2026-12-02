package com.sujoy.aashraysetuadmin.Domain.repo

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.Room
import kotlinx.coroutines.flow.Flow

interface RoomRepo {

    fun observeRooms(careHomeId: String): Flow<ResultState<List<Room>>>
}