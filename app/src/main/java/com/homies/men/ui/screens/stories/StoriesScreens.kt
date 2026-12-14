package com.homies.men.ui.screens.stories

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.homies.men.R
import com.homies.men.data.model.EditorialContentItem
import com.homies.men.data.model.FeaturedEditorialItem
import com.homies.men.data.model.NewsArticle
import com.homies.men.data.model.NewsCategories
import com.homies.men.data.model.PostType
import com.homies.men.data.model.StorySection
import com.homies.men.data.remote.DemoModeConfig
import com.homies.men.data.remote.HomiesApiService
import com.homies.men.ui.components.FeedVideoPlayer
import com.homies.men.ui.components.HomiesTopBarBrand
import com.homies.men.ui.components.ToastManager
import com.homies.men.ui.components.ToastType
import com.homies.men.ui.theme.HomiesCyan
import com.homies.men.ui.theme.HomiesElectricBlue
import com.homies.men.ui.theme.HomiesError
import com.homies.men.ui.theme.HomiesNavyBg
import com.homies.men.ui.theme.HomiesNavyBorder
import com.homies.men.ui.theme.HomiesNavyCard
import com.homies.men.ui.theme.HomiesOnAccent
import com.homies.men.ui.theme.HomiesSoftGrey
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private sealed class StoriesRoute {
    data object Home : StoriesRoute()
    data object LatestNews : StoriesRoute()
    data class ArticleDetail(val article: NewsArticle) : StoriesRoute()
    data class SectionDetail(val section: StorySection) : StoriesRoute()
}

