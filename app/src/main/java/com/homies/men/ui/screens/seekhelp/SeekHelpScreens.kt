package com.homies.men.ui.screens.seekhelp

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.homies.men.R
import com.homies.men.data.local.TokenManager
import com.homies.men.data.model.Comment
import com.homies.men.data.model.CreateCommentRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.Post
import com.homies.men.data.model.PostType
import com.homies.men.data.model.User
import com.homies.men.data.remote.HomiesApiService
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
import com.homies.men.ui.theme.HomiesSoftGrey
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

val SeekHelpTopics = listOf(
    "Stress & Anxiety",
    "Relationships",
    "Career",
    "Family & Marriage",
    "Legal & Rights",
    "Finances",
    "Other"
)

private const val MAX_POST_CHARS = 1000
private const val CARE_TEAM_COMMENT_THRESHOLD = 4

/**
 * Pure four-comment support trigger logic:
 * - Counts only comments written by OTHER members (never the post author's own replies).
 * - Evaluates per-post independently.
 * - Triggers once when other-member comment count reaches 4 (never repeats every 4 comments).
 */
fun countEligibleOtherMemberComments(
    postAuthorId: String,
    comments: List<Comment>
): Int {
    return comments.count { comment ->
        val isAuthorByFlag = comment.isMine && postAuthorId.isBlank()
        val isAuthorById = postAuthorId.isNotBlank() && comment.userId == postAuthorId
        !isAuthorByFlag && !isAuthorById
    }
}

fun shouldShowCareTeamInvitation(
    postAuthorId: String,
    comments: List<Comment>
): Boolean {
    return countEligibleOtherMemberComments(postAuthorId, comments) >= CARE_TEAM_COMMENT_THRESHOLD
}

data class CareTeamChatMessage(
    val id: String,
    val text: String,
    val isFromCareTeam: Boolean,
    val timestampLabel: String
)

private sealed class SeekHelpRoute {
    data object Home : SeekHelpRoute()
    data object TellUs : SeekHelpRoute()
    data class Discussion(val postId: String) : SeekHelpRoute()
    data class CareTeamChat(val postTitle: String?) : SeekHelpRoute()
}

