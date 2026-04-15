package com.ubaya.livescore

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlin.random.Random

class MyFirebaseMessagingService: FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("FCM", "onMessageReceived: $message")
        if(!MainActivity.isVisible) {
            val title = message.notification?.title ?: "N/A"
            val body = message.notification?.body ?: "N/A"
            showNotification(title, body)
        } else {
            val title = message.data["title"] ?: "N/A"
            val body = message.data["body"] ?: "N/A"

            Log.d("FCM", "title, body = $title, $body")
            // Forward to the UI
            val intent = Intent("FCM_MESSAGE")
                .putExtra("title", title)
                .putExtra("body", body)
            // Hint the system this is user-visible work
            sendBroadcast(intent)
        }
    }



    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token: $token")
        sendRegistrationToServer(token)
    }

    private fun sendRegistrationToServer(token: String) {
        // Send token to your backend
    }
    private fun showNotification(title: String, body: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            "default",
            "Default notifications",
            NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)
        val notification = NotificationCompat.Builder(this, "default")
            .setSmallIcon(R.drawable.baseline_notifications_24)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()
        manager.notify(Random.nextInt(), notification)
    }
}
