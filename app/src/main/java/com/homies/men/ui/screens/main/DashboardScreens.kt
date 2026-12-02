package com.homies.men.ui.screens.main

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homies.men.data.local.TokenManager
import com.homies.men.data.model.ConversationData
import com.homies.men.data.model.ExpertUser
import com.homies.men.data.model.Post
import com.homies.men.data.model.PostType
import com.homies.men.data.model.User
import com.homies.men.data.remote.DemoModeConfig
import com.homies.men.data.remote.HomiesApiService
import com.homies.men.data.remote.SocketManager
import com.homies.men.ui.components.PostCard
import com.homies.men.ui.components.ToastManager
import com.homies.men.ui.components.ToastType
import com.homies.men.ui.theme.HomiesBlack
import com.homies.men.ui.theme.HomiesCardBackground
import com.homies.men.ui.theme.HomiesError
import com.homies.men.ui.theme.HomiesGray2
import com.homies.men.ui.theme.HomiesGray4
import com.homies.men.ui.theme.HomiesLogoutBg
import com.homies.men.ui.theme.HomiesLogoutBorder
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesPrimaryAccentText
import com.homies.men.ui.theme.HomiesPrimaryBorder
import com.homies.men.ui.theme.HomiesPrimaryDark
import com.homies.men.ui.theme.HomiesSurfaceGray
import com.homies.men.ui.theme.HomiesTagBorder
import com.homies.men.ui.theme.HomiesTagText
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val api: HomiesApiService,
    private val tokenManager: TokenManager,
    private val socketManager: SocketManager,
    private val toastManager: ToastManager
) : ViewModel() {

    var posts by mutableStateOf<List<Post>>(emptyList())
        private set
    var isLoadingPosts by mutableStateOf(false)
        private set
    var isRefreshing by mutableStateOf(false)
        private set
    var isLoadingMore by mutableStateOf(false)
        private set
    private var currentPage = 1
    private var totalPages = 1

    var conversations by mutableStateOf<List<ConversationData>>(emptyList())
        private set
    var experts by mutableStateOf<List<ExpertUser>>(emptyList())
        private set
    var currentUser by mutableStateOf<User?>(null)
        private set
    private var expertPage = 1
    private var expertTotalPages = 1
    var isLoadingMoreExperts by mutableStateOf(false)
        private set
    private var convPage = 1
    private var convTotalPages = 1
    var isLoadingMoreConvs by mutableStateOf(false)
        private set

    fun loadFeed(type: PostType, refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) isRefreshing = true else isLoadingPosts = true
            currentPage = 1
            try {
                val resp = api.getPosts(page = 1, limit = 10, type = type.name)
                val data = resp.body()?.data
                posts = data?.posts.orEmpty()
                totalPages = data?.totalPages ?: 1
            } catch (_: Exception) {
                toastManager.show("Failed to load ${type.name} feed", ToastType.Error)
            } finally {
                isLoadingPosts = false
                isRefreshing = false
            }
        }
    }

    fun loadNextPage(type: PostType) {
        if (isLoadingMore || currentPage >= totalPages) return
        viewModelScope.launch {
            isLoadingMore = true
            val nextPage = currentPage + 1
            try {
                val resp = api.getPosts(page = nextPage, limit = 10, type = type.name)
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
            }
        }
    }

    fun unlockStory(postId: String, type: PostType) {
        viewModelScope.launch {
            try {
                val resp = api.unlockStory(postId)
                if (resp.isSuccessful && resp.body()?.data?.isUnlocked == true) {
                    toastManager.show("Story unlocked!", ToastType.Success)
                    loadFeed(type, refresh = true)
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

    fun loadChatLists() {
        viewModelScope.launch {
            convPage = 1
            runCatching {
                val resp = api.getConversations(page = 1, limit = 10).body()?.data
                val convs = resp?.conversations.orEmpty()
                convTotalPages = resp?.totalPages ?: 1
                conversations = convs.sortedByDescending { it.isOnline }
            }
            expertPage = 1
            runCatching {
                val expResp = api.getExperts(page = 1, limit = 10).body()?.data
                val expList = expResp?.list.orEmpty()
                expertTotalPages = expResp?.resolvedTotalPages ?: 1
                experts = expList.sortedByDescending { it.isOnline }
            }
            socketManager.observeChatListEvents(
                onChatUpdate = { json ->
                    val convId = json.optString("conversationId").ifBlank { json.optString("convId") }
                    val lastText = json.optString("text").ifBlank {
                        json.optJSONObject("lastMessage")?.optString("message").orEmpty()
                    }
                    val lastAt = json.optString("createdAt").ifBlank {
                        json.optJSONObject("lastMessage")?.optString("createdAt").orEmpty()
                    }
                    if (convId.isNotBlank() && lastText.isNotBlank()) {
                        val target = conversations.firstOrNull { it.id == convId }
                        if (target != null) {
                            conversations = listOf(target.copy(lastMessage = lastText, lastMessageAt = lastAt)) +
                                conversations.filterNot { it.id == convId }
                        }
                    }
                },
                onStatusChange = { json ->
                    val userId = json.optString("expertId").ifBlank { json.optString("userId") }
                    val status = json.optString("availability").ifBlank { json.optString("status") }
                    if (userId.isNotBlank() && status.isNotBlank()) {
                        experts = experts.map { if (it.id == userId) it.copy(status = status) else it }
                            .sortedByDescending { it.isOnline }
                        conversations = conversations.map { conv ->
                            when {
                                conv.other?.id == userId -> conv.copy(other = conv.other.copy(status = status))
                                conv.user?.id == userId -> conv.copy(user = conv.user.copy(status = status))
                                conv.expert?.id == userId -> conv.copy(expert = conv.expert.copy(status = status))
                                else -> conv
                            }
                        }.sortedByDescending { it.isOnline }
                    }
                }
            )
        }
    }

    fun loadMoreExperts() {
        if (isLoadingMoreExperts || expertPage >= expertTotalPages) return
        viewModelScope.launch {
            isLoadingMoreExperts = true
            val nextPage = expertPage + 1
            runCatching {
                val resp = api.getExperts(page = nextPage, limit = 10).body()?.data
                val more = resp?.list.orEmpty()
                if (more.isNotEmpty()) {
                    expertPage = nextPage
                    expertTotalPages = resp?.resolvedTotalPages ?: expertTotalPages
                    experts = (experts + more).distinctBy { it.id }.sortedByDescending { it.isOnline }
                }
            }
            isLoadingMoreExperts = false
        }
    }

    fun loadMoreConversations() {
        if (isLoadingMoreConvs || convPage >= convTotalPages) return
        viewModelScope.launch {
            isLoadingMoreConvs = true
            val nextPage = convPage + 1
            runCatching {
                val resp = api.getConversations(page = nextPage, limit = 10).body()?.data
                val more = resp?.conversations.orEmpty()
                if (more.isNotEmpty()) {
                    convPage = nextPage
                    convTotalPages = resp?.totalPages ?: convTotalPages
                    conversations = (conversations + more).distinctBy { it.id }.sortedByDescending { it.isOnline }
                }
            }
            isLoadingMoreConvs = false
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            currentUser = tokenManager.getUser()
            runCatching { api.getMe().body()?.data }.getOrNull()?.let { fresh ->
                currentUser = fresh
                tokenManager.updateUser(fresh)
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            socketManager.disconnect()
            tokenManager.clearSession()
            onLoggedOut()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedTabScreen(
    title: String,
    postType: PostType,
    showCreatePost: Boolean,
    onCreatePost: () -> Unit,
    onPostClick: (String) -> Unit,
    onUserProfileClick: (String) -> Unit,
    onChargeWallet: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val listState = rememberLazyListState()
    var storyToUnlock by remember { mutableStateOf<Post?>(null) }

    LaunchedEffect(postType) {
        viewModel.loadFeed(postType)
    }

    storyToUnlock?.let { lockedPost ->
        PaidStoryUnlockSheet(
            storyTitle = lockedPost.title?.takeIf { it.isNotBlank() } ?: "Premium Story",
            price = if (lockedPost.price > 0) lockedPost.price else 49.0,
            onDismiss = { storyToUnlock = null },
            onUnlock = {
                storyToUnlock = null
                viewModel.unlockStory(lockedPost.id, postType)
            }
        )
    }

    // Track post occupying >= 60% viewport visibility for video autoplay
    val activePostId by remember(viewModel.posts) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportHeight = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).coerceAtLeast(1)
            layoutInfo.visibleItemsInfo.firstOrNull { item ->
                val visibleStart = maxOf(item.offset, layoutInfo.viewportStartOffset)
                val visibleEnd = minOf(item.offset + item.size, layoutInfo.viewportEndOffset)
                val visibleHeight = (visibleEnd - visibleStart).coerceAtLeast(0)
                val ratio = visibleHeight.toFloat() / item.size.coerceAtLeast(1)
                ratio >= 0.6f || visibleHeight >= viewportHeight * 0.6f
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
        if (shouldLoadMore) viewModel.loadNextPage(postType)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesBlack)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = HomiesWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(12.dp))
            if (showCreatePost) {
                Surface(
                    color = HomiesPrimaryDark,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HomiesPrimaryAccentText),
                    modifier = Modifier.clickable(onClick = onCreatePost)
                ) {
                    Text(
                        text = "Create Post",
                        color = HomiesPrimaryAccentText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.loadFeed(postType, refresh = true) },
            modifier = Modifier.fillMaxSize()
        ) {
            if (viewModel.isLoadingPosts && viewModel.posts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = HomiesPrimary)
                }
            } else if (viewModel.posts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No posts yet. Pull down to refresh.",
                        color = HomiesGray2,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ChargeWalletBannerCard(onChargeWallet = onChargeWallet)
                    }

                    items(viewModel.posts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            isActive = activePostId == post.id,
                            onProfileClick = { onUserProfileClick(post.userId) },
                            onCommentClick = { onPostClick(post.id) },
                            onPatClick = { viewModel.togglePat(post.id) },
                            onUnlockClick = if (post.locked) { { storyToUnlock = post } } else null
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
                                CircularProgressIndicator(color = HomiesPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatListScreen(
    onOpenConversation: (conversationId: String, title: String, expertId: String?, fromTab: String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Experts", "Conversations")
    var showEndedDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadChatLists() }

    if (showEndedDialog) {
        AlertDialog(
            onDismissRequest = { showEndedDialog = false },
            properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
            containerColor = HomiesSurfaceGray,
            titleContentColor = HomiesWhite,
            textContentColor = HomiesGray2,
            title = { Text("Conversation Ended", fontWeight = FontWeight.Bold) },
            text = { Text("Conversation has ended, Please create new conversation.") },
            confirmButton = {
                TextButton(onClick = { showEndedDialog = false }) {
                    Text("OK", color = HomiesPrimary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesBlack)
            .statusBarsPadding()
    ) {
        // Segmented Pill Tab Bar matching RN ChatScreen.tsx
        Surface(
            color = HomiesSurfaceGray,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                tabs.forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Surface(
                        color = if (active) HomiesPrimary else Color.Transparent,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) HomiesWhite else HomiesGray2,
                                fontSize = 16.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                if (viewModel.experts.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text("No items found", color = HomiesGray2, fontSize = 15.sp)
                        }
                    }
                } else {
                    itemsIndexed(viewModel.experts, key = { _, item -> item.id }) { index, expert ->
                        if (index >= viewModel.experts.lastIndex) {
                            LaunchedEffect(viewModel.experts.size) { viewModel.loadMoreExperts() }
                        }
                        val subtitle = expert.bio?.takeIf { it.isNotBlank() }
                            ?: expert.qualifications.takeIf { it.isNotEmpty() }?.joinToString(", ")
                            ?: expert.email
                            ?: expert.profession
                            ?: "Tap to start consultation"
                        ChatListItemRow(
                            name = expert.name.ifBlank { "Expert" },
                            subText = if (expert.fee > 0) "₹${expert.fee.toInt()} • $subtitle" else subtitle,
                            isOnline = expert.isOnline,
                            isCompleted = false,
                            onClick = { onOpenConversation("new", expert.name, expert.id, "Experts") }
                        )
                    }
                    if (viewModel.isLoadingMoreExperts) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = HomiesPrimary, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            } else {
                if (viewModel.conversations.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            Text("No items found", color = HomiesGray2, fontSize = 15.sp)
                        }
                    }
                } else {
                    itemsIndexed(viewModel.conversations, key = { _, item -> item.id }) { index, conv ->
                        if (index >= viewModel.conversations.lastIndex) {
                            LaunchedEffect(viewModel.conversations.size) { viewModel.loadMoreConversations() }
                        }
                        val isCompleted = conv.isClosed
                        val sub = if (isCompleted) {
                            "Conversation has ended, Please create new conversation."
                        } else {
                            conv.lastMessage?.takeIf { it.isNotBlank() } ?: "No messages yet"
                        }
                        ChatListItemRow(
                            name = conv.displayTitle,
                            subText = sub,
                            isOnline = conv.isOnline,
                            isCompleted = isCompleted,
                            onClick = {
                                if (isCompleted) {
                                    showEndedDialog = true
                                } else {
                                    onOpenConversation(conv.id, conv.displayTitle, conv.participant?.id, "Conversations")
                                }
                            }
                        )
                    }
                    if (viewModel.isLoadingMoreConvs) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = HomiesPrimary, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatListItemRow(
    name: String,
    subText: String,
    isOnline: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = HomiesSurfaceGray,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isCompleted) 0.75f else 1f)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(50.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0xFF3A3A3C)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.take(2).uppercase(),
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (isOnline) Color(0xFF4CD964) else HomiesGray2)
                        .border(2.dp, HomiesSurfaceGray, CircleShape)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = HomiesWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subText,
                    color = if (isCompleted) Color(0xFFFF3B30) else HomiesGray2,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    @Suppress("UNUSED_PARAMETER") onOpenCrisisHelp: () -> Unit,
    onEditHelps: () -> Unit,
    onEditInterests: () -> Unit,
    onLoggedOut: () -> Unit,
    onOpenWallet: () -> Unit = {},
    onOpenSubscription: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadProfile() }
    val user = viewModel.currentUser
    val name = user?.name.orEmpty()
    val avatarText = name.trim().take(2).uppercase().ifBlank { "??" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0E))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = HomiesPrimaryDark,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, HomiesPrimaryBorder),
                modifier = Modifier.clickable { onOpenCrisisHelp() }
            ) {
                Text(
                    text = "🚨 Crisis Help",
                    color = HomiesPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Surface(
                color = HomiesLogoutBg,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, HomiesLogoutBorder),
                modifier = Modifier.clickable { viewModel.logout(onLoggedOut) }
            ) {
                Text(
                    text = "Logout",
                    color = HomiesError,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(HomiesPrimaryDark),
            contentAlignment = Alignment.Center
        ) {
            Text(avatarText, color = HomiesPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "@${name.ifBlank { "homie" }}",
            color = HomiesWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(24.dp))

        // Wallet & Membership Quick Actions
        ProfileActionButton(
            label = "💳  My Wallet",
            onClick = onOpenWallet
        )

        Spacer(Modifier.height(12.dp))

        ProfileActionButton(
            label = "⭐  Homies Premium Subscription",
            onClick = onOpenSubscription
        )

        Spacer(Modifier.height(24.dp))

        // Interests Section
        ProfileTagSection(
            title = "Interests",
            tags = user?.interests.orEmpty(),
            onEdit = onEditInterests
        )

        Spacer(Modifier.height(20.dp))

        // Helps Section
        ProfileTagSection(
            title = "Helps",
            tags = user?.helps.orEmpty(),
            onEdit = onEditHelps
        )

        Spacer(Modifier.height(100.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileTagSection(
    title: String,
    tags: List<String>,
    onEdit: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = HomiesWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = "✎",
                color = HomiesPrimary,
                fontSize = 18.sp,
                modifier = Modifier
                    .clickable(onClick = onEdit)
                    .padding(4.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        if (tags.isEmpty()) {
            Text("None selected", color = HomiesGray2, fontSize = 13.sp)
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    Surface(
                        color = HomiesCardBackground,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HomiesTagBorder)
                    ) {
                        Text(
                            text = tag,
                            color = HomiesTagText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileActionButton(label: String, onClick: () -> Unit) {
    Surface(
        color = HomiesSurfaceGray,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HomiesGray4),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = HomiesWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun PaidStoryUnlockSheet(
    storyTitle: String,
    price: Double = 49.0,
    onDismiss: () -> Unit,
    onUnlock: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        title = { Text("Unlock Premium Story", color = HomiesWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Unlock full access to: \"$storyTitle\"", color = HomiesGray2)
                Text("Price: ₹${price.toInt()}", color = HomiesPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = onUnlock,
                colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary)
            ) {
                Text("Unlock for ₹${price.toInt()}", color = HomiesWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = HomiesGray2)
            }
        },
        containerColor = HomiesCardBackground
    )
}

@Composable
fun ExpertPaymentBottomSheet(
    expertName: String,
    fee: Double,
    hasFreeCredits: Boolean = true,
    onDismiss: () -> Unit,
    onSelectPayment: (paymentMethod: String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        title = { Text("Consultation with $expertName", color = HomiesWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Session Fee: ₹${fee.toInt()}", color = HomiesPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Choose your preferred payment method:", color = HomiesGray2, fontSize = 13.sp)

                if (hasFreeCredits) {
                    Button(
                        onClick = { onSelectPayment("FREE_CREDIT") },
                        colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimaryDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Use 1 Free Membership Credit", color = HomiesWhite)
                    }
                }

                Button(
                    onClick = { onSelectPayment("WALLET") },
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesSurfaceGray),
                    border = BorderStroke(1.dp, HomiesPrimaryBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pay from Wallet Balance", color = HomiesWhite)
                }

                Button(
                    onClick = { onSelectPayment("RAZORPAY") },
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pay via UPI / Cards (Razorpay)", color = HomiesWhite)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = HomiesGray2)
            }
        },
        containerColor = HomiesCardBackground
    )
}

@Composable
fun ChargeWalletBannerCard(
    onChargeWallet: () -> Unit
) {
    Surface(
        color = HomiesCardBackground,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HomiesPrimaryBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onChargeWallet)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "💳 Charge Your Wallet",
                    color = HomiesWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Top up balance for instant expert chats & stories",
                    color = HomiesGray2,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                color = HomiesPrimary,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Top Up",
                    color = HomiesWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}
