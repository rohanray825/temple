package com.srigokuldham.app.ui

import android.Manifest
import android.app.DownloadManager
import android.graphics.Bitmap
import android.content.Intent
import android.content.pm.PackageManager
import android.app.WallpaperManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.composed
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import androidx.media3.common.MediaItem as PlayerMediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.srigokuldham.app.R
import com.srigokuldham.app.auth.AuthUiState
import com.srigokuldham.app.auth.AuthViewModel
import com.srigokuldham.app.auth.SessionRepository
import com.srigokuldham.app.auth.SessionState
import com.srigokuldham.app.core.data.model.BlogPost
import com.srigokuldham.app.core.data.model.Darshan
import com.srigokuldham.app.core.data.model.DarshanImage
import com.srigokuldham.app.core.data.model.EventItem
import com.srigokuldham.app.core.data.model.HomeSliderItem
import com.srigokuldham.app.core.data.model.MediaItem
import com.srigokuldham.app.core.data.model.MediaType
import com.srigokuldham.app.core.data.model.SliderType
import com.srigokuldham.app.core.data.model.UserProfile
import com.srigokuldham.app.core.data.repository.TempleRepository
import com.srigokuldham.app.core.designsystem.SriGokulDhamTheme
import com.srigokuldham.app.home.HomeViewModel
import com.srigokuldham.app.notifications.NotificationTarget
import com.srigokuldham.app.wallpaper.TempleWallpaperManager
import com.srigokuldham.app.wallpaper.WallpaperTarget
import com.srigokuldham.app.wallpaper.TempleWallpaperSyncScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

private enum class BottomDestination(val label: String) {
    HOME("Home"),
    DARSHAN("Darshan"),
    SOCIAL("Social"),
    MEDIA("Media"),
    MORE("More"),
}

private enum class SocialTab {
    EVENTS,
    BLOGS,
}

private sealed interface ContentDetail {
    val title: String

    data class DarshanItem(val darshan: Darshan) : ContentDetail {
        override val title: String = darshan.title
    }

    data class EventItemDetail(val event: EventItem) : ContentDetail {
        override val title: String = event.title
    }

    data class BlogItem(val blog: BlogPost) : ContentDetail {
        override val title: String = blog.title
    }

    data class MediaItemDetail(val media: MediaItem) : ContentDetail {
        override val title: String = media.title
    }
}

@Composable
@UnstableApi
fun SriGokulDhamApp(
    contentRepository: TempleRepository,
    sessionRepository: SessionRepository,
    notificationTarget: NotificationTarget? = null,
    onNotificationHandled: () -> Unit = {},
) {
    SriGokulDhamTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val sessionState by sessionRepository.sessionState.collectAsState()
            AnimatedContent(
                targetState = sessionState,
                transitionSpec = {
                    (fadeIn(tween(320)) + slideInHorizontally(initialOffsetX = { it / 8 }) + scaleIn(initialScale = 0.98f)) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally(targetOffsetX = { -it / 10 }) + scaleOut(targetScale = 0.99f))
                },
                label = "session_content"
            ) { state ->
                when (state) {
                    SessionState.Loading -> SplashScreen()
                    SessionState.SignedOut -> {
                        val authViewModel = remember(sessionRepository) { AuthViewModel(sessionRepository) }
                        val authUiState by authViewModel.uiState.collectAsState()
                        AuthScreen(
                            uiState = authUiState,
                            onSignIn = authViewModel::signIn
                        )
                    }

                    is SessionState.NeedsProfile -> {
                        val scope = rememberCoroutineScope()
                        ProfileSetupScreen(
                            userName = state.user.displayName,
                            onSubmit = { name, phone, gender, age ->
                                scope.launch {
                                    sessionRepository.saveProfile(name, phone, gender, age)
                                }
                            }
                        )
                    }

                    is SessionState.Authenticated -> {
                        val scope = rememberCoroutineScope()
                        MainTempleScaffold(
                            profile = state.profile,
                            contentRepository = contentRepository,
                            onSignOut = { scope.launch { sessionRepository.signOut() } },
                            notificationTarget = notificationTarget,
                            onNotificationHandled = onNotificationHandled
                        )
                    }
                }
            }
        }
    }
}

@Composable
@UnstableApi
private fun SplashScreen() {
    val glow by rememberInfiniteTransition(label = "splash_glow").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_glow_value"
    )
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        SplashVideoBackground()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB8020617),
                            Color(0x66020A16),
                            Color(0xCC020617)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(320.dp)
                .graphicsLayer {
                    alpha = 0.18f + (glow * 0.12f)
                    scaleX = 1f + (glow * 0.12f)
                    scaleY = 1f + (glow * 0.12f)
                }
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF38BDF8), Color(0x008B5CF6))
                    ),
                    shape = CircleShape
                )
        )
        Column(
            modifier = Modifier.padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(Color(0x2BFFFFFF))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            listOf(Color(0xCCFFFFFF), Color(0x6638BDF8), Color(0x998B5CF6))
                        ),
                        shape = RoundedCornerShape(40.dp)
                    )
                    .padding(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.iconimage),
                    contentDescription = "Sri Gokul Dham app icon",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Sri Gokul Dham",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFFF8FAFC)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Darshan, devotion, and daily rhythm",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFE2E8F0)
            )
        }
    }
}

