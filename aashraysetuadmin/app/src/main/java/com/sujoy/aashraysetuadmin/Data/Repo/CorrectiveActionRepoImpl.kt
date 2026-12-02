package com.sujoy.aashraysetuadmin.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.ActionStatus
import com.sujoy.aashraysetuadmin.Domain.model.CorrectiveAction
import com.sujoy.aashraysetuadmin.Domain.repo.CorrectiveActionRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class CorrectiveActionRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CorrectiveActionRepo {

    private val collection get() = firestore.collection("CorrectiveActions")

    override fun observeActions(
        careHomeId: String
    ): Flow<ResultState<List<CorrectiveAction>>> = callbackFlow {

        trySend(ResultState.Loading)

        val registration = collection
            .whereEqualTo("careHomeId", careHomeId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResultState.Error(mapError(error)))
                    return@addSnapshotListener
                }

                val list = snapshot?.documents
                    ?.mapNotNull { document ->
                        document.toObject(CorrectiveAction::class.java)
                            ?.copy(id = document.id)
                    }
                    .orEmpty()

                trySend(ResultState.Success(list))
            }

        awaitClose { registration.remove() }
    }

    override fun respond(
        actionId: String,
        response: String
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        val now = System.currentTimeMillis()

        val changes = hashMapOf<String, Any>(
            "status" to ActionStatus.RESPONDED,
            "homeResponse" to response,
            "respondedAt" to now,
            "updatedAt" to now
        )

        collection.document(actionId)
            .update(changes)
            .addOnSuccessListener {
                trySend(ResultState.Success(actionId))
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
            "Not allowed. This issue may already have been answered. Also " +
                    "check that the latest Firestore rules are published and " +
                    "your phone's date and time are correct."
        } else {
            exception.message ?: "Something went wrong. Please try again."
        }
}