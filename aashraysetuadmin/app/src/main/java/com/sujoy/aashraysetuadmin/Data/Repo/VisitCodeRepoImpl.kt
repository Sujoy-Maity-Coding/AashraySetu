package com.sujoy.aashraysetuadmin.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.VisitCode
import com.sujoy.aashraysetuadmin.Domain.repo.VisitCodeRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class VisitCodeRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : VisitCodeRepo {

    override fun observeVisitCode(
        careHomeId: String
    ): Flow<ResultState<VisitCode?>> = callbackFlow {

        trySend(ResultState.Loading)

        val registration = firestore.collection("HomeVisitCodes")
            .document(careHomeId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResultState.Error(mapError(error)))
                    return@addSnapshotListener
                }

                trySend(
                    ResultState.Success(snapshot?.toObject(VisitCode::class.java))
                )
            }

        awaitClose { registration.remove() }
    }

    override fun saveVisitCode(
        careHomeId: String,
        visitCode: VisitCode
    ): Flow<ResultState<VisitCode>> = callbackFlow {

        trySend(ResultState.Loading)

        val data = hashMapOf<String, Any>(
            "code" to visitCode.code,
            "expiresAt" to visitCode.expiresAt,
            "generatedAt" to visitCode.generatedAt
        )

        firestore.collection("HomeVisitCodes")
            .document(careHomeId)
            .set(data)
            .addOnSuccessListener {
                trySend(ResultState.Success(visitCode))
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
            "Permission denied. Check that the latest Firestore rules are " +
                    "published and that your account is active."
        } else {
            exception.message ?: "Something went wrong. Please try again."
        }
}