@Composable
@UnstableApi
private fun SplashVideoBackground() {
    val context = LocalContext.current
    val videoUri = remember {
        Uri.parse("android.resource://${context.packageName}/${R.raw.fast_forward_day_night_wind_rain_animation}")
    }
    val exoPlayer = remember(context, videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(PlayerMediaItem.fromUri(videoUri))
            repeatMode = Player.REPEAT_MODE_ALL
            playWhenReady = true
            volume = 0f
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { viewContext ->
            PlayerView(viewContext).apply {
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                layoutParams = android.view.ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                player = exoPlayer
            }
        },
        update = { view ->
            view.player = exoPlayer
        }
    )
}

@Composable
private fun AuthScreen(
    uiState: AuthUiState,
    onSignIn: (android.content.Context) -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackgroundBrush())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        GlassCard(contentPadding = PaddingValues(24.dp)) {
            Text(text = "Sri Gokul Dham", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Daily Darshan, events, lectures, blogs, and seva updates in one devotional home.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFCBD5E1)
            )
            Spacer(modifier = Modifier.height(24.dp))
            PremiumButton(
                text = if (uiState.isLoading) "Signing in..." else "Continue with Google",
                onClick = { onSignIn(context) },
                enabled = !uiState.isLoading
            )
            uiState.errorMessage?.let { message ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun ProfileSetupScreen(
    userName: String,
    onSubmit: (String, String, String, String) -> Unit,
) {
    var displayName by remember { androidx.compose.runtime.mutableStateOf(userName) }
    var phoneNumber by remember { androidx.compose.runtime.mutableStateOf("") }
    var gender by remember { androidx.compose.runtime.mutableStateOf("") }
    var age by remember { androidx.compose.runtime.mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackgroundBrush())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                Text("Complete your devotee profile", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "We use this for temple coordination, blog interaction, and donation support.",
                    color = Color(0xFFCBD5E1)
                )
            }
        }
        item { TempleTextField("Name", displayName) { displayName = it } }
        item { TempleTextField("Phone Number", phoneNumber) { phoneNumber = it } }
        item { GenderSelector(selectedGender = gender, onGenderSelected = { gender = it }) }
        item { TempleTextField("Age", age) { age = it } }
        item {
            PremiumButton(
                text = "Complete Profile",
                enabled = displayName.isNotBlank() && phoneNumber.isNotBlank() && gender.isNotBlank() && age.isNotBlank(),
                onClick = { onSubmit(displayName, phoneNumber, gender, age) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainTempleScaffold(
    profile: UserProfile,
    contentRepository: TempleRepository,
    onSignOut: () -> Unit,
    notificationTarget: NotificationTarget?,
    onNotificationHandled: () -> Unit,
) {
    var selectedDestination by remember { mutableIntStateOf(BottomDestination.HOME.ordinal) }
    var activeDetail by remember { mutableStateOf<ContentDetail?>(null) }
    NotificationPermissionEffect()

    LaunchedEffect(notificationTarget?.contentType, notificationTarget?.contentId) {
        val target = notificationTarget ?: return@LaunchedEffect
        when (target.contentType) {
            "darshans" -> {
                contentRepository.getDarshans()
                    .firstOrNull { it.id == target.contentId }
                    ?.let { darshan ->
                        selectedDestination = BottomDestination.DARSHAN.ordinal
                        activeDetail = ContentDetail.DarshanItem(darshan)
                    }
            }
            "events" -> {
                contentRepository.getEvents()
                    .firstOrNull { it.id == target.contentId }
                    ?.let { event ->
                        selectedDestination = BottomDestination.SOCIAL.ordinal
                        activeDetail = ContentDetail.EventItemDetail(event)
                    }
            }
            "blogs" -> {
                contentRepository.getBlogs()
                    .firstOrNull { it.id == target.contentId }
                    ?.let { blog ->
                        selectedDestination = BottomDestination.SOCIAL.ordinal
                        activeDetail = ContentDetail.BlogItem(blog)
                    }
            }
            "videos" -> {
                contentRepository.getVideos()
                    .firstOrNull { it.id == target.contentId }
                    ?.let { media ->
                        selectedDestination = BottomDestination.MEDIA.ordinal
                        activeDetail = ContentDetail.MediaItemDetail(media)
                    }
            }
            "lectures" -> {
                contentRepository.getLectures()
                    .firstOrNull { it.id == target.contentId }
                    ?.let { media ->
                        selectedDestination = BottomDestination.MEDIA.ordinal
                        activeDetail = ContentDetail.MediaItemDetail(media)
                    }
            }
        }
        onNotificationHandled()
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                colors = androidx.compose.material3.TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0x440F172A),
                    titleContentColor = Color(0xFFF8FAFC)
                ),
                navigationIcon = {
                    activeDetail?.let {
                        TextButton(onClick = { activeDetail = null }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFFF8FAFC)
                            )
                        }
                    }
                },
                title = {
                    Text(
                        activeDetail?.title ?: when (BottomDestination.entries[selectedDestination]) {
                            BottomDestination.HOME -> "Sri Gokul Dham"
                            BottomDestination.DARSHAN -> "Daily Darshan"
                            BottomDestination.SOCIAL -> "Social"
                            BottomDestination.MEDIA -> "Media"
                            BottomDestination.MORE -> "More"
                        }
                    )
                }
            )
        },
        bottomBar = {
            if (activeDetail == null) {
                NavigationBar(
                    containerColor = Color(0xAA0F172A),
                    tonalElevation = 0.dp
                ) {
                    val items = listOf(
                        BottomDestination.HOME to Icons.Outlined.Home,
                        BottomDestination.DARSHAN to Icons.Outlined.AutoAwesome,
                        BottomDestination.SOCIAL to Icons.Outlined.Event,
                        BottomDestination.MEDIA to Icons.Outlined.PhotoLibrary,
                        BottomDestination.MORE to Icons.Outlined.Settings,
                    )
                    items.forEach { (destination, icon) ->
                        NavigationBarItem(
                            selected = selectedDestination == destination.ordinal,
                            onClick = { selectedDestination = destination.ordinal },
                            icon = { Icon(icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        if (activeDetail != null) {
            DetailScreen(
                detail = activeDetail!!,
                paddingValues = paddingValues,
                onBack = { activeDetail = null }
            )
        } else {
            AnimatedContent(
                targetState = BottomDestination.entries[selectedDestination],
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInHorizontally(initialOffsetX = { it / 10 })) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally(targetOffsetX = { -it / 12 }))
                },
                label = "nav_content"
            ) { destination ->
                when (destination) {
                    BottomDestination.HOME -> HomeScreen(
                        contentRepository = contentRepository,
                        paddingValues = paddingValues,
                        onOpenDetail = { activeDetail = it },
                        onNavigate = { selectedDestination = it.ordinal }
                    )
                    BottomDestination.DARSHAN -> DarshanScreen(
                        repository = contentRepository,
                        paddingValues = paddingValues,
                        onOpenDetail = { activeDetail = ContentDetail.DarshanItem(it) }
                    )
                    BottomDestination.SOCIAL -> SocialScreen(
                        repository = contentRepository,
                        paddingValues = paddingValues,
                        onOpenDetail = { activeDetail = it }
                    )
                    BottomDestination.MEDIA -> MediaScreen(
                        repository = contentRepository,
                        paddingValues = paddingValues,
                        onOpenDetail = { activeDetail = ContentDetail.MediaItemDetail(it) }
                    )
                    BottomDestination.MORE -> MoreScreen(onSignOut, paddingValues)
                }
            }
        }
    }
}

@Composable
private fun NotificationPermissionEffect() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun HomeScreen(
    contentRepository: TempleRepository,
    paddingValues: PaddingValues,
    onOpenDetail: (ContentDetail) -> Unit,
    onNavigate: (BottomDestination) -> Unit,
) {
    val viewModel = remember(contentRepository) { HomeViewModel(contentRepository) }
    val uiState by viewModel.uiState.collectAsState()
    val homeContent = uiState.homeContent

    if (uiState.isLoading || homeContent == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(appBackgroundBrush()),
            contentAlignment = Alignment.Center
        ) {
            ShimmerLoadingScreen()
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text("Featured Today", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            AutoSlider(
                items = homeContent.sliderItems,
                onItemClick = { sliderItem ->
                    when (sliderItem.type) {
                        SliderType.BLOG -> homeContent.recentBlogs.find { it.id == sliderItem.id }
                            ?.let { onOpenDetail(ContentDetail.BlogItem(it)) }
                        SliderType.DARSHAN -> homeContent.featuredDarshan?.let { onOpenDetail(ContentDetail.DarshanItem(it)) }
                        SliderType.EVENT -> homeContent.upcomingEvents.find { it.id == sliderItem.id }?.let { onOpenDetail(ContentDetail.EventItemDetail(it)) }
                        SliderType.LECTURE, SliderType.VIDEO -> (homeContent.latestLectures + homeContent.latestVideos)
                            .find { it.id == sliderItem.id }
                            ?.let { onOpenDetail(ContentDetail.MediaItemDetail(it)) }
                    }
                }
            )
        }
        item {
            QuickActionsRow(
                onDarshanClick = { onNavigate(BottomDestination.DARSHAN) },
                onSocialClick = { onNavigate(BottomDestination.SOCIAL) },
                onDonateClick = { onNavigate(BottomDestination.MORE) },
                onContactClick = { onNavigate(BottomDestination.MORE) }
            )
        }
        item { SectionTitle("Social Highlights") }
        items(homeContent.upcomingEvents.take(2), key = { it.id }) { event ->
            EventCard(event = event, onClick = { onOpenDetail(ContentDetail.EventItemDetail(event)) })
        }
        items(homeContent.recentBlogs.take(2), key = { it.id }) { blog ->
            BlogCard(blog = blog, onClick = { onOpenDetail(ContentDetail.BlogItem(blog)) })
        }
        item { SectionTitle("Latest Lectures") }
        items(homeContent.latestLectures, key = { it.id }) { item ->
            MediaCard(item = item, onClick = { onOpenDetail(ContentDetail.MediaItemDetail(item)) })
        }
        item { SectionTitle("Latest Videos") }
        items(homeContent.latestVideos, key = { it.id }) { item ->
            MediaCard(item = item, onClick = { onOpenDetail(ContentDetail.MediaItemDetail(item)) })
        }
    }
}

@Composable
private fun AutoSlider(items: List<HomeSliderItem>, onItemClick: (HomeSliderItem) -> Unit) {
    val pagerState = rememberPagerState(pageCount = { items.size })
    LaunchedEffect(items.size) {
        if (items.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(3500)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % items.size)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) { page ->
            val item = items[page]
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 12.dp)
                    .clickable { onItemClick(item) }
                    .graphicsLayer {
                        val pageOffset = ((pagerState.currentPage - page).toFloat()).coerceIn(-1f, 1f)
                        scaleX = 1f - (kotlin.math.abs(pageOffset) * 0.04f)
                        scaleY = 1f - (kotlin.math.abs(pageOffset) * 0.04f)
                        translationY = kotlin.math.abs(pageOffset) * 10f
                    },
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x66111C31)),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(Color(0x888B5CF6), Color(0x8822D3EE)))
                )
            ) {
                Box {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xDD020617))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Text(
                            item.type.name.lowercase().replaceFirstChar { it.uppercase() },
                            color = Color(0xFF67E8F9),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            item.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(item.subtitle, color = Color.White.copy(alpha = 0.92f))
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            items.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier
                        .size(width = if (index == pagerState.currentPage) 26.dp else 8.dp, height = 8.dp)
                        .clip(CircleShape)
                        .background(if (index == pagerState.currentPage) Color(0xFF8B5CF6) else Color(0x3322D3EE))
                )
                if (index != items.lastIndex) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onDarshanClick: () -> Unit,
    onSocialClick: () -> Unit,
    onDonateClick: () -> Unit,
    onContactClick: () -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        item { QuickActionChip("Donate", Icons.Outlined.VolunteerActivism, onDonateClick, highlighted = true) }
        item { QuickActionChip("Darshan", Icons.Outlined.AutoAwesome, onDarshanClick) }
        item { QuickActionChip("Social", Icons.Outlined.Event, onSocialClick) }
        item { QuickActionChip("Contact", Icons.Outlined.Call, onContactClick) }
    }
}

