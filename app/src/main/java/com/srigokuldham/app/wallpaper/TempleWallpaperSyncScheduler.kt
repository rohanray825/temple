package com.srigokuldham.app.wallpaper

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object TempleWallpaperSyncScheduler {
    private const val PERIODIC_WORK_NAME = "featured_darshan_wallpaper_periodic"
    private const val IMMEDIATE_WORK_NAME = "featured_darshan_wallpaper_immediate"

    fun syncAutoWallpaperSettings(context: Context) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!TempleWallpaperManager.isAutoWallpaperEnabled(context)) {
            workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
            workManager.cancelUniqueWork(IMMEDIATE_WORK_NAME)
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<FeaturedDarshanWallpaperWorker>(6, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicRequest
        )
    }

    fun triggerImmediateSync(context: Context, imageUrl: String? = null, uniqueKey: String? = null) {
        if (!TempleWallpaperManager.isAutoWallpaperEnabled(context)) {
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<FeaturedDarshanWallpaperWorker>()
            .setConstraints(constraints)
            .setInputData(
                workDataOf(
                    FeaturedDarshanWallpaperWorker.KEY_IMAGE_URL to imageUrl,
                    FeaturedDarshanWallpaperWorker.KEY_UNIQUE_KEY to uniqueKey
                )
            )
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
