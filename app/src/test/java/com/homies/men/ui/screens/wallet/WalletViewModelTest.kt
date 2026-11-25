package com.homies.men.ui.screens.wallet

import com.homies.men.data.model.RazorpayOrderResponse
import com.homies.men.data.model.WalletBalanceResponse
import com.homies.men.data.repository.PaymentRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WalletViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository: PaymentRepository = mockk(relaxed = true)
    private lateinit var viewModel: WalletViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        coEvery { repository.getWalletBalance(any()) } returns Result.success(
            WalletBalanceResponse(userId = "user_1", balance = 750.0)
        )
        coEvery { repository.getWalletHistory(any(), any()) } returns Result.success(
            com.homies.men.data.model.WalletHistoryResponse(transactions = emptyList(), total = 0)
        )

        viewModel = WalletViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadWalletData_updatesBalanceState() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(750.0, viewModel.balance.value, 0.01)
    }

    @Test
    fun initiateTopUp_triggersCallbackOnSuccess() = runTest {
        val mockOrder = RazorpayOrderResponse(
            id = "ord_123",
            amount = 50000,
            currency = "INR",
            status = "created"
        )

        coEvery { repository.createOrder(500.0) } returns Result.success(mockOrder)

        var capturedOrder: RazorpayOrderResponse? = null
        viewModel.initiateTopUp(500.0) { order ->
            capturedOrder = order
        }

        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("ord_123", capturedOrder?.id)
    }
}
