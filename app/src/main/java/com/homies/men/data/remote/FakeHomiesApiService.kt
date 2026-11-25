package com.homies.men.data.remote

import com.homies.men.BuildConfig
import com.homies.men.data.model.ApiResponse
import com.homies.men.data.model.ChatMessage
import com.homies.men.data.model.ChatUserRef
import com.homies.men.data.model.Comment
import com.homies.men.data.model.CommentListResponse
import com.homies.men.data.model.ConversationData
import com.homies.men.data.model.ConversationListResponse
import com.homies.men.data.model.CreateCommentRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.ExpertListResponse
import com.homies.men.data.model.ExpertUser
import com.homies.men.data.model.HashtagsResponse
import com.homies.men.data.model.HelpItem
import com.homies.men.data.model.HelpsResponse
import com.homies.men.data.model.InterestItem
import com.homies.men.data.model.InterestsResponse
import com.homies.men.data.model.LastMessageRef
import com.homies.men.data.model.LoginRequest
import com.homies.men.data.model.MediaAttachment
import com.homies.men.data.model.PageMeta
import com.homies.men.data.model.Post
import com.homies.men.data.model.PostListResponse
import com.homies.men.data.model.PostType
import com.homies.men.data.model.RegisterRequest
import com.homies.men.data.model.UpdateProfileRequest
import com.homies.men.data.model.UpdateVerificationRequest
import com.homies.men.data.model.UploadMultipleResponse
import com.homies.men.data.model.UploadedFileDto
import com.homies.men.data.model.User
import com.homies.men.data.model.UserData
import com.homies.men.data.model.VerificationResult
import okhttp3.MultipartBody
import retrofit2.Response

object DemoModeConfig {
    @Volatile
    private var _isOfflineDemoEnabled: Boolean = BuildConfig.OFFLINE_DEMO_DEFAULT

    var isOfflineDemoEnabled: Boolean
        get() = _isOfflineDemoEnabled
        set(value) {
            _isOfflineDemoEnabled = value
        }
}

class FakeHomiesApiService : HomiesApiService {

    private var demoUser = User(
        id = "demo_user_001",
        name = "homie_demo",
        email = "demo@homies.support",
        country = "India",
        state = "Karnataka",
        city = "Bengaluru",
        profession = "Software Engineer",
        helps = listOf("Career Stress", "Work-Life Balance"),
        interests = listOf("Fitness", "Tech"),
        isImageVerified = true,
        isProfileVerified = true,
        homieId = "HOMIE #0001"
    )

    private val demoPosts = mutableListOf(
        Post(
            id = "post_help_1",
            userId = "user_101",
            authorName = "arjun_m",
            type = PostType.HELP,
            content = "Feeling overwhelmed with tight deadlines this week. How do you guys decompress after a 10-hour sprint?",
            hashtags = listOf("CareerStress", "MentalHealth"),
            pats = 14,
            isPatted = false,
            totalComments = 7,
            createdAt = "2026-11-12T18:30:00.000Z"
        ),
        Post(
            id = "post_social_1",
            userId = "user_102",
            authorName = "rahul_k",
            type = PostType.SOCIAL,
            content = "Morning 5K done before work. Small wins build momentum! Keep showing up for yourself every single day.",
            media = listOf(
                MediaAttachment(type = "image", uri = "android.resource://com.homies.men/drawable/guys"),
                MediaAttachment(type = "image", uri = "android.resource://com.homies.men/drawable/guys_1")
            ),
            hashtags = listOf("Fitness", "Routine"),
            pats = 28,
            isPatted = true,
            totalComments = 1,
            createdAt = "2026-11-12T07:15:00.000Z"
        ),
        Post(
            id = "post_events_1",
            userId = "user_103",
            authorName = "vikram_s",
            type = PostType.TRUE_EVENTS,
            content = "True story: Two years ago I couldn't speak in a 3-person standup. Today I led my first architecture review.",
            hashtags = listOf("Growth", "TrueEvents"),
            pats = 42,
            isPatted = false,
            totalComments = 1,
            createdAt = "2026-11-11T14:00:00.000Z"
        )
    ).apply {
        for (i in 2..12) {
            add(
                Post(
                    id = "post_help_$i",
                    userId = "user_${100 + i}",
                    authorName = "homie_$i",
                    type = PostType.HELP,
                    content = "Demo help post #$i: Checking in with the community on balancing focus and rest.",
                    hashtags = listOf("CareerStress"),
                    pats = i,
                    totalComments = 0,
                    createdAt = "2026-11-${(12 - (i % 10)).toString().padStart(2, '0')}T10:00:00.000Z"
                )
            )
            add(
                Post(
                    id = "post_social_$i",
                    userId = "user_${200 + i}",
                    authorName = "social_$i",
                    type = PostType.SOCIAL,
                    content = "Demo social post #$i: Evening walk and journaling check-in.",
                    hashtags = listOf("Routine"),
                    pats = i * 2,
                    totalComments = 0,
                    createdAt = "2026-11-${(12 - (i % 10)).toString().padStart(2, '0')}T08:00:00.000Z"
                )
            )
        }
    }

