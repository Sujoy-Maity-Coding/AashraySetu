package com.sujoy.aashraysetu.Data.Repo

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.AdmissionEnquiry
import com.sujoy.aashraysetu.Domain.model.EnquiryStatus
import com.sujoy.aashraysetu.Domain.model.NewEnquiry
import com.sujoy.aashraysetu.Domain.repo.AdmissionEnquiryRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class AdmissionEnquiryRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : AdmissionEnquiryRepo {

    override fun submitEnquiry(
        request: NewEnquiry
    ): Flow<ResultState<AdmissionEnquiry>> = callbackFlow {

        trySend(ResultState.Loading)

        val uid = firebaseAuth.currentUser?.uid

        if (uid == null) {
            trySend(ResultState.Error("Please log in again."))
            close()
            return@callbackFlow
        }

        val now = System.currentTimeMillis()
        val enquiryRef = firestore.collection("AdmissionEnquiries")
            .document("${uid}_${request.careHomeId}")

        firestore.collection("Users").document(uid).get()
            .addOnCompleteListener { userTask ->

                val userSnapshot =
                    if (userTask.isSuccessful) userTask.result else null

                val familyName = userSnapshot?.getString("name").orEmpty()
                    .ifBlank { "Family member" }

                val familyPhone = userSnapshot?.getString("phoneNumber")
                    .orEmpty()
                    .ifBlank {
                        firebaseAuth.currentUser?.phoneNumber.orEmpty()
                    }

                val enquiry = AdmissionEnquiry(
                    id = enquiryRef.id,
                    careHomeId = request.careHomeId,
                    careHomeName = request.careHomeName,
                    familyUid = uid,
                    familyName = familyName,
                    familyPhone = familyPhone,
                    parentName = request.parentName,
                    parentAge = request.parentAge,
                    careNeed = request.careNeed,
                    monthlyBudget = request.monthlyBudget,
                    notes = request.notes,
                    elderConsent = request.elderConsent,
                    status = EnquiryStatus.PENDING,
                    createdAt = now,
                    updatedAt = now
                )

                enquiryRef.get()
                    .addOnSuccessListener { existing ->

                        val currentStatus = existing.getString("status")

                        when {
                            existing.exists() &&
                                    (currentStatus == EnquiryStatus.PENDING ||
                                            currentStatus ==
                                            EnquiryStatus.MEETING_SCHEDULED) -> {
                                trySend(
                                    ResultState.Error(
                                        "You already have an active " +
                                                "enquiry for this home."
                                    )
                                )
                                close()
                            }

                            existing.exists() &&
                                    currentStatus == EnquiryStatus.ADMITTED -> {
                                trySend(
                                    ResultState.Error(
                                        "Your parent is already admitted " +
                                                "to this home."
                                    )
                                )
                                close()
                            }

                            else -> {
                                // New enquiry, or a new one after a decline.
                                enquiryRef.set(enquiry)
                                    .addOnSuccessListener {
                                        trySend(ResultState.Success(enquiry))
                                        close()
                                    }
                                    .addOnFailureListener { exception ->
                                        trySend(
                                            ResultState.Error(mapError(exception))
                                        )
                                        close()
                                    }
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

    override fun getMyEnquiries(): Flow<ResultState<List<AdmissionEnquiry>>> =
        callbackFlow {

            trySend(ResultState.Loading)

            val uid = firebaseAuth.currentUser?.uid

            if (uid == null) {
                trySend(ResultState.Error("Please log in again."))
                close()
                return@callbackFlow
            }

            firestore.collection("AdmissionEnquiries")
                .whereEqualTo("familyUid", uid)
                .get()
                .addOnSuccessListener { snapshot ->
                    val enquiries = snapshot.documents
                        .mapNotNull { document ->
                            document.toObject(AdmissionEnquiry::class.java)
                                ?.copy(id = document.id)
                        }
                        .sortedByDescending { it.updatedAt }

                    trySend(ResultState.Success(enquiries))
                    close()
                }
                .addOnFailureListener { exception ->
                    trySend(
                        ResultState.Error(
                            exception.message ?: "Failed to load enquiries."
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
            "Unable to send this enquiry. Enquiries are only for old age " +
                    "homes. Also check your phone's date and time."
        } else {
            exception.message ?: "Failed to send your enquiry."
        }
}