package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room

import com.sujoy.aashraysetusuperadmin.Domain.repo.RoomRepo
import javax.inject.Inject

class DeleteRoomUseCase @Inject constructor(
    private val repo: RoomRepo
) {
    operator fun invoke(careHomeId: String, roomId: String) =
        repo.deleteRoom(careHomeId, roomId)
}