    private val demoComments = mutableListOf(
        Comment(
            id = "comment_1",
            postId = "post_help_1",
            userId = "user_102",
            name = "rahul_k",
            content = "Take a 20-minute walk without your phone right after logging off. Works wonders.",
            pats = 5,
            isPatted = false,
            repliesCount = 1,
            postedTime = "2026-11-12T19:00:00.000Z"
        ),
        Comment(
            id = "comment_1_reply_1",
            postId = "post_help_1",
            userId = "user_101",
            name = "arjun_m",
            content = "Tried this tonight and it actually helped clear my head. Thanks!",
            parentCommentId = "comment_1",
            pats = 2,
            isPatted = false,
            repliesCount = 0,
            postedTime = "2026-11-12T19:45:00.000Z"
        )
    ).apply {
        for (i in 2..7) {
            add(
                Comment(
                    id = "comment_$i",
                    postId = "post_help_1",
                    userId = "user_${110 + i}",
                    name = "peer_$i",
                    content = "Demo comment #$i: Setting a hard stop at 7 PM helped me recover.",
                    pats = i,
                    isPatted = false,
                    repliesCount = 0,
                    postedTime = "2026-11-12T20:0$i:00.000Z"
                )
            )
        }
    }

    private val demoMessages = mutableListOf(
        ChatMessage(
            id = "msg_1",
            conversationId = "conv_1",
            senderId = "expert_1",
            senderType = "expert",
            message = "Hey! I'm here to listen. What's been on your mind today?",
            timestamp = "2026-11-13T09:00:00.000Z"
        ),
        ChatMessage(
            id = "msg_2",
            conversationId = "conv_1",
            senderId = "demo_user_001",
            senderType = "user",
            message = "Just trying to balance work pressure and sleep.",
            timestamp = "2026-11-13T09:02:00.000Z"
        )
    )

    override suspend fun register(payload: RegisterRequest): Response<ApiResponse<UserData>> {
        demoUser = demoUser.copy(
            email = payload.email,
            name = payload.firstName.lowercase(),
            city = payload.city,
            state = payload.state,
            country = payload.country,
            profession = payload.profession,
            isImageVerified = false
        )
        return Response.success(ApiResponse(success = true, data = UserData(user = demoUser, token = "demo_jwt_token")))
    }

    override suspend fun login(payload: LoginRequest): Response<ApiResponse<UserData>> {
        demoUser = demoUser.copy(email = payload.email)
        return Response.success(ApiResponse(success = true, data = UserData(user = demoUser, token = "demo_jwt_token")))
    }