@Composable
private fun QuickActionChip(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    highlighted: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .pressMotion(interaction)
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) Color(0x66F59E0B) else Color(0x55111C31)
        ),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                if (highlighted) {
                    listOf(Color(0xFFF59E0B), Color(0xFFFCD34D))
                } else {
                    listOf(Color(0x668B5CF6), Color(0x6622D3EE))
                }
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = title,
                tint = if (highlighted) Color(0xFFFFF7ED) else Color(0xFF22D3EE)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, color = if (highlighted) Color(0xFFFFF7ED) else Color.Unspecified)
        }
    }
}

@Composable
private fun EventCard(event: EventItem, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .pressMotion(interaction)
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x55111C31)),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(Color(0x5538BDF8), Color(0x668B5CF6)))
        )
    ) {
        Column {
            NetworkImage(url = event.coverImageUrl, height = 180.dp)
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(event.title, style = MaterialTheme.typography.titleMedium)
                Text("${event.eventDateTime} . ${event.venue}", color = Color(0xFF94A3B8))
                Text(event.description, color = Color(0xFFCBD5E1), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("Tap to open event details", color = Color(0xFF22D3EE), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun MediaCard(item: MediaItem, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x55111C31)),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(Color(0x558B5CF6), Color(0x6622D3EE)))
        ),
        modifier = Modifier
            .pressMotion(interaction)
            .clickable(interactionSource = interaction, indication = null) { onClick() }
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            NetworkImage(url = item.thumbnailUrl, height = 92.dp, width = 120.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(item.subtitle, color = Color(0xFFCBD5E1), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    if (item.type.name == "LECTURE") "Daily Lecture" else "Latest Video",
                    color = Color(0xFF22D3EE),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun BlogCard(blog: BlogPost, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .pressMotion(interaction)
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x55111C31)),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(Color(0x668B5CF6), Color(0x5538BDF8)))
        )
    ) {
        Column {
            NetworkImage(url = blog.coverImageUrl, height = 180.dp)
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(blog.title, style = MaterialTheme.typography.titleMedium)
                Text(blog.excerpt, color = Color(0xFFCBD5E1))
                Text("${blog.likeCount} likes . ${blog.commentCount} comments", color = Color(0xFF94A3B8))
                Text("Tap to open likes and comments", color = Color(0xFF22D3EE), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun DarshanScreen(
    repository: TempleRepository,
    paddingValues: PaddingValues,
    onOpenDetail: (Darshan) -> Unit,
) {
    val darshans by produceState(initialValue = emptyList<Darshan>(), repository) {
        value = repository.getDarshans()
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(darshans) { darshan ->
            Card(
                modifier = Modifier.clickable { onOpenDetail(darshan) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x55111C31)),
                border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(Color(0x668B5CF6), Color(0x5538BDF8))))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    NetworkImage(url = darshan.images.first().imageUrl, height = 220.dp)
                    Text(darshan.title, style = MaterialTheme.typography.titleLarge)
                    Text(darshan.description, color = Color(0xFFCBD5E1))
                    Text("Tap to open darshan gallery", color = Color(0xFF22D3EE), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SocialScreen(
    repository: TempleRepository,
    paddingValues: PaddingValues,
    onOpenDetail: (ContentDetail) -> Unit,
) {
    val events by produceState(initialValue = emptyList<EventItem>(), repository) {
        value = repository.getEvents()
    }
    val blogs by produceState(initialValue = emptyList<BlogPost>(), repository) {
        value = repository.getBlogs()
    }
    var selectedTab by remember { mutableStateOf(SocialTab.EVENTS) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                Text("Social", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Temple events and community blog updates live together here so nothing gets buried.",
                    color = Color(0xFFCBD5E1)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(
                        selected = selectedTab == SocialTab.EVENTS,
                        onClick = { selectedTab = SocialTab.EVENTS },
                        label = { Text("Events") }
                    )
                    FilterChip(
                        selected = selectedTab == SocialTab.BLOGS,
                        onClick = { selectedTab = SocialTab.BLOGS },
                        label = { Text("Blogs") }
                    )
                }
            }
        }
        if (selectedTab == SocialTab.EVENTS) {
            items(events, key = { it.id }) { event -> EventCard(event = event, onClick = { onOpenDetail(ContentDetail.EventItemDetail(event)) }) }
        } else {
            items(blogs, key = { it.id }) { blog -> BlogCard(blog = blog, onClick = { onOpenDetail(ContentDetail.BlogItem(blog)) }) }
        }
    }
}

@Composable
private fun MediaScreen(
    repository: TempleRepository,
    paddingValues: PaddingValues,
    onOpenDetail: (MediaItem) -> Unit,
) {
    val media by produceState(initialValue = emptyList<MediaItem>(), repository) {
        value = repository.getVideos() + repository.getLectures()
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(media, key = { it.id }) { item -> MediaCard(item = item, onClick = { onOpenDetail(item) }) }
    }
}

@Composable
private fun MoreScreen(onSignOut: () -> Unit, paddingValues: PaddingValues) {
    val context = LocalContext.current
    val powerManager = remember(context) {
        context.getSystemService(android.content.Context.POWER_SERVICE) as PowerManager
    }
    var autoWallpaperEnabled by remember { mutableStateOf(TempleWallpaperManager.isAutoWallpaperEnabled(context)) }
    var wallpaperTarget by remember { mutableStateOf(TempleWallpaperManager.getTarget(context)) }
    val needsBatteryExemption = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
        autoWallpaperEnabled &&
        !powerManager.isIgnoringBatteryOptimizations(context.packageName)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MoreActionCard("Contact Temple", Icons.Outlined.Call) {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+911234567890")))
            }
        }
        item {
            MoreActionCard("Donate", Icons.Outlined.VolunteerActivism) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay?pa=donate@srigokuldham&pn=Sri%20Gokul%20Dham")))
            }
        }
        item {
            GlassCard {
                Text("Wallpaper Automation", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Auto-apply the featured daily darshan when a new update syncs into the app.",
                    color = Color(0xFFCBD5E1)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto update wallpaper", color = Color(0xFFF8FAFC))
                    Switch(
                        checked = autoWallpaperEnabled,
                        onCheckedChange = { checked ->
                            autoWallpaperEnabled = checked
                            TempleWallpaperManager.setAutoWallpaperEnabled(context, checked)
                            TempleWallpaperSyncScheduler.syncAutoWallpaperSettings(context)
                            if (checked) {
                                TempleWallpaperSyncScheduler.triggerImmediateSync(context)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF22D3EE),
                            checkedTrackColor = Color(0x668B5CF6)
                        )
                    )
                }
                WallpaperTargetSelector(
                    selectedTarget = wallpaperTarget,
                    onTargetSelected = { target ->
                        wallpaperTarget = target
                        TempleWallpaperManager.setTarget(context, target)
                    }
                )
                if (needsBatteryExemption) {
                    Text(
                        "For reliable wallpaper updates while the app is closed, allow unrestricted battery use for Sri Gokul Dham.",
                        color = Color(0xFFFCD34D)
                    )
                    TextButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            context.startActivity(intent)
                        }
                    ) {
                        Text("Allow background updates", color = Color(0xFF22D3EE))
                    }
                }
            }
        }
        item { MoreActionCard("Settings", Icons.Outlined.Settings) }
        item {
            TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                Text("Sign Out")
            }
        }
    }
}

