package com.srigokuldham.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.media3.common.util.UnstableApi
import com.srigokuldham.app.auth.CredentialManagerGoogleAuthManager
import com.srigokuldham.app.auth.FirebaseSessionRepository
import com.srigokuldham.app.core.data.repository.FirebaseTempleRepository
import com.srigokuldham.app.notifications.NotificationRouting
import com.srigokuldham.app.notifications.NotificationTarget
import com.srigokuldham.app.notifications.TempleNotificationManager
import com.srigokuldham.app.ui.SriGokulDhamApp
import com.srigokuldham.app.wallpaper.TempleWallpaperSyncScheduler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private var notificationTarget: NotificationTarget? by mutableStateOf(null)

    @UnstableApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationTarget = NotificationRouting.fromIntent(intent)

        TempleNotificationManager.initialize(this)
        TempleWallpaperSyncScheduler.syncAutoWallpaperSettings(this)

        val contentRepository = FirebaseTempleRepository(this)
        val authManager = CredentialManagerGoogleAuthManager(this)
        val sessionRepository = FirebaseSessionRepository(authManager)

        setContent {
            SriGokulDhamApp(
                contentRepository = contentRepository,
                sessionRepository = sessionRepository,
                notificationTarget = notificationTarget,
                onNotificationHandled = { notificationTarget = null }
            )
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        notificationTarget = NotificationRouting.fromIntent(intent)
    }
}
