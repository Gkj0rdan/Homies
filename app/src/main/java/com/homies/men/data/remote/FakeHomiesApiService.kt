package com.homies.men.data.remote

import com.homies.men.BuildConfig
import com.homies.men.data.model.ApiResponse
import com.homies.men.data.model.ChatMessage
import com.homies.men.data.model.ChatUserRef
import com.homies.men.data.model.Comment
import com.homies.men.data.model.CommentListResponse
import com.homies.men.data.model.ConsultationDto
import com.homies.men.data.model.ConversationData
import com.homies.men.data.model.ConversationListResponse
import com.homies.men.data.model.CreateCommentRequest
import com.homies.men.data.model.CreateOrderRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.ExpertListResponse
import com.homies.men.data.model.ExpertUser
import com.homies.men.data.model.HashtagsResponse
import com.homies.men.data.model.HelpItem
import com.homies.men.data.model.HelpsResponse
import com.homies.men.data.model.InterestItem
import com.homies.men.data.model.InterestsResponse
import com.homies.men.data.model.LoginRequest
import com.homies.men.data.model.MediaAttachment
import com.homies.men.data.model.MessagesListResponse
import com.homies.men.data.model.PageMeta
import com.homies.men.data.model.PaymentFailureRequest
import com.homies.men.data.model.PaymentVerificationRequest
import com.homies.men.data.model.PaymentVerificationResponse
import com.homies.men.data.model.Post
import com.homies.men.data.model.PostListResponse
import com.homies.men.data.model.PostType
import com.homies.men.data.model.RazorpayOrderResponse
import com.homies.men.data.model.RegisterRequest
import com.homies.men.data.model.SendMessageRequest
import com.homies.men.data.model.StartConsultationRequest
import com.homies.men.data.model.StartConsultationResponse
import com.homies.men.data.model.StoryUnlockResponse
import com.homies.men.data.model.ToggleLikeResponse
import com.homies.men.data.model.UpdateProfileRequest
import com.homies.men.data.model.UpdateVerificationRequest
import com.homies.men.data.model.UploadMultipleResponse
import com.homies.men.data.model.UploadedFileDto
import com.homies.men.data.model.User
import com.homies.men.data.model.UserData
import com.homies.men.data.model.VerificationResult
import com.homies.men.data.model.VerifyConsultationResponse
import com.homies.men.data.model.WalletBalanceResponse
import com.homies.men.data.model.WalletHistoryResponse
import com.homies.men.data.model.WalletTransaction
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
            authorName = "Anonymous Member",
            isAnonymous = true,
            type = PostType.HELP,
            title = "Feeling lost in my career.",
            content = "I've been working for years but feel like I'm going nowhere. I've lost motivation and don't know what to do next. Has anyone experienced this?",
            hashtags = listOf("Career", "StressAnxiety"),
            pats = 24,
            isPatted = false,
            totalComments = 7,
            createdAt = "2026-12-12T18:30:00.000Z"
        ),
        Post(
            id = "post_help_rel_1",
            userId = "user_104",
            authorName = "Anonymous Member",
            isAnonymous = true,
            type = PostType.HELP,
            title = "Going through a difficult relationship.",
            content = "I don't know how to deal with everything happening at home lately. Trying to stay calm for my family while feeling completely drained.",
            hashtags = listOf("Relationships", "FamilyMarriage"),
            pats = 18,
            isPatted = false,
            totalComments = 3,
            createdAt = "2026-12-12T15:10:00.000Z"
        ),
        Post(
            id = "post_social_1",
            userId = "user_102",
            authorName = "Raghav K.",
            isAuthorVerified = true,
            type = PostType.SOCIAL,
            content = "Morning 5K done before work. Small wins build momentum! Keep showing up for yourself every single day — consistency beats intensity when you're rebuilding habits.",
            media = listOf(
                MediaAttachment(type = "image", uri = "android.resource://com.homies.men/drawable/guys"),
                MediaAttachment(type = "image", uri = "android.resource://com.homies.men/drawable/guys_1")
            ),
            hashtags = listOf("Fitness", "MentalHealth", "Discipline"),
            pats = 28,
            isPatted = true,
            totalComments = 1,
            createdAt = "2026-12-12T18:20:00.000Z"
        ),
        Post(
            id = "post_social_anon_1",
            userId = "user_105",
            authorName = "Anonymous Member",
            isAnonymous = true,
            type = PostType.SOCIAL,
            content = "It's been 6 months since my divorce. The first few months were tough, but talking openly here and sticking to a morning routine helped me slowly get back on my feet.",
            hashtags = listOf("Relationships", "Healing", "MenKiBaat"),
            pats = 64,
            isPatted = false,
            totalComments = 12,
            createdAt = "2026-12-12T17:32:00.000Z"
        ),
        Post(
            id = "post_events_1",
            userId = "user_103",
            authorName = "vikram_s",
            type = PostType.TRUE_EVENTS,
            title = "From Silent Standups to Leading Reviews",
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
            timestamp = "2026-11-13T09:00:00.000Z",
            createdAt = "2026-11-13T09:00:00.000Z"
        ),
        ChatMessage(
            id = "msg_2",
            conversationId = "conv_1",
            senderId = "demo_user_001",
            senderType = "user",
            message = "Just trying to balance work pressure and sleep.",
            timestamp = "2026-11-13T09:02:00.000Z",
            createdAt = "2026-11-13T09:02:00.000Z"
        )
    )

    override suspend fun register(payload: RegisterRequest): Response<ApiResponse<UserData>> {
        val email = payload.idToken.removePrefix("dev:").ifBlank { demoUser.email }
        demoUser = demoUser.copy(
            email = email,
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
        val email = payload.idToken.removePrefix("dev:").ifBlank { demoUser.email }
        demoUser = demoUser.copy(email = email)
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
            InterestItem("i1", "Mental Health"),
            InterestItem("i2", "Relationships"),
            InterestItem("i3", "Career & Work"),
            InterestItem("i4", "Money & Finance"),
            InterestItem("i5", "Legal & Rights"),
            InterestItem("i6", "Life & Personal Growth")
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

    override suspend fun getMe(): Response<ApiResponse<User>> =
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
        val targetType = if (type.equals("STORIES", ignoreCase = true)) PostType.TRUE_EVENTS else runCatching { PostType.valueOf(type) }.getOrNull()
        val filtered = demoPosts.filter { targetType == null || it.type == targetType }
        val (slice, totalPages) = paginate(filtered, page, limit)
        return Response.success(ApiResponse(success = true, data = PostListResponse(posts = slice, page = page, totalPages = totalPages)))
    }

    override suspend fun getPostDetails(postId: String): Response<ApiResponse<Post>> {
        val found = demoPosts.firstOrNull { it.id == postId } ?: demoPosts.first()
        return Response.success(ApiResponse(success = true, data = found))
    }

    override suspend fun createPost(payload: CreatePostRequest): Response<ApiResponse<Post>> {
        val resolvedType = if (payload.type.equals("STORIES", ignoreCase = true)) {
            PostType.TRUE_EVENTS
        } else {
            runCatching { PostType.valueOf(payload.type) }.getOrDefault(PostType.HELP)
        }
        val created = Post(
            id = "post_${System.currentTimeMillis()}",
            userId = demoUser.id,
            authorName = if (payload.isAnonymous) "Anonymous Member" else demoUser.name,
            isMine = true,
            isAuthorVerified = !payload.isAnonymous && demoUser.isProfileVerified,
            type = resolvedType,
            title = payload.title,
            content = payload.content,
            media = payload.media,
            hashtags = payload.hashtags,
            isAnonymous = payload.isAnonymous,
            createdAt = "2026-12-12T22:30:00.000Z"
        )
        demoPosts.add(0, created)
        return Response.success(ApiResponse(success = true, data = created))
    }

    override suspend fun deletePost(postId: String): Response<ApiResponse<Unit>> {
        demoPosts.removeAll { it.id == postId }
        return Response.success(ApiResponse(success = true, message = "Post deleted"))
    }

    override suspend fun togglePostLike(postId: String): Response<ApiResponse<ToggleLikeResponse>> {
        val idx = demoPosts.indexOfFirst { it.id == postId }
        return if (idx >= 0) {
            val current = demoPosts[idx]
            val nextLiked = !current.isPatted
            val nextPats = if (nextLiked) current.pats + 1 else (current.pats - 1).coerceAtLeast(0)
            demoPosts[idx] = current.copy(isPatted = nextLiked, pats = nextPats)
            Response.success(ApiResponse(success = true, data = ToggleLikeResponse(liked = nextLiked, pats = nextPats)))
        } else {
            Response.success(ApiResponse(success = true, data = ToggleLikeResponse(liked = true, pats = 1)))
        }
    }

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

    override suspend fun deleteComment(commentId: String): Response<ApiResponse<Unit>> {
        demoComments.removeAll { it.id == commentId }
        return Response.success(ApiResponse(success = true, message = "Comment deleted"))
    }

    override suspend fun toggleCommentLike(commentId: String): Response<ApiResponse<ToggleLikeResponse>> =
        Response.success(ApiResponse(success = true, data = ToggleLikeResponse(liked = true, pats = 1)))

    private val demoExperts = listOf(
        ExpertUser(
            id = "expert_1",
            name = "Dr. Neha Rajan",
            email = "neha@homies.support",
            photo = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80",
            profession = "Counsellor",
            experience = "12+ years",
            qualifications = listOf("M.Phil Psychology", "Licensed Clinical Counsellor"),
            bio = "Clinical counsellor with 12+ years of experience in men's mental health, stress management, burnout recovery, and life transitions.",
            helps = listOf("Anxiety", "Stress", "Life Transitions"),
            fee = 500.0,
            feePaise = 50000L,
            status = "online"
        ),
        ExpertUser(
            id = "expert_2",
            name = "Adv. Krishnan Iyer",
            email = "krishnan@homies.support",
            photo = "https://images.unsplash.com/photo-1560250097-0b93528c311a?auto=format&fit=crop&w=400&q=80",
            profession = "Legal Advisor",
            experience = "18+ years",
            qualifications = listOf("LL.M Family & Civil Law", "High Court Advocate"),
            bio = "Senior advocate specializing in family law, divorce mediation, custody documentation, and workplace legal rights.",
            helps = listOf("Legal & Rights", "Divorce", "Custody"),
            fee = 600.0,
            feePaise = 60000L,
            status = "online"
        ),
        ExpertUser(
            id = "expert_3",
            name = "Rohan Varghese",
            email = "rohan@homies.support",
            photo = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
            profession = "Financial Advisor",
            experience = "10+ years",
            qualifications = listOf("CFA & SEBI Registered RIA", "MBA Finance"),
            bio = "Helps working professionals structure debt recovery, emergency funds, tax optimization, and long-term wealth plans.",
            helps = listOf("Finances", "Debt Planning", "Investing"),
            fee = 700.0,
            feePaise = 70000L,
            status = "online"
        ),
        ExpertUser(
            id = "expert_4",
            name = "Dr. Siddharth Rao",
            email = "siddharth@homies.support",
            photo = "https://images.unsplash.com/photo-1612349317150-e413f6a5b16d?auto=format&fit=crop&w=400&q=80",
            profession = "Health & Lifestyle Doctor",
            experience = "14+ years",
            qualifications = listOf("MD Internal Medicine", "Sleep & Preventive Health"),
            bio = "Preventive physician guiding men on sleep architecture, stress physiology, energy recovery, and sustainable fitness.",
            helps = listOf("Health", "Sleep", "Fitness"),
            fee = 500.0,
            feePaise = 50000L,
            status = "online"
        ),
        ExpertUser(
            id = "expert_5",
            name = "Kabir Mehta",
            email = "kabir@homies.support",
            photo = "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&w=400&q=80",
            profession = "Career & Business Mentor",
            experience = "15+ years",
            qualifications = listOf("Executive Leadership Coach", "Ex-VP Engineering"),
            bio = "Guides mid-career professionals and founders through promotions, role transitions, and executive communication.",
            helps = listOf("Career", "Leadership", "Business"),
            fee = 450.0,
            feePaise = 45000L,
            includedInMembership = true,
            status = "online"
        ),
        ExpertUser(
            id = "expert_6",
            name = "Meera Nair",
            email = "meera@homies.support",
            photo = "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=400&q=80",
            profession = "Relationship & Family Counsellor",
            experience = "11+ years",
            qualifications = listOf("M.Sc Counselling Psychology", "Certified Family Therapist"),
            bio = "Supports men navigating marriage conflict, co-parenting, and rebuilding healthy family communication.",
            helps = listOf("Relationships", "Family & Marriage", "Co-Parenting"),
            fee = 500.0,
            feePaise = 50000L,
            status = "offline"
        )
    ).toMutableList()

    private val demoConversations = (
        listOf(
            ConversationData(
                id = "conv_1",
                status = "active",
                other = ChatUserRef(id = "expert_1", firstName = "Dr. Siddharth Rao", role = "expert", status = "online"),
                lastMessage = "Just trying to balance work pressure and sleep.",
                lastMessageAt = "2026-11-13T09:02:00.000Z"
            ),
            ConversationData(
                id = "conv_2",
                status = "closed",
                other = ChatUserRef(id = "expert_2", firstName = "Kabir Mehta", role = "expert", status = "offline"),
                lastMessage = "Thanks for chatting!",
                lastMessageAt = "2026-11-10T18:00:00.000Z"
            )
        ) + (3..12).map { i ->
            ConversationData(
                id = "conv_$i",
                status = "active",
                other = ChatUserRef(
                    id = "expert_$i",
                    firstName = "Mentor Aarav $i",
                    role = "expert",
                    status = if (i % 3 == 0) "online" else "offline"
                ),
                lastMessage = "Check-in thread #$i",
                lastMessageAt = "2026-11-09T1$i:00:00.000Z"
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
                timestamp = timestamp,
                createdAt = timestamp
            )
        )
        val idx = demoConversations.indexOfFirst { it.id == conversationId }
        if (idx >= 0) {
            val updated = demoConversations.removeAt(idx).copy(
                lastMessage = message,
                lastMessageAt = timestamp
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
                conv.other?.id == userId -> conv.copy(other = conv.other.copy(status = status))
                conv.user?.id == userId -> conv.copy(user = conv.user.copy(status = status))
                conv.expert?.id == userId -> conv.copy(expert = conv.expert.copy(status = status))
                else -> conv
            }
        }
    }

    override suspend fun getExperts(page: Int, limit: Int): Response<ApiResponse<ExpertListResponse>> {
        val (slice, totalPages) = paginate(demoExperts, page, limit)
        return Response.success(
            ApiResponse(
                success = true,
                data = ExpertListResponse(
                    list = slice,
                    page = page,
                    limit = limit,
                    total = demoExperts.size,
                    hasMore = page < totalPages,
                    pageMeta = PageMeta(page, totalPages)
                )
            )
        )
    }

    override suspend fun startConsultation(payload: StartConsultationRequest): Response<ApiResponse<StartConsultationResponse>> {
        val dto = ConsultationDto(
            id = "con_demo_${System.currentTimeMillis()}",
            userId = demoUser.id,
            expertId = payload.expertId,
            conversationId = "conv_1",
            fee = 300.0,
            paidBy = "wallet",
            status = "active"
        )
        return Response.success(
            ApiResponse(
                success = true,
                data = StartConsultationResponse(consultation = dto, alreadyActive = false, balance = 950.0)
            )
        )
    }

    override suspend fun createConsultationOrder(payload: StartConsultationRequest): Response<ApiResponse<RazorpayOrderResponse>> {
        return Response.success(
            ApiResponse(
                success = true,
                data = RazorpayOrderResponse(
                    paymentId = "pay_demo_${System.currentTimeMillis()}",
                    id = "order_demo_${System.currentTimeMillis()}",
                    amount = 30000L,
                    currency = "INR",
                    keyId = "rzp_test_mock"
                )
            )
        )
    }

    override suspend fun verifyConsultation(payload: PaymentVerificationRequest): Response<ApiResponse<VerifyConsultationResponse>> {
        val dto = ConsultationDto(
            id = "con_demo_${System.currentTimeMillis()}",
            userId = demoUser.id,
            expertId = "expert_1",
            conversationId = "conv_1",
            fee = 300.0,
            paidBy = "razorpay",
            status = "active"
        )
        return Response.success(
            ApiResponse(
                success = true,
                data = VerifyConsultationResponse(consultation = dto, processing = false, alreadyProcessed = false)
            )
        )
    }

    override suspend fun getConversations(page: Int, limit: Int): Response<ApiResponse<ConversationListResponse>> {
        val (slice, totalPages) = paginate(demoConversations, page, limit)
        return Response.success(ApiResponse(success = true, data = ConversationListResponse(conversations = slice, currentPage = page, totalPages = totalPages)))
    }

    override suspend fun getMessages(conversationId: String, limit: Int): Response<ApiResponse<MessagesListResponse>> {
        val list = demoMessages.filter { it.conversationId == conversationId }.reversed().take(limit)
        return Response.success(ApiResponse(success = true, data = MessagesListResponse(messages = list, hasMore = false)))
    }

    override suspend fun sendMessageRest(conversationId: String, payload: SendMessageRequest): Response<ApiResponse<ChatMessage>> {
        val msg = ChatMessage(
            id = "demo_msg_${System.currentTimeMillis()}",
            conversationId = conversationId,
            senderId = demoUser.id,
            senderType = "user",
            message = payload.text,
            timestamp = "2026-11-13T10:15:00.000Z",
            createdAt = "2026-11-13T10:15:00.000Z"
        )
        demoMessages.add(msg)
        return Response.success(ApiResponse(success = true, data = msg))
    }

    override suspend fun getWalletBalance(): Response<ApiResponse<WalletBalanceResponse>> {
        return Response.success(ApiResponse(success = true, data = WalletBalanceResponse(balance = 1250.0, balancePaise = 125000L)))
    }

    override suspend fun getWalletHistory(page: Int, limit: Int): Response<ApiResponse<WalletHistoryResponse>> {
        val txs = listOf(
            WalletTransaction(id = "tx_1", amount = 500.0, type = "credit", description = "Wallet Top-up", createdAt = "2025-02-01T10:00:00Z"),
            WalletTransaction(id = "tx_2", amount = 300.0, type = "debit", description = "Expert Consultation", createdAt = "2025-02-02T14:30:00Z")
        )
        return Response.success(ApiResponse(success = true, data = WalletHistoryResponse(transactions = txs, page = page, limit = limit, total = 2, hasMore = false)))
    }

    override suspend fun createRazorpayOrder(payload: CreateOrderRequest): Response<ApiResponse<RazorpayOrderResponse>> {
        return Response.success(
            ApiResponse(
                success = true,
                data = RazorpayOrderResponse(
                    paymentId = "pay_demo_${System.currentTimeMillis()}",
                    id = "order_demo_${System.currentTimeMillis()}",
                    amount = payload.amount * 100L,
                    currency = "INR",
                    keyId = "rzp_test_mock"
                )
            )
        )
    }

    override suspend fun verifyPayment(payload: PaymentVerificationRequest): Response<ApiResponse<PaymentVerificationResponse>> {
        return Response.success(
            ApiResponse(
                success = true,
                data = PaymentVerificationResponse(status = "paid", credited = true, walletBalance = 1750.0, balancePaise = 175000L, message = "Demo payment verified")
            )
        )
    }

    override suspend fun reportTopupFailure(payload: PaymentFailureRequest): Response<ApiResponse<Unit>> {
        return Response.success(ApiResponse(success = true, message = "Payment failure recorded"))
    }

    override suspend fun unlockStory(storyId: String): Response<ApiResponse<StoryUnlockResponse>> {
        return Response.success(ApiResponse(success = true, data = StoryUnlockResponse(storyId = storyId, isUnlocked = true, message = "Story unlocked")))
    }

    override suspend fun createStoryUnlockOrder(storyId: String): Response<ApiResponse<RazorpayOrderResponse>> {
        return Response.success(
            ApiResponse(
                success = true,
                data = RazorpayOrderResponse(
                    paymentId = "pay_demo_${System.currentTimeMillis()}",
                    id = "order_demo_${System.currentTimeMillis()}",
                    amount = 4900L,
                    currency = "INR",
                    keyId = "rzp_test_mock"
                )
            )
        )
    }

    override suspend fun verifyStoryUnlock(storyId: String, payload: PaymentVerificationRequest): Response<ApiResponse<StoryUnlockResponse>> {
        return Response.success(ApiResponse(success = true, data = StoryUnlockResponse(storyId = storyId, isUnlocked = true, message = "Story unlocked")))
    }
}

