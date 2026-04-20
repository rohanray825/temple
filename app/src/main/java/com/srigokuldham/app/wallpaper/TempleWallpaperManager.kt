package com.srigokuldham.app.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.srigokuldham.app.core.data.model.Darshan

enum class WallpaperTarget {
    HOME,
    LOCK,
    BOTH,
}

object TempleWallpaperManager {
    private const val PREFS_NAME = "temple_wallpaper_prefs"
    private const val KEY_AUTO_ENABLED = "auto_wallpaper_enabled"
    private const val KEY_TARGET = "wallpaper_target"
    private const val KEY_LAST_APPLIED_IMAGE_ID = "last_applied_image_id"

    fun isAutoWallpaperEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_ENABLED, false)

    fun setAutoWallpaperEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_ENABLED, enabled).apply()
    }

    fun getTarget(context: Context): WallpaperTarget {
        val stored = prefs(context).getString(KEY_TARGET, WallpaperTarget.HOME.name)
        return stored?.let {
            runCatching { WallpaperTarget.valueOf(it) }.getOrDefault(WallpaperTarget.HOME)
        } ?: WallpaperTarget.HOME
    }

    fun setTarget(context: Context, target: WallpaperTarget) {
        prefs(context).edit().putString(KEY_TARGET, target.name).apply()
    }

    suspend fun applyWallpaper(context: Context, imageUrl: String, target: WallpaperTarget = getTarget(context)): Result<Unit> {
        return runCatching {
            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .build()
            val result = context.imageLoader.execute(request)
            val drawable = (result as? SuccessResult)?.drawable
                ?: error("Wallpaper image download failed")
            val sourceBitmap = drawable.toBitmap()
            val wallpaperManager = WallpaperManager.getInstance(context)
            val centeredBitmap = createCenteredWallpaperBitmap(context, sourceBitmap)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                when (target) {
                    WallpaperTarget.HOME -> wallpaperManager.setBitmap(
                        centeredBitmap,
                        null,
                        true,
                        WallpaperManager.FLAG_SYSTEM
                    )
                    WallpaperTarget.LOCK -> wallpaperManager.setBitmap(
                        centeredBitmap,
                        null,
                        true,
                        WallpaperManager.FLAG_LOCK
                    )
                    WallpaperTarget.BOTH -> {
                        wallpaperManager.setBitmap(
                            centeredBitmap,
                            null,
                            true,
                            WallpaperManager.FLAG_SYSTEM
                        )
                        wallpaperManager.setBitmap(
                            centeredBitmap,
                            null,
                            true,
                            WallpaperManager.FLAG_LOCK
                        )
                    }
                }
            } else {
                wallpaperManager.setBitmap(centeredBitmap)
            }
        }
    }

    suspend fun applyFeaturedDarshanIfEnabled(context: Context, darshan: Darshan?) {
        if (!isAutoWallpaperEnabled(context) || darshan == null) {
            return
        }

        val featuredImage = darshan.images.firstOrNull { it.isFeatured } ?: darshan.images.firstOrNull() ?: return
        val lastAppliedImageId = prefs(context).getString(KEY_LAST_APPLIED_IMAGE_ID, null)
        if (lastAppliedImageId == featuredImage.id) {
            return
        }

        applyWallpaper(context, featuredImage.imageUrl).onSuccess {
            prefs(context).edit().putString(KEY_LAST_APPLIED_IMAGE_ID, featuredImage.id).apply()
        }
    }

    suspend fun applyImageIfEnabled(context: Context, imageUrl: String, uniqueKey: String) {
        if (!isAutoWallpaperEnabled(context) || imageUrl.isBlank()) {
            return
        }

        val lastAppliedImageId = prefs(context).getString(KEY_LAST_APPLIED_IMAGE_ID, null)
        if (lastAppliedImageId == uniqueKey) {
            return
        }

        applyWallpaper(context, imageUrl).onSuccess {
            prefs(context).edit().putString(KEY_LAST_APPLIED_IMAGE_ID, uniqueKey).apply()
        }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun createCenteredWallpaperBitmap(context: Context, bitmap: Bitmap): Bitmap {
        val displayMetrics = context.resources.displayMetrics
        val targetWidth = displayMetrics.widthPixels.coerceAtLeast(1)
        val targetHeight = displayMetrics.heightPixels.coerceAtLeast(1)

        val bitmapAspect = bitmap.width.toFloat() / bitmap.height.toFloat()
        val targetAspect = targetWidth.toFloat() / targetHeight.toFloat()

        val (cropWidth, cropHeight) = if (bitmapAspect > targetAspect) {
            (bitmap.height * targetAspect).toInt() to bitmap.height
        } else {
            bitmap.width to (bitmap.width / targetAspect).toInt()
        }

        val safeCropWidth = cropWidth.coerceIn(1, bitmap.width)
        val safeCropHeight = cropHeight.coerceIn(1, bitmap.height)
        val startX = ((bitmap.width - safeCropWidth) / 2).coerceAtLeast(0)
        val startY = ((bitmap.height - safeCropHeight) / 2).coerceAtLeast(0)

        val cropped = Bitmap.createBitmap(bitmap, startX, startY, safeCropWidth, safeCropHeight)
        return Bitmap.createScaledBitmap(cropped, targetWidth, targetHeight, true)
    }
}
