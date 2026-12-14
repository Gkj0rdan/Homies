package com.homies.men.ui.screens.social

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.homies.men.data.local.TokenManager
import com.homies.men.data.model.MediaAttachment
import com.homies.men.data.model.Post
import com.homies.men.data.model.PostType
import com.homies.men.data.model.User
import com.homies.men.data.remote.HomiesApiService
import com.homies.men.ui.components.FeedVideoPlayer
import com.homies.men.ui.components.HomiesTopBarBrand
import com.homies.men.ui.components.ToastManager
import com.homies.men.ui.components.ToastType
import com.homies.men.ui.theme.HomiesCyan
import com.homies.men.ui.theme.HomiesElectricBlue
import com.homies.men.ui.theme.HomiesError
import com.homies.men.ui.theme.HomiesHashtagBg
import com.homies.men.ui.theme.HomiesNavyBg
import com.homies.men.ui.theme.HomiesNavyBorder
import com.homies.men.ui.theme.HomiesNavyCard
import com.homies.men.ui.theme.HomiesOnAccent
import com.homies.men.ui.theme.HomiesSoftGrey
import com.homies.men.ui.theme.HomiesThemeManager
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SocialFeedViewModel @Inject constructor(
    private val api: HomiesApiService,
    private val tokenManager: TokenManager,
    val toastManager: ToastManager
) : ViewModel() {

    var posts by mutableStateOf<List<Post>>(emptyList())
        private set
    var currentUser by mutableStateOf<User?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isRefreshing by mutableStateOf(false)
        private set
    var isLoadingMore by mutableStateOf(false)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set

    val savedPostIds = mutableStateListOf<String>()
    val hiddenPostIds = mutableStateListOf<String>()

    private var currentPage = 1
    private var totalPages = 1

    fun loadCurrentUser() {
        viewModelScope.launch {
            currentUser = tokenManager.getUser()
        }
    }

    fun loadFeed(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) isRefreshing = true else isLoading = true
            loadError = null
            currentPage = 1
            try {
                val resp = api.getPosts(page = 1, limit = 10, type = PostType.SOCIAL.name)
                if (resp.isSuccessful) {
                    val data = resp.body()?.data
                    posts = data?.posts.orEmpty()
                    totalPages = data?.totalPages ?: 1
                } else {
                    loadError = resp.body()?.message ?: "Unable to load Social feed."
                }
            } catch (e: Exception) {
                loadError = e.message ?: "Network error. Please check your connection."
            } finally {
                isLoading = false
                isRefreshing = false
            }
        }
    }

    fun loadNextPage() {
        if (isLoadingMore || currentPage >= totalPages) return
        viewModelScope.launch {
            isLoadingMore = true
            val nextPage = currentPage + 1
            try {
                val resp = api.getPosts(page = nextPage, limit = 10, type = PostType.SOCIAL.name)
                val data = resp.body()?.data
                val newPosts = data?.posts.orEmpty()
                if (newPosts.isNotEmpty()) {
                    currentPage = nextPage
                    totalPages = data?.totalPages ?: totalPages
                    posts = (posts + newPosts).distinctBy { it.id }
                }
            } catch (_: Exception) {
            } finally {
                isLoadingMore = false
            }
        }
    }

    fun togglePat(postId: String) {
        viewModelScope.launch {
            try {
                val resp = api.togglePostLike(postId)
                val toggle = resp.body()?.data
                posts = posts.map { post ->
                    if (post.id == postId) {
                        val nextPatted = toggle?.liked ?: !post.isPatted
                        val nextPats = toggle?.pats ?: if (nextPatted) post.pats + 1 else (post.pats - 1).coerceAtLeast(0)
                        post.copy(isPatted = nextPatted, pats = nextPats)
                    } else post
                }
            } catch (_: Exception) {
                toastManager.show("Could not update Pat", ToastType.Error)
            }
        }
    }

    fun toggleSavePost(postId: String) {
        if (savedPostIds.contains(postId)) {
            savedPostIds.remove(postId)
            toastManager.show("Removed from saved posts", ToastType.Success)
        } else {
            savedPostIds.add(postId)
            toastManager.show("Post saved", ToastType.Success)
        }
    }

    fun hidePost(postId: String) {
        if (!hiddenPostIds.contains(postId)) {
            hiddenPostIds.add(postId)
            toastManager.show("Post hidden from your feed", ToastType.Success)
        }
    }

    fun reportPost(postId: String) {
        hidePost(postId)
        toastManager.show("Post reported for moderation review", ToastType.Success)
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            try {
                val resp = api.deletePost(postId)
                if (resp.isSuccessful) {
                    posts = posts.filterNot { it.id == postId }
                    toastManager.show("Post deleted", ToastType.Success)
                } else {
                    toastManager.show(resp.body()?.message ?: "Unable to delete post", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Error deleting post", ToastType.Error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialScreen(
    onCreatePost: () -> Unit,
    onPostClick: (String) -> Unit,
    onUserProfileClick: (String) -> Unit,
    onOpenMyProfile: () -> Unit,
    onLogoClick: () -> Unit,
    viewModel: SocialFeedViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showForYouInfoDialog by remember { mutableStateOf(false) }
    var reportTargetPostId by remember { mutableStateOf<String?>(null) }
    var lightboxMedia by remember { mutableStateOf<Pair<List<MediaAttachment>, Int>?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current

    var hasLoadedInitially by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadCurrentUser()
        viewModel.loadFeed()
        hasLoadedInitially = true
    }

    // Auto-refresh when returning from CreatePostScreen or resuming the app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && hasLoadedInitially) {
                viewModel.loadFeed(refresh = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Filter out hidden posts and apply optional search query
    val visiblePosts by remember(viewModel.posts, viewModel.hiddenPostIds.toList(), searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim().removePrefix("#")
            viewModel.posts
                .filterNot { viewModel.hiddenPostIds.contains(it.id) }
                .filter { post ->
                    if (q.isBlank()) true
                    else {
                        post.content.contains(q, ignoreCase = true) ||
                            (!post.isAnonymous && post.authorName.contains(q, ignoreCase = true)) ||
                            post.hashtags.any { it.contains(q, ignoreCase = true) }
                    }
                }
        }
    }

    // Viewport-aware active post for inline video playback
    val activePostId by remember(visiblePosts) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportHeight = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).coerceAtLeast(1)
            layoutInfo.visibleItemsInfo.firstOrNull { item ->
                val visibleStart = maxOf(item.offset, layoutInfo.viewportStartOffset)
                val visibleEnd = minOf(item.offset + item.size, layoutInfo.viewportEndOffset)
                val visibleHeight = (visibleEnd - visibleStart).coerceAtLeast(0)
                val ratio = visibleHeight.toFloat() / item.size.coerceAtLeast(1)
                ratio >= 0.55f || visibleHeight >= viewportHeight * 0.55f
            }?.key as? String
        }
    }

    // Infinite scroll trigger
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && searchQuery.isBlank()) {
            viewModel.loadNextPage()
        }
    }

    // Dialogs
    if (showForYouInfoDialog) {
        AlertDialog(
            onDismissRequest = { showForYouInfoDialog = false },
            containerColor = HomiesNavyCard,
            title = { Text("For You Feed", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Your personalized community feed surfaces relevant conversations based on freshness, your selected interests, and meaningful community engagement.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showForYouInfoDialog = false }) {
                    Text("Got it", color = HomiesElectricBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = HomiesNavyCard,
            title = { Text("Notifications", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You're all caught up! Pats, comments, and replies on your posts will appear here.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text("Close", color = HomiesElectricBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    reportTargetPostId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { reportTargetPostId = null },
            containerColor = HomiesNavyCard,
            title = { Text("Report Post", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Report this post for violating Homies community guidelines? It will also be hidden from your feed.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        reportTargetPostId = null
                        viewModel.reportPost(targetId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesError)
                ) {
                    Text("Report", color = HomiesWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { reportTargetPostId = null }) {
                    Text("Cancel", color = HomiesSoftGrey)
                }
            }
        )
    }

    lightboxMedia?.let { (mediaList, initialIndex) ->
        ImageGalleryLightbox(
            mediaList = mediaList,
            initialIndex = initialIndex,
            onDismiss = { lightboxMedia = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
    ) {
        // 1. TOP BRAND HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomiesTopBarBrand(onClick = onLogoClick)

            // Right: Search, Notification Bell, Member Avatar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search community",
                    tint = if (showSearchBar) HomiesElectricBlue else HomiesWhite,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            showSearchBar = !showSearchBar
                            if (!showSearchBar) searchQuery = ""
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

                // Member Avatar
                val user = viewModel.currentUser
                val userInitials = user?.name?.trim()?.take(2)?.uppercase()?.ifBlank { "HM" } ?: "HM"
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(HomiesNavyCard)
                        .border(1.5.dp, HomiesElectricBlue, CircleShape)
                        .clickable(onClick = onOpenMyProfile),
                    contentAlignment = Alignment.Center
                ) {
                    if (!user?.profileImage.isNullOrBlank()) {
                        AsyncImage(
                            model = user?.profileImage,
                            contentDescription = "My Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = userInitials,
                            color = HomiesWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Expandable Search Bar
        AnimatedVisibility(visible = showSearchBar) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search posts, hashtags, or members...", color = HomiesSoftGrey, fontSize = 14.sp) },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = HomiesSoftGrey)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = HomiesSoftGrey,
                            modifier = Modifier.clickable { searchQuery = "" }
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HomiesElectricBlue,
                    unfocusedBorderColor = HomiesNavyBorder,
                    focusedContainerColor = HomiesNavyCard,
                    unfocusedContainerColor = HomiesNavyCard,
                    focusedTextColor = HomiesWhite,
                    unfocusedTextColor = HomiesWhite,
                    cursorColor = HomiesElectricBlue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        // 2. SCROLLABLE FEED WITH HERO HEADER ("SOCIAL" + Create Post + For You pill)
        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.loadFeed(refresh = true) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(top = 0.dp, bottom = 118.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Banner matching Seek Help layout pattern
                item {
                    val heroDarkScrim = Color(0xFF061426)
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.social_hero_bg),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.CenterEnd,
                            modifier = Modifier.matchParentSize()
                        )

                        // Vertical scrim: moody navy behind text, smooth blend into HomiesNavyBg at bottom
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to heroDarkScrim.copy(alpha = 0.85f),
                                            0.18f to Color.Transparent,
                                            0.64f to heroDarkScrim.copy(alpha = 0.42f),
                                            0.84f to HomiesNavyBg.copy(alpha = 0.90f),
                                            1.0f to HomiesNavyBg
                                        )
                                    )
                                )
                        )

                        // Left-to-right scrim: crisp readability on left while keeping friends on right vivid
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.0f to heroDarkScrim.copy(alpha = 0.85f),
                                            0.42f to heroDarkScrim.copy(alpha = 0.50f),
                                            0.68f to Color.Transparent,
                                            1.0f to Color.Transparent
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 6.dp)
                        ) {
                            Text(
                                text = "SOCIAL",
                                color = HomiesOnAccent.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 4.5.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF16C9E8))
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Real conversations.\nNo judgement.",
                                color = HomiesOnAccent,
                                fontSize = 29.sp,
                                lineHeight = 34.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(0.68f)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Share your wins, thoughts, and\neveryday moments with the brotherhood.",
                                color = Color(0xFFD5E3F3),
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                modifier = Modifier.fillMaxWidth(0.66f)
                            )
                            Spacer(Modifier.height(20.dp))

                            // Prominent Glowing Create Post Pill Button
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .shadow(
                                        elevation = 16.dp,
                                        shape = RoundedCornerShape(50),
                                        ambientColor = HomiesCyan,
                                        spotColor = HomiesElectricBlue
                                    )
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(HomiesCyan, HomiesElectricBlue, Color(0xFF0091FF))
                                        )
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(50)
                                    )
                                    .clickable(onClick = onCreatePost),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = HomiesOnAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Create Post",
                                        color = HomiesOnAccent,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                when {
                    viewModel.isLoading && visiblePosts.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = HomiesElectricBlue)
                            }
                        }
                    }

                    viewModel.loadError != null && visiblePosts.isEmpty() -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = viewModel.loadError ?: "Something went wrong",
                                    color = HomiesSoftGrey,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = { viewModel.loadFeed() },
                                    border = BorderStroke(1.dp, HomiesElectricBlue),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Retry", color = HomiesElectricBlue, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    visiblePosts.isEmpty() -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (searchQuery.isNotBlank()) {
                                        "No posts match \"$searchQuery\"."
                                    } else {
                                        "No conversations yet. Start the first one!"
                                    },
                                    color = HomiesSoftGrey,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center
                                )
                                if (searchQuery.isBlank()) {
                                    Spacer(Modifier.height(16.dp))
                                    Button(
                                        onClick = onCreatePost,
                                        colors = ButtonDefaults.buttonColors(containerColor = HomiesElectricBlue),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text("Create Post", color = HomiesOnAccent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        items(visiblePosts, key = { it.id }) { post ->
                            SocialPostCard(
                                post = post,
                                isActive = activePostId == post.id,
                                isSaved = viewModel.savedPostIds.contains(post.id),
                                onProfileClick = {
                                    if (!post.isAnonymous && post.userId.isNotBlank()) {
                                        onUserProfileClick(post.userId)
                                    }
                                },
                                onCommentClick = { onPostClick(post.id) },
                                onPatClick = { viewModel.togglePat(post.id) },
                                onShareClick = { sharePost(context, post) },
                                onHashtagClick = { tag ->
                                    showSearchBar = true
                                    searchQuery = tag.removePrefix("#")
                                },
                                onSaveClick = { viewModel.toggleSavePost(post.id) },
                                onCopyLinkClick = {
                                    copyPostLink(context, post.id)
                                    viewModel.toastManager.show("Post link copied", ToastType.Success)
                                },
                                onReportClick = { reportTargetPostId = post.id },
                                onHideClick = { viewModel.hidePost(post.id) },
                                onDeleteClick = { viewModel.deletePost(post.id) },
                                onMediaTap = { mediaList, index ->
                                    lightboxMedia = mediaList to index
                                }
                            )
                        }

                        if (viewModel.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = HomiesElectricBlue,
                                        modifier = Modifier.size(26.dp)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SocialPostCard(
    post: Post,
    isActive: Boolean,
    isSaved: Boolean,
    onProfileClick: () -> Unit,
    onCommentClick: () -> Unit,
    onPatClick: () -> Unit,
    onShareClick: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCopyLinkClick: () -> Unit,
    onReportClick: () -> Unit,
    onHideClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMediaTap: (List<MediaAttachment>, Int) -> Unit
) {
    var isExpanded by remember(post.id) { mutableStateOf(false) }
    var menuExpanded by remember(post.id) { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    val displayName = if (post.isAnonymous) "Anonymous Member" else post.authorName
    val initials = displayName.trim().take(2).uppercase().ifBlank { "HM" }
    val hasVideo = post.media.any { it.type.startsWith("video", ignoreCase = true) }

    Surface(
        color = HomiesNavyCard,
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = HomiesNavyBorder.copy(alpha = 0.45f))
            val hasMedia = post.media.isNotEmpty()
            val headerContent: @Composable (Boolean) -> Unit = { overlaid ->
                val primaryInk = if (overlaid) HomiesOnAccent else HomiesWhite
                val secondaryInk = if (overlaid) Color(0xFFE0ECF8) else HomiesSoftGrey
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !post.isAnonymous, onClick = onProfileClick)
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (post.isAnonymous) Color(0xFF152942) else Color(0xFF102A45))
                                .border(
                                    1.dp,
                                    if (overlaid) Color.White.copy(alpha = 0.45f) else HomiesNavyBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                post.isAnonymous -> Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Anonymous Member",
                                    tint = if (overlaid) HomiesOnAccent else HomiesSoftGrey,
                                    modifier = Modifier.size(22.dp)
                                )
                                !post.authorAvatar.isNullOrBlank() -> AsyncImage(
                                    model = post.authorAvatar,
                                    contentDescription = displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                else -> Text(
                                    text = initials,
                                    color = if (overlaid) Color(0xFF66E2FF) else HomiesCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = displayName,
                                    color = primaryInk,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!post.isAnonymous && post.isAuthorVerified) {
                                    Spacer(Modifier.width(5.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified member",
                                        tint = Color(0xFF1AA7EC),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = formatPostDate(post.createdAt),
                                    color = secondaryInk,
                                    fontSize = 12.sp
                                )
                                if (hasVideo) {
                                    Text("  •  ", color = secondaryInk, fontSize = 12.sp)
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = "Video post",
                                        tint = secondaryInk,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                if (post.isAnonymous) {
                                    Text("  •  ", color = secondaryInk, fontSize = 12.sp)
                                    Icon(
                                        imageVector = Icons.Default.VisibilityOff,
                                        contentDescription = "Anonymous post",
                                        tint = secondaryInk,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Three-dot options menu
                    Box {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Post options",
                            tint = if (overlaid) HomiesOnAccent else HomiesSoftGrey,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { menuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = HomiesNavyBg
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (isSaved) "Unsave post" else "Save post", color = HomiesWhite) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = null,
                                        tint = HomiesElectricBlue
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onSaveClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Copy link", color = HomiesWhite) },
                                leadingIcon = {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = HomiesSoftGrey)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onCopyLinkClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Hide post", color = HomiesWhite) },
                                leadingIcon = {
                                    Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = HomiesSoftGrey)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onHideClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Report post", color = HomiesError) },
                                leadingIcon = {
                                    Icon(Icons.Default.Flag, contentDescription = null, tint = HomiesError)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onReportClick()
                                }
                            )
                            if (post.isMine) {
                                DropdownMenuItem(
                                    text = { Text("Delete post", color = HomiesError) },
                                    leadingIcon = {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = HomiesError)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onDeleteClick()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // A & B. MEDIA + OVERLAID HEADER (Instagram style for image/video posts) or Standard Header for text-only posts
            if (hasMedia) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SocialPostMediaSection(
                        media = post.media,
                        isActive = isActive,
                        onMediaTap = { index -> onMediaTap(post.media, index) }
                    )

                    // Top dark gradient scrim + overlaid header over the media
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Black.copy(alpha = 0.75f),
                                        0.68f to Color.Black.copy(alpha = 0.38f),
                                        1.0f to Color.Transparent
                                    )
                                )
                            )
                    ) {
                        headerContent(true)
                    }
                }
            } else {
                headerContent(false)
            }

            // C. POST CONTENT (Text + See more + Hashtag pills)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCommentClick)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!post.title.isNullOrBlank()) {
                    Text(
                        text = post.title,
                        color = HomiesWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (post.content.isNotBlank()) {
                    Column {
                        Text(
                            text = post.content,
                            color = HomiesWhite,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (post.content.length > 100) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isExpanded) "See less" else "See more",
                                color = HomiesCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { isExpanded = !isExpanded }
                            )
                        }
                    }
                }

                if (post.hashtags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        post.hashtags.forEach { tag ->
                            val formatted = if (tag.startsWith("#")) tag else "#$tag"
                            Surface(
                                color = HomiesHashtagBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, HomiesNavyBorder),
                                modifier = Modifier.clickable { onHashtagClick(tag) }
                            ) {
                                Text(
                                    text = formatted,
                                    color = HomiesCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = HomiesNavyBorder.copy(alpha = 0.7f), thickness = 1.dp)

            // D. POST ACTIONS FOOTER (Pats | Comments | Share)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pats
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPatClick()
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FrontHand,
                        contentDescription = "Pat",
                        tint = if (post.isPatted) HomiesElectricBlue else HomiesSoftGrey,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${formatCompactCount(post.pats)} Pats",
                        color = if (post.isPatted) HomiesWhite else HomiesSoftGrey,
                        fontSize = 13.sp,
                        fontWeight = if (post.isPatted) FontWeight.SemiBold else FontWeight.Medium
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(HomiesNavyBorder)
                )

                // Comments
                Row(
                    modifier = Modifier
                        .weight(1.1f)
                        .clickable(onClick = onCommentClick)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = HomiesSoftGrey,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${formatCompactCount(post.totalComments)} Comments",
                        color = HomiesSoftGrey,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(HomiesNavyBorder)
                )

                // Share
                Row(
                    modifier = Modifier
                        .weight(0.9f)
                        .clickable(onClick = onShareClick)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share post",
                        tint = HomiesSoftGrey,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Share",
                        color = HomiesSoftGrey,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialPostMediaSection(
    media: List<MediaAttachment>,
    isActive: Boolean,
    onMediaTap: (Int) -> Unit
) {
    if (media.size == 1) {
        val item = media.first()
        if (item.type.startsWith("video", ignoreCase = true)) {
            FeedVideoPlayer(
                videoUrl = item.resolvedUri,
                isPlaying = isActive,
                initialAspectRatio = item.aspectRatio,
                durationHintSeconds = item.durationSeconds,
                showFullControls = true,
                topOverlayPadding = 54.dp
            )
        } else {
            // Uniform 1:1 feed frame (Instagram/X standard) — tap opens uncropped fullscreen viewer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFF071323))
                    .clickable { onMediaTap(0) },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = item.resolvedUri,
                    contentDescription = "Post image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    } else {
        val pagerState = rememberPagerState(pageCount = { media.size })
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { index ->
                    val item = media[index]
                    if (item.type.startsWith("video", ignoreCase = true)) {
                        FeedVideoPlayer(
                            videoUrl = item.resolvedUri,
                            isPlaying = isActive && pagerState.currentPage == index,
                            initialAspectRatio = 1f,
                            durationHintSeconds = item.durationSeconds,
                            showFullControls = true,
                            topOverlayPadding = 54.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF071323))
                                .clickable { onMediaTap(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = item.resolvedUri,
                                contentDescription = "Post image ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Counter badge (e.g., 1 / 2) at bottom-right so it never overlaps the top-right 3-dot menu
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${media.size}",
                        color = HomiesOnAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(media.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(width = if (selected) 18.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) HomiesElectricBlue else HomiesNavyBorder)
                    )
                }
            }
        }
    }
}

@Composable
private fun ImageGalleryLightbox(
    mediaList: List<MediaAttachment>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val imagesOnly = mediaList.filterNot { it.type.startsWith("video", ignoreCase = true) }
    if (imagesOnly.isEmpty()) {
        onDismiss()
        return
    }
    val startPage = initialIndex.coerceIn(0, imagesOnly.lastIndex)
    val pagerState = rememberPagerState(initialPage = startPage, pageCount = { imagesOnly.size })

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) { idx ->
                AsyncImage(
                    model = imagesOnly[idx].resolvedUri,
                    contentDescription = "Full image ${idx + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .size(42.dp)
                    .clickable(onClick = onDismiss)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close viewer",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private fun sharePost(context: Context, post: Post) {
    val link = "https://homies.support/posts/${post.id}"
    val snippet = post.content.take(140)
    // Respect anonymous-post privacy — never expose member identity for anonymous posts
    val shareText = if (post.isAnonymous) {
        "Shared from Homies – Men Ki Baat:\n\n\"$snippet\"\n\n$link"
    } else {
        "${post.authorName} on Homies – Men Ki Baat:\n\n\"$snippet\"\n\n$link"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Post"))
}

private fun copyPostLink(context: Context, postId: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(
        ClipData.newPlainText("Homies Post Link", "https://homies.support/posts/$postId")
    )
}

internal fun formatCompactCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0).removeSuffix(".0")
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0).removeSuffix(".0")
        else -> count.toString()
    }
}

private fun formatPostDate(iso: String): String {
    if (iso.isBlank()) return "Just now"
    return iso.take(10)
}
