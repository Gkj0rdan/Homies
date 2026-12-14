package com.homies.men.ui.screens.seekhelp

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachFile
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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.homies.men.R
import com.homies.men.data.local.TokenManager
import com.homies.men.data.model.Comment
import com.homies.men.data.model.CreateCommentRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.MediaAttachment
import com.homies.men.data.model.Post
import com.homies.men.data.model.PostType
import com.homies.men.data.model.User
import com.homies.men.data.remote.DemoModeConfig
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
import com.homies.men.ui.theme.HomiesOnAccent
import com.homies.men.ui.theme.HomiesSoftGrey
import com.homies.men.ui.theme.HomiesThemeManager
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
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

    // Tell Us attachments (images & documents)
    val attachedMedia = mutableStateListOf<MediaAttachment>()
    val attachedFileNames = mutableStateMapOf<String, String>()
    var isUploadingMedia by mutableStateOf(false)
        private set

    fun uploadAttachments(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        val remaining = (5 - attachedMedia.size).coerceAtLeast(0)
        if (remaining == 0) {
            toastManager.show("You can attach up to 5 files per post.", ToastType.Error)
            return
        }
        viewModelScope.launch {
            isUploadingMedia = true
            try {
                val picked = uris.take(remaining)
                if (DemoModeConfig.isOfflineDemoEnabled) {
                    picked.forEachIndexed { idx, uri ->
                        val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                        val displayName = resolveUriDisplayName(context, uri, mime, idx)
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        if (bytes != null) {
                            val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                            val cacheFile = File(context.cacheDir, "seekhelp_${System.currentTimeMillis()}_${idx}_$safeName")
                            cacheFile.writeBytes(bytes)
                            val localUri = Uri.fromFile(cacheFile).toString()
                            val mediaType = when {
                                mime.startsWith("image/") -> "image"
                                mime.startsWith("video/") -> "video"
                                else -> "document"
                            }
                            if (attachedMedia.size < 5) {
                                attachedMedia.add(MediaAttachment(type = mediaType, uri = localUri))
                                attachedFileNames[localUri] = displayName
                            }
                        }
                    }
                    return@launch
                }

                val tempFiles = mutableListOf<File>()
                val nameByIndex = mutableListOf<String>()
                val parts = picked.mapIndexedNotNull { idx, uri ->
                    val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                    val displayName = resolveUriDisplayName(context, uri, mime, idx)
                    val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}_${idx}_$safeName")
                    val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                        tempFile.outputStream().use { output -> input.copyTo(output) }
                        true
                    } ?: false
                    if (!copied) return@mapIndexedNotNull null
                    tempFiles.add(tempFile)
                    nameByIndex.add(displayName)
                    val body = tempFile.asRequestBody(mime.toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("files", safeName, body)
                }

                val resp = try {
                    api.uploadMediaFiles(parts)
                } finally {
                    tempFiles.forEach { runCatching { it.delete() } }
                }
                val files = resp.body()?.data?.files.orEmpty()
                if (resp.isSuccessful && files.isNotEmpty()) {
                    files.forEachIndexed { idx, file ->
                        val remoteUrl = file.url ?: file.path ?: ""
                        val mime = file.mimetype ?: file.mime ?: "application/octet-stream"
                        val mediaType = when {
                            mime.startsWith("image/") -> "image"
                            mime.startsWith("video/") -> "video"
                            else -> "document"
                        }
                        if (remoteUrl.isNotBlank() && attachedMedia.size < 5) {
                            attachedMedia.add(MediaAttachment(type = mediaType, uri = remoteUrl))
                            attachedFileNames[remoteUrl] = file.filename?.takeIf { it.isNotBlank() }
                                ?: nameByIndex.getOrNull(idx)
                                ?: "Attachment"
                        }
                    }
                } else {
                    val errMsg = when (resp.code()) {
                        401 -> "Session expired. Please log out and sign in again."
                        413 -> "File is too large for upload."
                        else -> resp.body()?.message ?: "Unable to upload attachments (${resp.code()})."
                    }
                    toastManager.show(errMsg, ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Attachment upload failed.", ToastType.Error)
            } finally {
                isUploadingMedia = false
            }
        }
    }

    fun removeAttachmentAt(index: Int) {
        if (index in attachedMedia.indices) {
            val removed = attachedMedia.removeAt(index)
            attachedFileNames.remove(removed.uri)
        }
    }

    fun clearAttachments() {
        attachedMedia.clear()
        attachedFileNames.clear()
    }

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
                        media = attachedMedia.toList(),
                        hashtags = tags,
                        isAnonymous = true
                    )
                )
                if (resp.isSuccessful) {
                    clearAttachments()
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
                contentPadding = PaddingValues(top = 0.dp, bottom = 118.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Prompt + Tell Us CTA with atmospheric background image
                item {
                    val heroDarkScrim = Color(0xFF061426)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.seek_help_hero_bg),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.CenterEnd,
                            modifier = Modifier.matchParentSize()
                        )

                        // Vertical scrim: keeps hero moody behind text & fades into HomiesNavyBg at bottom
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to heroDarkScrim.copy(alpha = 0.85f),
                                            0.18f to Color.Transparent,
                                            0.68f to heroDarkScrim.copy(alpha = 0.35f),
                                            0.88f to HomiesNavyBg.copy(alpha = 0.88f),
                                            1.0f to HomiesNavyBg
                                        )
                                    )
                                )
                        )

                        // Horizontal scrim: keeps left typography crisp while keeping right subject vivid
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.0f to heroDarkScrim.copy(alpha = 0.85f),
                                            0.42f to heroDarkScrim.copy(alpha = 0.48f),
                                            0.68f to Color.Transparent,
                                            1.0f to Color.Transparent
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 10.dp)
                        ) {
                            Text(
                                text = "SEEK HELP",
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
                                text = "Let us know\nwhat you feel.",
                                color = HomiesOnAccent,
                                fontSize = 31.sp,
                                lineHeight = 36.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(0.68f)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Sometimes sharing what's on\nyour mind makes a difference.",
                                color = Color(0xFFD5E3F3),
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                modifier = Modifier.fillMaxWidth(0.66f)
                            )
                            Spacer(Modifier.height(22.dp))

                            // Prominent Glowing Tell Us Pill Button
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
                                        tint = HomiesOnAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Tell Us",
                                        color = HomiesOnAccent,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Talk to Homies Care Team Banner (below Hero, above category chips)
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        TalkToHomiesBannerCard(onClick = onOpenCareTeam)
                    }
                }

                // Optional Concern Category Shortcuts
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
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
                                    color = if (allSelected) HomiesOnAccent else HomiesSoftGrey,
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
                                    color = if (isSelected) HomiesOnAccent else HomiesSoftGrey,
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
                            .padding(start = 16.dp, end = 16.dp, top = 6.dp),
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
                                    .padding(horizontal = 16.dp, vertical = 32.dp),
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
                                    .padding(horizontal = 16.dp, vertical = 40.dp),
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
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = HomiesNavyBorder.copy(alpha = 0.45f))

            val imageMedia = post.media.filter { it.type.startsWith("image", ignoreCase = true) }
            val docMedia = post.media.filterNot { it.type.startsWith("image", ignoreCase = true) }

            // A & Media: If post has images, show full-width Social-style media with overlaid header
            if (imageMedia.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SeekHelpImageMediaGallery(
                        images = imageMedia,
                        edgeToEdge = true
                    )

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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnonymousBadgeAvatar(size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Anonymous Member",
                                        color = HomiesOnAccent,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = post.createdAt.take(10).ifBlank { "Just now" },
                                        color = Color(0xFFE0ECF8),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open discussion",
                                tint = HomiesOnAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                // A. Standard Header (matches SocialPostCard hierarchy)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnonymousBadgeAvatar(size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Anonymous Member",
                                color = HomiesWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = post.createdAt.take(10).ifBlank { "Just now" },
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

            // B. Discussion Content + Interactive Document Attachments
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 14.dp,
                        end = 14.dp,
                        top = if (imageMedia.isNotEmpty()) 12.dp else 0.dp,
                        bottom = 12.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                if (docMedia.isNotEmpty()) {
                    SeekHelpDocumentAttachmentsList(
                        documents = docMedia
                    )
                }
            }

            HorizontalDivider(
                color = HomiesNavyBorder.copy(alpha = 0.45f),
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            // C. Action Row (matches SocialPostCard action bar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                        imageVector = if (post.isPatted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Pat",
                        tint = if (post.isPatted) HomiesCyan else HomiesSoftGrey,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${post.pats} Pats",
                        color = if (post.isPatted) HomiesWhite else HomiesSoftGrey,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onClick)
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
                        text = "${post.totalComments} Comments",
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
private fun TellUsScreen(
    viewModel: SeekHelpViewModel,
    onBack: () -> Unit,
    onPublished: () -> Unit
) {
    var content by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val isDark = HomiesThemeManager.isDarkMode
    val canPublish = content.isNotBlank() && !viewModel.isSubmitting && !viewModel.isUploadingMedia

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.uploadAttachments(context, uris)
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.uploadAttachments(context, uris)
        }
    }
    val tellUsTopicGrid = remember {
        listOf(
            "Stress & Anxiety" to "Relationships",
            "Family & Marriage" to "Career",
            "Legal & Rights" to "Finances",
            "Other" to null
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
    ) {
        // Atmospheric full-bleed background in Dark Mode; clean Pearl White in Light Mode
        if (isDark) {
            Image(
                painter = painterResource(id = R.drawable.tell_us_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable(onClick = onBack)
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Tell Us",
                    color = HomiesWhite,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Share what's on your mind.",
                    color = HomiesWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Write freely about what you're feeling,\nexperiencing or dealing with.",
                    color = if (isDark) Color(0xFFC8D7E8) else HomiesSoftGrey,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(Modifier.height(18.dp))

                // Glassmorphic thoughts composer card (Dark) / Pearl elevated card (Light)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isDark) {
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF0E233F).copy(alpha = 0.74f),
                                        Color(0xFF08172B).copy(alpha = 0.86f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(listOf(HomiesNavyCard, HomiesNavyCard))
                            }
                        )
                        .border(
                            width = 1.dp,
                            brush = if (isDark) {
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF5D8BB8).copy(alpha = 0.65f),
                                        Color(0xFF284C75).copy(alpha = 0.45f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(listOf(HomiesNavyBorder, HomiesNavyBorder))
                            },
                            shape = RoundedCornerShape(18.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)) {
                        OutlinedTextField(
                            value = content,
                            onValueChange = { if (it.length <= MAX_POST_CHARS) content = it },
                            placeholder = {
                                Text(
                                    text = "Write your thoughts here...",
                                    color = if (isDark) Color(0xFFB3C4D8) else HomiesSoftGrey,
                                    fontSize = 15.sp
                                )
                            },
                            minLines = 6,
                            maxLines = 10,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedTextColor = HomiesWhite,
                                unfocusedTextColor = HomiesWhite,
                                cursorColor = HomiesCyan
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (viewModel.attachedMedia.isNotEmpty() || viewModel.isUploadingMedia) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(viewModel.attachedMedia.size) { idx ->
                                    val attachment = viewModel.attachedMedia[idx]
                                    val fileLabel = viewModel.attachedFileNames[attachment.uri]
                                        ?: attachment.uri.substringAfterLast('/').ifBlank { "Attachment" }
                                    if (attachment.type.startsWith("image", ignoreCase = true)) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(1.dp, HomiesNavyBorder, RoundedCornerShape(10.dp))
                                        ) {
                                            AsyncImage(
                                                model = attachment.resolvedUri,
                                                contentDescription = fileLabel,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(3.dp)
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.Black.copy(alpha = 0.72f))
                                                    .clickable { viewModel.removeAttachmentAt(idx) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove attachment",
                                                    tint = HomiesOnAccent,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Surface(
                                            color = if (isDark) Color(0xFF102A45) else HomiesHashtagBg,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, HomiesNavyBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Description,
                                                    contentDescription = null,
                                                    tint = HomiesCyan,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = fileLabel,
                                                    color = HomiesWhite,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.widthIn(max = 130.dp)
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove document",
                                                    tint = HomiesSoftGrey,
                                                    modifier = Modifier
                                                        .size(15.dp)
                                                        .clickable { viewModel.removeAttachmentAt(idx) }
                                                )
                                            }
                                        }
                                    }
                                }

                                if (viewModel.isUploadingMedia) {
                                    item {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = HomiesCyan,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Uploading...",
                                                color = HomiesSoftGrey,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Image,
                                    contentDescription = "Attach image",
                                    tint = if (isDark) Color(0xFFC5D5E6) else HomiesSoftGrey,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable(enabled = !viewModel.isUploadingMedia) {
                                            imagePickerLauncher.launch("image/*")
                                        }
                                )
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "Attach document",
                                    tint = if (isDark) Color(0xFFC5D5E6) else HomiesSoftGrey,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .clickable(enabled = !viewModel.isUploadingMedia) {
                                            documentPickerLauncher.launch(
                                                arrayOf(
                                                    "application/pdf",
                                                    "application/msword",
                                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                                    "text/plain",
                                                    "application/vnd.ms-excel",
                                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                                    "*/*"
                                                )
                                            )
                                        }
                                )
                            }

                            Text(
                                text = "${String.format(Locale.US, "%,d", content.length)} / 1,000",
                                color = if (isDark) Color(0xFFB3C4D8) else HomiesSoftGrey,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Optional Topic Selection
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Choose a topic ",
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "(Optional)",
                        color = if (isDark) Color(0xFFA7BCD2) else HomiesSoftGrey,
                        fontSize = 14.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                // 2-Column Glassmorphic Pill Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    tellUsTopicGrid.forEach { (leftTopic, rightTopic) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TellUsTopicChip(
                                topic = leftTopic,
                                isSelected = selectedTopic == leftTopic,
                                onClick = {
                                    selectedTopic = if (selectedTopic == leftTopic) null else leftTopic
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (rightTopic != null) {
                                TellUsTopicChip(
                                    topic = rightTopic,
                                    isSelected = selectedTopic == rightTopic,
                                    onClick = {
                                        selectedTopic = if (selectedTopic == rightTopic) null else rightTopic
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
            }

            // Glowing Publish Post CTA Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 14.dp)
                    .height(56.dp)
                    .shadow(
                        elevation = if (canPublish) 18.dp else 8.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = HomiesCyan,
                        spotColor = HomiesElectricBlue
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (canPublish) {
                            Brush.horizontalGradient(
                                listOf(Color(0xFF00D4FF), Color(0xFF0088FF), Color(0xFF0066FF))
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF00D4FF).copy(alpha = 0.55f),
                                    Color(0xFF0088FF).copy(alpha = 0.55f),
                                    Color(0xFF0066FF).copy(alpha = 0.55f)
                                )
                            )
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = if (canPublish) 0.35f else 0.18f),
                        shape = RoundedCornerShape(50)
                    )
                    .clickable(enabled = canPublish) {
                        viewModel.publishHelpPost("", content, selectedTopic, onPublished)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.isSubmitting) {
                    CircularProgressIndicator(
                        color = HomiesOnAccent,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = null,
                            tint = HomiesOnAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Publish Post",
                            color = HomiesOnAccent,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TellUsTopicChip(
    topic: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = HomiesThemeManager.isDarkMode
    val iconTint = if (isSelected) {
        Color(0xFFB8F2FF)
    } else {
        when {
            topic.contains("Stress", ignoreCase = true) -> HomiesCyan
            topic.contains("Relationship", ignoreCase = true) -> HomiesWhite
            topic.contains("Family", ignoreCase = true) -> if (isDark) Color(0xFF39D2C0) else Color(0xFF009688)
            topic.contains("Career", ignoreCase = true) -> if (isDark) Color(0xFFF5B942) else Color(0xFFD99400)
            topic.contains("Legal", ignoreCase = true) -> if (isDark) Color(0xFFF5B942) else Color(0xFFD99400)
            topic.contains("Finance", ignoreCase = true) -> if (isDark) Color(0xFFF5B942) else Color(0xFFD99400)
            else -> HomiesCyan
        }
    }

    Box(
        modifier = modifier
            .height(44.dp)
            .then(
                if (isSelected) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = HomiesCyan,
                        spotColor = HomiesCyan
                    )
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(50))
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(
                        listOf(Color(0xFF009CE8), Color(0xFF0064CC), Color(0xFF0088E8))
                    )
                } else if (isDark) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF102642).copy(alpha = 0.84f),
                            Color(0xFF07162A).copy(alpha = 0.92f)
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(HomiesNavyCard, HomiesNavyCard))
                }
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) {
                    Color(0xFF6CE2FF)
                } else if (isDark) {
                    Color(0xFF3E6087).copy(alpha = 0.65f)
                } else {
                    HomiesNavyBorder
                },
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = topicIconFor(topic),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = topic,
                color = if (isSelected) HomiesOnAccent else HomiesWhite,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
                                color = if (HomiesThemeManager.isDarkMode) Color(0xFFE0ECF8) else HomiesWhite,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )

                            if (post.media.isNotEmpty()) {
                                val detailImages = post.media.filter { it.type.startsWith("image", ignoreCase = true) }
                                val detailDocs = post.media.filterNot { it.type.startsWith("image", ignoreCase = true) }
                                if (detailImages.isNotEmpty()) {
                                    SeekHelpImageMediaGallery(
                                        images = detailImages,
                                        edgeToEdge = false
                                    )
                                }
                                if (detailDocs.isNotEmpty()) {
                                    SeekHelpDocumentAttachmentsList(
                                        documents = detailDocs
                                    )
                                }
                            }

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
    val isDark = HomiesThemeManager.isDarkMode
    Surface(
        color = if (isDark) Color(0xFF0C233E) else HomiesNavyCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            if (isDark) HomiesElectricBlue.copy(alpha = 0.65f) else HomiesNavyBorder
        ),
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
                        color = HomiesOnAccent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = HomiesOnAccent,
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

private fun resolveUriDisplayName(context: Context, uri: Uri, mime: String, index: Int): String {
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (col >= 0) {
                    val name = cursor.getString(col)
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
    }
    val ext = when {
        mime.contains("pdf", ignoreCase = true) -> "pdf"
        mime.contains("wordprocessingml", ignoreCase = true) -> "docx"
        mime.contains("msword", ignoreCase = true) -> "doc"
        mime.contains("spreadsheetml", ignoreCase = true) -> "xlsx"
        mime.contains("plain", ignoreCase = true) -> "txt"
        mime.startsWith("image/png", ignoreCase = true) -> "png"
        mime.startsWith("image/", ignoreCase = true) -> "jpg"
        mime.startsWith("video/", ignoreCase = true) -> "mp4"
        else -> "bin"
    }
    return "attachment_${index + 1}.$ext"
}

@Composable
private fun SeekHelpImageMediaGallery(
    images: List<MediaAttachment>,
    edgeToEdge: Boolean
) {
    var lightboxIndex by remember { mutableStateOf<Int?>(null) }
    val shape = if (edgeToEdge) RoundedCornerShape(0.dp) else RoundedCornerShape(14.dp)

    if (images.size == 1) {
        val item = images.first()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shape)
                .background(Color(0xFF071323))
                .clickable { lightboxIndex = 0 },
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = item.resolvedUri,
                contentDescription = "Attached image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        val pagerState = rememberPagerState(pageCount = { images.size })
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(shape)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF071323))
                            .clickable { lightboxIndex = index },
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = images[index].resolvedUri,
                            contentDescription = "Attached image ${index + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${images.size}",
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
                repeat(images.size) { index ->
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

    // Fullscreen image viewer when tapped
    lightboxIndex?.let { startIdx ->
        val viewerPager = rememberPagerState(initialPage = startIdx, pageCount = { images.size })
        Dialog(
            onDismissRequest = { lightboxIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                HorizontalPager(
                    state = viewerPager,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    AsyncImage(
                        model = images[page].resolvedUri,
                        contentDescription = "Fullscreen image ${page + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(40.dp)
                        .clickable { lightboxIndex = null }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close viewer",
                            tint = HomiesOnAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeekHelpDocumentAttachmentsList(
    documents: List<MediaAttachment>
) {
    val context = LocalContext.current
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        documents.forEach { item ->
            val rawName = item.uri.substringAfterLast('/')
                .replace(Regex("^seekhelp_\\d+_\\d+_"), "")
                .ifBlank { "Document" }
            val extLabel = rawName.substringAfterLast('.', "").uppercase().ifBlank { "FILE" }

            Surface(
                color = HomiesHashtagBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { openAttachedDocument(context, item, rawName) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(HomiesElectricBlue.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = HomiesCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rawName,
                                color = HomiesWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$extLabel • Tap to view",
                                color = HomiesSoftGrey,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open document",
                        tint = HomiesCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun openAttachedDocument(context: Context, item: MediaAttachment, displayName: String) {
    val resolved = item.resolvedUri.trim()
    if (resolved.isBlank()) return

    val ext = displayName.substringAfterLast('.', "").lowercase(Locale.US)
    val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: when (ext) {
        "pdf" -> "application/pdf"
        "doc" -> "application/msword"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        "xls" -> "application/vnd.ms-excel"
        "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        "txt" -> "text/plain"
        else -> "*/*"
    }

    try {
        val viewUri = if (resolved.startsWith("file://")) {
            val filePath = Uri.parse(resolved).path
            val file = filePath?.let { File(it) }
            if (file != null && file.exists()) {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } else {
                Uri.parse(resolved)
            }
        } else {
            Uri.parse(resolved)
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(viewUri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Open $displayName"))
    } catch (_: Exception) {
        android.widget.Toast.makeText(
            context,
            "No app found to open $displayName",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }
}
