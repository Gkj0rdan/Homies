package com.homies.men.ui.screens.detail

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.google.gson.Gson
import com.homies.men.data.local.TokenManager
import com.homies.men.data.model.ChatMessage
import com.homies.men.data.model.Comment
import com.homies.men.data.model.CreateCommentRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.MediaAttachment
import com.homies.men.data.model.Post
import com.homies.men.data.model.SendMessageRequest
import com.homies.men.data.model.StartConsultationRequest
import com.homies.men.data.remote.DemoModeConfig
import com.homies.men.data.remote.HomiesApiService
import java.io.File
import com.homies.men.data.remote.SocketManager
import com.homies.men.ui.components.PostCard
import com.homies.men.ui.components.ToastManager
import com.homies.men.ui.components.ToastType
import com.homies.men.ui.theme.HomiesBlack
import com.homies.men.ui.theme.HomiesCardBackground
import com.homies.men.ui.theme.HomiesError
import com.homies.men.ui.theme.HomiesGray2
import com.homies.men.ui.theme.HomiesGray4
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesPrimaryBorder
import com.homies.men.ui.theme.HomiesPrimaryDark
import com.homies.men.ui.theme.HomiesSurfaceGray
import com.homies.men.ui.theme.HomiesTagBorder
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject

private const val ENABLE_CHAT_SESSION_TIMER_AND_FILTER = false
private val PROFANITY_REGEX = Regex("\\b(fuck|shit|bitch|asshole|bastard|dick)\\b", RegexOption.IGNORE_CASE)

@HiltViewModel
class ChatWindowViewModel @Inject constructor(
    private val api: HomiesApiService,
    private val tokenManager: TokenManager,
    private val socketManager: SocketManager,
    private val gson: Gson,
    val toastManager: ToastManager
) : ViewModel() {

    var activeConversationId by mutableStateOf("")
        private set
    var messages by mutableStateOf<List<ChatMessage>>(emptyList())
        private set
    var currentUserId by mutableStateOf("")
        private set
    var currentUserName by mutableStateOf("Homie")
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun initChat(conversationId: String, expertId: String?, fromTab: String) {
        viewModelScope.launch {
            isLoading = true
            val user = tokenManager.getUser()
            currentUserId = user?.id.orEmpty()
            currentUserName = user?.name ?: "Homie"

            val resolvedId = if (fromTab == "Experts" && !expertId.isNullOrBlank() && conversationId == "new") {
                try {
                    val resp = api.startConsultation(StartConsultationRequest(expertId = expertId))
                    val convId = resp.body()?.data?.consultation?.conversationId
                    if (resp.isSuccessful && !convId.isNullOrBlank()) {
                        convId
                    } else {
                        val errMsg = resp.body()?.message ?: if (resp.code() == 402) {
                            "Insufficient wallet balance. Please top up your wallet first."
                        } else {
                            "Unable to start consultation."
                        }
                        toastManager.show(errMsg, ToastType.Error)
                        conversationId
                    }
                } catch (e: Exception) {
                    toastManager.show(e.message ?: "Unable to start consultation.", ToastType.Error)
                    conversationId
                }
            } else {
                conversationId
            }

            activeConversationId = resolvedId
            if (resolvedId.isNotBlank() && resolvedId != "new") {
                runCatching {
                    messages = api.getMessages(resolvedId).body()?.data?.messages.orEmpty()
                }
                socketManager.joinChat(resolvedId)
                socketManager.observeIncomingMessages { json ->
                    runCatching {
                        val msg = gson.fromJson(json.toString(), ChatMessage::class.java)
                        if (msg.conversationId == activeConversationId) {
                            val exists = messages.any {
                                (msg.id.isNotBlank() && it.id == msg.id) ||
                                    ((it.createdAt ?: it.timestamp) == (msg.createdAt ?: msg.timestamp) && it.message == msg.message)
                            }
                            if (!exists) {
                                messages = listOf(msg) + messages
                            }
                        }
                    }
                }
            }
            isLoading = false
        }
    }

    fun sendMessage(text: String, expertId: String?, title: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || activeConversationId.isBlank() || activeConversationId == "new") return false
        if (ENABLE_CHAT_SESSION_TIMER_AND_FILTER && PROFANITY_REGEX.containsMatchIn(trimmed)) {
            toastManager.show("Warning: Please keep discussions respectful.", ToastType.Warning)
            return false
        }

        val convId = activeConversationId
        socketManager.sendMessage(
            conversationId = convId,
            text = trimmed,
            senderId = currentUserId
        ) { ok, _, errMsg ->
            if (!ok) {
                viewModelScope.launch {
                    runCatching {
                        val resp = api.sendMessageRest(convId, SendMessageRequest(text = trimmed))
                        val sent = resp.body()?.data
                        if (resp.isSuccessful && sent != null) {
                            if (messages.none { it.id == sent.id }) {
                                messages = listOf(sent) + messages
                            }
                        } else {
                            toastManager.show(resp.body()?.message ?: errMsg ?: "Failed to send message", ToastType.Error)
                        }
                    }.onFailure {
                        toastManager.show(errMsg ?: it.message ?: "Failed to send message", ToastType.Error)
                    }
                }
            }
        }
        return true
    }

    fun leaveChat() {
        if (activeConversationId.isNotBlank() && activeConversationId != "new") {
            socketManager.leaveRoom(activeConversationId)
        }
    }
}