class OfflineAwareApiService(
    private val realApi: HomiesApiService,
    internal val fakeApi: FakeHomiesApiService = FakeHomiesApiService()
) : HomiesApiService {

    private val delegate: HomiesApiService
        get() = if (DemoModeConfig.isOfflineDemoEnabled) fakeApi else realApi

    override suspend fun getHelps() = delegate.getHelps()
    override suspend fun getInterests() = delegate.getInterests()
    override suspend fun getHashtags() = delegate.getHashtags()
    override suspend fun register(payload: RegisterRequest) = delegate.register(payload)
    override suspend fun login(payload: LoginRequest) = delegate.login(payload)
    override suspend fun getMe() = delegate.getMe()
    override suspend fun updateProfile(payload: UpdateProfileRequest) = delegate.updateProfile(payload)
    override suspend fun updateVerification(payload: UpdateVerificationRequest) = delegate.updateVerification(payload)
    override suspend fun verifyFace(payload: Map<String, String>) = delegate.verifyFace(payload)
    override suspend fun uploadMediaFiles(files: List<MultipartBody.Part>) = delegate.uploadMediaFiles(files)
    override suspend fun getPosts(page: Int, limit: Int, type: String) = delegate.getPosts(page, limit, type)
    override suspend fun getPostDetails(postId: String) = delegate.getPostDetails(postId)
    override suspend fun createPost(payload: CreatePostRequest) = delegate.createPost(payload)
    override suspend fun deletePost(postId: String) = delegate.deletePost(postId)
    override suspend fun togglePostLike(postId: String) = delegate.togglePostLike(postId)
    override suspend fun unlockStory(storyId: String) = delegate.unlockStory(storyId)
    override suspend fun createStoryUnlockOrder(storyId: String) = delegate.createStoryUnlockOrder(storyId)
    override suspend fun verifyStoryUnlock(storyId: String, payload: PaymentVerificationRequest) = delegate.verifyStoryUnlock(storyId, payload)
    override suspend fun getComments(page: Int, limit: Int, postId: String?, commentId: String?) =
        delegate.getComments(page, limit, postId, commentId)
    override suspend fun createComment(payload: CreateCommentRequest) = delegate.createComment(payload)
    override suspend fun deleteComment(commentId: String) = delegate.deleteComment(commentId)
    override suspend fun toggleCommentLike(commentId: String) = delegate.toggleCommentLike(commentId)
    override suspend fun getExperts(page: Int, limit: Int) = delegate.getExperts(page, limit)
    override suspend fun startConsultation(payload: StartConsultationRequest) = delegate.startConsultation(payload)
    override suspend fun createConsultationOrder(payload: StartConsultationRequest) = delegate.createConsultationOrder(payload)
    override suspend fun verifyConsultation(payload: PaymentVerificationRequest) = delegate.verifyConsultation(payload)
    override suspend fun getConversations(page: Int, limit: Int) = delegate.getConversations(page, limit)
    override suspend fun getMessages(conversationId: String, limit: Int) = delegate.getMessages(conversationId, limit)
    override suspend fun sendMessageRest(conversationId: String, payload: SendMessageRequest) = delegate.sendMessageRest(conversationId, payload)
    override suspend fun getWalletBalance() = delegate.getWalletBalance()
    override suspend fun getWalletHistory(page: Int, limit: Int) = delegate.getWalletHistory(page, limit)
    override suspend fun createRazorpayOrder(payload: CreateOrderRequest) = delegate.createRazorpayOrder(payload)
    override suspend fun verifyPayment(payload: PaymentVerificationRequest) = delegate.verifyPayment(payload)
    override suspend fun reportTopupFailure(payload: PaymentFailureRequest) = delegate.reportTopupFailure(payload)
}
