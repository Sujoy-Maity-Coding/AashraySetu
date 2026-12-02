
package com.sujoy.aashraysetu.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.CareHome
import com.sujoy.aashraysetu.Domain.repo.CareHomeRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class CareHomeRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CareHomeRepo {

    override fun getCareHomes(): Flow<ResultState<List<CareHome>>> =
        callbackFlow {
            trySend(ResultState.Loading)

            firestore.collection("CareHomes")
                .get()
                .addOnSuccessListener { snapshot ->
                    val careHomes = snapshot.documents.map { document ->
                        document.toObject(CareHome::class.java)
                            ?.copy(id = document.id)
                            ?: CareHome(id = document.id)
                    }

                    trySend(ResultState.Success(careHomes))
                    close()
                }
                .addOnFailureListener { exception ->
                    trySend(
                        ResultState.Error(
                            exception.message
                                ?: "Failed to load care homes."
                        )
                    )
                    close()
                }

            awaitClose { }
        }

    override fun getCareHomeById(
        careHomeId: String
    ): Flow<ResultState<CareHome>> = callbackFlow {
        trySend(ResultState.Loading)

        firestore.collection("CareHomes")
            .document(careHomeId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val careHome = document.toObject(CareHome::class.java)

                    if (careHome != null) {
                        trySend(
                            ResultState.Success(
                                careHome.copy(id = document.id)
                            )
                        )
                    } else {
                        trySend(
                            ResultState.Error(
                                "Unable to read care home details."
                            )
                        )
                    }
                } else {
                    trySend(
                        ResultState.Error("Care home not found.")
                    )
                }

                close()
            }
            .addOnFailureListener { exception ->
                trySend(
                    ResultState.Error(
                        exception.message
                            ?: "Failed to load care home details."
                    )
                )
                close()
            }

        awaitClose { }
    }
}
