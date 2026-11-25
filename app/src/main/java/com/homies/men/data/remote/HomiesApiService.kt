package com.homies.men.data.remote

import com.homies.men.data.model.ApiResponse
import com.homies.men.data.model.ChatMessage
import com.homies.men.data.model.Comment
import com.homies.men.data.model.CommentListResponse
import com.homies.men.data.model.ConversationData
import com.homies.men.data.model.ConversationListResponse
import com.homies.men.data.model.CreateCommentRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.ExpertListResponse
import com.homies.men.data.model.HashtagsResponse
import com.homies.men.data.model.HelpsResponse
import com.homies.men.data.model.InterestsResponse
import com.homies.men.data.model.LoginRequest
import com.homies.men.data.model.Post
import com.homies.men.data.model.PostListResponse
import com.homies.men.data.model.RegisterRequest
import com.homies.men.data.model.UpdateProfileRequest
import com.homies.men.data.model.UpdateVerificationRequest
import com.homies.men.data.model.UploadMultipleResponse
import com.homies.men.data.model.User
import com.homies.men.data.model.UserData
import com.homies.men.data.model.VerificationResult
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface HomiesApiService {

    @POST("auth/register")
    suspend fun register(@Body payload: RegisterRequest): Response<ApiResponse<UserData>>

    @POST("auth/login")
    suspend fun login(@Body payload: LoginRequest): Response<ApiResponse<UserData>>

    @GET("helps")
    suspend fun getHelps(): Response<ApiResponse<HelpsResponse>>

    @GET("interests")
    suspend fun getInterests(): Response<ApiResponse<InterestsResponse>>

    @PUT("auth/update-profile")
    suspend fun updateProfile(@Body payload: UpdateProfileRequest): Response<ApiResponse<User>>

    @GET("auth/profile")
    suspend fun getProfile(@Query("userId") userId: String): Response<ApiResponse<User>>

    @POST("verification/image")
    suspend fun verifyFace(@Body payload: Map<String, String>): Response<ApiResponse<VerificationResult>>

    @PATCH("auth/verification")
    suspend fun updateVerification(@Body payload: UpdateVerificationRequest): Response<ApiResponse<Unit>>

    @GET("hashtags")
    suspend fun getHashtags(): Response<ApiResponse<HashtagsResponse>>

    @Multipart
    @POST("upload/multiple")
    suspend fun uploadMediaFiles(@Part files: List<MultipartBody.Part>): Response<ApiResponse<UploadMultipleResponse>>

    @GET("posts")
    suspend fun getPosts(
        @Query("page") page: Int,
        @Query("limit") limit: Int = 10,
        @Query("type") type: String
    ): Response<ApiResponse<PostListResponse>>

    @GET("posts/{id}")
    suspend fun getPostDetails(@Path("id") postId: String): Response<ApiResponse<Post>>

    @POST("posts")
    suspend fun createPost(@Body payload: CreatePostRequest): Response<ApiResponse<Post>>

    @POST("posts/{id}/toggle-like")
    suspend fun togglePostLike(@Path("id") postId: String): Response<ApiResponse<Unit>>

    @GET("comments")
    suspend fun getComments(
        @Query("page") page: Int,
        @Query("limit") limit: Int = 5,
        @Query("postId") postId: String? = null,
        @Query("commentId") commentId: String? = null
    ): Response<ApiResponse<CommentListResponse>>

    @POST("comments")
    suspend fun createComment(@Body payload: CreateCommentRequest): Response<ApiResponse<Comment>>

    @POST("comments/{id}/toggle-like")
    suspend fun toggleCommentLike(@Path("id") commentId: String): Response<ApiResponse<Unit>>

    @GET("users/experts")
    suspend fun getExperts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiResponse<ExpertListResponse>>

    @POST("chats/conversations")
    suspend fun createConversation(@Body payload: Map<String, String>): Response<ApiResponse<ConversationData>>

    @GET("chats/conversations")
    suspend fun getConversations(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiResponse<ConversationListResponse>>

    @GET("chats/conversations/{id}/messages")
    suspend fun getMessages(@Path("id") conversationId: String): Response<ApiResponse<List<ChatMessage>>>

    // Wallet & Payments
    @GET("wallet/balance")
    suspend fun getWalletBalance(@Query("userId") userId: String? = null): Response<ApiResponse<com.homies.men.data.model.WalletBalanceResponse>>

    @GET("wallet/history")
    suspend fun getWalletHistory(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiResponse<com.homies.men.data.model.WalletHistoryResponse>>

    @POST("payments/create-order")
    suspend fun createRazorpayOrder(@Body payload: com.homies.men.data.model.CreateOrderRequest): Response<ApiResponse<com.homies.men.data.model.RazorpayOrderResponse>>

    @POST("payments/verify")
    suspend fun verifyPayment(@Body payload: com.homies.men.data.model.PaymentVerificationRequest): Response<ApiResponse<com.homies.men.data.model.PaymentVerificationResponse>>

    @POST("stories/{id}/unlock")
    suspend fun unlockStory(@Path("id") storyId: String): Response<ApiResponse<com.homies.men.data.model.StoryUnlockResponse>>
}
