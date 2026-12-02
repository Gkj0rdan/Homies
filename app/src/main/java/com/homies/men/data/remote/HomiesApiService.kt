package com.homies.men.data.remote

import com.homies.men.data.model.ApiResponse
import com.homies.men.data.model.ChatMessage
import com.homies.men.data.model.Comment
import com.homies.men.data.model.CommentListResponse
import com.homies.men.data.model.ConversationListResponse
import com.homies.men.data.model.CreateCommentRequest
import com.homies.men.data.model.CreateOrderRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.ExpertListResponse
import com.homies.men.data.model.HashtagsResponse
import com.homies.men.data.model.HelpsResponse
import com.homies.men.data.model.InterestsResponse
import com.homies.men.data.model.LoginRequest
import com.homies.men.data.model.MessagesListResponse
import com.homies.men.data.model.PaymentFailureRequest
import com.homies.men.data.model.PaymentVerificationRequest
import com.homies.men.data.model.PaymentVerificationResponse
import com.homies.men.data.model.Post
import com.homies.men.data.model.PostListResponse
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
import com.homies.men.data.model.User
import com.homies.men.data.model.UserData
import com.homies.men.data.model.VerificationResult
import com.homies.men.data.model.VerifyConsultationResponse
import com.homies.men.data.model.WalletBalanceResponse
import com.homies.men.data.model.WalletHistoryResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface HomiesApiService {

    // Public catalogs
    @GET("helps")
    suspend fun getHelps(): Response<ApiResponse<HelpsResponse>>

    @GET("interests")
    suspend fun getInterests(): Response<ApiResponse<InterestsResponse>>

    @GET("hashtags")
    suspend fun getHashtags(): Response<ApiResponse<HashtagsResponse>>

    // Auth & profile
    @POST("auth/register")
    suspend fun register(@Body payload: RegisterRequest): Response<ApiResponse<UserData>>

    @POST("auth/login")
    suspend fun login(@Body payload: LoginRequest): Response<ApiResponse<UserData>>

    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<User>>

    @PUT("auth/update-profile")
    suspend fun updateProfile(@Body payload: UpdateProfileRequest): Response<ApiResponse<User>>

    @PATCH("auth/verification")
    suspend fun updateVerification(@Body payload: UpdateVerificationRequest): Response<ApiResponse<Unit>>

    @POST("verification/image")
    suspend fun verifyFace(@Body payload: Map<String, String>): Response<ApiResponse<VerificationResult>>

    // Media
    @Multipart
    @POST("upload/multiple")
    suspend fun uploadMediaFiles(@Part files: List<MultipartBody.Part>): Response<ApiResponse<UploadMultipleResponse>>

    // Posts & stories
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

    @DELETE("posts/{id}")
    suspend fun deletePost(@Path("id") postId: String): Response<ApiResponse<Unit>>

    @POST("posts/{id}/toggle-like")
    suspend fun togglePostLike(@Path("id") postId: String): Response<ApiResponse<ToggleLikeResponse>>

    @POST("posts/{id}/unlock")
    suspend fun unlockStory(@Path("id") storyId: String): Response<ApiResponse<StoryUnlockResponse>>

    @POST("posts/{id}/unlock/order")
    suspend fun createStoryUnlockOrder(@Path("id") storyId: String): Response<ApiResponse<RazorpayOrderResponse>>

    @POST("posts/{id}/unlock/verify")
    suspend fun verifyStoryUnlock(
        @Path("id") storyId: String,
        @Body payload: PaymentVerificationRequest
    ): Response<ApiResponse<StoryUnlockResponse>>

    // Comments
    @GET("comments")
    suspend fun getComments(
        @Query("page") page: Int,
        @Query("limit") limit: Int = 5,
        @Query("postId") postId: String? = null,
        @Query("commentId") commentId: String? = null
    ): Response<ApiResponse<CommentListResponse>>

    @POST("comments")
    suspend fun createComment(@Body payload: CreateCommentRequest): Response<ApiResponse<Comment>>

    @DELETE("comments/{id}")
    suspend fun deleteComment(@Path("id") commentId: String): Response<ApiResponse<Unit>>

    @POST("comments/{id}/toggle-like")
    suspend fun toggleCommentLike(@Path("id") commentId: String): Response<ApiResponse<ToggleLikeResponse>>

    // Experts & consultations
    @GET("experts")
    suspend fun getExperts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiResponse<ExpertListResponse>>

    @POST("consultations")
    suspend fun startConsultation(@Body payload: StartConsultationRequest): Response<ApiResponse<StartConsultationResponse>>

    @POST("consultations/order")
    suspend fun createConsultationOrder(@Body payload: StartConsultationRequest): Response<ApiResponse<RazorpayOrderResponse>>

    @POST("consultations/verify")
    suspend fun verifyConsultation(@Body payload: PaymentVerificationRequest): Response<ApiResponse<VerifyConsultationResponse>>

    // Chat
    @GET("chats/conversations")
    suspend fun getConversations(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiResponse<ConversationListResponse>>

    @GET("chats/conversations/{id}/messages")
    suspend fun getMessages(
        @Path("id") conversationId: String,
        @Query("limit") limit: Int = 30
    ): Response<ApiResponse<MessagesListResponse>>

    @POST("chats/conversations/{id}/messages")
    suspend fun sendMessageRest(
        @Path("id") conversationId: String,
        @Body payload: SendMessageRequest
    ): Response<ApiResponse<ChatMessage>>

    // Wallet & payments
    @GET("wallet")
    suspend fun getWalletBalance(): Response<ApiResponse<WalletBalanceResponse>>

    @GET("wallet/transactions")
    suspend fun getWalletHistory(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse<WalletHistoryResponse>>

    @POST("wallet/topup/order")
    suspend fun createRazorpayOrder(@Body payload: CreateOrderRequest): Response<ApiResponse<RazorpayOrderResponse>>

    @POST("wallet/topup/verify")
    suspend fun verifyPayment(@Body payload: PaymentVerificationRequest): Response<ApiResponse<PaymentVerificationResponse>>

    @POST("wallet/topup/failure")
    suspend fun reportTopupFailure(@Body payload: PaymentFailureRequest): Response<ApiResponse<Unit>>
}
