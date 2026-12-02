package com.sujoy.aashraysetu.Notifications

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging

object FcmTokenManager {

    /** Saves this phone's notification token on the logged-in user's profile. */
    fun register() {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token -> save(token) }
    }

    fun save(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("Users")
            .document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())
    }
}