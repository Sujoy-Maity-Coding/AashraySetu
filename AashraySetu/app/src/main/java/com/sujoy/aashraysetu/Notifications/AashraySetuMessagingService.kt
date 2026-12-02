package com.sujoy.aashraysetu.Notifications

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class AashraySetuMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        FcmTokenManager.save(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data

        if (data["type"] != "MEETING_REMINDER") return

        // Show it only to the person who is logged in on this phone.
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid

        if (currentUid == null || currentUid != data["uid"]) return

        MeetingNotifications.show(
            context = applicationContext,
            title = data["title"] ?: "Meeting reminder",
            body = data["body"] ?: "You have a meeting soon."
        )
    }
}