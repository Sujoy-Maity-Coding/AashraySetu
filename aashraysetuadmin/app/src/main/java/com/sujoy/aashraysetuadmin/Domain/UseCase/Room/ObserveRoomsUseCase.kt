package com.sujoy.aashraysetuadmin.Domain.UseCase.Room

import com.sujoy.aashraysetuadmin.Domain.repo.RoomRepo
import javax.inject.Inject

class ObserveRoomsUseCase @Inject constructor(
    private val repo: RoomRepo
) {
    operator fun invoke(careHomeId: String) = repo.observeRooms(careHomeId)
}