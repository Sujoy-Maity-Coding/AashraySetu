package com.sujoy.aashraysetuadmin.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.Room
import com.sujoy.aashraysetuadmin.Domain.repo.RoomRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class RoomRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : RoomRepo {

    override fun observeRooms(
        careHomeId: String
    ): Flow<ResultState<List<Room>>> = callbackFlow {

        trySend(ResultState.Loading)

        val registration = firestore.collection("CareHomes")
            .document(careHomeId)
            .collection("Rooms")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(
                        ResultState.Error(
                            error.message ?: "Failed to load rooms."
                        )
                    )
                    return@addSnapshotListener
                }

                val rooms = snapshot?.documents
                    ?.mapNotNull { document ->
                        document.toObject(Room::class.java)
                            ?.copy(id = document.id)
                    }
                    .orEmpty()
                    .sortedWith(
                        compareBy<Room>(
                            { it.floor },
                            { it.roomNumber.length },
                            { it.roomNumber }
                        )
                    )

                trySend(ResultState.Success(rooms))
            }

        awaitClose { registration.remove() }
    }
}