@HiltViewModel
class StoriesViewModel @Inject constructor(
    private val api: HomiesApiService,
    val toastManager: ToastManager
) : ViewModel() {

    var featuredItems by mutableStateOf<List<FeaturedEditorialItem>>(emptyList())
        private set
    var newsArticles by mutableStateOf<List<NewsArticle>>(emptyList())
        private set
    var sectionItems by mutableStateOf<Map<StorySection, List<EditorialContentItem>>>(emptyMap())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isRefreshing by mutableStateOf(false)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set

    val bookmarkedIds = mutableStateListOf<String>()

    fun loadStories(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) isRefreshing = true else isLoading = true
            loadError = null
            try {
                // Pull existing Homies-team editorial stories from backend (PostType.TRUE_EVENTS)
                val backendPosts = runCatching {
                    api.getPosts(page = 1, limit = 20, type = PostType.TRUE_EVENTS.name)
                        .body()?.data?.posts.orEmpty()
                }.getOrDefault(emptyList())

                val backendInspiration = backendPosts.map { post ->
                    EditorialContentItem(
                        id = post.id,
                        section = StorySection.INSPIRATION,
                        categoryLabel = post.hashtags.firstOrNull()?.removePrefix("#") ?: "Story",
                        title = post.title?.takeIf { it.isNotBlank() } ?: "Homies Story",
                        description = post.content,
                        thumbnailUrl = post.media.firstOrNull()?.uri
                            ?: "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80",
                        authorOrHost = post.authorName.ifBlank { "Homies Editorial" },
                        metaLabel = post.createdAt.take(10).ifBlank { "Homies Team" },
                        videoUrl = post.media.firstOrNull { it.type.startsWith("video", ignoreCase = true) }?.uri,
                        isLocked = post.locked,
                        price = post.price
                    )
                }

                if (DemoModeConfig.isOfflineDemoEnabled) {
                    featuredItems = defaultFeaturedItems()
                    newsArticles = defaultNewsArticles()
                    sectionItems = mapOf(
                        StorySection.FREE_COURSES to defaultCourses(),
                        StorySection.INTERVIEWS to defaultInterviews(),
                        StorySection.INSPIRATION to (backendInspiration + defaultInspiration()).distinctBy { it.id }
                    )
                } else {
                    featuredItems = backendInspiration.take(3).map { item ->
                        FeaturedEditorialItem(
                            id = item.id,
                            categoryLabel = item.categoryLabel.uppercase(),
                            title = item.title,
                            description = item.description,
                            thumbnailUrl = item.thumbnailUrl,
                            videoUrl = item.videoUrl,
                            isVideo = !item.videoUrl.isNullOrBlank()
                        )
                    }
                    newsArticles = emptyList()
                    sectionItems = mapOf(
                        StorySection.FREE_COURSES to emptyList(),
                        StorySection.INTERVIEWS to emptyList(),
                        StorySection.INSPIRATION to backendInspiration
                    )
                }
            } catch (e: Exception) {
                loadError = e.message ?: "Unable to load Evolve content."
            } finally {
                isLoading = false
                isRefreshing = false
            }
        }
    }

    fun toggleBookmark(id: String) {
        if (bookmarkedIds.contains(id)) {
            bookmarkedIds.remove(id)
            toastManager.show("Removed from bookmarks", ToastType.Success)
        } else {
            bookmarkedIds.add(id)
            toastManager.show("Saved to bookmarks", ToastType.Success)
        }
    }

    fun unlockBackendStory(storyId: String) {
        viewModelScope.launch {
            try {
                val resp = api.unlockStory(storyId)
                if (resp.isSuccessful && resp.body()?.data?.isUnlocked == true) {
                    toastManager.show("Story unlocked!", ToastType.Success)
                    loadStories(refresh = true)
                } else {
                    val msg = resp.body()?.message ?: if (resp.code() == 402) {
                        "Insufficient wallet balance. Please top up your wallet."
                    } else {
                        "Unable to unlock story."
                    }
                    toastManager.show(msg, ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Unable to unlock story.", ToastType.Error)
            }
        }
    }
}

@Composable
fun StoriesHostScreen(
    onLogoClick: () -> Unit,
    viewModel: StoriesViewModel = hiltViewModel()
) {
    var currentRoute by remember { mutableStateOf<StoriesRoute>(StoriesRoute.Home) }
    var activeVideoModal by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(Unit) {
        if (viewModel.featuredItems.isEmpty() && viewModel.newsArticles.isEmpty()) {
            viewModel.loadStories()
        }
    }

    BackHandler(enabled = currentRoute != StoriesRoute.Home) {
        currentRoute = when (currentRoute) {
            is StoriesRoute.ArticleDetail -> StoriesRoute.LatestNews
            else -> StoriesRoute.Home
        }
    }

    // Inline/Fullscreen Video Modal for Podcasts & Interviews
    activeVideoModal?.let { (title, url) ->
        Dialog(
            onDismissRequest = { activeVideoModal = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        color = HomiesNavyCard,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { activeVideoModal = null }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = HomiesWhite, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    FeedVideoPlayer(
                        videoUrl = url,
                        isPlaying = true,
                        showFullControls = true
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    when (val route = currentRoute) {
        StoriesRoute.Home -> StoriesHomeScreen(
            viewModel = viewModel,
            onLogoClick = onLogoClick,
            onOpenSection = { section ->
                currentRoute = if (section == StorySection.LATEST_NEWS) {
                    StoriesRoute.LatestNews
                } else {
                    StoriesRoute.SectionDetail(section)
                }
            },
            onPlayFeatured = { item ->
                if (!item.videoUrl.isNullOrBlank()) {
                    activeVideoModal = item.title to item.videoUrl
                } else {
                    viewModel.toastManager.show("Opening ${item.title}", ToastType.Success)
                }
            }
        )

        StoriesRoute.LatestNews -> LatestNewsScreen(
            viewModel = viewModel,
            onBack = { currentRoute = StoriesRoute.Home },
            onSelectArticle = { article ->
                currentRoute = StoriesRoute.ArticleDetail(article)
            }
        )

        is StoriesRoute.ArticleDetail -> NewsArticleDetailScreen(
            article = route.article,
            isBookmarked = viewModel.bookmarkedIds.contains(route.article.id),
            onBack = { currentRoute = StoriesRoute.LatestNews },
            onToggleBookmark = { viewModel.toggleBookmark(route.article.id) }
        )

        is StoriesRoute.SectionDetail -> EditorialSectionScreen(
            section = route.section,
            viewModel = viewModel,
            onBack = { currentRoute = StoriesRoute.Home },
            onPlayVideo = { title, url -> activeVideoModal = title to url }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoriesHomeScreen(
    viewModel: StoriesViewModel,
    onLogoClick: () -> Unit,
    onOpenSection: (StorySection) -> Unit,
    onPlayFeatured: (FeaturedEditorialItem) -> Unit
) {
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = HomiesNavyCard,
            title = { Text("Editorial Updates", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "New Homies podcasts, curated news briefings, and free courses will appear here when published by the Homies team.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text("Close", color = HomiesElectricBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    val sectionThumbnails = remember {
        mapOf(
            StorySection.LATEST_NEWS to "https://images.unsplash.com/photo-1589829545856-d10d557cf95f?auto=format&fit=crop&w=600&q=80",
            StorySection.FREE_COURSES to "https://images.unsplash.com/photo-1522202176988-66273c2fd55f?auto=format&fit=crop&w=600&q=80",
            StorySection.INTERVIEWS to "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?auto=format&fit=crop&w=600&q=80",
            StorySection.INSPIRATION to "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=600&q=80"
        )
    }

    val filteredSections = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) StorySection.entries
        else StorySection.entries.filter {
            it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
    ) {
        // Top Brand Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomiesTopBarBrand(onClick = onLogoClick)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Evolve",
                    tint = if (showSearch) HomiesElectricBlue else HomiesWhite,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            showSearch = !showSearch
                            if (!showSearch) searchQuery = ""
                        }
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { showNotificationsDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = HomiesWhite,
                        modifier = Modifier.size(24.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(HomiesError)
                    )
                }
            }
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Evolve sections...", color = HomiesSoftGrey, fontSize = 14.sp) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HomiesSoftGrey) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = HomiesSoftGrey,
                            modifier = Modifier.clickable { searchQuery = "" }
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = storiesTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.loadStories(refresh = true) },
            modifier = Modifier.fillMaxSize()
        ) {
            if (viewModel.isLoading && viewModel.featuredItems.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = HomiesElectricBlue)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 0.dp, bottom = 118.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Hero Banner matching Seek Help layout pattern
                    item {
                        val heroDarkScrim = Color(0xFF061426)
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.evolve_hero_bg),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.CenterEnd,
                                modifier = Modifier.matchParentSize()
                            )

                            // Vertical scrim: moody navy behind text, smooth fade into HomiesNavyBg at bottom
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to heroDarkScrim.copy(alpha = 0.85f),
                                                0.20f to Color.Transparent,
                                                0.68f to heroDarkScrim.copy(alpha = 0.38f),
                                                0.88f to HomiesNavyBg.copy(alpha = 0.90f),
                                                1.0f to HomiesNavyBg
                                            )
                                        )
                                    )
                            )

                            // Left-to-right scrim: crisp readability on left while keeping right subject vivid
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colorStops = arrayOf(
                                                0.0f to heroDarkScrim.copy(alpha = 0.85f),
                                                0.44f to heroDarkScrim.copy(alpha = 0.50f),
                                                0.68f to Color.Transparent,
                                                1.0f to Color.Transparent
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = "EVOLVE",
                                    color = HomiesOnAccent.copy(alpha = 0.92f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 4.5.sp
                                )
                                Spacer(Modifier.height(5.dp))
                                Box(
                                    modifier = Modifier
                                        .width(52.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFF16C9E8))
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Grow with purpose.\nStay informed.",
                                    color = HomiesOnAccent,
                                    fontSize = 28.sp,
                                    lineHeight = 33.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth(0.66f)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Learn  •  Be Inspired  •  Stay Informed",
                                    color = Color(0xFFD5E3F3),
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.fillMaxWidth(0.70f)
                                )
                            }
                        }
                    }

                    // Featured Banner (Single large featured banner with optional carousel)
                    if (viewModel.featuredItems.isNotEmpty() && searchQuery.isBlank()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                FeaturedBannerCarousel(
                                    items = viewModel.featuredItems,
                                    onPlay = onPlayFeatured
                                )
                            }
                        }
                    }

                    // 4 Clean Image-Led Section Rows
                    items(filteredSections, key = { it.name }) { section ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            EditorialSectionRowCard(
                                title = section.title,
                                subtitle = section.subtitle,
                                thumbnailUrl = sectionThumbnails[section].orEmpty(),
                                onClick = { onOpenSection(section) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedBannerCarousel(
    items: List<FeaturedEditorialItem>,
    onPlay: (FeaturedEditorialItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { items.size })

    Surface(
        color = HomiesNavyCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, HomiesNavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val item = items[page]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onPlay(item) }
                ) {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Left-to-right dark navy scrim for crisp text readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE6061426),
                                        Color(0xB3061426),
                                        Color(0x33061426)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.68f)
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = Color(0xCC0D2847),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color(0xFF16C9E8).copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = item.categoryLabel,
                                color = Color(0xFF16C9E8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = item.title,
                            color = HomiesOnAccent,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 25.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = item.description,
                            color = Color(0xFFD6E4F5),
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Play button for video/podcast
                    if (item.isVideo) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.55f),
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, HomiesOnAccent.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp)
                                .size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play ${item.title}",
                                    tint = HomiesOnAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (items.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(items.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .size(if (active) 7.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) Color(0xFF16C9E8) else HomiesOnAccent.copy(alpha = 0.45f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialSectionRowCard(
    title: String,
    subtitle: String,
    thumbnailUrl: String,
    onClick: () -> Unit
) {
    Surface(
        color = HomiesNavyCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HomiesNavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(108.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A1B30))
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(HomiesCyan)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = title,
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = HomiesSoftGrey,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open $title",
                tint = HomiesSoftGrey,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LatestNewsScreen(
    viewModel: StoriesViewModel,
    onBack: () -> Unit,
    onSelectArticle: (NewsArticle) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var visibleCount by remember { mutableIntStateOf(5) }

    val filteredArticles = remember(viewModel.newsArticles, selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        viewModel.newsArticles.filter { article ->
            val matchesCategory = selectedCategory == "All" ||
                article.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = q.isBlank() ||
                article.headline.contains(q, ignoreCase = true) ||
                article.summary.contains(q, ignoreCase = true) ||
                article.category.contains(q, ignoreCase = true) ||
                article.sourceName.contains(q, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    val pagedArticles = filteredArticles.take(visibleCount)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
    ) {
        // Header: Back + Homies Logo + Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable(onClick = onBack)
                )
                Spacer(Modifier.width(4.dp))
                StoriesBrandLogoRow(onClick = onBack)
            }

            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search news",
                tint = if (showSearch) HomiesElectricBlue else HomiesWhite,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(24.dp)
                    .clickable {
                        showSearch = !showSearch
                        if (!showSearch) searchQuery = ""
                    }
            )
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search headlines, topics, categories...", color = HomiesSoftGrey, fontSize = 14.sp) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HomiesSoftGrey) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = HomiesSoftGrey,
                            modifier = Modifier.clickable { searchQuery = "" }
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = storiesTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        // Title & Subtitle
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
            Text(
                text = "Latest News",
                color = HomiesWhite,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "News, insights and updates for your life.",
                color = HomiesSoftGrey,
                fontSize = 13.sp
            )
        }

        // Horizontally scrollable News Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(NewsCategories) { category ->
                val selected = selectedCategory == category
                Surface(
                    color = if (selected) HomiesElectricBlue else HomiesNavyCard,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (selected) HomiesElectricBlue else HomiesNavyBorder),
                    modifier = Modifier.clickable {
                        selectedCategory = category
                        visibleCount = 5
                    }
                ) {
                    Text(
                        text = category,
                        color = if (selected) HomiesWhite else HomiesSoftGrey,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // News Feed List
        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.loadStories(refresh = true) },
            modifier = Modifier.fillMaxSize()
        ) {
            if (pagedArticles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank() || selectedCategory != "All") {
                            "No news articles match this filter."
                        } else {
                            "No news articles published yet. Pull down to refresh."
                        },
                        color = HomiesSoftGrey,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 118.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pagedArticles, key = { it.id }) { article ->
                        NewsArticleCard(
                            article = article,
                            isBookmarked = viewModel.bookmarkedIds.contains(article.id),
                            onClick = { onSelectArticle(article) },
                            onToggleBookmark = { viewModel.toggleBookmark(article.id) }
                        )
                    }

                    if (filteredArticles.size > visibleCount) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                OutlinedButton(
                                    onClick = { visibleCount += 5 },
                                    border = BorderStroke(1.dp, HomiesElectricBlue),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Load More News", color = HomiesElectricBlue, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticle,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Surface(
        color = HomiesNavyCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HomiesNavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left thumbnail
            AsyncImage(
                model = article.thumbnailUrl,
                contentDescription = article.headline,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(108.dp)
                    .height(94.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A1B30))
            )

            Spacer(Modifier.width(12.dp))

            // Right text block
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CategoryBadge(category = article.category)

                Text(
                    text = article.headline,
                    color = HomiesWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 19.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = HomiesSoftGrey,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${article.publishedLabel}  |  ${article.readTimeMinutes} min read",
                            color = HomiesSoftGrey,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }

                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) HomiesElectricBlue else HomiesSoftGrey,
                        modifier = Modifier
                            .size(19.dp)
                            .clickable(onClick = onToggleBookmark)
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsArticleDetailScreen(
    article: NewsArticle,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val context = LocalContext.current
    var isExpanded by remember(article.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
    ) {
        // Top bar: Back, Bookmark, Share
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Back",
                tint = HomiesWhite,
                modifier = Modifier
                    .size(30.dp)
                    .clickable(onClick = onBack)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark article",
                    tint = if (isBookmarked) HomiesElectricBlue else HomiesWhite,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable(onClick = onToggleBookmark)
                )
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share article",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { shareNewsArticle(context, article) }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 118.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Large featured image
            AsyncImage(
                model = article.thumbnailUrl,
                contentDescription = article.headline,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(HomiesNavyCard)
            )

            // Category badge + Editorial attribution
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryBadge(category = article.category)
                if (article.isHomiesSummary) {
                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, HomiesNavyBorder)
                    ) {
                        Text(
                            text = "Homies Editorial Summary",
                            color = HomiesSoftGrey,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Headline
            Text(
                text = article.headline,
                color = HomiesWhite,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 30.sp
            )

            // Short summary
            Text(
                text = article.summary,
                color = Color(0xFFD6E4F5),
                fontSize = 15.sp,
                lineHeight = 22.sp
            )

            // Metadata: time, read time, publisher attribution
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = HomiesSoftGrey,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${article.publishedLabel}  |  ${article.readTimeMinutes} min read  •  Source: ${article.sourceName}",
                    color = HomiesSoftGrey,
                    fontSize = 12.sp
                )
            }

            // Editorial body (expandable with Read More)
            Text(
                text = article.editorialBody,
                color = Color(0xFFCAD8E8),
                fontSize = 15.sp,
                lineHeight = 23.sp,
                maxLines = if (isExpanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { isExpanded = !isExpanded }
            ) {
                Text(
                    text = if (isExpanded) "Show Less" else "Read More",
                    color = HomiesCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = HomiesCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            // Read Full Article button (opens original publisher URL in browser)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(HomiesCyan, HomiesElectricBlue))
                    )
                    .clickable { openExternalUrl(context, article.sourceUrl) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Read Full Article",
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = HomiesWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorialSectionScreen(
    section: StorySection,
    viewModel: StoriesViewModel,
    onBack: () -> Unit,
    onPlayVideo: (title: String, url: String) -> Unit
) {
    val context = LocalContext.current
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val items = viewModel.sectionItems[section].orEmpty().filter { item ->
        val q = searchQuery.trim()
        q.isBlank() ||
            item.title.contains(q, ignoreCase = true) ||
            item.description.contains(q, ignoreCase = true) ||
            item.categoryLabel.contains(q, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable(onClick = onBack)
                )
                Spacer(Modifier.width(4.dp))
                StoriesBrandLogoRow(onClick = onBack)
            }

            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search ${section.title}",
                tint = if (showSearch) HomiesElectricBlue else HomiesWhite,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(24.dp)
                    .clickable {
                        showSearch = !showSearch
                        if (!showSearch) searchQuery = ""
                    }
            )
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ${section.title}...", color = HomiesSoftGrey, fontSize = 14.sp) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HomiesSoftGrey) },
                shape = RoundedCornerShape(14.dp),
                colors = storiesTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
            Text(
                text = section.title,
                color = HomiesWhite,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = section.headerSubtitle,
                color = HomiesSoftGrey,
                fontSize = 13.sp
            )
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No ${section.title.lowercase()} content published yet.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 118.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val isBookmarked = viewModel.bookmarkedIds.contains(item.id)
                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HomiesNavyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when {
                                    item.isLocked -> viewModel.unlockBackendStory(item.id)
                                    !item.videoUrl.isNullOrBlank() -> onPlayVideo(item.title, item.videoUrl)
                                    !item.externalUrl.isNullOrBlank() -> openExternalUrl(context, item.externalUrl)
                                    else -> viewModel.toastManager.show(item.title, ToastType.Success)
                                }
                            }
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp)
                            ) {
                                AsyncImage(
                                    model = item.thumbnailUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                if (!item.videoUrl.isNullOrBlank()) {
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.55f),
                                        shape = CircleShape,
                                        border = BorderStroke(1.5.dp, HomiesWhite),
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Play",
                                                tint = HomiesWhite,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = item.categoryLabel,
                                        color = HomiesCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    color = HomiesWhite,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.description,
                                    color = HomiesSoftGrey,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.authorOrHost}  •  ${item.metaLabel}",
                                        color = HomiesSoftGrey,
                                        fontSize = 12.sp
                                    )
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark",
                                        tint = if (isBookmarked) HomiesElectricBlue else HomiesSoftGrey,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { viewModel.toggleBookmark(item.id) }
                                    )
                                }

                                if (item.isLocked) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        color = Color(0xFF0E2947),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, HomiesElectricBlue),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = HomiesElectricBlue, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Unlock Story • ₹${item.price.toInt()}",
                                                color = HomiesWhite,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoriesBrandLogoRow(onClick: () -> Unit) {
    HomiesTopBarBrand(onClick = onClick)
}

