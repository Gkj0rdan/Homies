package com.homies.men

import com.homies.men.data.model.ChatUserRef
import com.homies.men.data.model.ConversationData
import com.homies.men.data.model.CreateCommentRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.LoginRequest
import com.homies.men.data.model.RegisterRequest
import com.homies.men.data.model.UpdateProfileRequest
import com.homies.men.data.model.UpdateVerificationRequest
import com.homies.men.data.model.User
import com.homies.men.data.remote.DemoModeConfig
import com.homies.men.data.remote.FakeHomiesApiService
import com.homies.men.data.remote.HomiesApiService
import com.homies.men.data.remote.OfflineAwareApiService
import com.homies.men.ui.navigation.Screen
import com.homies.men.ui.navigation.evaluateAuthRoute
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class HomiesParityUnitTest {

    @Test
    fun evaluateAuthRoute_routesByVerificationHelpsAndInterests() {
        val unverified = User(id = "u1", isImageVerified = false)
        assertEquals(Screen.FaceVerification.route, evaluateAuthRoute(unverified))

        val missingHelps = User(id = "u1", isImageVerified = true, helps = emptyList())
        assertEquals(Screen.HelpSelection.createRoute("Auth"), evaluateAuthRoute(missingHelps))

        val missingInterests = User(
            id = "u1",
            isImageVerified = true,
            helps = listOf("Career Stress"),
            interests = emptyList()
        )
        assertEquals(Screen.InterestSelection.createRoute("Auth"), evaluateAuthRoute(missingInterests))

        val complete = User(
            id = "u1",
            isImageVerified = true,
            helps = listOf("Career Stress"),
            interests = listOf("Fitness")
        )
        assertEquals(Screen.MainTab.route, evaluateAuthRoute(complete))
    }

    @Test
    fun fakeApi_servesExpectedRnContractPayloads() = runBlocking {
        val api = FakeHomiesApiService()

        val login = api.login(LoginRequest("demo@homies.support", "password"))
        assertTrue(login.isSuccessful)
        assertNotNull(login.body()?.data?.user)

        val helps = api.getHelps()
        assertTrue(helps.isSuccessful)
        assertTrue((helps.body()?.data?.helps?.size ?: 0) > 0)

        val interests = api.getInterests()
        assertTrue(interests.isSuccessful)
        assertTrue((interests.body()?.data?.interests?.size ?: 0) > 0)

        val hashtags = api.getHashtags()
        assertTrue(hashtags.isSuccessful)
        assertTrue((hashtags.body()?.data?.hashtags?.size ?: 0) > 0)

        val faceCheck = api.verifyFace(mapOf("image" to "base64"))
        assertTrue(faceCheck.isSuccessful)
        val result = faceCheck.body()?.data
        assertEquals(1, result?.facesDetected)
        assertTrue((result?.confidence ?: 0.0) > 0.75)
        assertEquals("male", result?.gender?.lowercase())

        val verify = api.updateVerification(
            UpdateVerificationRequest(id = "demo_user_001", isImageVerified = true, isVoiceVerified = false)
        )
        assertTrue(verify.isSuccessful)
    }

    @Test
    fun fakeApi_supportsPostCommentExpertAndCompletedConversationFlows() = runBlocking {
        val api = FakeHomiesApiService()

        val initialPosts = api.getPosts(page = 1, limit = 10, type = "HELP").body()?.data?.posts.orEmpty()
        assertTrue(initialPosts.isNotEmpty())

        val created = api.createPost(
            CreatePostRequest(
                type = "TRUE_EVENTS",
                content = "Offline unit test post",
                hashtags = listOf("Growth")
            )
        )
        assertTrue(created.isSuccessful)

        val postId = initialPosts.first().id
        val commentResp = api.createComment(CreateCommentRequest(postId = postId, content = "Test reply"))
        assertTrue(commentResp.isSuccessful)

        val commentsPage1 = api.getComments(page = 1, limit = 1, postId = postId).body()?.data
        assertEquals(1, commentsPage1?.comments?.size)
        assertTrue((commentsPage1?.totalPages ?: 1) >= 1)

        val expertsPage1 = api.getExperts(page = 1, limit = 1).body()?.data
        assertEquals(1, expertsPage1?.list?.size)
        assertTrue((expertsPage1?.pageMeta?.pages ?: 0) >= 2)

        val expertsPage2 = api.getExperts(page = 2, limit = 1).body()?.data
        assertEquals(1, expertsPage2?.list?.size)

        val conversationsPage1 = api.getConversations(page = 1, limit = 1).body()?.data
        assertEquals(1, conversationsPage1?.conversations?.size)
        assertTrue((conversationsPage1?.totalPages ?: 0) >= 2)

        val allConversations = api.getConversations(page = 1, limit = 10).body()?.data?.conversations.orEmpty()
        assertTrue(allConversations.any { it.status.equals("completed", ignoreCase = true) })
    }

    @Test
    fun fakeApi_persistsRegisterAndProfileHelpInterestUpdates() = runBlocking {
        val api = FakeHomiesApiService()
        val reg = api.register(
            RegisterRequest(
                email = "new@homies.support",
                platform = "google",
                firstName = "Aarav",
                dob = "2000-01-01T00:00:00.000Z",
                city = "Pune",
                state = "Maharashtra",
                country = "India",
                mobileNumber = "9876543210",
                profession = "Designer",
                workTiming = "2026-11-13T03:30:00.000Z",
                typeOfWork = "Product design and user research"
            )
        )
        assertTrue(reg.isSuccessful)

        val updated = api.updateProfile(
            UpdateProfileRequest(
                id = "demo_user_001",
                helps = listOf("Loneliness", "Anxiety"),
                interests = listOf("Music", "Fitness")
            )
        )
        assertTrue(updated.isSuccessful)

        val profile = api.getProfile("demo_user_001").body()?.data
        assertEquals(listOf("Loneliness", "Anxiety"), profile?.helps)
        assertEquals(listOf("Music", "Fitness"), profile?.interests)
    }

    @Test
    fun demoModeConfig_andOfflineAwareProxySwitchCleanlyBetweenFakeAndRealApi() = runBlocking {
        var realCalled = false
        val realApi = Proxy.newProxyInstance(
            HomiesApiService::class.java.classLoader,
            arrayOf(HomiesApiService::class.java)
        ) { _, method, _ ->
            if (method.name == "getHelps") {
                realCalled = true
            }
            null
        } as HomiesApiService

        val proxy = OfflineAwareApiService(realApi = realApi)
        val previous = DemoModeConfig.isOfflineDemoEnabled
        try {
            DemoModeConfig.isOfflineDemoEnabled = true
            assertTrue(DemoModeConfig.isOfflineDemoEnabled == BuildConfig.DEBUG)
            proxy.getHelps()
            assertFalse(realCalled)

            DemoModeConfig.isOfflineDemoEnabled = false
            assertFalse(DemoModeConfig.isOfflineDemoEnabled)
            runCatching { proxy.getHelps() }
            assertTrue(realCalled)
        } finally {
            DemoModeConfig.isOfflineDemoEnabled = previous
        }
    }

    @Test
    fun conversationData_displayTitleAndOnlineStatusMatchRnFallbackOrder() {
        val expertConv = ConversationData(
            id = "c1",
            expert = ChatUserRef(id = "e1", name = "Dr. Vikram", homiesId = "EXP-1", status = "online")
        )
        assertEquals("Dr. Vikram", expertConv.displayTitle)
        assertTrue(expertConv.isOnline)

        val userConv = ConversationData(
            id = "c2",
            user = ChatUserRef(id = "u2", firstName = "Arjun", status = "offline")
        )
        assertEquals("Arjun", userConv.displayTitle)
        assertFalse(userConv.isOnline)
    }

    @Test
    fun offlineDemoPosts_useLocalDrawableResourcesWithoutRemoteImageUrls() = runBlocking {
        val api = FakeHomiesApiService()
        val socialPosts = api.getPosts(page = 1, limit = 10, type = "SOCIAL").body()?.data?.posts.orEmpty()
        val firstWithMedia = socialPosts.first { it.id == "post_social_1" }

        assertTrue(firstWithMedia.media.isNotEmpty())
        assertTrue(firstWithMedia.media.all { it.uri.startsWith("android.resource://com.homies.men/drawable/") })
        assertTrue(firstWithMedia.media.none { it.uri.contains("picsum.photos") || it.uri.startsWith("http") })
    }

    @Test
    fun offlineDemoChat_persistsLastMessageAndStatusAcrossConversationsAndExpertsReloads() = runBlocking {
        val api = FakeHomiesApiService()
        val replyText = "Thanks for sharing that — I hear you. Want to unpack it?"
        api.recordDemoMessage(
            conversationId = "conv_1",
            senderId = "expert_1",
            senderType = "expert",
            message = replyText,
            timestamp = "2026-11-13T10:15:05.000Z"
        )
        api.updateDemoUserStatus("expert_2", "online")

        val convs = api.getConversations(page = 1, limit = 10).body()?.data?.conversations.orEmpty()
        val updatedConv1 = convs.first { it.id == "conv_1" }
        assertEquals(replyText, updatedConv1.lastMessage?.message)

        val updatedConv2 = convs.first { it.id == "conv_2" }
        assertTrue(updatedConv2.isOnline)

        val experts = api.getExperts(page = 1, limit = 10).body()?.data?.list.orEmpty()
        assertTrue(experts.first { it.id == "expert_2" }.isOnline)

        val messages = api.getMessages("conv_1").body()?.data.orEmpty()
        assertEquals(replyText, messages.first().message)
    }
}
