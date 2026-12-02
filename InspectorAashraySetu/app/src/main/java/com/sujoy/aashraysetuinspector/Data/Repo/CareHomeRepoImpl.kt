package com.sujoy.aashraysetuinspector.Data.Repo

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.CareHome
import com.sujoy.aashraysetuinspector.Domain.repo.CareHomeRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class CareHomeRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CareHomeRepo {

    override fun observeHomes(
        homeIds: List<String>
    ): Flow<ResultState<List<CareHome>>> = callbackFlow {

        trySend(ResultState.Loading)

        val ids = homeIds.filter { it.isNotBlank() }.distinct()

        if (ids.isEmpty()) {
            trySend(ResultState.Success(emptyList()))
            close()
            return@callbackFlow
        }

        // Firestore allows a limited number of ids per query, so ask in groups.
        val groups = ids.chunked(10)
        val results = HashMap<Int, List<CareHome>>()

        val registrations = groups.mapIndexed { index, group ->
            firestore.collection("CareHomes")
                .whereIn(FieldPath.documentId(), group)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(
                            ResultState.Error(
                                error.message ?: "Failed to load your homes."
                            )
                        )
                        return@addSnapshotListener
                    }

                    val homes = snapshot?.documents
                        ?.mapNotNull { document ->
                            document.toObject(CareHome::class.java)
                                ?.copy(id = document.id)
                        }
                        .orEmpty()

                    synchronized(results) {
                        results[index] = homes

                        if (results.size == groups.size) {
                            trySend(
                                ResultState.Success(
                                    results.values.flatten()
                                        .sortedBy { it.name.lowercase() }
                                )
                            )
                        }
                    }
                }
        }

        awaitClose { registrations.forEach { it.remove() } }
    }
}