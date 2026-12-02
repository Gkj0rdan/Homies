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
                "balance": 1500.50,
                "balancePaise": 150050,
                "currency": "INR"
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJsonResponse).setResponseCode(200))

        val response = apiService.getWalletBalance()
        val recordedRequest = mockWebServer.takeRequest()
        assertEquals("/wallet", recordedRequest.path)
        assertTrue(response.isSuccessful)
        val data = response.body()?.data
        assertNotNull(data)
        assertEquals(1500.50, data?.balance ?: 0.0, 0.01)
        assertEquals(150050L, data?.balancePaise)
    }

    @Test
    fun createRazorpayOrder_sendsCorrectBody() = runTest {
        val mockJsonResponse = """
            {
              "success": true,
              "data": {
                "paymentId": "pay_123",
                "orderId": "order_999",
                "amount": 50000,
                "currency": "INR",
                "keyId": "rzp_test_mock"
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJsonResponse).setResponseCode(201))

        val request = CreateOrderRequest(amount = 500)
        val response = apiService.createRazorpayOrder(request)

        val recordedRequest = mockWebServer.takeRequest()
        assertEquals("/wallet/topup/order", recordedRequest.path)
        assertTrue(recordedRequest.body.readUtf8().contains("500"))
        assertTrue(response.isSuccessful)
        assertEquals("order_999", response.body()?.data?.id)
        assertEquals("rzp_test_mock", response.body()?.data?.keyId)
    }

    @Test
    fun verifyPayment_sendsSignatureDetails() = runTest {
        val mockJsonResponse = """
            {
              "success": true,
              "message": "Wallet topped up",
              "data": {
                "status": "paid",
                "credited": true,
                "balance": 2000.0,
                "balancePaise": 200000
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
        assertEquals("/wallet/topup/verify", recordedRequest.path)
        assertTrue(recordedRequest.body.readUtf8().contains("pay_123"))
        assertTrue(response.isSuccessful)
        assertEquals("paid", response.body()?.data?.status)
        assertEquals(2000.0, response.body()?.data?.walletBalance ?: 0.0, 0.01)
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