    override suspend fun getHelps(): Response<ApiResponse<HelpsResponse>> {
        val list = listOf(
            HelpItem("h1", "Career Stress"),
            HelpItem("h2", "Work-Life Balance"),
            HelpItem("h3", "Anxiety"),
            HelpItem("h4", "Relationships"),
            HelpItem("h5", "Loneliness"),
            HelpItem("h6", "Sleep")
        )
        return Response.success(ApiResponse(success = true, data = HelpsResponse(helps = list)))
    }

    override suspend fun getInterests(): Response<ApiResponse<InterestsResponse>> {
        val list = listOf(
            InterestItem("i1", "Fitness"),
            InterestItem("i2", "Tech"),
            InterestItem("i3", "Music"),
            InterestItem("i4", "Reading"),
            InterestItem("i5", "Mindfulness"),
            InterestItem("i6", "Finance")
        )
        return Response.success(ApiResponse(success = true, data = InterestsResponse(interests = list)))
    }

    override suspend fun updateProfile(payload: UpdateProfileRequest): Response<ApiResponse<User>> {
        demoUser = demoUser.copy(
            helps = payload.helps ?: demoUser.helps,
            interests = payload.interests ?: demoUser.interests
        )
        return Response.success(ApiResponse(success = true, data = demoUser))
    }

    override suspend fun getProfile(userId: String): Response<ApiResponse<User>> =
        Response.success(ApiResponse(success = true, data = demoUser))

    override suspend fun verifyFace(payload: Map<String, String>): Response<ApiResponse<VerificationResult>> =
        Response.success(
            ApiResponse(
                success = true,
                data = VerificationResult(facesDetected = 1, confidence = 0.96, gender = "male", verified = true)
            )
        )

    override suspend fun updateVerification(payload: UpdateVerificationRequest): Response<ApiResponse<Unit>> {
        demoUser = demoUser.copy(isImageVerified = payload.isImageVerified)
        return Response.success(ApiResponse(success = true))
    }

    override suspend fun getHashtags(): Response<ApiResponse<HashtagsResponse>> =
        Response.success(
            ApiResponse(
                success = true,
                data = HashtagsResponse(listOf("CareerStress", "MentalHealth", "Fitness", "Routine", "Growth"))
            )
        )

    override suspend fun uploadMediaFiles(files: List<MultipartBody.Part>): Response<ApiResponse<UploadMultipleResponse>> {
        val uploaded = files.mapIndexed { idx, _ ->
            val localUri = if (idx % 2 == 0) {
                "android.resource://com.homies.men/drawable/guys"
            } else {
                "android.resource://com.homies.men/drawable/guys_1"
            }
            UploadedFileDto(
                url = localUri,
                mimetype = "image/png",
                filename = "upload_$idx.png"
            )
        }
        return Response.success(ApiResponse(success = true, data = UploadMultipleResponse(files = uploaded)))
    }

    override suspend fun getPosts(page: Int, limit: Int, type: String): Response<ApiResponse<PostListResponse>> {
        val filtered = demoPosts.filter { it.type.name == type }
        val (slice, totalPages) = paginate(filtered, page, limit)
        return Response.success(ApiResponse(success = true, data = PostListResponse(posts = slice, page = page, totalPages = totalPages)))
    }

    override suspend fun getPostDetails(postId: String): Response<ApiResponse<Post>> {
        val found = demoPosts.firstOrNull { it.id == postId } ?: demoPosts.first()
        return Response.success(ApiResponse(success = true, data = found))
    }

    override suspend fun createPost(payload: CreatePostRequest): Response<ApiResponse<Post>> {
        val created = Post(
            id = "post_${System.currentTimeMillis()}",
            userId = demoUser.id,
            authorName = if (payload.isAnonymous) "Anonymous Homie" else demoUser.name,
            type = runCatching { PostType.valueOf(payload.type) }.getOrDefault(PostType.HELP),
            content = payload.content,
            media = payload.media,
            hashtags = payload.hashtags,
            isAnonymous = payload.isAnonymous,
            createdAt = "2026-11-13T10:00:00.000Z"
        )
        demoPosts.add(0, created)
        return Response.success(ApiResponse(success = true, data = created))
    }

