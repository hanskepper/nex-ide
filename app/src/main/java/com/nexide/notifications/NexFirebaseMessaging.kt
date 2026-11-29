package com.nexide.notifications

import com.google.firebase.messaging.FirebaseMessagingService

class NexFirebaseMessaging : FirebaseMessagingService() {
    override fun onNewToken(token: String) {}
}