@HiltViewModel
class SeekHelpViewModel @Inject constructor(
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
    var isSubmitting by mutableStateOf(false)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set

    // Individual Discussion state
    var activePost by mutableStateOf<Post?>(null)
        private set
    var comments by mutableStateOf<List<Comment>>(emptyList())
        private set
    var isLoadingDiscussion by mutableStateOf(false)
        private set
    var isSendingComment by mutableStateOf(false)
        private set

    val bookmarkedPostIds = mutableStateListOf<String>()
    val careTeamMessages = mutableStateListOf<CareTeamChatMessage>()
    var isCareTeamTyping by mutableStateOf(false)
        private set

    private var currentPage = 1
    private var totalPages = 1

    fun loadCurrentUser() {
        viewModelScope.launch {
            currentUser = tokenManager.getUser()
        }
    }

    fun loadDiscussions(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) isRefreshing = true else isLoading = true
            loadError = null
            currentPage = 1
            try {
                val resp = api.getPosts(page = 1, limit = 10, type = PostType.HELP.name)
                if (resp.isSuccessful) {
                    val data = resp.body()?.data
                    posts = data?.posts.orEmpty()
                    totalPages = data?.totalPages ?: 1
                } else {
                    loadError = resp.body()?.message ?: "Unable to load discussions."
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
                val resp = api.getPosts(page = nextPage, limit = 10, type = PostType.HELP.name)
                val data = resp.body()?.data
                val more = data?.posts.orEmpty()
                if (more.isNotEmpty()) {
                    currentPage = nextPage
                    totalPages = data?.totalPages ?: totalPages
                    posts = (posts + more).distinctBy { it.id }
                }
            } catch (_: Exception) {
            } finally {
                isLoadingMore = false
            }
        }
    }

    fun publishHelpPost(
        title: String,
        content: String,
        selectedTopic: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isSubmitting = true
            try {
                val tags = selectedTopic?.let { listOf(it.replace(" & ", "").replace(" ", "")) } ?: emptyList()
                val resp = api.createPost(
                    CreatePostRequest(
                        type = PostType.HELP.name,
                        title = title.trim().takeIf { it.isNotBlank() },
                        content = content.trim(),
                        hashtags = tags,
                        isAnonymous = true
                    )
                )
                if (resp.isSuccessful) {
                    toastManager.show("Your post is now live in Community Discussions.", ToastType.Success)
                    loadDiscussions(refresh = true)
                    onSuccess()
                } else {
                    val serverMsg = runCatching {
                        val raw = resp.errorBody()?.string()
                        if (!raw.isNullOrBlank()) org.json.JSONObject(raw).optString("message").takeIf { it.isNotBlank() }
                        else null
                    }.getOrNull()
                    toastManager.show(serverMsg ?: resp.body()?.message ?: "Failed to publish post.", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Error publishing post.", ToastType.Error)
            } finally {
                isSubmitting = false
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
                if (activePost?.id == postId) {
                    activePost = activePost?.let { post ->
                        val nextPatted = toggle?.liked ?: !post.isPatted
                        val nextPats = toggle?.pats ?: if (nextPatted) post.pats + 1 else (post.pats - 1).coerceAtLeast(0)
                        post.copy(isPatted = nextPatted, pats = nextPats)
                    }
                }
            } catch (_: Exception) {
                toastManager.show("Unable to update Pat.", ToastType.Error)
            }
        }
    }

    fun loadDiscussion(postId: String) {
        viewModelScope.launch {
            isLoadingDiscussion = true
            activePost = posts.firstOrNull { it.id == postId }
            try {
                val postResp = api.getPostDetails(postId).body()?.data
                if (postResp != null) activePost = postResp
                val commResp = api.getComments(page = 1, limit = 50, postId = postId).body()?.data
                comments = commResp?.comments.orEmpty()
            } catch (_: Exception) {
                toastManager.show("Unable to load discussion details.", ToastType.Error)
            } finally {
                isLoadingDiscussion = false
            }
        }
    }

    fun addComment(postId: String, text: String, onDone: () -> Unit) {
        if (text.isBlank()) return
        viewModelScope.launch {
            isSendingComment = true
            try {
                val resp = api.createComment(CreateCommentRequest(postId = postId, content = text.trim()))
                if (resp.isSuccessful) {
                    loadDiscussion(postId)
                    loadDiscussions(refresh = true)
                    onDone()
                } else {
                    toastManager.show("Unable to post comment.", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Unable to post comment.", ToastType.Error)
            } finally {
                isSendingComment = false
            }
        }
    }

    fun toggleCommentPat(commentId: String) {
        viewModelScope.launch {
            runCatching {
                api.toggleCommentLike(commentId)
                comments = comments.map { c ->
                    if (c.id == commentId) {
                        val next = !c.isPatted
                        c.copy(isPatted = next, pats = if (next) c.pats + 1 else (c.pats - 1).coerceAtLeast(0))
                    } else c
                }
            }
        }
    }

    fun toggleBookmark(postId: String) {
        if (bookmarkedPostIds.contains(postId)) {
            bookmarkedPostIds.remove(postId)
            toastManager.show("Removed from saved discussions", ToastType.Success)
        } else {
            bookmarkedPostIds.add(postId)
            toastManager.show("Discussion saved", ToastType.Success)
        }
    }

    fun initCareTeamChat(postTitle: String?) {
        if (careTeamMessages.isEmpty()) {
            val opening = if (!postTitle.isNullOrBlank()) {
                "Hi, I'm from the Homies Care Team. I've read your post (\"$postTitle\") and I'm here to listen. Tell me more about what you're going through."
            } else {
                "Hi, I'm from the Homies Care Team. I've read your post and I'm here to listen. Tell me more about what you're going through."
            }
            careTeamMessages.add(
                CareTeamChatMessage(
                    id = "care_welcome",
                    text = opening,
                    isFromCareTeam = true,
                    timestampLabel = currentTimeLabel()
                )
            )
        }
    }

    fun sendCareTeamMessage(text: String) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        careTeamMessages.add(
            CareTeamChatMessage(
                id = "usr_${System.currentTimeMillis()}",
                text = cleaned,
                isFromCareTeam = false,
                timestampLabel = currentTimeLabel()
            )
        )
        // Coordinator acknowledgement & support guidance workflow
        viewModelScope.launch {
            isCareTeamTyping = true
            delay(1100L)
            isCareTeamTyping = false
            careTeamMessages.add(
                CareTeamChatMessage(
                    id = "care_${System.currentTimeMillis()}",
                    text = "I hear you, and thank you for sharing this openly. Let's talk through what feels heaviest right now — and whenever you're ready, with your consent, I can also connect you with a verified counsellor, legal advisor, or financial expert from our team.",
                    isFromCareTeam = true,
                    timestampLabel = currentTimeLabel()
                )
            )
        }
    }

    private fun currentTimeLabel(): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
    }
}

