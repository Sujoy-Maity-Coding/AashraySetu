package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room

import com.sujoy.aashraysetusuperadmin.Domain.repo.RoomRepo
import javax.inject.Inject

class GetRoomsUseCase @Inject constructor(
    private val repo: RoomRepo
) {
    operator fun invoke(careHomeId: String) = repo.getRooms(careHomeId)
}