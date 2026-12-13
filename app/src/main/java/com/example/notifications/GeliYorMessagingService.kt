package com.example.notifications

import android.util.Log
import com.example.R
import com.example.data.local.OnboardingPreferences
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class GeliYorMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed")
        serviceScope.launch {
            OnboardingPreferences(applicationContext).setFcmToken(token)
            val uid = Firebase.auth.currentUser?.uid
            if (!uid.isNullOrBlank()) {
                runCatching {
                    val db = FirebaseFirestore.getInstance(
                        applicationContext.getString(R.string.firestore_database_id)
                    )
                    db.collection("users").document(uid)
                        .update(
                            mapOf(
                                "fcmToken" to token.take(512),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                        .await()
                }
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "پیام امروز گلیور ✨"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "کارت روزانه شما در دنیای فال و آگاهی آماده است."
        val target = message.data["target_tab"] ?: "daily"
        val channelId = if (message.data["type"] == "personal") {
            getString(R.string.notification_channel_personal_id)
        } else {
            getString(R.string.notification_channel_daily_id)
        }

        NotificationChannels.showNotification(
            context = applicationContext,
            channelId = channelId,
            notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
            title = title,
            body = body,
            targetTab = target,
        )
    }

    companion object {
        private const val TAG = "GeliYorFCM"
        const val TOPIC_DAILY_FORTUNE_FA = "daily_fortune_fa"
        const val TOPIC_PERSONALIZED_FA = "geliyor_courses_fa"

        suspend fun syncSubscriptionsAndToken(
            context: android.content.Context,
            dailyEnabled: Boolean,
        ): String? {
            return runCatching {
                val messaging = FirebaseMessaging.getInstance()
                if (dailyEnabled) {
                    messaging.subscribeToTopic(TOPIC_DAILY_FORTUNE_FA).await()
                    messaging.subscribeToTopic(TOPIC_PERSONALIZED_FA).await()
                } else {
                    messaging.unsubscribeFromTopic(TOPIC_DAILY_FORTUNE_FA).await()
                }
                val token = messaging.token.await()
                if (!token.isNullOrBlank()) {
                    OnboardingPreferences(context.applicationContext).setFcmToken(token)
                }
                token
            }.getOrNull()
        }
    }
}
