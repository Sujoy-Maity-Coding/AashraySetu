package com.sujoy.aashraysetusuperadmin.Data.Repo

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.Room
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomInput
import com.sujoy.aashraysetusuperadmin.Domain.repo.RoomRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class RoomRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : RoomRepo {

    private fun rooms(careHomeId: String): CollectionReference =
        firestore.collection("CareHomes")
            .document(careHomeId)
            .collection("Rooms")

    override fun getRooms(careHomeId: String): Flow<ResultState<List<Room>>> =
        callbackFlow {

            trySend(ResultState.Loading)

            val registration = rooms(careHomeId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(ResultState.Error(mapError(error)))
                        return@addSnapshotListener
                    }

                    val list = snapshot?.documents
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

                    trySend(ResultState.Success(list))
                }

            awaitClose { registration.remove() }
        }

    override fun addRooms(
        careHomeId: String,
        rooms: List<RoomInput>
    ): Flow<ResultState<Int>> = callbackFlow {

        trySend(ResultState.Loading)

        val batch = firestore.batch()
        val now = System.currentTimeMillis()

        rooms.forEach { room ->
            val data = hashMapOf<String, Any>(
                "roomNumber" to room.roomNumber,
                "floor" to room.floor,
                "capacity" to room.capacity,
                "occupied" to 0,
                "gender" to room.gender,
                "createdAt" to now
            )

            batch.set(rooms(careHomeId).document(room.roomNumber), data)
        }

        batch.commit()
            .addOnSuccessListener {
                trySend(ResultState.Success(rooms.size))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun updateRoom(
        careHomeId: String,
        roomId: String,
        floor: Int,
        capacity: Int,
        gender: String
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        val changes = hashMapOf<String, Any>(
            "floor" to floor,
            "capacity" to capacity,
            "gender" to gender
        )

        rooms(careHomeId).document(roomId)
            .update(changes)
            .addOnSuccessListener {
                trySend(ResultState.Success(roomId))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun deleteRoom(
        careHomeId: String,
        roomId: String
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        rooms(careHomeId).document(roomId)
            .delete()
            .addOnSuccessListener {
                trySend(ResultState.Success(roomId))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    private fun mapError(exception: Exception): String =
        if (exception is FirebaseFirestoreException &&
            exception.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        ) {
            "Permission denied. A room with residents cannot be deleted or " +
                    "reduced, and the latest Firestore rules must be published."
        } else {
            exception.message ?: "Something went wrong. Please try again."
        }
}