@Composable
private fun CategoryBadge(category: String) {
    val bgColor = when {
        category.contains("Law", ignoreCase = true) -> Color(0xFFB83B5E)
        category.contains("Tech", ignoreCase = true) -> Color(0xFF1A73E8)
        category.contains("Health", ignoreCase = true) -> Color(0xFF2E8B57)
        category.contains("Economy", ignoreCase = true) -> Color(0xFFD97706)
        category.contains("Politics", ignoreCase = true) -> Color(0xFF6D4C9F)
        category.contains("Career", ignoreCase = true) -> Color(0xFF0284C7)
        else -> Color(0xFF165B8A)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = category,
            color = HomiesWhite,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun storiesTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = HomiesElectricBlue,
    unfocusedBorderColor = HomiesNavyBorder,
    focusedContainerColor = HomiesNavyCard,
    unfocusedContainerColor = HomiesNavyCard,
    focusedTextColor = HomiesWhite,
    unfocusedTextColor = HomiesWhite,
    cursorColor = HomiesElectricBlue
)

private fun openExternalUrl(context: Context, url: String) {
    if (url.isBlank()) return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun shareNewsArticle(context: Context, article: NewsArticle) {
    val text = "${article.headline}\n\n${article.summary}\n\nSource: ${article.sourceName}\n${article.sourceUrl}"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Article"))
}

private const val DEMO_BUNDLED_VIDEO_URI = "android.resource://com.homies.men/raw/demo_editorial_video"

// Curated demo-mode editorial catalog (distinct high-res photography per item, bundled offline MP4 for instant playback)
private fun defaultFeaturedItems(): List<FeaturedEditorialItem> = listOf(
    FeaturedEditorialItem(
        id = "feat_podcast_1",
        categoryLabel = "PODCAST",
        title = "Men, Pressure\nand Purpose",
        description = "A candid conversation on modern manhood.",
        thumbnailUrl = "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?auto=format&fit=crop&w=1000&q=80",
        videoUrl = DEMO_BUNDLED_VIDEO_URI,
        durationLabel = "0:06",
        isVideo = true
    ),
    FeaturedEditorialItem(
        id = "feat_interview_2",
        categoryLabel = "PODCAST",
        title = "Building Resilience\nUnder Career Stress",
        description = "Practical frameworks from clinical psychologists.",
        thumbnailUrl = "https://images.unsplash.com/photo-1551836022-d5d88e9218df?auto=format&fit=crop&w=1000&q=80",
        videoUrl = DEMO_BUNDLED_VIDEO_URI,
        durationLabel = "0:06",
        isVideo = true
    )
)

private fun defaultNewsArticles(): List<NewsArticle> = listOf(
    NewsArticle(
        id = "news_1",
        category = "Law & Justice",
        headline = "Understanding Maintenance & Family Law Reforms in India",
        summary = "An overview of key legal discussions around marital laws, financial transparency, and balanced family court guidelines.",
        editorialBody = "Family courts across India have increasingly emphasized transparent financial affidavits and mediation before prolonged litigation. Understanding your legal documentation, rights, and responsibilities early can reduce emotional and financial strain for all parties involved. Homies Editorial summarizes the major legal developments and links directly to verified legal journalism for full reading.",
        thumbnailUrl = "https://images.unsplash.com/photo-1589829545856-d10d557cf95f?auto=format&fit=crop&w=800&q=80",
        publishedLabel = "2h ago",
        readTimeMinutes = 4,
        sourceName = "LiveLaw",
        sourceUrl = "https://www.livelaw.in"
    ),
    NewsArticle(
        id = "news_2",
        category = "Technology",
        headline = "How AI is Creating New Career Opportunities in India",
        summary = "From applied AI engineering to domain-specific automation, new roles are emerging across tech and non-tech sectors.",
        editorialBody = "Hiring trends across major Indian metros show strong demand for professionals who combine domain expertise with practical AI tooling. Rather than replacing experienced specialists, companies are prioritizing upskilled teams capable of auditing, integrating, and shipping reliable AI-assisted workflows.",
        thumbnailUrl = "https://images.unsplash.com/photo-1677442136019-21780ecad995?auto=format&fit=crop&w=800&q=80",
        publishedLabel = "5h ago",
        readTimeMinutes = 6,
        sourceName = "The Economic Times",
        sourceUrl = "https://economictimes.indiatimes.com/tech"
    ),
    NewsArticle(
        id = "news_3",
        category = "Health",
        headline = "Managing Daily Stress: Simple Evidence-Based Habits That Work",
        summary = "Short bouts of morning sunlight, strength training, and structured wind-down routines measurably lower cortisol.",
        editorialBody = "Behavioral health researchers highlight that sustainable stress recovery rarely requires drastic lifestyle overhauls. Consistent sleep timing, 20 minutes of brisk movement, and candid peer conversations remain the strongest predictors of long-term mental resilience in working adults.",
        thumbnailUrl = "https://images.unsplash.com/photo-1506126613408-eca07ce68773?auto=format&fit=crop&w=800&q=80",
        publishedLabel = "7h ago",
        readTimeMinutes = 5,
        sourceName = "WHO Health Topics",
        sourceUrl = "https://www.who.int/health-topics/mental-health"
    ),
    NewsArticle(
        id = "news_4",
        category = "Economy",
        headline = "Personal Finance Checklist for Salaried Professionals This Quarter",
        summary = "Key tax-saving reminders, emergency fund benchmarks, and long-term SIP discipline amid market volatility.",
        editorialBody = "Financial planners recommend maintaining at least six months of essential living expenses in liquid instruments before increasing equity exposure. Reviewing health insurance coverage and nominee details annually protects families against unexpected disruptions.",
        thumbnailUrl = "https://images.unsplash.com/photo-1579621970563-ebec7560ff3e?auto=format&fit=crop&w=800&q=80",
        publishedLabel = "10h ago",
        readTimeMinutes = 4,
        sourceName = "Mint",
        sourceUrl = "https://www.livemint.com/money"
    ),
    NewsArticle(
        id = "news_5",
        category = "Career",
        headline = "Negotiating Work-Life Boundaries Without Hurting Career Growth",
        summary = "Practical communication templates for setting clear deliverables and protecting personal recovery time.",
        editorialBody = "High performers often struggle with silent burnout because availability is mistaken for impact. Aligning weekly priorities transparently with managers allows professionals to deliver measurable outcomes while preserving evenings and weekends.",
        thumbnailUrl = "https://images.unsplash.com/photo-1521737711867-e3b97375f902?auto=format&fit=crop&w=800&q=80",
        publishedLabel = "1d ago",
        readTimeMinutes = 5,
        sourceName = "Harvard Business Review",
        sourceUrl = "https://hbr.org"
    ),
    NewsArticle(
        id = "news_6",
        category = "Sports",
        headline = "Strength & Mobility Basics for Men Over 30",
        summary = "A 3-day joint-friendly training split designed for busy schedules and long-term athletic longevity.",
        editorialBody = "Focusing on compound strength movements, thoracic mobility, and progressive overload twice or thrice a week improves metabolic health, posture, and energy levels far more effectively than sporadic high-intensity workouts.",
        thumbnailUrl = "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?auto=format&fit=crop&w=800&q=80",
        publishedLabel = "1d ago",
        readTimeMinutes = 4,
        sourceName = "Homies Wellness Desk",
        sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/physical-activity"
    )
)

private fun defaultCourses(): List<EditorialContentItem> = listOf(
    EditorialContentItem(
        id = "course_1",
        section = StorySection.FREE_COURSES,
        categoryLabel = "Financial Literacy",
        title = "Personal Finance & Investing Fundamentals",
        description = "Learn budgeting, emergency funds, index investing, and tax planning in clear, jargon-free modules.",
        thumbnailUrl = "https://images.unsplash.com/photo-1554224155-6726b3ff858f?auto=format&fit=crop&w=800&q=80",
        authorOrHost = "Homies Learning",
        metaLabel = "6 Modules • Free",
        externalUrl = "https://zerodha.com/varsity/"
    ),
    EditorialContentItem(
        id = "course_2",
        section = StorySection.FREE_COURSES,
        categoryLabel = "Career Skills",
        title = "Clear Communication & Leadership at Work",
        description = "Structured techniques for executive presence, difficult conversations, and leading high-trust teams.",
        thumbnailUrl = "https://images.unsplash.com/photo-1522202176988-66273c2fd55f?auto=format&fit=crop&w=800&q=80",
        authorOrHost = "Homies Learning",
        metaLabel = "5 Modules • Free",
        externalUrl = "https://www.coursera.org"
    )
)

private fun defaultInterviews(): List<EditorialContentItem> = listOf(
    EditorialContentItem(
        id = "interview_1",
        section = StorySection.INTERVIEWS,
        categoryLabel = "Podcast",
        title = "Men, Pressure and Purpose — Full Episode",
        description = "Candid conversation on expectations, fatherhood, mental health, and finding grounded purpose.",
        thumbnailUrl = "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?auto=format&fit=crop&w=800&q=80",
        authorOrHost = "Homies Podcast",
        metaLabel = "34 min",
        videoUrl = DEMO_BUNDLED_VIDEO_URI
    ),
    EditorialContentItem(
        id = "interview_2",
        section = StorySection.INTERVIEWS,
        categoryLabel = "Expert Talk",
        title = "Navigating Divorce & Co-Parenting with Dignity",
        description = "A family therapist and legal advisor discuss emotional stability and putting children first.",
        thumbnailUrl = "https://images.unsplash.com/photo-1551836022-d5d88e9218df?auto=format&fit=crop&w=800&q=80",
        authorOrHost = "Homies Expert Panel",
        metaLabel = "26 min",
        videoUrl = DEMO_BUNDLED_VIDEO_URI
    )
)

private fun defaultInspiration(): List<EditorialContentItem> = listOf(
    EditorialContentItem(
        id = "insp_1",
        section = StorySection.INSPIRATION,
        categoryLabel = "Resilience",
        title = "Starting Over at 35: Lessons in Rebuilding",
        description = "How small daily promises and honest friendships turn setbacks into lasting strength.",
        thumbnailUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=800&q=80",
        authorOrHost = "Homies Editorial",
        metaLabel = "4 min watch",
        videoUrl = DEMO_BUNDLED_VIDEO_URI
    )
)
