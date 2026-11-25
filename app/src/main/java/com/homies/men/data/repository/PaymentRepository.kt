package com.homies.men.data.repository

import com.homies.men.data.model.CreateOrderRequest
import com.homies.men.data.model.PaymentVerificationRequest
import com.homies.men.data.model.PaymentVerificationResponse
import com.homies.men.data.model.RazorpayOrderResponse
import com.homies.men.data.model.WalletBalanceResponse
import com.homies.men.data.model.WalletHistoryResponse
import com.homies.men.data.remote.HomiesApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepository @Inject constructor(
    private val apiService: HomiesApiService
) {
    suspend fun getWalletBalance(userId: String? = null): Result<WalletBalanceResponse> {
        return runCatching {
            val response = apiService.getWalletBalance(userId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                body.data
            } else {
                throw Exception(body?.message ?: "Failed to fetch wallet balance")
            }
        }
    }

    suspend fun getWalletHistory(page: Int = 1, limit: Int = 10): Result<WalletHistoryResponse> {
        return runCatching {
            val response = apiService.getWalletHistory(page, limit)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                body.data
            } else {
                throw Exception(body?.message ?: "Failed to fetch wallet history")
            }
        }
    }

    suspend fun createOrder(amount: Double): Result<RazorpayOrderResponse> {
        return runCatching {
            val response = apiService.createRazorpayOrder(CreateOrderRequest(amount = amount))
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                body.data
            } else {
                throw Exception(body?.message ?: "Failed to create payment order")
            }
        }
    }

    suspend fun verifyPayment(
        paymentId: String,
        orderId: String,
        signature: String
    ): Result<PaymentVerificationResponse> {
        return runCatching {
            val request = PaymentVerificationRequest(
                razorpayPaymentId = paymentId,
                razorpayOrderId = orderId,
                razorpaySignature = signature
            )
            val response = apiService.verifyPayment(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                body.data
            } else {
                throw Exception(body?.message ?: "Failed to verify payment")
            }
        }
    }
}
