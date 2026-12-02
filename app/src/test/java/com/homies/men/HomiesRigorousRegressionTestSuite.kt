package com.homies.men

import com.homies.men.data.model.CreateOrderRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.User
import com.homies.men.data.remote.FakeHomiesApiService
import com.homies.men.data.repository.PaymentRepository
import com.homies.men.ui.navigation.Screen
import com.homies.men.ui.navigation.evaluateAuthRoute
import com.homies.men.ui.screens.wallet.WalletViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomiesRigorousRegressionTestSuite {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeApi = FakeHomiesApiService()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- SCREEN 1 & AUTH ROUTING REGRESSION TESTS ---
    @Test
    fun authRouting_evaluatesUnverifiedAndIncompleteProfilesCorrectly() {
        val unverifiedUser = User(id = "1", isImageVerified = false)
        assertEquals(Screen.FaceVerification.route, evaluateAuthRoute(unverifiedUser))

        val noHelpsUser = User(id = "2", isImageVerified = true, helps = emptyList())
        assertEquals(Screen.HelpSelection.createRoute("Auth"), evaluateAuthRoute(noHelpsUser))

        val noInterestsUser = User(id = "3", isImageVerified = true, helps = listOf("Just exploring"), interests = emptyList())
        assertEquals(Screen.InterestSelection.createRoute("Auth"), evaluateAuthRoute(noInterestsUser))

        val completeUser = User(id = "4", isImageVerified = true, helps = listOf("Just exploring"), interests = listOf("Fitness"))
        assertEquals(Screen.MainTab.route, evaluateAuthRoute(completeUser))
    }

    // --- SCREEN 2 & WALLET REGRESSION TESTS ---
    @Test
    fun walletApi_returnsValidBalanceAndTransactionLedger() = runBlocking {
        val balanceResp = fakeApi.getWalletBalance()
        assertTrue(balanceResp.isSuccessful)
        assertEquals(1250.0, balanceResp.body()?.data?.balance ?: 0.0, 0.01)

        val historyResp = fakeApi.getWalletHistory(page = 1, limit = 10)
        assertTrue(historyResp.isSuccessful)
        val transactions = historyResp.body()?.data?.transactions.orEmpty()
        assertTrue(transactions.isNotEmpty())
        assertTrue(transactions.any { it.type.equals("credit", ignoreCase = true) })
        assertTrue(transactions.any { it.type.equals("debit", ignoreCase = true) })
    }

    @Test
    fun walletViewModel_handlesPaymentVerificationAndRefreshesBalance() = runBlocking {
        val repository: PaymentRepository = mockk(relaxed = true)
        coEvery { repository.getWalletBalance() } returnsMany listOf(
            Result.success(com.homies.men.data.model.WalletBalanceResponse(balance = 1000.0, balancePaise = 100000L)),
            Result.success(com.homies.men.data.model.WalletBalanceResponse(balance = 1500.0, balancePaise = 150000L))
        )
        coEvery { repository.getWalletHistory(any(), any()) } returns Result.success(
            com.homies.men.data.model.WalletHistoryResponse(transactions = emptyList(), total = 0)
        )
        coEvery { repository.verifyPayment(any(), any(), any()) } returns Result.success(
            com.homies.men.data.model.PaymentVerificationResponse(status = "paid", credited = true, walletBalance = 1500.0)
        )

        val viewModel = WalletViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1000.0, viewModel.balance.value, 0.01)

        viewModel.onPaymentVerified("pay_123", "ord_123", "sig_123")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1500.0, viewModel.balance.value, 0.01)
    }

    // --- SCREEN 3 & SEEK HELP ANONYMOUS POST REGRESSION TESTS ---
    @Test
    fun createPost_supportsAnonymousFlagAndDataIntegrity() = runBlocking {
        val request = CreatePostRequest(
            type = "HELP",
            content = "I need confidential support",
            isAnonymous = true
        )
        val response = fakeApi.createPost(request)
        assertTrue(response.isSuccessful)
        val post = response.body()?.data
        assertNotNull(post)
        assertEquals(true, post?.isAnonymous)
        assertEquals("HELP", post?.type?.name)
    }

    // --- SCREEN 4 & PAID STORY UNLOCK REGRESSION TESTS ---
    @Test
    fun unlockStory_returnsSuccessConfirmation() = runBlocking {
        val response = fakeApi.unlockStory("story_999")
        assertTrue(response.isSuccessful)
        val data = response.body()?.data
        assertEquals("story_999", data?.storyId)
        assertEquals(true, data?.isUnlocked)
    }

    // --- SCREEN 5 & RAZORPAY ORDER CREATION REGRESSION TESTS ---
    @Test
    fun createRazorpayOrder_generatesOrderWithCorrectPaiseAmount() = runBlocking {
        val response = fakeApi.createRazorpayOrder(CreateOrderRequest(amount = 249))
        assertTrue(response.isSuccessful)
        val order = response.body()?.data
        assertNotNull(order)
        assertEquals(24900L, order?.amount) // 249 * 100 paise
        assertEquals("INR", order?.currency)
    }

    // --- SCREEN 6 & EDGE CASE / ERROR HANDLING REGRESSION TESTS ---
    @Test
    fun walletViewModel_handlesRepositoryErrorGracefullyWithoutCrash() = runBlocking {
        val repository: PaymentRepository = mockk(relaxed = true)
        val errorMsg = "Network timeout error"
        coEvery { repository.getWalletBalance() } returns Result.failure<com.homies.men.data.model.WalletBalanceResponse>(
            Exception(errorMsg)
        )
        coEvery { repository.getWalletHistory(any(), any()) } returns Result.success(
            com.homies.men.data.model.WalletHistoryResponse(transactions = emptyList(), total = 0)
        )

        val viewModel = WalletViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0.0, viewModel.balance.value, 0.01)
        assertEquals(errorMsg, viewModel.errorMessage.value)
    }
}