@Composable
private fun MoreActionCard(title: String, icon: ImageVector, onClick: (() -> Unit)? = null) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pressMotion(interaction)
            .clickable(enabled = onClick != null, interactionSource = interaction, indication = null) { onClick?.invoke() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x55111C31)),
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(Color(0x668B5CF6), Color(0x5538BDF8))))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = Color(0xFF22D3EE))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun DetailScreen(
    detail: ContentDetail,
    paddingValues: PaddingValues,
    onBack: () -> Unit,
) {
    when (detail) {
        is ContentDetail.DarshanItem -> DarshanDetailScreen(detail.darshan, paddingValues, onBack)
        is ContentDetail.EventItemDetail -> EventDetailScreen(detail.event, paddingValues, onBack)
        is ContentDetail.BlogItem -> BlogDetailScreen(detail.blog, paddingValues, onBack)
        is ContentDetail.MediaItemDetail -> MediaDetailScreen(detail.media, paddingValues, onBack)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DarshanDetailScreen(
    darshan: Darshan,
    paddingValues: PaddingValues,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val previewBringIntoViewRequester = remember { BringIntoViewRequester() }
    var selectedImage by remember(darshan.id) {
        mutableStateOf(darshan.images.firstOrNull())
    }
    var isSettingWallpaper by remember(darshan.id) { mutableStateOf(false) }
    var isSharingImage by remember(darshan.id) { mutableStateOf(false) }
    var fullScreenImage by remember(darshan.id) { mutableStateOf<DarshanImage?>(null) }
    var wallpaperTarget by remember { mutableStateOf(TempleWallpaperManager.getTarget(context)) }

    fullScreenImage?.let { image ->
        Dialog(onDismissRequest = { fullScreenImage = null }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE020617))
                    .clickable { fullScreenImage = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = image.imageUrl,
                    contentDescription = image.caption,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                Text(darshan.date, color = Color(0xFF67E8F9), style = MaterialTheme.typography.labelLarge)
                Text(darshan.title, style = MaterialTheme.typography.headlineSmall)
                Text(darshan.description, color = Color(0xFFCBD5E1))
            }
        }
        selectedImage?.let { image ->
            item {
                GlassCard(
                    modifier = Modifier.bringIntoViewRequester(previewBringIntoViewRequester)
                ) {
                    NetworkImage(url = image.imageUrl, height = 280.dp)
                    Text(image.caption.ifBlank { "Darshan image" }, style = MaterialTheme.typography.titleMedium)
                    DarshanImageActions(
                        onShare = {
                            scope.launch {
                                isSharingImage = true
                                val result = shareDarshanImage(
                                    context = context,
                                    imageUrl = image.imageUrl,
                                    fileName = "${darshan.title}-${image.id}"
                                )
                                isSharingImage = false
                                result.exceptionOrNull()?.let {
                                    Toast.makeText(context, "Could not share image right now", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onDownload = {
                            val enqueued = downloadDarshanImage(
                                context = context,
                                imageUrl = image.imageUrl,
                                fileName = "${darshan.title}-${image.id}.jpg"
                            )
                            val message = if (enqueued.isSuccess) {
                                "Download started"
                            } else {
                                "Could not start download"
                            }
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        },
                        onFullImage = { fullScreenImage = image },
                        shareInProgress = isSharingImage
                    )
                    WallpaperTargetSelector(
                        selectedTarget = wallpaperTarget,
                        onTargetSelected = { target ->
                            wallpaperTarget = target
                            TempleWallpaperManager.setTarget(context, target)
                        }
                    )
                    PremiumButton(
                        text = if (isSettingWallpaper) {
                            "Applying Wallpaper..."
                        } else {
                            when (wallpaperTarget) {
                                WallpaperTarget.HOME -> "Set as Home Wallpaper"
                                WallpaperTarget.LOCK -> "Set as Lock Wallpaper"
                                WallpaperTarget.BOTH -> "Set as Home + Lock Wallpaper"
                            }
                        },
                        enabled = !isSettingWallpaper,
                        onClick = {
                            scope.launch {
                                isSettingWallpaper = true
                                val result = TempleWallpaperManager.applyWallpaper(context, image.imageUrl, wallpaperTarget)
                                isSettingWallpaper = false
                                val message = if (result.isSuccess) {
                                    "Wallpaper applied successfully"
                                } else {
                                    "Could not set wallpaper right now"
                                }
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
        item {
            SectionTitle("Darshan Gallery")
        }
        item {
            TextButton(
                onClick = {
                    val started = darshan.images.count { image ->
                        downloadDarshanImage(
                            context = context,
                            imageUrl = image.imageUrl,
                            fileName = "${darshan.title}-${image.id}.jpg"
                        ).isSuccess
                    }
                    val message = if (started > 0) {
                        "Downloading today's darshan images"
                    } else {
                        "Could not start darshan downloads"
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Download Today's Darshan")
            }
        }
        items(darshan.images, key = { it.id }) { image ->
            Card(
                modifier = Modifier.clickable {
                    selectedImage = image
                    scope.launch {
                        delay(32)
                        previewBringIntoViewRequester.bringIntoView()
                    }
                },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x55111C31)),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            if (selectedImage?.id == image.id) Color(0xFF22D3EE) else Color(0x668B5CF6),
                            Color(0x5538BDF8)
                        )
                    )
                )
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    NetworkImage(url = image.imageUrl, height = 84.dp, width = 110.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(image.caption.ifBlank { "Darshan image" }, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (image.isFeatured) "Featured image of the day" else "Tap to open this image",
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }
        item {
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Darshan")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DarshanImageActions(
    onShare: () -> Unit,
    onDownload: () -> Unit,
    onFullImage: () -> Unit,
    shareInProgress: Boolean,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FilterChip(
            selected = false,
            onClick = onShare,
            label = { Text(if (shareInProgress) "Sharing..." else "Share") }
        )
        FilterChip(
            selected = false,
            onClick = onDownload,
            label = { Text("Download") }
        )
        FilterChip(
            selected = false,
            onClick = onFullImage,
            label = { Text("Full Image") }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WallpaperTargetSelector(
    selectedTarget: WallpaperTarget,
    onTargetSelected: (WallpaperTarget) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Wallpaper target", style = MaterialTheme.typography.titleSmall, color = Color(0xFFCBD5E1))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = selectedTarget == WallpaperTarget.HOME,
                onClick = { onTargetSelected(WallpaperTarget.HOME) },
                label = { Text("Home") }
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                FilterChip(
                    selected = selectedTarget == WallpaperTarget.LOCK,
                    onClick = { onTargetSelected(WallpaperTarget.LOCK) },
                    label = { Text("Lock") }
                )
                FilterChip(
                    selected = selectedTarget == WallpaperTarget.BOTH,
                    onClick = { onTargetSelected(WallpaperTarget.BOTH) },
                    label = { Text("Both") }
                )
            }
        }
    }
}

@Composable
private fun EventDetailScreen(
    event: EventItem,
    paddingValues: PaddingValues,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var showReceiptHelp by remember(event.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                NetworkImage(url = event.coverImageUrl, height = 260.dp)
                Text(event.title, style = MaterialTheme.typography.headlineSmall)
                Text("${event.eventDateTime} . ${event.venue}", color = Color(0xFF67E8F9))
                Text(event.description, color = Color(0xFFCBD5E1))
                if (event.donationEnabled) {
                    PremiumButton(
                        text = "Donate for This Event",
                        onClick = {
                            showReceiptHelp = true
                            event.upiLink?.let { upiLink ->
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upiLink)))
                            }
                        }
                    )
                    if (showReceiptHelp) {
                        DonationHelperCard()
                    }
                }
            }
        }
        item {
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Social")
            }
        }
    }
}

@Composable
private fun BlogDetailScreen(
    blog: BlogPost,
    paddingValues: PaddingValues,
    onBack: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                NetworkImage(url = blog.coverImageUrl, height = 260.dp)
                Text(blog.title, style = MaterialTheme.typography.headlineSmall)
                Text("By ${blog.authorName}", color = Color(0xFF67E8F9))
                Text(blog.body.ifBlank { blog.excerpt }, color = Color(0xFFCBD5E1))
                SocialMetaRow(blog.likeCount, blog.commentCount)
            }
        }
        item {
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Social")
            }
        }
    }
}

@Composable
private fun MediaDetailScreen(
    media: MediaItem,
    paddingValues: PaddingValues,
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(appBackgroundBrush()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                NetworkImage(url = media.thumbnailUrl, height = 260.dp)
                Text(
                    if (media.type == MediaType.LECTURE) "Daily Lecture" else "Latest Video",
                    color = Color(0xFF67E8F9),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(media.title, style = MaterialTheme.typography.headlineSmall)
                Text(media.subtitle, color = Color(0xFFCBD5E1))
                PremiumButton(
                    text = "Open on YouTube",
                    onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(media.youtubeUrl))) }
                )
            }
        }
        item {
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Media")
            }
        }
    }
}

