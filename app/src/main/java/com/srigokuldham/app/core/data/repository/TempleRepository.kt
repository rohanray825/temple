package com.srigokuldham.app.core.data.repository

import com.srigokuldham.app.core.data.model.BlogPost
import com.srigokuldham.app.core.data.model.Darshan
import com.srigokuldham.app.core.data.model.DarshanImage
import com.srigokuldham.app.core.data.model.EventItem
import com.srigokuldham.app.core.data.model.HomeContent
import com.srigokuldham.app.core.data.model.HomeSliderItem
import com.srigokuldham.app.core.data.model.MediaItem
import com.srigokuldham.app.core.data.model.MediaType
import com.srigokuldham.app.core.data.model.SliderType

interface TempleRepository {
    suspend fun getHomeContent(): HomeContent
    suspend fun getDarshans(): List<Darshan>
    suspend fun getEvents(): List<EventItem>
    suspend fun getVideos(): List<MediaItem>
    suspend fun getLectures(): List<MediaItem>
    suspend fun getBlogs(): List<BlogPost>
}

class FakeTempleRepository : TempleRepository {
    private val darshan = Darshan(
        id = "darshan-today",
        title = "Featured Darshan of the Day",
        date = "Today",
        description = "Offer your morning prayers with today's featured darshan from Sri Gokul Dham.",
        images = listOf(
            DarshanImage(
                id = "darshan-image-featured",
                imageUrl = "https://images.unsplash.com/photo-1524492412937-b28074a5d7da?auto=format&fit=crop&w=1200&q=80",
                caption = "Featured altar darshan",
                isFeatured = true
            ),
            DarshanImage(
                id = "darshan-image-gallery-1",
                imageUrl = "https://images.unsplash.com/photo-1512632578888-169bbbc64f33?auto=format&fit=crop&w=1200&q=80",
                caption = "Temple floral decoration",
                isFeatured = false
            )
        )
    )

    private val events = listOf(
        EventItem(
            id = "event-1",
            title = "Sunday Love Feast",
            eventDateTime = "Sunday, 6:00 PM",
            venue = "Main Temple Hall",
            description = "Kirtan, lecture, and prasadam for the community.",
            coverImageUrl = "https://images.unsplash.com/photo-1461183479101-5a4e4badddfc?auto=format&fit=crop&w=1200&q=80",
            donationEnabled = true,
            upiLink = "upi://pay?pa=donate@srigokuldham&pn=Sri%20Gokul%20Dham&tn=Sunday%20Love%20Feast"
        ),
        EventItem(
            id = "event-2",
            title = "Janmashtami Preparation Seva",
            eventDateTime = "Wednesday, 4:00 PM",
            venue = "Temple Courtyard",
            description = "Join the seva team for decorations and kitchen support.",
            coverImageUrl = "https://images.unsplash.com/photo-1516402707257-787c50fc3898?auto=format&fit=crop&w=1200&q=80",
            donationEnabled = false
        ),
        EventItem(
            id = "event-3",
            title = "Ekadashi Special Kirtan",
            eventDateTime = "Friday, 7:30 PM",
            venue = "Bhajan Hall",
            description = "A contemplative evening of nama sankirtan and satsang.",
            coverImageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1200&q=80",
            donationEnabled = true,
            upiLink = "upi://pay?pa=donate@srigokuldham&pn=Sri%20Gokul%20Dham&tn=Ekadashi%20Special%20Kirtan"
        )
    )

    private val lectures = listOf(
        MediaItem(
            id = "lecture-1",
            title = "Srimad Bhagavatam Class",
            subtitle = "Latest lecture from the temple acharya",
            youtubeUrl = "https://www.youtube.com/",
            thumbnailUrl = "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80",
            type = MediaType.LECTURE
        )
    )

    private val videos = listOf(
        MediaItem(
            id = "video-1",
            title = "Temple Festival Highlights",
            subtitle = "Latest community video",
            youtubeUrl = "https://www.youtube.com/",
            thumbnailUrl = "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?auto=format&fit=crop&w=1200&q=80",
            type = MediaType.VIDEO
        ),
        MediaItem(
            id = "video-2",
            title = "Morning Aarti Moments",
            subtitle = "Fresh upload from the temple channel",
            youtubeUrl = "https://www.youtube.com/",
            thumbnailUrl = "https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?auto=format&fit=crop&w=1200&q=80",
            type = MediaType.VIDEO
        )
    )

    private val blogs = listOf(
        BlogPost(
            id = "blog-1",
            title = "Why Daily Darshan Matters",
            excerpt = "A short reflection on anchoring the day with remembrance and seva.",
            body = "Daily darshan gently resets the mind toward remembrance, gratitude, and service. Beginning the day with the Lord's form helps carry devotion into work, family life, and every small decision that follows.",
            authorName = "Temple Team",
            coverImageUrl = "https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=1200&q=80",
            likeCount = 42,
            commentCount = 8
        ),
        BlogPost(
            id = "blog-2",
            title = "Preparing for Janmashtami Seva",
            excerpt = "How devotees can participate joyfully in the upcoming festival preparations.",
            body = "Janmashtami seva becomes beautiful when many small offerings come together. Flower preparation, altar support, kitchen seva, and guest hospitality all help create a devotional experience for everyone who visits the temple.",
            authorName = "Temple Team",
            coverImageUrl = "https://images.unsplash.com/photo-1505253213348-cd54c92b37d6?auto=format&fit=crop&w=1200&q=80",
            likeCount = 27,
            commentCount = 5
        )
    )

    override suspend fun getHomeContent(): HomeContent {
        val featuredSocial = blogs.firstOrNull()
        val sliderItems = buildList {
            featuredSocial?.let { blog ->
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
            } ?: events.firstOrNull()?.let { event ->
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

            add(
                HomeSliderItem(
                    id = darshan.id,
                    type = SliderType.DARSHAN,
                    title = darshan.title,
                    subtitle = darshan.date,
                    imageUrl = darshan.images.first().imageUrl,
                    targetRoute = "darshan",
                    sortPriority = 1
                )
            )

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

        return HomeContent(
            sliderItems = sliderItems.take(4),
            featuredDarshan = darshan,
            upcomingEvents = events,
            latestVideos = videos,
            latestLectures = lectures,
            recentBlogs = blogs
        )
    }

    override suspend fun getDarshans(): List<Darshan> = listOf(darshan)
    override suspend fun getEvents(): List<EventItem> = events
    override suspend fun getVideos(): List<MediaItem> = videos
    override suspend fun getLectures(): List<MediaItem> = lectures
    override suspend fun getBlogs(): List<BlogPost> = blogs
}
