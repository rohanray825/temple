package com.srigokuldham.app.notifications

import android.content.Intent

data class NotificationTarget(
    val contentType: String,
    val contentId: String,
    val destination: String,
)

object NotificationRouting {
    const val EXTRA_CONTENT_TYPE = "notification_content_type"
    const val EXTRA_CONTENT_ID = "notification_content_id"
    const val EXTRA_DESTINATION = "notification_destination"

    fun fromIntent(intent: Intent?): NotificationTarget? {
        if (intent == null) return null

        val contentType = intent.getStringExtra(EXTRA_CONTENT_TYPE)?.takeIf { it.isNotBlank() } ?: return null
        val contentId = intent.getStringExtra(EXTRA_CONTENT_ID)?.takeIf { it.isNotBlank() } ?: return null
        val destination = intent.getStringExtra(EXTRA_DESTINATION).orEmpty()

        return NotificationTarget(
            contentType = contentType,
            contentId = contentId,
            destination = destination
        )
    }
}
