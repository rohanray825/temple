package com.srigokuldham.app.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.srigokuldham.app.wallpaper.TempleWallpaperSyncScheduler

class TempleFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val contentType = message.data["contentType"]
        val contentId = message.data["contentId"]
        val destination = message.data["destination"]
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "Sri Gokul Dham"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "New temple update available."
        val imageUrl = message.notification?.imageUrl?.toString()
            ?: message.data["imageUrl"]

        if (contentType == "darshans") {
            TempleWallpaperSyncScheduler.triggerImmediateSync(
                context = applicationContext,
                imageUrl = imageUrl,
                uniqueKey = contentId ?: imageUrl
            )
        }

        TempleNotificationManager.showNotification(
            context = applicationContext,
            title = title,
            body = body,
            imageUrl = imageUrl,
            contentType = contentType,
            contentId = contentId,
            destination = destination,
        )
    }
}
