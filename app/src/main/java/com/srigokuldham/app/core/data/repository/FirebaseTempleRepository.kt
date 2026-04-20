package com.srigokuldham.app.core.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.srigokuldham.app.core.data.model.BlogPost
import com.srigokuldham.app.core.data.model.Darshan
import com.srigokuldham.app.core.data.model.DarshanImage
import com.srigokuldham.app.core.data.model.EventItem
import com.srigokuldham.app.core.data.model.HomeContent
import com.srigokuldham.app.core.data.model.HomeSliderItem
import com.srigokuldham.app.core.data.model.MediaItem
import com.srigokuldham.app.core.data.model.MediaType
import com.srigokuldham.app.core.data.model.SliderType
import com.srigokuldham.app.wallpaper.TempleWallpaperManager
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class FirebaseTempleRepository(
    context: Context,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val fallbackRepository: TempleRepository = FakeTempleRepository(),
) : TempleRepository {
    private companion object {
        const val TAG = "FirebaseTempleRepo"
        const val CACHE_TTL_MS = 60_000L
        const val MAX_CACHE_ITEMS = 7
        const val PREFS_NAME = "temple_content_cache"
        const val KEY_DARSHANS = "cached_darshans"
        const val KEY_EVENTS = "cached_events"
        const val KEY_VIDEOS = "cached_videos"
        const val KEY_LECTURES = "cached_lectures"
        const val KEY_BLOGS = "cached_blogs"
    }

    private data class CacheEntry<T>(val value: T, val timestampMs: Long)

    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val listeners = mutableListOf<ListenerRegistration>()
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var homeContentCache: CacheEntry<HomeContent>? = null
    private var darshanCache: CacheEntry<List<Darshan>>? = null
    private var eventCache: CacheEntry<List<EventItem>>? = null
    private var videoCache: CacheEntry<List<MediaItem>>? = null
    private var lectureCache: CacheEntry<List<MediaItem>>? = null
    private var blogCache: CacheEntry<List<BlogPost>>? = null

    init {
        startRealtimeSync()
    }

    override suspend fun getHomeContent(): HomeContent {
        getValidCache(homeContentCache)?.let { return it }

        val fallbackContent = fallbackRepository.getHomeContent()
        val content = coroutineScope {
            val darshansDeferred = async { getDarshans() }
            val eventsDeferred = async { getEvents() }
            val videosDeferred = async { getVideos() }
            val lecturesDeferred = async { getLectures() }
            val blogsDeferred = async { getBlogs() }

            val darshans = darshansDeferred.await()
            val events = eventsDeferred.await()
            val videos = videosDeferred.await()
            val lectures = lecturesDeferred.await()
            val blogs = blogsDeferred.await()
            val featuredDarshan = darshans.firstOrNull()
            val featuredSocialBlog = blogs.firstOrNull()
            val featuredSocialEvent = if (featuredSocialBlog == null) events.firstOrNull() else null

            val sliderItems = buildList {
                featuredSocialBlog?.let { blog ->
                    add(
                        HomeSliderItem(
                            id = blog.id,
                            type = SliderType.BLOG,
                            title = blog.title,
                            subtitle = blog.authorName.ifBlank { "Latest post" },
                            imageUrl = blog.coverImageUrl,
                            targetRoute = "blogs",
                            sortPriority = 0
                        )
                    )
                }
                featuredSocialEvent?.let { event ->
                    add(
                        HomeSliderItem(
                            id = event.id,
                            type = SliderType.EVENT,
                            title = event.title,
                            subtitle = event.eventDateTime,
                            imageUrl = event.coverImageUrl,
                            targetRoute = "events",
                            sortPriority = 0
                        )
                    )
                }

                featuredDarshan?.let { darshan ->
                    add(
                        HomeSliderItem(
                            id = darshan.id,
                            type = SliderType.DARSHAN,
                            title = darshan.title,
                            subtitle = darshan.date,
                            imageUrl = darshan.images.firstOrNull()?.imageUrl.orEmpty(),
                            targetRoute = "darshan",
                            sortPriority = 1
                        )
                    )
                }

                lectures.firstOrNull()?.let { lecture ->
                    add(
                        HomeSliderItem(
                            id = lecture.id,
                            type = SliderType.LECTURE,
                            title = lecture.title,
                            subtitle = lecture.subtitle,
                            imageUrl = lecture.thumbnailUrl,
                            targetRoute = "media",
                            sortPriority = 2
                        )
                    )
                }

                videos.firstOrNull()?.let { video ->
                    add(
                        HomeSliderItem(
                            id = video.id,
                            type = SliderType.VIDEO,
                            title = video.title,
                            subtitle = video.subtitle,
                            imageUrl = video.thumbnailUrl,
                            targetRoute = "media",
                            sortPriority = 3
                        )
                    )
                }
            }

            fallbackContent.copy(
                sliderItems = sliderItems.take(4),
                featuredDarshan = featuredDarshan,
                upcomingEvents = events,
                latestVideos = videos,
                latestLectures = lectures,
                recentBlogs = blogs,
            )
        }

        homeContentCache = CacheEntry(content, System.currentTimeMillis())
        return content
    }

    override suspend fun getDarshans(): List<Darshan> {
        getValidCache(darshanCache)?.let { return it }

        loadDarshansFromDisk().takeIf { it.isNotEmpty() }?.let { cached ->
            darshanCache = CacheEntry(cached, System.currentTimeMillis())
            return cached
        }

        return try {
            val snapshot = firestore.collection("darshans")
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(MAX_CACHE_ITEMS.toLong())
                .get()
                .await()

            val darshans = snapshot.toDarshans()
                .sortedByDescending { it.date }
                .take(MAX_CACHE_ITEMS)

            resolveDarshans(darshans)
        } catch (exception: Exception) {
            Log.e(TAG, "Darshan fetch failed. Falling back to sample content.", exception)
            fallbackRepository.getDarshans()
        }
    }

    override suspend fun getEvents(): List<EventItem> {
        getValidCache(eventCache)?.let { return it }

        loadEventsFromDisk().takeIf { it.isNotEmpty() }?.let { cached ->
            eventCache = CacheEntry(cached, System.currentTimeMillis())
            return cached
        }

        return try {
            val snapshot = firestore.collection("events")
                .orderBy("eventDateTime", Query.Direction.ASCENDING)
                .get()
                .await()

            val events = snapshot.toUpcomingEvents(deletePastEvents = true)
            resolveEvents(events)
        } catch (exception: Exception) {
            Log.e(TAG, "Event fetch failed. Falling back to sample content.", exception)
            fallbackRepository.getEvents()
        }
    }

    override suspend fun getVideos(): List<MediaItem> = getMediaCollection(
        collectionName = "videos",
        mediaType = MediaType.VIDEO,
        cacheKey = KEY_VIDEOS,
        inMemoryCache = videoCache,
        fallback = fallbackRepository.getVideos()
    ) { videoCache = it }

    override suspend fun getLectures(): List<MediaItem> = getMediaCollection(
        collectionName = "lectures",
        mediaType = MediaType.LECTURE,
        cacheKey = KEY_LECTURES,
        inMemoryCache = lectureCache,
        fallback = fallbackRepository.getLectures()
    ) { lectureCache = it }

    override suspend fun getBlogs(): List<BlogPost> {
        getValidCache(blogCache)?.let { return it }

        loadBlogsFromDisk().takeIf { it.isNotEmpty() }?.let { cached ->
            blogCache = CacheEntry(cached, System.currentTimeMillis())
            return cached
        }

        return try {
            val snapshot = firestore.collection("blogs")
                .orderBy("publishedAt", Query.Direction.DESCENDING)
                .limit(MAX_CACHE_ITEMS.toLong())
                .get()
                .await()

            val blogs = snapshot.toBlogs()
            resolveBlogs(blogs)
        } catch (exception: Exception) {
            Log.e(TAG, "Blog fetch failed. Falling back to sample content.", exception)
            fallbackRepository.getBlogs()
        }
    }

    private suspend fun getMediaCollection(
        collectionName: String,
        mediaType: MediaType,
        cacheKey: String,
        inMemoryCache: CacheEntry<List<MediaItem>>?,
        fallback: List<MediaItem>,
        updateCache: (CacheEntry<List<MediaItem>>) -> Unit,
    ): List<MediaItem> {
        getValidCache(inMemoryCache)?.let { return it }

        loadMediaFromDisk(cacheKey, mediaType).takeIf { it.isNotEmpty() }?.let { cached ->
            updateCache(CacheEntry(cached, System.currentTimeMillis()))
            return cached
        }

        return try {
            val snapshot = firestore.collection(collectionName)
                .orderBy("publishedAt", Query.Direction.DESCENDING)
                .limit(MAX_CACHE_ITEMS.toLong())
                .get()
                .await()

            val items = snapshot.toMedia(mediaType)
            resolveMedia(items, mediaType, cacheKey, fallback, updateCache)
        } catch (exception: Exception) {
            Log.e(TAG, "Media fetch failed for $collectionName. Falling back to sample content.", exception)
            fallback
        }
    }

    private fun startRealtimeSync() {
        if (listeners.isNotEmpty()) {
            return
        }

        listeners += firestore.collection("darshans")
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(MAX_CACHE_ITEMS.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Darshan listener failed.", error)
                    return@addSnapshotListener
                }
                snapshot ?: return@addSnapshotListener
                val darshans = snapshot.toDarshans()
                    .sortedByDescending { it.date }
                    .take(MAX_CACHE_ITEMS)
                if (darshans.isNotEmpty()) {
                    resolveDarshans(darshans)
                }
            }

        listeners += firestore.collection("events")
            .orderBy("eventDateTime", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Event listener failed.", error)
                    return@addSnapshotListener
                }
                snapshot ?: return@addSnapshotListener
                val events = snapshot.toUpcomingEvents(deletePastEvents = true)
                if (events.isNotEmpty()) {
                    resolveEvents(events)
                }
            }

        listOf("videos" to MediaType.VIDEO, "lectures" to MediaType.LECTURE).forEach { (collectionName, mediaType) ->
            listeners += firestore.collection(collectionName)
                .orderBy("publishedAt", Query.Direction.DESCENDING)
                .limit(MAX_CACHE_ITEMS.toLong())
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "$collectionName listener failed.", error)
                        return@addSnapshotListener
                    }
                    snapshot ?: return@addSnapshotListener
                    val items = snapshot.toMedia(mediaType)
                    if (items.isNotEmpty()) {
                        val cacheKey = if (mediaType == MediaType.VIDEO) KEY_VIDEOS else KEY_LECTURES
                        resolveMedia(
                            items = items,
                            mediaType = mediaType,
                            cacheKey = cacheKey,
                            fallback = emptyList(),
                            updateCache = { entry ->
                                when (mediaType) {
                                    MediaType.VIDEO -> videoCache = entry
                                    MediaType.LECTURE -> lectureCache = entry
                                }
                            }
                        )
                    }
                }
        }

        listeners += firestore.collection("blogs")
            .orderBy("publishedAt", Query.Direction.DESCENDING)
            .limit(MAX_CACHE_ITEMS.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Blog listener failed.", error)
                    return@addSnapshotListener
                }
                snapshot ?: return@addSnapshotListener
                val blogs = snapshot.toBlogs()
                if (blogs.isNotEmpty()) {
                    resolveBlogs(blogs)
                }
            }
    }

    private fun QuerySnapshot.toUpcomingEvents(deletePastEvents: Boolean): List<EventItem> {
        val now = LocalDateTime.now()

        val events = documents.mapNotNull { document ->
            if (document.getBoolean("published") == false) {
                return@mapNotNull null
            }

            val title = document.getString("title") ?: return@mapNotNull null
            val eventDateTime = document.getString("eventDateTime").orEmpty()
            val parsedDate = parseEventDate(eventDateTime)

            if (parsedDate != null && parsedDate.isBefore(now)) {
                if (deletePastEvents) {
                    firestore.collection("events").document(document.id).delete()
                        .addOnFailureListener { error ->
                            Log.w(TAG, "Failed to delete past event ${document.id}.", error)
                        }
                }
                return@mapNotNull null
            }

            EventItem(
                id = document.id,
                title = title,
                eventDateTime = eventDateTime,
                venue = document.getString("venue").orEmpty(),
                description = document.getString("description").orEmpty(),
                coverImageUrl = document.getString("coverImageUrl").orEmpty(),
                donationEnabled = document.getBoolean("donationEnabled") ?: false,
                upiLink = document.getString("upiLink")
            )
        }

        return events.take(MAX_CACHE_ITEMS)
    }

    private fun QuerySnapshot.toBlogs(): List<BlogPost> {
        return documents.mapNotNull { document ->
            if (document.getBoolean("published") == false) {
                return@mapNotNull null
            }

            val title = document.getString("title") ?: return@mapNotNull null

            BlogPost(
                id = document.id,
                title = title,
                excerpt = document.getString("excerpt")
                    ?: document.getString("body").orEmpty().take(140),
                body = document.getString("body")
                    ?: document.getString("excerpt").orEmpty(),
                authorName = document.getString("authorName").orEmpty(),
                coverImageUrl = document.getString("coverImageUrl").orEmpty(),
                likeCount = (document.getLong("likeCount") ?: 0L).toInt(),
                commentCount = (document.getLong("commentCount") ?: 0L).toInt()
            )
        }.take(MAX_CACHE_ITEMS)
    }

    private fun QuerySnapshot.toMedia(mediaType: MediaType): List<MediaItem> {
        return documents.mapNotNull { document ->
            if (document.getBoolean("published") == false) {
                return@mapNotNull null
            }

            val title = document.getString("title") ?: return@mapNotNull null
            val youtubeUrl = document.getString("youtubeUrl") ?: return@mapNotNull null

            MediaItem(
                id = document.id,
                title = title,
                subtitle = document.getString("subtitle")
                    ?: document.getString("publishedAt").orEmpty(),
                youtubeUrl = youtubeUrl,
                thumbnailUrl = document.getString("thumbnailUrl").orEmpty(),
                type = mediaType
            )
        }.take(MAX_CACHE_ITEMS)
    }

    private fun QuerySnapshot.toDarshans(): List<Darshan> {
        return documents.mapNotNull { document ->
            if (document.getBoolean("published") == false) {
                return@mapNotNull null
            }

            val date = document.getString("date").orEmpty()
            val title = document.getString("title")
                ?.takeIf { it.isNotBlank() }
                ?: "Daily Darshan${if (date.isNotBlank()) " - $date" else ""}"
            val description = document.getString("description").orEmpty()
            val images = parseImages(document.get("images"))

            if (images.isEmpty()) {
                return@mapNotNull null
            }

            Darshan(
                id = document.id,
                title = title,
                date = date,
                description = description,
                images = images.sortedWith(
                    compareByDescending<DarshanImage> { it.isFeatured }.thenBy { it.id }
                )
            )
        }.take(MAX_CACHE_ITEMS)
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseImages(rawImages: Any?): List<DarshanImage> {
        val imageMaps = rawImages as? List<*> ?: return emptyList()
        return imageMaps.mapNotNull { image ->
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
    }

    private fun parseEventDate(value: String): LocalDateTime? {
        if (value.isBlank()) {
            return null
        }

        return try {
            LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    private fun resolveDarshans(items: List<Darshan>): List<Darshan> {
        val resolved = items.take(MAX_CACHE_ITEMS)
        darshanCache = CacheEntry(resolved, System.currentTimeMillis())
        persistDarshans(resolved)
        invalidateHomeCache()
        repositoryScope.launch {
            TempleWallpaperManager.applyFeaturedDarshanIfEnabled(appContext, resolved.firstOrNull())
        }
        return resolved
    }

    private fun resolveEvents(items: List<EventItem>): List<EventItem> {
        val resolved = items.take(MAX_CACHE_ITEMS)
        eventCache = CacheEntry(resolved, System.currentTimeMillis())
        persistEvents(resolved)
        invalidateHomeCache()
        return resolved
    }

    private fun resolveBlogs(items: List<BlogPost>): List<BlogPost> {
        val resolved = items.take(MAX_CACHE_ITEMS)
        blogCache = CacheEntry(resolved, System.currentTimeMillis())
        persistBlogs(resolved)
        invalidateHomeCache()
        return resolved
    }

    private fun resolveMedia(
        items: List<MediaItem>,
        mediaType: MediaType,
        cacheKey: String,
        fallback: List<MediaItem>,
        updateCache: (CacheEntry<List<MediaItem>>) -> Unit,
    ): List<MediaItem> {
        val resolved = items.take(MAX_CACHE_ITEMS).ifEmpty { fallback.take(MAX_CACHE_ITEMS) }
        if (resolved.isNotEmpty()) {
            updateCache(CacheEntry(resolved, System.currentTimeMillis()))
            persistMedia(cacheKey, resolved)
            invalidateHomeCache()
        }
        return resolved
    }

    private fun invalidateHomeCache() {
        homeContentCache = null
    }

    private fun <T> getValidCache(entry: CacheEntry<T>?): T? {
        if (entry == null) {
            return null
        }
        val isFresh = System.currentTimeMillis() - entry.timestampMs < CACHE_TTL_MS
        return entry.value.takeIf { isFresh }
    }

    private fun persistDarshans(items: List<Darshan>) {
        val json = JSONArray().apply {
            items.forEach { darshan ->
                put(
                    JSONObject().apply {
                        put("id", darshan.id)
                        put("title", darshan.title)
                        put("date", darshan.date)
                        put("description", darshan.description)
                        put(
                            "images",
                            JSONArray().apply {
                                darshan.images.forEach { image ->
                                    put(
                                        JSONObject().apply {
                                            put("id", image.id)
                                            put("imageUrl", image.imageUrl)
                                            put("caption", image.caption)
                                            put("isFeatured", image.isFeatured)
                                        }
                                    )
                                }
                            }
                        )
                    }
                )
            }
        }
        preferences.edit().putString(KEY_DARSHANS, json.toString()).apply()
    }

    private fun persistEvents(items: List<EventItem>) {
        val json = JSONArray().apply {
            items.forEach { event ->
                put(
                    JSONObject().apply {
                        put("id", event.id)
                        put("title", event.title)
                        put("eventDateTime", event.eventDateTime)
                        put("venue", event.venue)
                        put("description", event.description)
                        put("coverImageUrl", event.coverImageUrl)
                        put("donationEnabled", event.donationEnabled)
                        put("upiLink", event.upiLink)
                    }
                )
            }
        }
        preferences.edit().putString(KEY_EVENTS, json.toString()).apply()
    }

    private fun persistMedia(key: String, items: List<MediaItem>) {
        val json = JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("title", item.title)
                        put("subtitle", item.subtitle)
                        put("youtubeUrl", item.youtubeUrl)
                        put("thumbnailUrl", item.thumbnailUrl)
                        put("type", item.type.name)
                    }
                )
            }
        }
        preferences.edit().putString(key, json.toString()).apply()
    }

    private fun persistBlogs(items: List<BlogPost>) {
        val json = JSONArray().apply {
            items.forEach { blog ->
                put(
                    JSONObject().apply {
                        put("id", blog.id)
                        put("title", blog.title)
                        put("excerpt", blog.excerpt)
                        put("body", blog.body)
                        put("authorName", blog.authorName)
                        put("coverImageUrl", blog.coverImageUrl)
                        put("likeCount", blog.likeCount)
                        put("commentCount", blog.commentCount)
                    }
                )
            }
        }
        preferences.edit().putString(KEY_BLOGS, json.toString()).apply()
    }

    private fun loadDarshansFromDisk(): List<Darshan> {
        return parseArray(KEY_DARSHANS) { item ->
            Darshan(
                id = item.optString("id"),
                title = item.optString("title"),
                date = item.optString("date"),
                description = item.optString("description"),
                images = item.optJSONArray("images").toDarshanImages()
            )
        }.filter { it.images.isNotEmpty() }.take(MAX_CACHE_ITEMS)
    }

    private fun loadEventsFromDisk(): List<EventItem> {
        return parseArray(KEY_EVENTS) { item ->
            EventItem(
                id = item.optString("id"),
                title = item.optString("title"),
                eventDateTime = item.optString("eventDateTime"),
                venue = item.optString("venue"),
                description = item.optString("description"),
                coverImageUrl = item.optString("coverImageUrl"),
                donationEnabled = item.optBoolean("donationEnabled"),
                upiLink = item.optString("upiLink").takeIf { it.isNotBlank() }
            )
        }.take(MAX_CACHE_ITEMS)
    }

    private fun loadMediaFromDisk(key: String, mediaType: MediaType): List<MediaItem> {
        return parseArray(key) { item ->
            MediaItem(
                id = item.optString("id"),
                title = item.optString("title"),
                subtitle = item.optString("subtitle"),
                youtubeUrl = item.optString("youtubeUrl"),
                thumbnailUrl = item.optString("thumbnailUrl"),
                type = item.optString("type")
                    .takeIf { it.isNotBlank() }
                    ?.let { MediaType.valueOf(it) }
                    ?: mediaType
            )
        }.take(MAX_CACHE_ITEMS)
    }

    private fun loadBlogsFromDisk(): List<BlogPost> {
        return parseArray(KEY_BLOGS) { item ->
            BlogPost(
                id = item.optString("id"),
                title = item.optString("title"),
                excerpt = item.optString("excerpt"),
                body = item.optString("body"),
                authorName = item.optString("authorName"),
                coverImageUrl = item.optString("coverImageUrl"),
                likeCount = item.optInt("likeCount"),
                commentCount = item.optInt("commentCount")
            )
        }.take(MAX_CACHE_ITEMS)
    }

    private fun JSONArray?.toDarshanImages(): List<DarshanImage> {
        if (this == null) {
            return emptyList()
        }

        return buildList {
            for (index in 0 until length()) {
                val item = optJSONObject(index) ?: continue
                add(
                    DarshanImage(
                        id = item.optString("id"),
                        imageUrl = item.optString("imageUrl"),
                        caption = item.optString("caption"),
                        isFeatured = item.optBoolean("isFeatured")
                    )
                )
            }
        }
    }

    private fun <T> parseArray(key: String, mapper: (JSONObject) -> T): List<T> {
        val raw = preferences.getString(key, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    add(mapper(item))
                }
            }
        } catch (exception: Exception) {
            Log.w(TAG, "Failed to parse cached payload for $key.", exception)
            emptyList()
        }
    }
}