@Composable
private fun DonationHelperCard() {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x40111C31)),
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(Color(0x66F59E0B), Color(0x66FCD34D))))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Need an 80G receipt?", style = MaterialTheme.typography.titleMedium)
            Text(
                "This is optional. Share your donation screenshot on WhatsApp only if you want an 80G receipt.",
                color = Color(0xFFCBD5E1)
            )
            TextButton(onClick = {
                val uri = Uri.parse("https://wa.me/911234567890?text=I%20want%20an%2080g%20receipt")
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }) {
                Text("Request on WhatsApp", color = Color(0xFFFCD34D))
            }
        }
    }
}

private fun downloadDarshanImage(context: android.content.Context, imageUrl: String, fileName: String): Result<Unit> {
    return runCatching {
        val request = DownloadManager.Request(Uri.parse(imageUrl))
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setTitle(fileName)
            .setDescription("Sri Gokul Dham darshan image")
            .setMimeType("image/jpeg")
            .setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, sanitizeFileName(fileName))
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        val manager = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as DownloadManager
        manager.enqueue(request)
    }
}

private suspend fun shareDarshanImage(
    context: android.content.Context,
    imageUrl: String,
    fileName: String,
): Result<Unit> {
    return runCatching {
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .allowHardware(false)
            .build()
        val result = context.imageLoader.execute(request)
        val drawable = (result as? SuccessResult)?.drawable
            ?: error("Could not load image for sharing")
        val bitmap = drawable.toBitmap()

        val shareDir = File(context.cacheDir, "shared_darshans").apply { mkdirs() }
        val targetFile = File(shareDir, "${sanitizeFileName(fileName)}.jpg")
        FileOutputStream(targetFile).use { output: FileOutputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, output)
        }

        val shareUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Darshan"))
    }
}

