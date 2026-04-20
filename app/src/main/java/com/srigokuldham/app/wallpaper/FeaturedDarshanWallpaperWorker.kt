package com.srigokuldham.app.wallpaper

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.srigokuldham.app.core.data.model.Darshan
import com.srigokuldham.app.core.data.model.DarshanImage
import kotlinx.coroutines.tasks.await

class FeaturedDarshanWallpaperWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    companion object {
        const val KEY_IMAGE_URL = "image_url"
        const val KEY_UNIQUE_KEY = "unique_key"
    }

    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun doWork(): Result {
        if (!TempleWallpaperManager.isAutoWallpaperEnabled(applicationContext)) {
            return Result.success()
        }

        val imageUrl = inputData.getString(KEY_IMAGE_URL)
        val uniqueKey = inputData.getString(KEY_UNIQUE_KEY)
        if (!imageUrl.isNullOrBlank() && !uniqueKey.isNullOrBlank()) {
            return runCatching {
                TempleWallpaperManager.applyImageIfEnabled(applicationContext, imageUrl, uniqueKey)
                Result.success()
            }.getOrElse {
                Result.retry()
            }
        }

        return runCatching {
            val snapshot = firestore.collection("darshans")
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()

            val darshan = snapshot.documents.firstOrNull()?.toDarshan()
            TempleWallpaperManager.applyFeaturedDarshanIfEnabled(applicationContext, darshan)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toDarshan(): Darshan? {
        if (getBoolean("published") == false) {
            return null
        }

        val rawImages = get("images") as? List<*> ?: return null
        val images = rawImages.mapNotNull { image ->
            val imageMap = image as? Map<*, *> ?: return@mapNotNull null
            val imageUrl = imageMap["imageUrl"] as? String ?: return@mapNotNull null
            val id = imageMap["id"] as? String ?: return@mapNotNull null

            DarshanImage(
                id = id,
                imageUrl = imageUrl,
                caption = imageMap["caption"] as? String ?: "",
                isFeatured = imageMap["isFeatured"] as? Boolean ?: false
            )
        }

        if (images.isEmpty()) {
            return null
        }

        val date = getString("date").orEmpty()
        val title = getString("title")
            ?.takeIf { it.isNotBlank() }
            ?: "Daily Darshan${if (date.isNotBlank()) " - $date" else ""}"

        return Darshan(
            id = id,
            title = title,
            date = date,
            description = getString("description").orEmpty(),
            images = images
        )
    }
}