    override suspend fun togglePostLike(postId: String): Response<ApiResponse<Unit>> =
        Response.success(ApiResponse(success = true))

    private fun <T> paginate(items: List<T>, page: Int, limit: Int): Pair<List<T>, Int> {
        val safeLimit = limit.coerceAtLeast(1)
        val safePage = page.coerceAtLeast(1)
        val totalPages = ((items.size + safeLimit - 1) / safeLimit).coerceAtLeast(1)
        val fromIndex = ((safePage - 1) * safeLimit).coerceAtMost(items.size)
        val toIndex = (fromIndex + safeLimit).coerceAtMost(items.size)
        return items.subList(fromIndex, toIndex) to totalPages
    }

    override suspend fun getComments(
        page: Int,
        limit: Int,
        postId: String?,
        commentId: String?
    ): Response<ApiResponse<CommentListResponse>> {
        val filtered = if (!commentId.isNullOrBlank()) {
            demoComments.filter { it.parentCommentId == commentId }
        } else {
            demoComments.filter { it.postId == postId && it.parentCommentId == null }
        }
        val (slice, totalPages) = paginate(filtered, page, limit)
        return Response.success(ApiResponse(success = true, data = CommentListResponse(comments = slice, page = page, totalPages = totalPages)))
    }

    override suspend fun createComment(payload: CreateCommentRequest): Response<ApiResponse<Comment>> {
        val created = Comment(
            id = "comment_${System.currentTimeMillis()}",
            postId = payload.postId,
            userId = demoUser.id,
            name = demoUser.name,
            content = payload.content,
            parentCommentId = payload.parentCommentId,
            postedTime = "2026-11-13T10:05:00.000Z"
        )
        demoComments.add(0, created)
        return Response.success(ApiResponse(success = true, data = created))
    }

    override suspend fun toggleCommentLike(commentId: String): Response<ApiResponse<Unit>> =
        Response.success(ApiResponse(success = true))

    private val demoExperts = (
        listOf(
            ExpertUser(id = "expert_1", name = "Dr. Siddharth Rao", email = "siddharth@homies.support", status = "online"),
            ExpertUser(id = "expert_2", name = "Kabir Mehta", email = "kabir@homies.support", status = "offline")
        ) + (3..12).map { i ->
            ExpertUser(
                id = "expert_$i",
                name = "Mentor Aarav $i",
                email = "mentor$i@homies.support",
                status = if (i % 3 == 0) "online" else "offline"
            )
        }
    ).toMutableList()

    private val demoConversations = (
        listOf(
            ConversationData(
                id = "conv_1",
                status = "active",
                expert = ChatUserRef(id = "expert_1", name = "Dr. Siddharth Rao", status = "online"),
                lastMessage = LastMessageRef("Just trying to balance work pressure and sleep.", "2026-11-13T09:02:00.000Z")
            ),
            ConversationData(
                id = "conv_2",
                status = "completed",
                expert = ChatUserRef(id = "expert_2", name = "Kabir Mehta", status = "offline"),
                lastMessage = LastMessageRef("Thanks for chatting!", "2026-11-10T18:00:00.000Z")
            )
        ) + (3..12).map { i ->
            ConversationData(
                id = "conv_$i",
                status = "active",
                expert = ChatUserRef(
                    id = "expert_$i",
                    name = "Mentor Aarav $i",
                    status = if (i % 3 == 0) "online" else "offline"
                ),
                lastMessage = LastMessageRef("Check-in thread #$i", "2026-11-09T1$i:00:00.000Z")
            )
        }
    ).toMutableList()

