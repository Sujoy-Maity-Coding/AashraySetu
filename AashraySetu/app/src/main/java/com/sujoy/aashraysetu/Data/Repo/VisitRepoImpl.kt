package com.sujoy.aashraysetu.Data.Repo

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.Visit
import com.sujoy.aashraysetu.Domain.repo.VisitRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class VisitRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : VisitRepo {

    override fun logVisit(
        careHomeId: String,
        careHomeName: String,
        visitCode: String
    ): Flow<ResultState<Visit>> = callbackFlow {

        trySend(ResultState.Loading)

        val uid = firebaseAuth.currentUser?.uid

        if (uid == null) {
            trySend(ResultState.Error("Please log in again."))
            close()
            return@callbackFlow
        }

        val now = System.currentTimeMillis()
        val day = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(now))
        val visitId = "${uid}_${careHomeId}_$day"

        val visit = Visit(
            id = visitId,
            careHomeId = careHomeId,
            careHomeName = careHomeName,
            familyUid = uid,
            visitedAt = now,
            method = "CODE",
            visitCode = visitCode
        )

        val documentRef = firestore.collection("Visits").document(visitId)

        documentRef.get()
            .addOnSuccessListener { existing ->
                if (existing.exists()) {
                    trySend(
                        ResultState.Error(
                            "You have already logged a visit to this " +
                                    "home today."
                        )
                    )
                    close()
                } else {
                    documentRef.set(visit)
                        .addOnSuccessListener {
                            trySend(ResultState.Success(visit))
                            close()
                        }
                        .addOnFailureListener { exception ->
                            trySend(ResultState.Error(mapError(exception)))
                            close()
                        }
                }
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun getMyVisits(): Flow<ResultState<List<Visit>>> =
        callbackFlow {

            trySend(ResultState.Loading)

            val uid = firebaseAuth.currentUser?.uid

            if (uid == null) {
                trySend(ResultState.Error("Please log in again."))
                close()
                return@callbackFlow
            }

            firestore.collection("Visits")
                .whereEqualTo("familyUid", uid)
                .get()
                .addOnSuccessListener { snapshot ->
                    val visits = snapshot.documents
                        .mapNotNull { document ->
                            document.toObject(Visit::class.java)
                                ?.copy(id = document.id)
                        }
                        .sortedByDescending { it.visitedAt }

                    trySend(ResultState.Success(visits))
                    close()
                }
                .addOnFailureListener { exception ->
                    trySend(
                        ResultState.Error(
                            exception.message ?: "Failed to load visits."
                        )
                    )
                    close()
                }

            awaitClose { }
        }

    private fun mapError(exception: Exception): String =
        if (exception is FirebaseFirestoreException &&
            exception.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        ) {
            "Invalid or expired visit code. Ask the home staff for " +
                    "today's code, and check your phone's date and time."
        } else {
            exception.message ?: "Failed to log your visit."
        }
}