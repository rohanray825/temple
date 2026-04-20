package com.srigokuldham.app.core.data.model

data class UserProfile(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String?,
    val phoneNumber: String,
    val gender: String,
    val age: String,
)

data class DarshanImage(
    val id: String,
    val imageUrl: String,
    val caption: String,
    val isFeatured: Boolean,
)

data class Darshan(
    val id: String,
    val title: String,
    val date: String,
    val description: String,
    val images: List<DarshanImage>,
)

data class EventItem(
    val id: String,
    val title: String,
    val eventDateTime: String,
    val venue: String,
    val description: String,
    val coverImageUrl: String,
    val donationEnabled: Boolean,
    val upiLink: String? = null,
)

enum class MediaType {
    VIDEO,
    LECTURE,
}

data class MediaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val youtubeUrl: String,
    val thumbnailUrl: String,
    val type: MediaType,
)

data class BlogPost(
    val id: String,
    val title: String,
    val excerpt: String,
    val body: String,
    val authorName: String,
    val coverImageUrl: String,
    val likeCount: Int,
    val commentCount: Int,
)

enum class SliderType {
    BLOG,
    DARSHAN,
    EVENT,
    LECTURE,
    VIDEO,
}

data class HomeSliderItem(
    val id: String,
    val type: SliderType,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val targetRoute: String,
    val sortPriority: Int,
)

data class HomeContent(
    val sliderItems: List<HomeSliderItem>,
    val featuredDarshan: Darshan?,
    val upcomingEvents: List<EventItem>,
    val latestVideos: List<MediaItem>,
    val latestLectures: List<MediaItem>,
    val recentBlogs: List<BlogPost>,
)