private fun sanitizeFileName(value: String): String {
    return value
        .replace(Regex("[^a-zA-Z0-9._-]"), "_")
        .replace(Regex("_+"), "_")
        .trim('_')
        .ifBlank { "darshan" }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun TempleTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF22D3EE),
            focusedLabelColor = Color(0xFF22D3EE),
            unfocusedBorderColor = Color(0x558B5CF6),
            unfocusedLabelColor = Color(0xFF94A3B8),
            focusedTextColor = Color(0xFFF8FAFC),
            unfocusedTextColor = Color(0xFFF8FAFC),
            cursorColor = Color(0xFF22D3EE)
        )
    )
}

@Composable
private fun GenderSelector(selectedGender: String, onGenderSelected: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Gender", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GenderButton(
                label = "Male",
                selected = selectedGender == "Male",
                onClick = { onGenderSelected("Male") }
            )
            GenderButton(
                label = "Female",
                selected = selectedGender == "Female",
                onClick = { onGenderSelected("Female") }
            )
        }
    }
}

@Composable
private fun GenderButton(label: String, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val borderColor = if (selected) Color(0xFF22D3EE) else Color(0x558B5CF6)
    val backgroundColor = if (selected) Color(0x331D4ED8) else Color(0x33111C31)
    Box(
        modifier = Modifier
            .pressMotion(interaction)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Text(label, color = if (selected) Color(0xFFF8FAFC) else Color(0xFFCBD5E1))
    }
}

