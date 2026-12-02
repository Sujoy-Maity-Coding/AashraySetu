package com.sujoy.aashraysetuinspector.Data.Repo

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.InspectionInput
import com.sujoy.aashraysetuinspector.Domain.model.InspectionRecord
import com.sujoy.aashraysetuinspector.Domain.model.InspectionScoring
import com.sujoy.aashraysetuinspector.Domain.repo.InspectionRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class InspectionRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : InspectionRepo {

    override fun submitInspection(
        input: InspectionInput,
        submittedAt: Long
    ): Flow<ResultState<Double>> = callbackFlow {

        trySend(ResultState.Loading)

        val user = firebaseAuth.currentUser

        if (user == null) {
            trySend(ResultState.Error("Please log in again."))
            close()
            return@callbackFlow
        }

        val total = InspectionScoring.average(input.scores)

        val inspectorName = user.displayName
            ?.takeIf { it.isNotBlank() }
            ?: user.email.orEmpty().ifBlank { "Inspector" }

        val data = hashMapOf<String, Any>(
            "careHomeId" to input.careHomeId,
            "careHomeName" to input.careHomeName,
            "inspectorUid" to user.uid,
            "inspectorName" to inspectorName.take(80),
            "gpsLat" to input.gpsLat,
            "gpsLng" to input.gpsLng,
            "gpsAccuracy" to input.gpsAccuracy,
            "distanceMeters" to input.distanceMeters,
            "startedAt" to input.startedAt,
            "submittedAt" to submittedAt,
            "scores" to input.scores,
            "comments" to input.comments,
            "remarks" to input.remarks,
            "totalScore" to total
        )

        firestore.collection("Inspections")
            .add(data)
            .addOnSuccessListener {
                trySend(ResultState.Success(total))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun observeInspections(
        careHomeId: String
    ): Flow<ResultState<List<InspectionRecord>>> = callbackFlow {

        trySend(ResultState.Loading)

        val registration = firestore.collection("Inspections")
            .whereEqualTo("careHomeId", careHomeId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResultState.Error(mapError(error)))
                    return@addSnapshotListener
                }

                val records = snapshot?.documents
                    ?.mapNotNull { document ->
                        document.toObject(InspectionRecord::class.java)
                            ?.copy(id = document.id)
                    }
                    .orEmpty()
                    .sortedByDescending { it.submittedAt }

                trySend(ResultState.Success(records))
            }

        awaitClose { registration.remove() }
    }

    private fun mapError(exception: Exception): String =
        if (exception is FirebaseFirestoreException &&
            exception.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        ) {
            "Not allowed. Check that this home is assigned to you, that you " +
                    "are at the home, that your phone's date and time are " +
                    "correct, and that the latest Firestore rules are published."
        } else {
            exception.message ?: "Something went wrong. Please try again."
        }
}