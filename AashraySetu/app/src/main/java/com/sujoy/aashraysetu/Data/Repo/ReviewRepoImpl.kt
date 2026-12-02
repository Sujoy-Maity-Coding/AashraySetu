package com.sujoy.aashraysetu.Data.Repo

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.Review
import com.sujoy.aashraysetu.Domain.repo.ReviewRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class ReviewRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : ReviewRepo {

    override fun getReviews(
        careHomeId: String
    ): Flow<ResultState<List<Review>>> = callbackFlow {

        trySend(ResultState.Loading)

        firestore.collection("Reviews")
            .whereEqualTo("careHomeId", careHomeId)
            .get()
            .addOnSuccessListener { snapshot ->
                val reviews = snapshot.documents
                    .mapNotNull { document ->
                        document.toObject(Review::class.java)
                            ?.copy(id = document.id)
                    }
                    .sortedByDescending { it.createdAt }

                trySend(ResultState.Success(reviews))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(
                    ResultState.Error(
                        exception.message ?: "Failed to load reviews."
                    )
                )
                close()
            }

        awaitClose { }
    }

    override fun submitReview(
        careHomeId: String,
        visitId: String,
        rating: Int,
        comment: String
    ): Flow<ResultState<Review>> = callbackFlow {

        trySend(ResultState.Loading)

        val uid = firebaseAuth.currentUser?.uid

        if (uid == null) {
            trySend(ResultState.Error("Please log in again."))
            close()
            return@callbackFlow
        }

        val now = System.currentTimeMillis()
        val reviewRef = firestore.collection("Reviews")
            .document("${uid}_$careHomeId")

        firestore.collection("Users").document(uid).get()
            .addOnCompleteListener { userTask ->

                val fullName =
                    if (userTask.isSuccessful) {
                        userTask.result?.getString("name").orEmpty()
                    } else {
                        ""
                    }

                // Only the first name is shown publicly, for privacy.
                val reviewerName = fullName.trim()
                    .substringBefore(" ")
                    .ifBlank { "Family member" }

                val newReview = Review(
                    id = reviewRef.id,
                    careHomeId = careHomeId,
                    familyUid = uid,
                    reviewerName = reviewerName,
                    rating = rating,
                    comment = comment,
                    visitId = visitId,
                    createdAt = now,
                    updatedAt = now
                )

                reviewRef.get()
                    .addOnSuccessListener { existing ->
                        if (existing.exists()) {
                            val updated = existing.toObject(Review::class.java)
                                ?.copy(
                                    id = reviewRef.id,
                                    rating = rating,
                                    comment = comment,
                                    updatedAt = now
                                ) ?: newReview

                            reviewRef.update(
                                mapOf(
                                    "rating" to rating,
                                    "comment" to comment,
                                    "updatedAt" to now
                                )
                            )
                                .addOnSuccessListener {
                                    trySend(ResultState.Success(updated))
                                    close()
                                }
                                .addOnFailureListener { exception ->
                                    trySend(ResultState.Error(mapError(exception)))
                                    close()
                                }
                        } else {
                            reviewRef.set(newReview)
                                .addOnSuccessListener {
                                    trySend(ResultState.Success(newReview))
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
            }

        awaitClose { }
    }

    private fun mapError(exception: Exception): String =
        if (exception is FirebaseFirestoreException &&
            exception.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        ) {
            "You can review a home only after logging a visit there. " +
                    "Also check your phone's date and time."
        } else {
            exception.message ?: "Failed to save your review."
        }
}