@Composable
private fun SocialMetaRow(likeCount: Int, commentCount: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickActionChip("$likeCount Likes", Icons.Outlined.VolunteerActivism, onClick = {})
        QuickActionChip("$commentCount Comments", Icons.AutoMirrored.Outlined.MenuBook, onClick = {})
    }
}

@Composable
private fun NetworkImage(url: String, height: Dp, width: Dp = Dp.Unspecified) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val baseModifier = if (width == Dp.Unspecified) Modifier.fillMaxWidth() else Modifier.width(width)
    val targetWidth = if (width == Dp.Unspecified) configuration.screenWidthDp.dp - 32.dp else width
    val request = remember(url, targetWidth, height, density) {
        ImageRequest.Builder(context)
            .data(url)
            .crossfade(false)
            .size(
                with(density) { targetWidth.roundToPx() },
                with(density) { height.roundToPx() }
            )
            .build()
    }

    AsyncImage(
        model = request,
        contentDescription = null,
        modifier = baseModifier
            .height(height)
            .clip(RoundedCornerShape(20.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    borderBrush: Brush = Brush.horizontalGradient(listOf(Color(0x558B5CF6), Color(0x5522D3EE))),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x55111C31)),
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun PremiumButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .pressMotion(interaction),
        interactionSource = interaction,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color(0xFFF8FAFC),
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color(0xFFCBD5E1)
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(colors = listOf(Color(0xFF8B5CF6), Color(0xFF22D3EE))),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text)
        }
    }
}

private fun appBackgroundBrush(): Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF111827))
)

private fun Modifier.pressMotion(interactionSource: MutableInteractionSource): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "press_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = tween(140),
        label = "press_alpha"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}

@Composable
private fun ShimmerLoadingScreen() {
    val shimmer by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Color(0x33111C31), Color(0x668B5CF6), Color(0x3322D3EE)),
        start = Offset(shimmer - 320f, shimmer - 320f),
        end = Offset(shimmer, shimmer)
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth(0.88f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(shimmerBrush)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(shimmerBrush)
        )
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(shimmerBrush)
            )
        }
    }
}
