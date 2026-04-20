package com.srigokuldham.app.notifications

import android.Manifest
import android.app.PendingIntent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.srigokuldham.app.MainActivity
import com.srigokuldham.app.R
import java.net.URL

object TempleNotificationManager {
    private const val CHANNEL_ID = "sri_gokul_dham_updates"
    private const val CHANNEL_NAME = "Temple Updates"
    private const val CHANNEL_DESCRIPTION = "Daily darshans, events, blogs, videos, and lecture updates."
    private val TOPICS = listOf("darshans", "events", "blogs", "videos", "lectures")

    fun initialize(context: Context) {
        createNotificationChannel(context)
        subscribeToTopics()
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        imageUrl: String? = null,
        contentType: String? = null,
        contentId: String? = null,
        destination: String? = null,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val imageBitmap = imageUrl
            ?.takeIf { it.isNotBlank() }
            ?.let(::loadBitmapSafely)

        val contentIntent = if (!contentType.isNullOrBlank() && !contentId.isNullOrBlank()) {
            PendingIntent.getActivity(
                context,
                contentId.hashCode(),
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(NotificationRouting.EXTRA_CONTENT_TYPE, contentType)
                    putExtra(NotificationRouting.EXTRA_CONTENT_ID, contentId)
                    putExtra(NotificationRouting.EXTRA_DESTINATION, destination.orEmpty())
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            null
        }

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)

        imageBitmap?.let { bitmap ->
            notificationBuilder
                .setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(bitmap)
                        .bigLargeIcon(null as Bitmap?)
                )
                .setLargeIcon(bitmap)
        }

        NotificationManagerCompat.from(context).notify(
            (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
            notificationBuilder.build()
        )
    }

    private fun subscribeToTopics() {
        TOPICS.forEach { topic ->
            FirebaseMessaging.getInstance().subscribeToTopic(topic)
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
            description = CHANNEL_DESCRIPTION
        }
        manager.createNotificationChannel(channel)
    }

    private fun loadBitmapSafely(url: String): Bitmap? {
        return runCatching {
            URL(url).openStream().use(BitmapFactory::decodeStream)
        }.getOrNull()
    }
}