    fun recordDemoMessage(
        conversationId: String,
        senderId: String,
        senderType: String,
        message: String,
        timestamp: String
    ) {
        if (conversationId.isBlank() || message.isBlank()) return
        demoMessages.add(
            ChatMessage(
                id = "demo_msg_${demoMessages.size + 1}",
                conversationId = conversationId,
                senderId = senderId,
                senderType = senderType,
                message = message,
                timestamp = timestamp
            )
        )
        val idx = demoConversations.indexOfFirst { it.id == conversationId }
        if (idx >= 0) {
            val updated = demoConversations.removeAt(idx).copy(
                lastMessage = LastMessageRef(message = message, createdAt = timestamp)
            )
            demoConversations.add(0, updated)
        }
    }

    fun updateDemoUserStatus(userId: String, status: String) {
        if (userId.isBlank() || status.isBlank()) return
        for (i in demoExperts.indices) {
            if (demoExperts[i].id == userId) {
                demoExperts[i] = demoExperts[i].copy(status = status)
            }
        }
        for (i in demoConversations.indices) {
            val conv = demoConversations[i]
            demoConversations[i] = when {
                conv.user?.id == userId -> conv.copy(user = conv.user.copy(status = status))
                conv.expert?.id == userId -> conv.copy(expert = conv.expert.copy(status = status))
                else -> conv
            }
        }
    }

    override suspend fun getExperts(page: Int, limit: Int): Response<ApiResponse<ExpertListResponse>> {
        val (slice, totalPages) = paginate(demoExperts, page, limit)
        return Response.success(ApiResponse(success = true, data = ExpertListResponse(list = slice, pageMeta = PageMeta(page, totalPages))))
    }

    override suspend fun createConversation(payload: Map<String, String>): Response<ApiResponse<ConversationData>> {
        val conv = ConversationData(
            id = "conv_1",
            status = "active",
            expert = ChatUserRef(id = payload["expertId"].orEmpty(), name = "Dr. Siddharth Rao", status = "online")
        )
        return Response.success(ApiResponse(success = true, data = conv))
    }

    override suspend fun getConversations(page: Int, limit: Int): Response<ApiResponse<ConversationListResponse>> {
        val (slice, totalPages) = paginate(demoConversations, page, limit)
        return Response.success(ApiResponse(success = true, data = ConversationListResponse(conversations = slice, currentPage = page, totalPages = totalPages)))
    }

    override suspend fun getMessages(conversationId: String): Response<ApiResponse<List<ChatMessage>>> {
        val list = demoMessages.filter { it.conversationId == conversationId }.reversed()
        return Response.success(ApiResponse(success = true, data = list))
    }

    override suspend fun getWalletBalance(userId: String?): Response<ApiResponse<com.homies.men.data.model.WalletBalanceResponse>> {
        return Response.success(ApiResponse(success = true, data = com.homies.men.data.model.WalletBalanceResponse(userId = userId ?: "demo_user", balance = 1250.0)))
    }

    override suspend fun getWalletHistory(page: Int, limit: Int): Response<ApiResponse<com.homies.men.data.model.WalletHistoryResponse>> {
        val txs = listOf(
            com.homies.men.data.model.WalletTransaction(id = "tx_1", amount = 500.0, type = "CREDIT", description = "Wallet Top-up", createdAt = "2025-02-01T10:00:00Z", status = "SUCCESS"),
            com.homies.men.data.model.WalletTransaction(id = "tx_2", amount = 300.0, type = "DEBIT", description = "Expert Consultation", createdAt = "2025-02-02T14:30:00Z", status = "SUCCESS")
        )
        return Response.success(ApiResponse(success = true, data = com.homies.men.data.model.WalletHistoryResponse(transactions = txs, total = 2)))
    }

