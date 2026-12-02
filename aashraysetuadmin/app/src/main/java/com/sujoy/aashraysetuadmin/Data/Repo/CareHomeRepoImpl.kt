package com.sujoy.aashraysetuadmin.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.CareHome
import com.sujoy.aashraysetuadmin.Domain.repo.CareHomeRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class CareHomeRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CareHomeRepo {

    override fun observeCareHome(
        careHomeId: String
    ): Flow<ResultState<CareHome>> = callbackFlow {

        trySend(ResultState.Loading)

        val registration = firestore.collection("CareHomes")
            .document(careHomeId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(
                        ResultState.Error(
                            error.message ?: "Failed to load your care home."
                        )
                    )
                    return@addSnapshotListener
                }

                val home = snapshot?.let { document ->
                    document.toObject(CareHome::class.java)
                        ?.copy(id = document.id)
                }

                if (home == null) {
                    trySend(
                        ResultState.Error(
                            "Your care home was not found. " +
                                    "Contact the system owner."
                        )
                    )
                } else {
                    trySend(ResultState.Success(home))
                }
            }

        awaitClose { registration.remove() }
    }
}