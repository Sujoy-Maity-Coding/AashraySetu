package com.sujoy.aashraysetu.Data.Repo

import android.app.Activity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.FamilyUser
import com.sujoy.aashraysetu.Domain.repo.AuthRepo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import com.google.firebase.FirebaseException

class AuthRepoImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepo {

    override fun sendOtp(
        activity: Activity,
        phoneNumber: String
    ): Flow<ResultState<String>> = callbackFlow {

        trySend(ResultState.Loading)

        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(
                object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                    override fun onVerificationCompleted(
                        credential: com.google.firebase.auth.PhoneAuthCredential
                    ) {
                        // Automatic verification can occur on some devices.
                        // This flow continues through the manual OTP screen.
                    }

                    override fun onVerificationFailed(
                        exception: FirebaseException
                    ) {
                        trySend(
                            ResultState.Error(
                                exception.message
                                    ?: "Unable to send OTP. Please try again."
                            )
                        )
                        close()
                    }

                    override fun onCodeSent(
                        verificationId: String,
                        token: PhoneAuthProvider.ForceResendingToken
                    ) {
                        trySend(ResultState.Success(verificationId))
                        close()
                    }

                    override fun onCodeAutoRetrievalTimeOut(
                        verificationId: String
                    ) {
                        // The SMS code can still be entered manually.
                    }
                }
            )
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)

        awaitClose { }
    }

    override fun verifyOtp(
        verificationId: String,
        otp: String
    ): Flow<ResultState<FamilyUser>> = callbackFlow {

        trySend(ResultState.Loading)

        val credential = PhoneAuthProvider.getCredential(
            verificationId,
            otp
        )

        firebaseAuth.signInWithCredential(credential)
            .addOnSuccessListener { result ->

                val firebaseUser = result.user

                if (firebaseUser == null) {
                    trySend(
                        ResultState.Error("Authentication failed.")
                    )
                    close()
                    return@addOnSuccessListener
                }

                val uid = firebaseUser.uid
                val phone = firebaseUser.phoneNumber.orEmpty()

                val userRef = firestore
                    .collection("Users")
                    .document(uid)

                userRef.get()
                    .addOnSuccessListener { snapshot ->

                        val familyUser = if (snapshot.exists()) {
                            snapshot.toObject(FamilyUser::class.java)
                                ?.copy(
                                    uid = uid,
                                    phoneNumber = phone
                                )
                        } else {
                            FamilyUser(
                                uid = uid,
                                phoneNumber = phone
                            )
                        }

                        if (familyUser == null) {
                            trySend(
                                ResultState.Error(
                                    "Unable to read your profile."
                                )
                            )
                            close()
                            return@addOnSuccessListener
                        }

                        val saveTask = if (snapshot.exists()) {
                            // Keep existing profile data unchanged.
                            com.google.android.gms.tasks.Tasks.forResult<Void>(null)
                        } else {
                            userRef.set(familyUser)
                        }

                        saveTask
                            .addOnSuccessListener {
                                trySend(ResultState.Success(familyUser))
                                close()
                            }
                            .addOnFailureListener { exception ->
                                trySend(
                                    ResultState.Error(
                                        exception.message
                                            ?: "Failed to save your profile."
                                    )
                                )
                                close()
                            }
                    }
                    .addOnFailureListener { exception ->
                        trySend(
                            ResultState.Error(
                                exception.message
                                    ?: "Failed to load your profile."
                            )
                        )
                        close()
                    }
            }
            .addOnFailureListener { exception ->
                trySend(
                    ResultState.Error(
                        exception.message
                            ?: "Invalid OTP. Please try again."
                    )
                )
                close()
            }

        awaitClose { }
    }
    override fun getCurrentUser(): Flow<ResultState<FamilyUser>> =
        callbackFlow {

            trySend(ResultState.Loading)

            val firebaseUser = firebaseAuth.currentUser

            if (firebaseUser == null) {
                trySend(ResultState.Error("No logged-in user found."))
                close()
                return@callbackFlow
            }

            firestore.collection("Users")
                .document(firebaseUser.uid)
                .get()
                .addOnSuccessListener { snapshot ->

                    val phone = firebaseUser.phoneNumber.orEmpty()

                    // If no profile document exists yet, return a blank-name user.
                    // App.kt sends blank-name users to the profile screen.
                    val user = snapshot.toObject(FamilyUser::class.java)
                        ?.copy(uid = firebaseUser.uid, phoneNumber = phone)
                        ?: FamilyUser(
                            uid = firebaseUser.uid,
                            phoneNumber = phone
                        )

                    trySend(ResultState.Success(user))
                    close()
                }
                .addOnFailureListener { exception ->
                    trySend(
                        ResultState.Error(
                            exception.message
                                ?: "Failed to load user profile."
                        )
                    )
                    close()
                }

            awaitClose { }
        }
    override fun saveFamilyProfile(
        familyUser: FamilyUser
    ): Flow<ResultState<FamilyUser>> = callbackFlow {

        trySend(ResultState.Loading)

        val firebaseUser = firebaseAuth.currentUser

        if (firebaseUser == null) {
            trySend(ResultState.Error("Please verify your phone number first."))
            close()
            return@callbackFlow
        }

        val updatedUser = familyUser.copy(
            uid = firebaseUser.uid,
            phoneNumber = firebaseUser.phoneNumber.orEmpty(),
            role = "FAMILY"
        )

        val userRef = firestore.collection("Users")
            .document(firebaseUser.uid)

        val profileData = mapOf(
            "uid" to updatedUser.uid,
            "phoneNumber" to updatedUser.phoneNumber,
            "name" to updatedUser.name.trim(),
            "role" to updatedUser.role,
            "preferredLanguage" to updatedUser.preferredLanguage
        )

        userRef.set(
            profileData,
            com.google.firebase.firestore.SetOptions.merge()
        )
            .addOnSuccessListener {
                trySend(ResultState.Success(updatedUser))
                close()
            }
            .addOnFailureListener { exception ->
                trySend(
                    ResultState.Error(
                        exception.message ?: "Failed to save your profile."
                    )
                )
                close()
            }

        awaitClose { }
    }


    override fun logout() {
        firebaseAuth.signOut()
    }
}