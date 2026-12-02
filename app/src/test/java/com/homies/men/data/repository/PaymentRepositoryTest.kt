package com.homies.men.data.repository

import com.google.gson.GsonBuilder
import com.homies.men.data.remote.HomiesApiService
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PaymentRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var repository: PaymentRepository

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val gson = GsonBuilder().create()
        val apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(HomiesApiService::class.java)

        repository = PaymentRepository(apiService)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun createOrder_returnsSuccess() = runTest {
        val mockJsonResponse = """
            {
              "success": true,
              "data": {
                "paymentId": "pay_1",
                "orderId": "order_abc123",
                "amount": 10000,
                "currency": "INR",
                "keyId": "rzp_test_mock"
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJsonResponse).setResponseCode(201))

        val result = repository.createOrder(100.0)
        assertTrue(result.isSuccess)
        assertEquals("order_abc123", result.getOrNull()?.id)
    }

    @Test
    fun verifyPayment_returnsSuccess() = runTest {
        val mockJsonResponse = """
            {
              "success": true,
              "data": {
                "status": "paid",
                "credited": true,
                "balance": 500.0,
                "balancePaise": 50000
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJsonResponse).setResponseCode(200))

        val result = repository.verifyPayment("pay_1", "order_1", "sig_1")
        assertTrue(result.isSuccess)
        assertEquals("paid", result.getOrNull()?.status)
        assertEquals(500.0, result.getOrNull()?.walletBalance ?: 0.0, 0.01)
    }
}
