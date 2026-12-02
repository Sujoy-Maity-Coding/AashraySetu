package com.sujoy.aashraysetuadmin.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.AdmitInput
import com.sujoy.aashraysetuadmin.Domain.model.EnquiryStatus
import com.sujoy.aashraysetuadmin.Domain.model.Resident
import com.sujoy.aashraysetuadmin.Domain.model.ResidentStatus
import com.sujoy.aashraysetuadmin.Domain.model.RoomGender
import com.sujoy.aashraysetuadmin.Domain.repo.ResidentRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class ResidentRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ResidentRepo {

    private fun homeRef(careHomeId: String) =
        firestore.collection("CareHomes").document(careHomeId)

    override fun observeResidents(
        careHomeId: String
    ): Flow<ResultState<List<Resident>>> = callbackFlow {

        trySend(ResultState.Loading)

        val registration = homeRef(careHomeId)
            .collection("Residents")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResultState.Error(mapError(error)))
                    return@addSnapshotListener
                }

                val residents = snapshot?.documents
                    ?.mapNotNull { document ->
                        document.toObject(Resident::class.java)
                            ?.copy(id = document.id)
                    }
                    .orEmpty()
                    .sortedBy { it.name.lowercase() }

                trySend(ResultState.Success(residents))
            }

        awaitClose { registration.remove() }
    }

    override fun admitResident(
        input: AdmitInput
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        val now = System.currentTimeMillis()
        val home = homeRef(input.careHomeId)
        val roomRef = home.collection("Rooms").document(input.roomId)
        val residentRef = home.collection("Residents").document()
        val enquiryRef = input.enquiryId?.let {
            firestore.collection("AdmissionEnquiries").document(it)
        }

        firestore.runTransaction { transaction ->

            // 1. Read everything first.
            val roomSnap = transaction.get(roomRef)

            if (!roomSnap.exists()) {
                throw failure("This room no longer exists.")
            }

            val capacity = (roomSnap.getLong("capacity") ?: 0L).toInt()
            val occupied = (roomSnap.getLong("occupied") ?: 0L).toInt()
            val roomGender = roomSnap.getString("gender") ?: RoomGender.ANY

            if (occupied >= capacity) {
                throw failure("Room ${input.roomId} is full. Choose another room.")
            }

            if (roomGender != RoomGender.ANY && roomGender != input.gender) {
                throw failure(
                    "Room ${input.roomId} is for " +
                            RoomGender.label(roomGender).lowercase() + "."
                )
            }

            if (enquiryRef != null) {
                val enquirySnap = transaction.get(enquiryRef)

                if (enquirySnap.getString("status") !=
                    EnquiryStatus.MEETING_SCHEDULED ||
                    enquirySnap.getString("careHomeId") != input.careHomeId
                ) {
                    throw failure(
                        "This enquiry is no longer open for admission."
                    )
                }
            }

            // 2. Then write.
            transaction.update(roomRef, mapOf<String, Any>("occupied" to occupied + 1))

            transaction.set(
                residentRef,
                hashMapOf<String, Any>(
                    "careHomeId" to input.careHomeId,
                    "name" to input.name,
                    "age" to input.age,
                    "gender" to input.gender,
                    "careNeed" to input.careNeed,
                    "roomId" to input.roomId,
                    "familyUid" to input.familyUid,
                    "familyName" to input.familyName,
                    "familyPhone" to input.familyPhone,
                    "enquiryId" to (input.enquiryId ?: ""),
                    "notes" to input.notes,
                    "status" to ResidentStatus.ACTIVE,
                    "admittedAt" to now,
                    "dischargedAt" to 0L,
                    "dischargeNote" to ""
                )
            )

            if (enquiryRef != null) {
                transaction.update(
                    enquiryRef,
                    mapOf<String, Any>(
                        "status" to EnquiryStatus.ADMITTED,
                        "residentId" to residentRef.id,
                        "updatedAt" to now
                    )
                )
            }

            residentRef.id
        }
            .addOnSuccessListener { residentId ->
                trySend(ResultState.Success(residentId))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun dischargeResident(
        careHomeId: String,
        residentId: String,
        note: String
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        val now = System.currentTimeMillis()
        val home = homeRef(careHomeId)
        val residentRef = home.collection("Residents").document(residentId)

        firestore.runTransaction { transaction ->

            // 1. Read everything first.
            val residentSnap = transaction.get(residentRef)

            if (!residentSnap.exists() ||
                residentSnap.getString("status") != ResidentStatus.ACTIVE
            ) {
                throw failure("This resident has already been discharged.")
            }

            val roomId = residentSnap.getString("roomId").orEmpty()
            val roomRef = home.collection("Rooms").document(roomId)
            val roomSnap = transaction.get(roomRef)
            val occupied = (roomSnap.getLong("occupied") ?: 0L).toInt()

            val enquiryId = residentSnap.getString("enquiryId").orEmpty()
            val enquiryRef =
                if (enquiryId.isNotBlank()) {
                    firestore.collection("AdmissionEnquiries").document(enquiryId)
                } else {
                    null
                }
            val enquirySnap = enquiryRef?.let { transaction.get(it) }

            // 2. Then write.
            transaction.update(
                residentRef,
                mapOf<String, Any>(
                    "status" to ResidentStatus.DISCHARGED,
                    "dischargedAt" to now,
                    "dischargeNote" to note
                )
            )

            if (roomSnap.exists() && occupied > 0) {
                transaction.update(
                    roomRef,
                    mapOf<String, Any>("occupied" to occupied - 1)
                )
            }

            // The family no longer sees this admission.
            if (enquiryRef != null &&
                enquirySnap != null &&
                enquirySnap.exists() &&
                enquirySnap.getString("status") == EnquiryStatus.ADMITTED
            ) {
                transaction.update(
                    enquiryRef,
                    mapOf<String, Any>(
                        "status" to EnquiryStatus.DISCHARGED,
                        "updatedAt" to now
                    )
                )
            }

            residentId
        }
            .addOnSuccessListener {
                trySend(ResultState.Success(residentId))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    private fun failure(message: String) =
        FirebaseFirestoreException(
            message,
            FirebaseFirestoreException.Code.FAILED_PRECONDITION
        )

    private fun mapError(exception: Exception): String {
        if (exception is FirebaseFirestoreException) {
            return when (exception.code) {
                FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
                    exception.message ?: "This action is not possible now."

                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Not allowed. Residents are only for old age homes. " +
                            "Also check that the latest Firestore rules are " +
                            "published and your phone's date and time are correct."

                FirebaseFirestoreException.Code.ABORTED ->
                    "Another change happened at the same time. Please try again."

                else -> exception.message ?: "Something went wrong."
            }
        }

        return exception.message ?: "Something went wrong. Please try again."
    }
}