package com.sujoy.aashraysetusuperadmin.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeInput
import com.sujoy.aashraysetusuperadmin.Domain.repo.CareHomeRepo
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

            val registration = firestore.collection("CareHomes")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(ResultState.Error(mapError(error)))
                        return@addSnapshotListener
                    }

                    val homes = snapshot?.documents
                        ?.mapNotNull { document ->
                            document.toObject(CareHome::class.java)
                                ?.copy(id = document.id)
                        }
                        .orEmpty()
                        .sortedBy { it.name.lowercase() }

                    trySend(ResultState.Success(homes))
                }

            awaitClose { registration.remove() }
        }

    override fun getCareHomeById(
        careHomeId: String
    ): Flow<ResultState<CareHome>> = callbackFlow {

        trySend(ResultState.Loading)

        firestore.collection("CareHomes")
            .document(careHomeId)
            .get()
            .addOnSuccessListener { snapshot ->
                val home = snapshot.toObject(CareHome::class.java)
                    ?.copy(id = snapshot.id)

                if (home != null) {
                    trySend(ResultState.Success(home))
                } else {
                    trySend(ResultState.Error("Care home not found."))
                }
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun addCareHome(
        input: HomeInput
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        // A new home starts with no beds and no scores.
        // trustScore is an Int 0 so the security rule's "== 0" check matches.
        val data = hashMapOf<String, Any>(
            "name" to input.name,
            "type" to input.type,
            "address" to input.address,
            "phone" to input.phone,
            "latitude" to input.latitude,
            "longitude" to input.longitude,
            "monthlyFee" to input.monthlyFee,
            "facilities" to input.facilities,
            "verified" to input.verified,
            "imageUrl" to "",
            "totalBeds" to 0,
            "availableBeds" to 0,
            "trustScore" to 0,
            "inspectionScore" to 0.0,
            "reviewRating" to 0.0,
            "reviewCount" to 0,
            "complaintResolutionPercent" to 100.0,
            "lastInspectionAt" to 0L
        )

        firestore.collection("CareHomes")
            .add(data)
            .addOnSuccessListener { reference ->
                trySend(ResultState.Success(reference.id))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun updateCareHome(
        careHomeId: String,
        input: HomeInput
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        // Only the fields a Super Admin may edit. Beds and scores are not here.
        val changes = hashMapOf<String, Any>(
            "name" to input.name,
            "type" to input.type,
            "address" to input.address,
            "phone" to input.phone,
            "latitude" to input.latitude,
            "longitude" to input.longitude,
            "monthlyFee" to input.monthlyFee,
            "facilities" to input.facilities,
            "verified" to input.verified
        )

        firestore.collection("CareHomes")
            .document(careHomeId)
            .update(changes)
            .addOnSuccessListener {
                trySend(ResultState.Success(careHomeId))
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
            "Permission denied. Check that you are logged in as Super " +
                    "Admin and that the latest Firestore rules are published."
        } else {
            exception.message ?: "Something went wrong. Please try again."
        }
}