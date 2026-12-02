package com.sujoy.aashraysetuadmin.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.AdmissionEnquiry
import com.sujoy.aashraysetuadmin.Domain.model.EnquiryStatus
import com.sujoy.aashraysetuadmin.Domain.repo.EnquiryRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class EnquiryRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : EnquiryRepo {

    private val collection get() = firestore.collection("AdmissionEnquiries")

    override fun observeEnquiries(
        careHomeId: String
    ): Flow<ResultState<List<AdmissionEnquiry>>> = callbackFlow {

        trySend(ResultState.Loading)

        val registration = collection
            .whereEqualTo("careHomeId", careHomeId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResultState.Error(mapError(error)))
                    return@addSnapshotListener
                }

                val list = snapshot?.documents
                    ?.mapNotNull { document ->
                        document.toObject(AdmissionEnquiry::class.java)
                            ?.copy(id = document.id)
                    }
                    .orEmpty()
                    .sortedByDescending { it.createdAt }

                trySend(ResultState.Success(list))
            }

        awaitClose { registration.remove() }
    }

    override fun scheduleMeeting(
        enquiryId: String,
        meetingAt: Long,
        note: String
    ): Flow<ResultState<String>> = update(
        enquiryId = enquiryId,
        changes = hashMapOf(
            "status" to EnquiryStatus.MEETING_SCHEDULED,
            "meetingAt" to meetingAt,
            "adminNote" to note,
            "updatedAt" to System.currentTimeMillis()
        )
    )

    override fun declineEnquiry(
        enquiryId: String,
        reason: String
    ): Flow<ResultState<String>> = update(
        enquiryId = enquiryId,
        changes = hashMapOf(
            "status" to EnquiryStatus.DECLINED,
            "meetingAt" to 0L,
            "adminNote" to reason,
            "updatedAt" to System.currentTimeMillis()
        )
    )

    private fun update(
        enquiryId: String,
        changes: HashMap<String, Any>
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        collection.document(enquiryId)
            .update(changes)
            .addOnSuccessListener {
                trySend(ResultState.Success(enquiryId))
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
            "Not allowed. The enquiry may already be closed, or the latest " +
                    "Firestore rules are not published. Also check your " +
                    "phone's date and time."
        } else {
            exception.message ?: "Something went wrong. Please try again."
        }
}