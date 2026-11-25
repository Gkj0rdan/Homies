package com.homies.men.data.remote

import com.google.gson.GsonBuilder
import com.homies.men.data.model.CreateOrderRequest
import com.homies.men.data.model.CreatePostRequest
import com.homies.men.data.model.PaymentVerificationRequest
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class HomiesApiServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: HomiesApiService

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val gson = GsonBuilder().create()
        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(HomiesApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun getWalletBalance_returnsValidResponse() = runTest {
        val mockJsonResponse = """
            {
              "success": true,
              "data": {
                "userId": "user_123",
                "balance": 1500.50,
                "currency": "INR"
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJsonResponse).setResponseCode(200))

        val response = apiService.getWalletBalance("user_123")
        assertTrue(response.isSuccessful)
        val data = response.body()?.data
        assertNotNull(data)
        assertEquals("user_123", data?.userId)
        assertEquals(1500.50, data?.balance ?: 0.0, 0.01)
    }

    @Test
    fun createRazorpayOrder_sendsCorrectBody() = runTest {
        val mockJsonResponse = """
            {
              "success": true,
              "data": {
                "id": "order_999",
                "entity": "order",
                "amount": 50000,
                "currency": "INR",
                "status": "created"
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJsonResponse).setResponseCode(200))

        val request = CreateOrderRequest(amount = 500.0, currency = "INR")
        val response = apiService.createRazorpayOrder(request)

        val recordedRequest = mockWebServer.takeRequest()
        assertTrue(recordedRequest.body.readUtf8().contains("500.0"))
        assertTrue(response.isSuccessful)
        assertEquals("order_999", response.body()?.data?.id)
    }

    @Test
    fun verifyPayment_sendsSignatureDetails() = runTest {
        val mockJsonResponse = """
            {
              "success": true,
              "data": {
                "status": "SUCCESS",
                "message": "Payment verified successfully",
                "walletBalance": 2000.0
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJsonResponse).setResponseCode(200))

        val payload = PaymentVerificationRequest(
            razorpayPaymentId = "pay_123",
            razorpayOrderId = "order_123",
            razorpaySignature = "sig_123"
        )
        val response = apiService.verifyPayment(payload)

        val recordedRequest = mockWebServer.takeRequest()
        assertTrue(recordedRequest.body.readUtf8().contains("pay_123"))
        assertTrue(response.isSuccessful)
        assertEquals("SUCCESS", response.body()?.data?.status)
    }

    @Test
    fun createPost_withAnonymousFlag_serializesCorrectly() = runTest {
        val mockJsonResponse = """
            {
              "success": true,
              "data": {
                "id": "post_777",
                "type": "HELP",
                "content": "Need advice",
                "isAnonymous": true
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJsonResponse).setResponseCode(200))

        val request = CreatePostRequest(
            type = "HELP",
            content = "Need advice",
            isAnonymous = true
        )
        val response = apiService.createPost(request)

        val recordedRequest = mockWebServer.takeRequest()
        assertTrue(recordedRequest.body.readUtf8().contains("\"isAnonymous\":true"))
        assertTrue(response.isSuccessful)
        assertEquals(true, response.body()?.data?.isAnonymous)
    }
}