@Composable
fun ChatWindowScreen(
    conversationId: String,
    title: String,
    expertId: String?,
    fromTab: String,
    onBack: () -> Unit,
    viewModel: ChatWindowViewModel = hiltViewModel()
) {
    var inputText by remember { mutableStateOf("") }
    var remainingSeconds by remember { mutableIntStateOf(20 * 60) }
    val sessionEnded = ENABLE_CHAT_SESSION_TIMER_AND_FILTER && remainingSeconds <= 0

    LaunchedEffect(conversationId, expertId, fromTab) {
        viewModel.initChat(conversationId, expertId, fromTab)
    }

    LaunchedEffect(ENABLE_CHAT_SESSION_TIMER_AND_FILTER) {
        if (!ENABLE_CHAT_SESSION_TIMER_AND_FILTER) return@LaunchedEffect
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.leaveChat() }
    }

    val timerText = "%02d:%02d".format(remainingSeconds / 60, remainingSeconds % 60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomiesBlack)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("✕", color = HomiesWhite, fontSize = 22.sp, modifier = Modifier.clickable(onClick = onBack))
            Text(title, color = HomiesWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (ENABLE_CHAT_SESSION_TIMER_AND_FILTER) {
                Text(
                    text = if (sessionEnded) "Session Ended" else timerText,
                    color = if (sessionEnded) HomiesError else HomiesPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Spacer(Modifier.size(24.dp))
            }
        }

        if (viewModel.isLoading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HomiesPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                reverseLayout = true,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.messages) { msg ->
                    val isMe = msg.senderId == viewModel.currentUserId
                    val timeLabel = (msg.timestamp.ifBlank { msg.createdAt.orEmpty() })
                        .substringAfter("T", "")
                        .take(5)
                    val bubbleShape = if (isMe) {
                        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
                    } else {
                        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (isMe) HomiesPrimary else Color(0xFF2C2C2E),
                            shape = bubbleShape
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.message,
                                    color = HomiesWhite,
                                    fontSize = 15.sp
                                )
                                if (timeLabel.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = timeLabel,
                                        color = HomiesWhite.copy(alpha = 0.7f),
                                        fontSize = 10.sp,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomiesSurfaceGray)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                enabled = !sessionEnded,
                placeholder = { Text(if (sessionEnded) "Session Ended" else "Type a message...", color = HomiesGray2) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HomiesPrimary,
                    unfocusedBorderColor = HomiesGray4,
                    focusedTextColor = HomiesWhite,
                    unfocusedTextColor = HomiesWhite
                ),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (viewModel.sendMessage(inputText, expertId, title)) {
                        inputText = ""
                    }
                },
                enabled = !sessionEnded && inputText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Send", color = HomiesWhite)
            }
        }
    }
}

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    private val api: HomiesApiService,
    val toastManager: ToastManager
) : ViewModel() {

    var post by mutableStateOf<Post?>(null)
        private set
    var comments by mutableStateOf<List<Comment>>(emptyList())
        private set
    var availableHashtags by mutableStateOf<List<String>>(emptyList())
        private set
    val uploadedMedia = mutableStateListOf<MediaAttachment>()
    var isUploadingMedia by mutableStateOf(false)
        private set
    var isSubmitting by mutableStateOf(false)
        private set
    private var commentPage = 1
    private var commentTotalPages = 1
    var isLoadingMoreComments by mutableStateOf(false)
        private set

    fun loadHashtags() {
        viewModelScope.launch {
            runCatching {
                availableHashtags = api.getHashtags().body()?.data?.hashtags.orEmpty()
            }
        }
    }

    fun uploadMediaUris(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        val remaining = (5 - uploadedMedia.size).coerceAtLeast(0)
        if (remaining == 0) {
            toastManager.show("You can upload a maximum of 5 media files.", ToastType.Warning)
            return
        }

        viewModelScope.launch {
            isUploadingMedia = true
            try {
                if (DemoModeConfig.isOfflineDemoEnabled) {
                    uris.take(remaining).forEachIndexed { idx, uri ->
                        val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        if (bytes != null) {
                            val ext = if (mime.startsWith("video/")) "mp4" else "jpg"
                            val cacheFile = File(context.cacheDir, "demo_media_${System.currentTimeMillis()}_$idx.$ext")
                            cacheFile.writeBytes(bytes)
                            if (uploadedMedia.size < 5) {
                                uploadedMedia.add(
                                    MediaAttachment(
                                        type = if (mime.startsWith("video/")) "video" else "image",
                                        uri = Uri.fromFile(cacheFile).toString()
                                    )
                                )
                            }
                        }
                    }
                    return@launch
                }
                val tempFiles = mutableListOf<File>()
                val parts = uris.take(remaining).mapIndexedNotNull { idx, uri ->
                    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                    val ext = if (mime.startsWith("video/")) "mp4" else "jpg"
                    val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}_$idx.$ext")
                    val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                        tempFile.outputStream().use { output -> input.copyTo(output) }
                        true
                    } ?: false
                    if (!copied) return@mapIndexedNotNull null
                    tempFiles.add(tempFile)
                    val body = tempFile.asRequestBody(mime.toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("files", tempFile.name, body)
                }

                val resp = try {
                    api.uploadMediaFiles(parts)
                } finally {
                    tempFiles.forEach { runCatching { it.delete() } }
                }
                val files = resp.body()?.data?.files.orEmpty()
                if (resp.isSuccessful && files.isNotEmpty()) {
                    files.forEach { file ->
                        val remoteUrl = file.url ?: file.path ?: ""
                        val mime = file.mimetype ?: file.mime ?: "image/jpeg"
                        if (remoteUrl.isNotBlank() && uploadedMedia.size < 5) {
                            uploadedMedia.add(
                                MediaAttachment(
                                    type = if (mime.startsWith("video/")) "video" else "image",
                                    uri = remoteUrl
                                )
                            )
                        }
                    }
                } else {
                    val errMsg = when (resp.code()) {
                        401 -> "Session expired. Please log out and sign in again."
                        413 -> "File is too large for upload."
                        else -> resp.body()?.message ?: "Unable to upload media files (${resp.code()})."
                    }
                    toastManager.show(errMsg, ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Media upload failed", ToastType.Error)
            } finally {
                isUploadingMedia = false
            }
        }
    }

    fun removeMediaAt(index: Int) {
        if (index in uploadedMedia.indices) {
            uploadedMedia.removeAt(index)
        }
    }

    fun createPost(
        type: String,
        content: String,
        hashtags: List<String>,
        isAnonymous: Boolean = false,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isSubmitting = true
            try {
                val postType = if (type.equals("Social", ignoreCase = true)) "SOCIAL" else "HELP"
                val cleanTags = hashtags.map { it.removePrefix("#") }
                val resp = api.createPost(
                    CreatePostRequest(
                        type = postType,
                        content = content.trim(),
                        media = uploadedMedia.toList(),
                        hashtags = cleanTags,
                        isAnonymous = isAnonymous
                    )
                )
                if (resp.isSuccessful) {
                    toastManager.show("Post created successfully!", ToastType.Success)
                    onSuccess()
                } else {
                    val serverMsg = runCatching {
                        val raw = resp.errorBody()?.string()
                        if (!raw.isNullOrBlank()) org.json.JSONObject(raw).optString("message").takeIf { it.isNotBlank() }
                        else null
                    }.getOrNull()
                    toastManager.show(serverMsg ?: resp.body()?.message ?: "Failed to create post", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Error creating post", ToastType.Error)
            } finally {
                isSubmitting = false
            }
        }
    }

    fun loadPostDetails(postId: String, parentCommentId: String?) {
        viewModelScope.launch {
            commentPage = 1
            runCatching {
                post = api.getPostDetails(postId).body()?.data
                val commentResp = api.getComments(
                    page = 1,
                    limit = 5,
                    postId = if (parentCommentId.isNullOrBlank()) postId else null,
                    commentId = parentCommentId?.takeIf { it.isNotBlank() }
                ).body()?.data
                comments = commentResp?.comments.orEmpty()
                commentTotalPages = commentResp?.totalPages ?: 1
            }
        }
    }

    fun loadMoreComments(postId: String, parentCommentId: String?) {
        if (isLoadingMoreComments || commentPage >= commentTotalPages) return
        viewModelScope.launch {
            isLoadingMoreComments = true
            val nextPage = commentPage + 1
            runCatching {
                val commentResp = api.getComments(
                    page = nextPage,
                    limit = 5,
                    postId = if (parentCommentId.isNullOrBlank()) postId else null,
                    commentId = parentCommentId?.takeIf { it.isNotBlank() }
                ).body()?.data
                val more = commentResp?.comments.orEmpty()
                if (more.isNotEmpty()) {
                    commentPage = nextPage
                    commentTotalPages = commentResp?.totalPages ?: commentTotalPages
                    comments = (comments + more).distinctBy { it.id }
                }
            }
            isLoadingMoreComments = false
        }
    }

    fun togglePostPat(postId: String) {
        viewModelScope.launch {
            runCatching {
                api.togglePostLike(postId)
                post = post?.let { current ->
                    val next = !current.isPatted
                    current.copy(isPatted = next, pats = if (next) current.pats + 1 else (current.pats - 1).coerceAtLeast(0))
                }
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

    fun addComment(postId: String, content: String, parentCommentId: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching {
                api.createComment(
                    CreateCommentRequest(
                        postId = postId,
                        content = content.trim(),
                        parentCommentId = parentCommentId?.takeIf { it.isNotBlank() }
                    )
                )
                loadPostDetails(postId, parentCommentId)
                onDone()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatePostScreen(
    from: String,
    onBack: () -> Unit,
    viewModel: PostDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var content by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(false) }
    var showPreviewDialog by remember { mutableStateOf(false) }
    val selectedHashtags = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) { viewModel.loadHashtags() }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.uploadMediaUris(context, uris)
        }
    }

    val hasValidContent = content.isNotBlank() || viewModel.uploadedMedia.isNotEmpty()
    val navyBg = com.homies.men.ui.theme.HomiesNavyBg
    val navyCard = com.homies.men.ui.theme.HomiesNavyCard
    val navyBorder = com.homies.men.ui.theme.HomiesNavyBorder
    val electricBlue = com.homies.men.ui.theme.HomiesElectricBlue
    val cyan = com.homies.men.ui.theme.HomiesCyan
    val softGrey = com.homies.men.ui.theme.HomiesSoftGrey

    if (showPreviewDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPreviewDialog = false },
            containerColor = navyCard,
            title = {
                Text("Post Preview", color = HomiesWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isAnonymous) "Anonymous Member • Just now" else "You • Just now",
                        color = softGrey,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (content.isNotBlank()) {
                        Text(text = content.trim(), color = HomiesWhite, fontSize = 15.sp, lineHeight = 21.sp)
                    }
                    if (viewModel.uploadedMedia.isNotEmpty()) {
                        Text(
                            text = "${viewModel.uploadedMedia.size} media attachment(s) ready",
                            color = cyan,
                            fontSize = 13.sp
                        )
                    }
                    if (selectedHashtags.isNotEmpty()) {
                        Text(
                            text = selectedHashtags.joinToString(" ") { if (it.startsWith("#")) it else "#$it" },
                            color = cyan,
                            fontSize = 13.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPreviewDialog = false
                        viewModel.createPost(from, content, selectedHashtags.toList(), isAnonymous, onBack)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = electricBlue)
                ) {
                    Text("Post Now", color = HomiesWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showPreviewDialog = false }) {
                    Text("Edit", color = softGrey)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(navyBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cancel",
                    color = softGrey,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable(onClick = onBack)
                )
                Text(
                    text = "Create Post",
                    color = HomiesWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Preview",
                    color = if (hasValidContent) cyan else softGrey.copy(alpha = 0.4f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(enabled = hasValidContent) { showPreviewDialog = true }
                )
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("What's on your mind?", color = softGrey) },
                minLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = electricBlue,
                    unfocusedBorderColor = navyBorder,
                    focusedContainerColor = navyCard,
                    unfocusedContainerColor = navyCard,
                    focusedTextColor = HomiesWhite,
                    unfocusedTextColor = HomiesWhite,
                    cursorColor = electricBlue
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Anonymous Posting Toggle
            Surface(
                color = navyCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (isAnonymous) electricBlue else navyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Post Anonymously",
                            color = HomiesWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Displays as Anonymous Member. Your identity stays private.",
                            color = softGrey,
                            fontSize = 12.sp
                        )
                    }
                    androidx.compose.material3.Switch(
                        checked = isAnonymous,
                        onCheckedChange = { isAnonymous = it },
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedThumbColor = HomiesWhite,
                            checkedTrackColor = electricBlue,
                            uncheckedThumbColor = softGrey,
                            uncheckedTrackColor = navyBg
                        )
                    )
                }
            }

            // Attached Media Section (Max 5) - shown for SOCIAL flow, hidden for HELP flow
            if (!from.equals("HelpList", ignoreCase = true)) {
                Text(
                    "Media (${viewModel.uploadedMedia.size}/5)",
                    color = softGrey,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = navyCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, navyBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !viewModel.isUploadingMedia && viewModel.uploadedMedia.size < 5) {
                                mediaPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Add Photo",
                                tint = electricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Add Photo", color = HomiesWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Surface(
                        color = navyCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, navyBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !viewModel.isUploadingMedia && viewModel.uploadedMedia.size < 5) {
                                mediaPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Add Video",
                                tint = cyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Add Video", color = HomiesWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                if (viewModel.isUploadingMedia) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = electricBlue, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Uploading media...", color = softGrey, fontSize = 13.sp)
                    }
                }

                if (viewModel.uploadedMedia.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(viewModel.uploadedMedia) { index, item ->
                            Box(modifier = Modifier.size(96.dp)) {
                                AsyncImage(
                                    model = item.resolvedUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(navyBg.copy(alpha = 0.8f))
                                        .clickable { viewModel.removeMediaAt(index) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = HomiesWhite, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (viewModel.availableHashtags.isNotEmpty()) {
                Text("Hashtags", color = softGrey, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.availableHashtags.forEach { tag ->
                        val selected = selectedHashtags.contains(tag)
                        Surface(
                            color = if (selected) com.homies.men.ui.theme.HomiesHashtagBg else navyCard,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (selected) electricBlue else navyBorder),
                            modifier = Modifier.clickable {
                                if (selected) selectedHashtags.remove(tag) else selectedHashtags.add(tag)
                            }
                        ) {
                            Text(
                                text = if (tag.startsWith("#")) tag else "#$tag",
                                color = if (selected) cyan else softGrey,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { viewModel.createPost(from, content, selectedHashtags.toList(), isAnonymous, onBack) },
            enabled = hasValidContent && !viewModel.isSubmitting && !viewModel.isUploadingMedia,
            colors = ButtonDefaults.buttonColors(containerColor = electricBlue),
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text(
                text = if (viewModel.isSubmitting) "Posting..." else "Post",
                color = HomiesWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PostDetailsScreen(
    postId: String,
    parentCommentId: String?,
    onBack: () -> Unit,
    onOpenReplies: (String) -> Unit,
    onUserProfile: (String) -> Unit,
    viewModel: PostDetailViewModel = hiltViewModel()
) {
    var commentText by remember { mutableStateOf("") }
    val isReplyThread = !parentCommentId.isNullOrBlank()

    LaunchedEffect(postId, parentCommentId) { viewModel.loadPostDetails(postId, parentCommentId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("← Back", color = HomiesPrimary, modifier = Modifier.clickable(onClick = onBack))
            Text(
                text = if (isReplyThread) "Replies" else "Post Details",
                color = HomiesWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            viewModel.post?.let { post ->
                item {
                    PostCard(
                        post = post,
                        isActive = true,
                        onProfileClick = { onUserProfile(post.userId) },
                        onCommentClick = {},
                        onPatClick = { viewModel.togglePostPat(post.id) }
                    )
                }
            }

            item {
                Text(
                    text = if (isReplyThread) "Thread Replies" else "Comments",
                    color = HomiesWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (viewModel.comments.isEmpty()) {
                item {
                    Text(
                        text = "💬 No conversations yet. Start the thread!",
                        color = HomiesGray2,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }

            itemsIndexed(viewModel.comments, key = { _, item -> item.id }) { index, comment ->
                if (index >= viewModel.comments.lastIndex) {
                    LaunchedEffect(viewModel.comments.size) {
                        viewModel.loadMoreComments(postId, parentCommentId)
                    }
                }
                Surface(color = HomiesSurfaceGray, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(comment.name, color = HomiesPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(comment.content, color = HomiesWhite, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "👍 ${comment.pats}",
                                color = if (comment.isPatted) HomiesPrimary else HomiesGray2,
                                fontSize = 12.sp,
                                fontWeight = if (comment.isPatted) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.clickable { viewModel.toggleCommentPat(comment.id) }
                            )
                            if (!isReplyThread) {
                                Text(
                                    text = "Reply (${comment.repliesCount})",
                                    color = HomiesPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.clickable { onOpenReplies(comment.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                placeholder = {
                    Text(if (isReplyThread) "Write a reply..." else "Add a comment...", color = HomiesGray2)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HomiesPrimary,
                    unfocusedBorderColor = HomiesGray4,
                    focusedTextColor = HomiesWhite,
                    unfocusedTextColor = HomiesWhite
                ),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    viewModel.addComment(postId, commentText, parentCommentId) { commentText = "" }
                },
                enabled = commentText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary)
            ) {
                Text("Post", color = HomiesWhite)
            }
        }
    }
}

@Composable
fun UserProfileScreen(userId: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesBlack)
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Text("← Back", color = HomiesPrimary, modifier = Modifier.clickable(onClick = onBack))
        Spacer(Modifier.height(20.dp))
        Text("Homie Profile: $userId", color = HomiesWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

private data class Helpline(val name: String, val number: String, val hours: String)

@Composable
fun CrisisHelpScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val helplines = listOf(
        Helpline("Mission Men's Commission", "01123381111", "24/7 Helpline"),
        Helpline("Tele-MANAS", "14416", "24/7 Toll-Free"),
        Helpline("Tele-MANAS Alternate", "18008914416", "24/7 Toll-Free"),
        Helpline("KIRAN Helpline", "18005990019", "24/7 Mental Health Helpline"),
        Helpline("iCall Helpline", "9152987821", "Mon-Sat (10:00 AM - 08:00 PM)"),
        Helpline("Vandrevala Foundation", "18602662345", "24/7 Mental Health Support")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesBlack)
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Text("← Back", color = HomiesPrimary, modifier = Modifier.clickable(onClick = onBack))
        Spacer(Modifier.height(12.dp))
        Text("Crisis Helplines", color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Tap any helpline below to open your phone dialer.", color = HomiesGray2, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(helplines) { line ->
                Surface(
                    color = HomiesCardBackground,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HomiesPrimaryBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${line.number}")))
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(line.name, color = HomiesWhite, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(line.hours, color = HomiesGray2, fontSize = 12.sp)
                        }
                        Text(line.number, color = HomiesPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
