package com.homies.men.ui.screens.onboarding

import com.homies.men.data.local.TokenManager
import com.homies.men.data.model.User
import com.homies.men.ui.navigation.Screen
import com.homies.men.ui.navigation.resolveStartupRoute
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingAndStartupRoutingTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun completeUser() = User(
        id = "u1",
        name = "Test Homie",
        email = "user1@test.com",
        isImageVerified = true,
        helps = listOf("Career Stress"),
        interests = listOf("Mental Health")
    )

    @Test
    fun `first launch unauthenticated routes to onboarding`() {
        val route = resolveStartupRoute(
            token = null,
            user = null,
            isOnboardingCompleted = false
        )
        assertEquals(Screen.Onboarding.route, route)
    }

    @Test
    fun `onboarding completed unauthenticated routes to login`() {
        val route = resolveStartupRoute(
            token = null,
            user = null,
            isOnboardingCompleted = true
        )
        assertEquals(Screen.Login.route, route)
    }

    @Test
    fun `authenticated user with incomplete face verification routes to face verification`() {
        val user = completeUser().copy(isImageVerified = false)
        val route = resolveStartupRoute(
            token = "jwt_token",
            user = user,
            isOnboardingCompleted = true
        )
        assertEquals(Screen.FaceVerification.route, route)
    }

    @Test
    fun `authenticated user with incomplete helps routes to help selection`() {
        val user = completeUser().copy(helps = emptyList())
        val route = resolveStartupRoute(
            token = "jwt_token",
            user = user,
            isOnboardingCompleted = true
        )
        assertEquals(Screen.HelpSelection.createRoute("Auth"), route)
    }

    @Test
    fun `authenticated user with incomplete interests routes to interest selection`() {
        val user = completeUser().copy(interests = emptyList())
        val route = resolveStartupRoute(
            token = "jwt_token",
            user = user,
            isOnboardingCompleted = true
        )
        assertEquals(Screen.InterestSelection.createRoute("Auth"), route)
    }

    @Test
    fun `authenticated user with complete profile routes to dashboard`() {
        val route = resolveStartupRoute(
            token = "jwt_token",
            user = completeUser(),
            isOnboardingCompleted = true
        )
        assertEquals(Screen.MainTab.route, route)
    }

    @Test
    fun `existing authenticated user upgrading app skips onboarding`() {
        val route = resolveStartupRoute(
            token = "existing_jwt_token",
            user = completeUser(),
            isOnboardingCompleted = false
        )
        assertEquals(Screen.MainTab.route, route)
    }

    @Test
    fun `logged out user does not see onboarding again`() {
        val route = resolveStartupRoute(
            token = "",
            user = null,
            isOnboardingCompleted = true
        )
        assertEquals(Screen.Login.route, route)
    }

    @Test
    fun `completeOnboarding persists flag once and ignores rapid duplicate clicks`() = runTest(testDispatcher) {
        val tokenManager = mockk<TokenManager>()
        coEvery { tokenManager.setOnboardingCompleted(true) } returns Unit

        val viewModel = OnboardingViewModel(tokenManager)
        var callbackCount = 0

        viewModel.completeOnboarding { callbackCount++ }
        viewModel.completeOnboarding { callbackCount++ }
        advanceUntilIdle()

        assertTrue(viewModel.isCompleting)
        assertEquals(1, callbackCount)
        coVerify(exactly = 1) { tokenManager.setOnboardingCompleted(true) }
    }
}