    override suspend fun createRazorpayOrder(payload: com.homies.men.data.model.CreateOrderRequest): Response<ApiResponse<com.homies.men.data.model.RazorpayOrderResponse>> {
        return Response.success(ApiResponse(success = true, data = com.homies.men.data.model.RazorpayOrderResponse(id = "order_demo_${System.currentTimeMillis()}", amount = (payload.amount * 100).toLong(), currency = payload.currency, status = "created")))
    }

    override suspend fun verifyPayment(payload: com.homies.men.data.model.PaymentVerificationRequest): Response<ApiResponse<com.homies.men.data.model.PaymentVerificationResponse>> {
        return Response.success(ApiResponse(success = true, data = com.homies.men.data.model.PaymentVerificationResponse(status = "SUCCESS", message = "Demo payment verified", walletBalance = 1750.0)))
    }

    override suspend fun unlockStory(storyId: String): Response<ApiResponse<com.homies.men.data.model.StoryUnlockResponse>> {
        return Response.success(ApiResponse(success = true, data = com.homies.men.data.model.StoryUnlockResponse(storyId = storyId, isUnlocked = true, message = "Story unlocked")))
    }
}

class OfflineAwareApiService(
    private val realApi: HomiesApiService,
    internal val fakeApi: FakeHomiesApiService = FakeHomiesApiService()
) : HomiesApiService {

    private val delegate: HomiesApiService
        get() = if (DemoModeConfig.isOfflineDemoEnabled) fakeApi else realApi

    override suspend fun register(payload: RegisterRequest) = delegate.register(payload)
    override suspend fun login(payload: LoginRequest) = delegate.login(payload)
    override suspend fun getHelps() = delegate.getHelps()
    override suspend fun getInterests() = delegate.getInterests()
    override suspend fun updateProfile(payload: UpdateProfileRequest) = delegate.updateProfile(payload)
    override suspend fun getProfile(userId: String) = delegate.getProfile(userId)
    override suspend fun verifyFace(payload: Map<String, String>) = delegate.verifyFace(payload)
    override suspend fun updateVerification(payload: UpdateVerificationRequest) = delegate.updateVerification(payload)
    override suspend fun getHashtags() = delegate.getHashtags()
    override suspend fun uploadMediaFiles(files: List<MultipartBody.Part>) = delegate.uploadMediaFiles(files)
    override suspend fun getPosts(page: Int, limit: Int, type: String) = delegate.getPosts(page, limit, type)
    override suspend fun getPostDetails(postId: String) = delegate.getPostDetails(postId)
    override suspend fun createPost(payload: CreatePostRequest) = delegate.createPost(payload)
    override suspend fun togglePostLike(postId: String) = delegate.togglePostLike(postId)
    override suspend fun getComments(page: Int, limit: Int, postId: String?, commentId: String?) =
        delegate.getComments(page, limit, postId, commentId)
    override suspend fun createComment(payload: CreateCommentRequest) = delegate.createComment(payload)
    override suspend fun toggleCommentLike(commentId: String) = delegate.toggleCommentLike(commentId)
    override suspend fun getExperts(page: Int, limit: Int) = delegate.getExperts(page, limit)
    override suspend fun createConversation(payload: Map<String, String>) = delegate.createConversation(payload)
    override suspend fun getConversations(page: Int, limit: Int) = delegate.getConversations(page, limit)
    override suspend fun getMessages(conversationId: String) = delegate.getMessages(conversationId)
    override suspend fun getWalletBalance(userId: String?) = delegate.getWalletBalance(userId)
    override suspend fun getWalletHistory(page: Int, limit: Int) = delegate.getWalletHistory(page, limit)
    override suspend fun createRazorpayOrder(payload: com.homies.men.data.model.CreateOrderRequest) = delegate.createRazorpayOrder(payload)
    override suspend fun verifyPayment(payload: com.homies.men.data.model.PaymentVerificationRequest) = delegate.verifyPayment(payload)
    override suspend fun unlockStory(storyId: String) = delegate.unlockStory(storyId)
}
