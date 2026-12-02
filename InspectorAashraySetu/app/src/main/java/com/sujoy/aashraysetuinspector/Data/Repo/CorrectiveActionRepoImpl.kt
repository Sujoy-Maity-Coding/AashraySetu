package com.sujoy.aashraysetuinspector.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.ActionStatus
import com.sujoy.aashraysetuinspector.Domain.model.CorrectiveAction
import com.sujoy.aashraysetuinspector.Domain.repo.CorrectiveActionRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class CorrectiveActionRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CorrectiveActionRepo {

    private val collection get() = firestore.collection("CorrectiveActions")

    override fun observeActions(
        homeIds: List<String>
    ): Flow<ResultState<List<CorrectiveAction>>> = callbackFlow {

        trySend(ResultState.Loading)

        val ids = homeIds.filter { it.isNotBlank() }.distinct()

        if (ids.isEmpty()) {
            trySend(ResultState.Success(emptyList()))
            close()
            return@callbackFlow
        }

        // One listener per home, because the security rules check each home.
        val results = HashMap<String, List<CorrectiveAction>>()

        val registrations = ids.map { homeId ->
            collection
                .whereEqualTo("careHomeId", homeId)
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

                    synchronized(results) {
                        results[homeId] = list

                        if (results.size == ids.size) {
                            trySend(ResultState.Success(results.values.flatten()))
                        }
                    }
                }
        }

        awaitClose { registrations.forEach { it.remove() } }
    }

    override fun verify(
        actionId: String,
        note: String
    ): Flow<ResultState<String>> {
        val now = System.currentTimeMillis()

        return update(
            actionId = actionId,
            changes = hashMapOf(
                "status" to ActionStatus.VERIFIED,
                "inspectorNote" to note,
                "verifiedAt" to now,
                "updatedAt" to now
            )
        )
    }

    override fun sendBack(
        actionId: String,
        note: String,
        deadlineAt: Long
    ): Flow<ResultState<String>> {
        val now = System.currentTimeMillis()

        return update(
            actionId = actionId,
            changes = hashMapOf(
                "status" to ActionStatus.OPEN,
                "inspectorNote" to note,
                "deadlineAt" to deadlineAt,
                "updatedAt" to now
            )
        )
    }

    private fun update(
        actionId: String,
        changes: HashMap<String, Any>
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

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
            "Not allowed. The home admin may not have responded yet, or the " +
                    "issue was already closed. Also check that the latest " +
                    "Firestore rules are published and your phone's date " +
                    "and time are correct."
        } else {
            exception.message ?: "Something went wrong. Please try again."
        }
}