@Composable
fun SeekHelpHostScreen(
    onOpenMyProfile: () -> Unit,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {},
    viewModel: SeekHelpViewModel = hiltViewModel()
) {
    var currentRoute by remember { mutableStateOf<SeekHelpRoute>(SeekHelpRoute.Home) }

    LaunchedEffect(currentRoute) {
        onBottomBarVisibilityChange(currentRoute == SeekHelpRoute.Home)
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { onBottomBarVisibilityChange(true) }
    }

    LaunchedEffect(Unit) {
        viewModel.loadCurrentUser()
        if (viewModel.posts.isEmpty()) {
            viewModel.loadDiscussions()
        }
    }

    BackHandler(enabled = currentRoute != SeekHelpRoute.Home) {
        currentRoute = when (currentRoute) {
            is SeekHelpRoute.CareTeamChat -> {
                val postId = viewModel.activePost?.id
                if (!postId.isNullOrBlank()) SeekHelpRoute.Discussion(postId) else SeekHelpRoute.Home
            }
            else -> SeekHelpRoute.Home
        }
    }

    when (val route = currentRoute) {
        SeekHelpRoute.Home -> SeekHelpHomeScreen(
            viewModel = viewModel,
            onOpenMyProfile = onOpenMyProfile,
            onTapTellUs = { currentRoute = SeekHelpRoute.TellUs },
            onOpenDiscussion = { postId ->
                currentRoute = SeekHelpRoute.Discussion(postId)
            },
            onOpenCareTeam = {
                viewModel.initCareTeamChat(null)
                currentRoute = SeekHelpRoute.CareTeamChat(null)
            }
        )

        SeekHelpRoute.TellUs -> TellUsScreen(
            viewModel = viewModel,
            onBack = { currentRoute = SeekHelpRoute.Home },
            onPublished = { currentRoute = SeekHelpRoute.Home }
        )

        is SeekHelpRoute.Discussion -> SeekHelpDiscussionScreen(
            postId = route.postId,
            viewModel = viewModel,
            onBack = { currentRoute = SeekHelpRoute.Home },
            onTalkToHomies = { title ->
                viewModel.initCareTeamChat(title)
                currentRoute = SeekHelpRoute.CareTeamChat(title)
            }
        )

        is SeekHelpRoute.CareTeamChat -> HomiesCareTeamChatScreen(
            viewModel = viewModel,
            onBack = {
                val postId = viewModel.activePost?.id
                currentRoute = if (!postId.isNullOrBlank()) SeekHelpRoute.Discussion(postId) else SeekHelpRoute.Home
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeekHelpHomeScreen(
    viewModel: SeekHelpViewModel,
    onOpenMyProfile: () -> Unit,
    onTapTellUs: () -> Unit,
    onOpenDiscussion: (String) -> Unit,
    onOpenCareTeam: () -> Unit
) {
    val listState = rememberLazyListState()
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf<String?>(null) }
    var sortByLatest by remember { mutableStateOf(true) }
    var showNotifications by remember { mutableStateOf(false) }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            containerColor = HomiesNavyCard,
            title = { Text("Notifications", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Replies on your Seek Help discussions and messages from the Homies Care Team will appear here.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) {
                    Text("Close", color = HomiesElectricBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    val displayedPosts by remember(viewModel.posts, selectedTopic, searchQuery, sortByLatest) {
        derivedStateOf {
            val q = searchQuery.trim()
            val topicNormalized = selectedTopic?.replace(" & ", "")?.replace(" ", "")
            val filtered = viewModel.posts.filter { post ->
                val matchesTopic = selectedTopic == null ||
                    post.hashtags.any { it.contains(topicNormalized.orEmpty(), ignoreCase = true) } ||
                    post.content.contains(selectedTopic.orEmpty().substringBefore(" "), ignoreCase = true) ||
                    (post.title?.contains(selectedTopic.orEmpty().substringBefore(" "), ignoreCase = true) == true)
                val matchesSearch = q.isBlank() ||
                    post.content.contains(q, ignoreCase = true) ||
                    (post.title?.contains(q, ignoreCase = true) == true) ||
                    post.hashtags.any { it.contains(q, ignoreCase = true) }
                matchesTopic && matchesSearch
            }
            if (sortByLatest) filtered else filtered.sortedByDescending { it.pats }
        }
    }

    // Infinite scroll
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && searchQuery.isBlank() && selectedTopic == null) {
            viewModel.loadNextPage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
    ) {
        // Header: Original Homies Logo + Search + Bell + Profile Avatar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomiesTopBarBrand()

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search discussions",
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
                        .clickable { showNotifications = true },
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
                        Text(userInitials, color = HomiesWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search community discussions...", color = HomiesSoftGrey, fontSize = 14.sp) },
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
                colors = seekHelpTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.loadDiscussions(refresh = true) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 118.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Prompt + Tell Us CTA
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Seek Help",
                            color = HomiesWhite,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Let us know what you feel.",
                            color = Color(0xFFE0ECF8),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Sometimes sharing what's on your mind makes a difference.",
                            color = HomiesSoftGrey,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        // Prominent Tell Us Pill Button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(listOf(HomiesCyan, HomiesElectricBlue))
                                )
                                .clickable(onClick = onTapTellUs),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = HomiesWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Tell Us",
                                    color = HomiesWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Talk to Homies Care Team Banner (below Tell Us, above category chips)
                        TalkToHomiesBannerCard(onClick = onOpenCareTeam)
                    }
                }

                // Optional Concern Category Shortcuts
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            val allSelected = selectedTopic == null
                            Surface(
                                color = if (allSelected) HomiesElectricBlue else HomiesNavyCard,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (allSelected) HomiesElectricBlue else HomiesNavyBorder),
                                modifier = Modifier.clickable { selectedTopic = null }
                            ) {
                                Text(
                                    text = "All",
                                    color = if (allSelected) HomiesWhite else HomiesSoftGrey,
                                    fontSize = 12.sp,
                                    fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                        items(SeekHelpTopics) { topic ->
                            val isSelected = selectedTopic == topic
                            Surface(
                                color = if (isSelected) HomiesElectricBlue else HomiesNavyCard,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (isSelected) HomiesElectricBlue else HomiesNavyBorder),
                                modifier = Modifier.clickable {
                                    selectedTopic = if (isSelected) null else topic
                                }
                            ) {
                                Text(
                                    text = topic,
                                    color = if (isSelected) HomiesWhite else HomiesSoftGrey,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Community Discussions Section Header + Sort
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Community Discussions",
                            color = HomiesWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            color = HomiesNavyCard,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, HomiesNavyBorder),
                            modifier = Modifier.clickable { sortByLatest = !sortByLatest }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (sortByLatest) "Latest" else "Top",
                                    color = HomiesWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Sort",
                                    tint = HomiesSoftGrey,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Feed states
                when {
                    viewModel.isLoading && displayedPosts.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = HomiesElectricBlue)
                            }
                        }
                    }

                    viewModel.loadError != null && displayedPosts.isEmpty() -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = viewModel.loadError ?: "Unable to load discussions.",
                                    color = HomiesSoftGrey,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { viewModel.loadDiscussions() },
                                    border = BorderStroke(1.dp, HomiesElectricBlue),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Retry", color = HomiesElectricBlue, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    displayedPosts.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No discussions yet. Tap Tell Us to share what's on your mind.",
                                    color = HomiesSoftGrey,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    else -> {
                        items(displayedPosts, key = { it.id }) { post ->
                            SeekHelpDiscussionCard(
                                post = post,
                                onClick = { onOpenDiscussion(post.id) },
                                onPatClick = { viewModel.togglePat(post.id) }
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
                                    CircularProgressIndicator(color = HomiesElectricBlue, modifier = Modifier.size(24.dp))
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
private fun SeekHelpDiscussionCard(
    post: Post,
    onClick: () -> Unit,
    onPatClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val displayTitle = post.title?.takeIf { it.isNotBlank() }
        ?: post.content.lineSequence().firstOrNull()?.take(70)
        ?: "Community Discussion"

    Surface(
        color = HomiesNavyCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HomiesNavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnonymousBadgeAvatar(size = 30.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Anonymous Member",
                        color = HomiesWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = post.createdAt.take(10).ifBlank { "Just now" },
                    color = HomiesSoftGrey,
                    fontSize = 11.sp
                )
            }

            Text(
                text = displayTitle,
                color = HomiesWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = post.content,
                color = HomiesSoftGrey,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPatClick()
                        }
                    ) {
                        Icon(
                            imageVector = if (post.isPatted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Pat",
                            tint = if (post.isPatted) HomiesCyan else HomiesSoftGrey,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${post.pats} Pats",
                            color = if (post.isPatted) HomiesWhite else HomiesSoftGrey,
                            fontSize = 12.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = HomiesSoftGrey,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${post.totalComments} Comments",
                            color = HomiesSoftGrey,
                            fontSize = 12.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open discussion",
                    tint = HomiesSoftGrey,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TellUsScreen(
    viewModel: SeekHelpViewModel,
    onBack: () -> Unit,
    onPublished: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf<String?>(null) }

    val canPublish = content.isNotBlank() && !viewModel.isSubmitting

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Back",
                tint = HomiesWhite,
                modifier = Modifier
                    .size(30.dp)
                    .clickable(onClick = onBack)
            )

            Text(
                text = "Tell Us",
                color = HomiesWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Column {
                Text(
                    text = "Share what's on your mind.",
                    color = HomiesWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Write freely about what you're feeling, experiencing or dealing with.",
                    color = HomiesSoftGrey,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                placeholder = { Text("Headline (optional)", color = HomiesSoftGrey, fontSize = 14.sp) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = seekHelpTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                color = HomiesNavyCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = content,
                        onValueChange = { if (it.length <= MAX_POST_CHARS) content = it },
                        placeholder = { Text("Write your thoughts here...", color = HomiesSoftGrey) },
                        minLines = 6,
                        maxLines = 10,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = HomiesWhite,
                            unfocusedTextColor = HomiesWhite,
                            cursorColor = HomiesElectricBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "${content.length} / $MAX_POST_CHARS",
                            color = HomiesSoftGrey,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Optional Topic Selection
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Choose a topic ",
                    color = HomiesWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "(Optional)",
                    color = HomiesSoftGrey,
                    fontSize = 13.sp
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeekHelpTopics.forEach { topic ->
                    val isSelected = selectedTopic == topic
                    Surface(
                        color = if (isSelected) HomiesElectricBlue else HomiesNavyCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (isSelected) HomiesCyan else HomiesNavyBorder),
                        modifier = Modifier.clickable {
                            selectedTopic = if (isSelected) null else topic
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = topicIconFor(topic),
                                contentDescription = null,
                                tint = if (isSelected) HomiesWhite else HomiesCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = topic,
                                color = HomiesWhite,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        // Publish Post Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp)
                .height(54.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (canPublish) {
                        Brush.horizontalGradient(listOf(HomiesCyan, HomiesElectricBlue))
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                HomiesCyan.copy(alpha = 0.35f),
                                HomiesElectricBlue.copy(alpha = 0.35f)
                            )
                        )
                    }
                )
                .clickable(enabled = canPublish) {
                    viewModel.publishHelpPost(title, content, selectedTopic, onPublished)
                },
            contentAlignment = Alignment.Center
        ) {
            if (viewModel.isSubmitting) {
                CircularProgressIndicator(color = HomiesWhite, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = HomiesWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Publish Post",
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SeekHelpDiscussionScreen(
    postId: String,
    viewModel: SeekHelpViewModel,
    onBack: () -> Unit,
    onTalkToHomies: (String?) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var commentDraft by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(postId) {
        viewModel.loadDiscussion(postId)
    }

    val post = viewModel.activePost
    val isBookmarked = viewModel.bookmarkedPostIds.contains(postId)
    val showCareTeamInvite = post != null && shouldShowCareTeamInvitation(
        postAuthorId = post.userId,
        comments = viewModel.comments
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .imePadding()
    ) {
        // Top bar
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
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Save discussion",
                    tint = if (isBookmarked) HomiesElectricBlue else HomiesWhite,
                    modifier = Modifier
                        .size(23.dp)
                        .clickable { viewModel.toggleBookmark(postId) }
                )
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share discussion",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(21.dp)
                        .clickable {
                            post?.let { shareAnonymousDiscussion(context, it) }
                        }
                )
                Box {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = HomiesWhite,
                        modifier = Modifier
                            .size(23.dp)
                            .clickable { menuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = HomiesNavyCard
                    ) {
                        DropdownMenuItem(
                            text = { Text("Talk to Homies Care Team", color = HomiesCyan) },
                            onClick = {
                                menuExpanded = false
                                onTalkToHomies(post?.title)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Report post", color = HomiesError) },
                            onClick = {
                                menuExpanded = false
                                viewModel.toastManager.show("Post reported for moderation review.", ToastType.Success)
                            }
                        )
                    }
                }
            }
        }

        if (viewModel.isLoadingDiscussion && post == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HomiesElectricBlue)
            }
        } else if (post != null) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Full Post Card
                item {
                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HomiesNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnonymousBadgeAvatar(size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Anonymous Member",
                                        color = HomiesWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = post.createdAt.take(10).ifBlank { "Just now" },
                                        color = HomiesSoftGrey,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            if (!post.title.isNullOrBlank()) {
                                Text(
                                    text = post.title,
                                    color = HomiesWhite,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 26.sp
                                )
                            }

                            Text(
                                text = post.content,
                                color = Color(0xFFE0ECF8),
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )

                            if (post.hashtags.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    post.hashtags.take(3).forEach { tag ->
                                        Surface(
                                            color = HomiesHashtagBg,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, HomiesNavyBorder)
                                        ) {
                                            Text(
                                                text = tag.removePrefix("#"),
                                                color = HomiesCyan,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = HomiesNavyBorder.copy(alpha = 0.6f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewModel.togglePat(post.id)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (post.isPatted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Pat",
                                            tint = if (post.isPatted) HomiesCyan else HomiesSoftGrey,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${post.pats} Pats",
                                            color = if (post.isPatted) HomiesWhite else HomiesSoftGrey,
                                            fontSize = 13.sp
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChatBubbleOutline,
                                            contentDescription = "Comments",
                                            tint = HomiesSoftGrey,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${viewModel.comments.size} Comments",
                                            color = HomiesSoftGrey,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = HomiesSoftGrey,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { shareAnonymousDiscussion(context, post) }
                                )
                            }
                        }
                    }
                }

                // Comments Header
                item {
                    Text(
                        text = "Comments (${viewModel.comments.size})",
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                // Comments List
                items(viewModel.comments, key = { it.id }) { comment ->
                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HomiesNavyBorder.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            AnonymousBadgeAvatar(size = 30.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Anonymous Member",
                                        color = HomiesWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = comment.postedTime.take(10).ifBlank { "Just now" },
                                        color = HomiesSoftGrey,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = comment.content,
                                    color = Color(0xFFD6E4F5),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { viewModel.toggleCommentPat(comment.id) }
                            ) {
                                Icon(
                                    imageVector = if (comment.isPatted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Pat comment",
                                    tint = if (comment.isPatted) HomiesCyan else HomiesSoftGrey,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${comment.pats}",
                                    color = HomiesSoftGrey,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Four-Comment Support Invitation Card (Displayed ONCE when >= 4 comments from other members)
                if (showCareTeamInvite) {
                    item(key = "care_team_invitation") {
                        TalkToHomiesBannerCard(
                            onClick = { onTalkToHomies(post.title) },
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }

            // Bottom Add Comment Bar
            Surface(
                color = HomiesNavyCard,
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnonymousBadgeAvatar(size = 32.dp)
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text("Add a comment...", color = HomiesSoftGrey, fontSize = 14.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = HomiesWhite,
                            unfocusedTextColor = HomiesWhite,
                            cursorColor = HomiesElectricBlue
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send comment",
                        tint = if (commentDraft.isNotBlank() && !viewModel.isSendingComment) HomiesElectricBlue else HomiesSoftGrey,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(enabled = commentDraft.isNotBlank() && !viewModel.isSendingComment) {
                                val textToSend = commentDraft
                                commentDraft = ""
                                viewModel.addComment(postId, textToSend) {}
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomiesCareTeamChatScreen(
    viewModel: SeekHelpViewModel,
    onBack: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(viewModel.careTeamMessages.size) {
        if (viewModel.careTeamMessages.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.careTeamMessages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .imePadding()
    ) {
        // Header: Back + Care Team Headset Avatar + "Homies Care Team" + Online
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomiesNavyCard)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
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
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(HomiesElectricBlue.copy(alpha = 0.22f))
                        .border(1.5.dp, HomiesCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HeadsetMic,
                        contentDescription = null,
                        tint = HomiesCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Homies Care Team",
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CD964))
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Online",
                            color = HomiesSoftGrey,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = HomiesNavyBorder, thickness = 1.dp)

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, HomiesNavyBorder)
                    ) {
                        Text(
                            text = "Today",
                            color = HomiesSoftGrey,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            items(viewModel.careTeamMessages, key = { it.id }) { msg ->
                if (msg.isFromCareTeam) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(HomiesElectricBlue.copy(alpha = 0.2f))
                                .border(1.dp, HomiesCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HeadsetMic,
                                contentDescription = null,
                                tint = HomiesCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = HomiesNavyCard,
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                            border = BorderStroke(1.dp, HomiesNavyBorder),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    color = HomiesWhite,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = msg.timestampLabel,
                                    color = HomiesSoftGrey,
                                    fontSize = 10.sp,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            color = HomiesElectricBlue,
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    color = HomiesWhite,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = msg.timestampLabel,
                                        color = HomiesWhite.copy(alpha = 0.85f),
                                        fontSize = 10.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = null,
                                        tint = HomiesWhite,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (viewModel.isCareTeamTyping) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(HomiesElectricBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = HomiesNavyCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HomiesNavyBorder)
                        ) {
                            Text(
                                text = "• • •",
                                color = HomiesSoftGrey,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Chat Input Bar (in-app chat only — no phone or WhatsApp buttons)
        Surface(
            color = HomiesNavyCard,
            border = BorderStroke(1.dp, HomiesNavyBorder),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = { Text("Type a message...", color = HomiesSoftGrey, fontSize = 14.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = HomiesWhite,
                        unfocusedTextColor = HomiesWhite,
                        cursorColor = HomiesElectricBlue
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (messageInput.isNotBlank()) HomiesElectricBlue else HomiesNavyBorder
                        )
                        .clickable(enabled = messageInput.isNotBlank()) {
                            val toSend = messageInput
                            messageInput = ""
                            viewModel.sendCareTeamMessage(toSend)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = HomiesWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TalkToHomiesBannerCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF0C233E),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, HomiesElectricBlue.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(HomiesElectricBlue.copy(alpha = 0.2f))
                        .border(1.dp, HomiesCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HeadsetMic,
                        contentDescription = null,
                        tint = HomiesCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "We're here to listen.",
                        color = HomiesWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Sometimes talking to someone who understands can make a difference.",
                        color = HomiesSoftGrey,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(HomiesCyan, HomiesElectricBlue))
                    )
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Talk to Homies",
                        color = HomiesWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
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
private fun AnonymousBadgeAvatar(size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF132D4F))
            .border(1.dp, HomiesElectricBlue.copy(alpha = 0.45f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Anonymous Member",
            tint = HomiesCyan,
            modifier = Modifier.size(size * 0.6f)
        )
    }
}

private fun topicIconFor(topic: String): ImageVector {
    return when {
        topic.contains("Stress", ignoreCase = true) -> Icons.Default.Psychology
        topic.contains("Relationship", ignoreCase = true) -> Icons.Default.FavoriteBorder
        topic.contains("Career", ignoreCase = true) -> Icons.Default.Work
        topic.contains("Family", ignoreCase = true) -> Icons.Default.Groups
        topic.contains("Legal", ignoreCase = true) -> Icons.Default.Balance
        topic.contains("Finance", ignoreCase = true) -> Icons.Default.AccountBalanceWallet
        else -> Icons.Default.MoreHoriz
    }
}

@Composable
private fun seekHelpTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = HomiesElectricBlue,
    unfocusedBorderColor = HomiesNavyBorder,
    focusedContainerColor = HomiesNavyCard,
    unfocusedContainerColor = HomiesNavyCard,
    focusedTextColor = HomiesWhite,
    unfocusedTextColor = HomiesWhite,
    cursorColor = HomiesElectricBlue
)

private fun shareAnonymousDiscussion(context: Context, post: Post) {
    val snippet = post.content.take(140)
    val text = "Community Discussion on Homies – Men Ki Baat:\n\n\"$snippet\"\n\nhttps://homies.support/posts/${post.id}"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Discussion"))
}
