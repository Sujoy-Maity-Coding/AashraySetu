package com.sujoy.aashraysetusuperadmin.Data.Repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import com.google.firebase.functions.FirebaseFunctionsException.Code
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.NewInspector
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffRole
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import com.sujoy.aashraysetusuperadmin.Domain.repo.InspectorRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class InspectorRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val functions: FirebaseFunctions
) : InspectorRepo {

    override fun getInspectors(): Flow<ResultState<List<StaffUser>>> =
        callbackFlow {

            trySend(ResultState.Loading)

            val registration = firestore.collection("Users")
                .whereEqualTo("role", StaffRole.INSPECTOR)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(ResultState.Error(mapError(error)))
                        return@addSnapshotListener
                    }

                    val inspectors = snapshot?.documents
                        ?.mapNotNull { document ->
                            document.toObject(StaffUser::class.java)
                                ?.copy(uid = document.id)
                        }
                        .orEmpty()
                        .sortedBy { it.name.lowercase() }

                    trySend(ResultState.Success(inspectors))
                }

            awaitClose { registration.remove() }
        }

    override fun createInspector(
        input: NewInspector
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        val payload = hashMapOf<String, Any>(
            "role" to StaffRole.INSPECTOR,
            "name" to input.name,
            "email" to input.email,
            "password" to input.password,
            "assignedHomeIds" to input.assignedHomeIds
        )

        functions.getHttpsCallable("createStaffUser")
            .call(payload)
            .addOnSuccessListener { result ->
                val data = result.data as? Map<*, *>
                val uid = (data?.get("uid") as? String).orEmpty()
                trySend(ResultState.Success(uid))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun setActive(
        uid: String,
        active: Boolean
    ): Flow<ResultState<Boolean>> = callbackFlow {

        trySend(ResultState.Loading)

        val payload = hashMapOf<String, Any>(
            "uid" to uid,
            "active" to active
        )

        functions.getHttpsCallable("setStaffActive")
            .call(payload)
            .addOnSuccessListener {
                trySend(ResultState.Success(active))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun updateAssignedHomes(
        uid: String,
        homeIds: List<String>
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        firestore.collection("Users")
            .document(uid)
            .update("assignedHomeIds", homeIds)
            .addOnSuccessListener {
                trySend(ResultState.Success(uid))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapError(exception)))
                close()
            }

        awaitClose { }
    }

    private fun mapError(exception: Exception): String {
        if (exception is FirebaseFunctionsException) {
            return when (exception.code) {
                Code.INVALID_ARGUMENT,
                Code.ALREADY_EXISTS,
                Code.NOT_FOUND,
                Code.PERMISSION_DENIED,
                Code.FAILED_PRECONDITION,
                Code.UNAUTHENTICATED ->
                    exception.message ?: "The request was rejected."

                Code.UNAVAILABLE,
                Code.DEADLINE_EXCEEDED ->
                    "Network problem. Check your internet and try again."

                else -> "Something went wrong. Please try again."
            }
        }

        if (exception is FirebaseFirestoreException &&
            exception.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        ) {
            return "Permission denied. Check that you are logged in as " +
                    "Super Admin and that the latest Firestore rules are " +
                    "published."
        }

        return exception.message ?: "Something went wrong. Please try again."
    }
}