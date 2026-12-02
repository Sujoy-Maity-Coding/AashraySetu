package com.sujoy.aashraysetusuperadmin.Data.Repo

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffRole
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import com.sujoy.aashraysetusuperadmin.Domain.repo.AuthRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class AuthRepoImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepo {

    override fun login(
        email: String,
        password: String
    ): Flow<ResultState<StaffUser>> = callbackFlow {

        trySend(ResultState.Loading)

        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid

                if (uid == null) {
                    firebaseAuth.signOut()
                    trySend(ResultState.Error("Login failed. Please try again."))
                    close()
                } else {
                    loadSuperAdmin(uid) { outcome ->
                        trySend(outcome)
                        close()
                    }
                }
            }
            .addOnFailureListener { exception ->
                trySend(ResultState.Error(mapLoginError(exception)))
                close()
            }

        awaitClose { }
    }

    override fun getCurrentUser(): Flow<ResultState<StaffUser?>> =
        callbackFlow {

            trySend(ResultState.Loading)

            val firebaseUser = firebaseAuth.currentUser

            if (firebaseUser == null) {
                trySend(ResultState.Success(null))
                close()
                return@callbackFlow
            }

            firestore.collection("Users")
                .document(firebaseUser.uid)
                .get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.toObject(StaffUser::class.java)
                        ?.copy(uid = firebaseUser.uid)

                    if (user != null &&
                        user.role == StaffRole.SUPER_ADMIN &&
                        user.active
                    ) {
                        trySend(ResultState.Success(user))
                    } else {
                        // Not a valid Super Admin: sign out and show login.
                        firebaseAuth.signOut()
                        trySend(ResultState.Success(null))
                    }
                    close()
                }
                .addOnFailureListener { exception ->
                    trySend(
                        ResultState.Error(
                            exception.message ?: "Unable to check your session."
                        )
                    )
                    close()
                }

            awaitClose { }
        }

    override fun logout() {
        firebaseAuth.signOut()
    }

    private fun loadSuperAdmin(
        uid: String,
        onResult: (ResultState<StaffUser>) -> Unit
    ) {
        firestore.collection("Users")
            .document(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.toObject(StaffUser::class.java)
                    ?.copy(uid = uid)

                when {
                    user == null -> {
                        firebaseAuth.signOut()
                        onResult(
                            ResultState.Error(
                                "This account has no profile. " +
                                        "Contact the system owner."
                            )
                        )
                    }

                    user.role != StaffRole.SUPER_ADMIN -> {
                        firebaseAuth.signOut()
                        onResult(
                            ResultState.Error(
                                "This account is not a Super Admin account."
                            )
                        )
                    }

                    !user.active -> {
                        firebaseAuth.signOut()
                        onResult(ResultState.Error("This account is disabled."))
                    }

                    else -> onResult(ResultState.Success(user))
                }
            }
            .addOnFailureListener { exception ->
                firebaseAuth.signOut()
                onResult(
                    ResultState.Error(
                        exception.message ?: "Unable to load your profile."
                    )
                )
            }
    }

    private fun mapLoginError(exception: Exception): String =
        when (exception) {
            is FirebaseAuthInvalidCredentialsException,
            is FirebaseAuthInvalidUserException ->
                "Incorrect email or password."

            is FirebaseNetworkException ->
                "No internet connection. Please try again."

            is FirebaseTooManyRequestsException ->
                "Too many attempts. Please try again later."

            else -> exception.message ?: "Login failed. Please try again."
        }
}