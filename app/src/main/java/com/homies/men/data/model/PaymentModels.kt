package com.homies.men.data.model

import com.google.gson.annotations.SerializedName

data class CreateOrderRequest(
    @SerializedName("amount") val amount: Int
)

data class RazorpayOrderResponse(
    @SerializedName("paymentId") val paymentId: String? = null,
    @SerializedName(value = "orderId", alternate = ["id"]) val id: String,
    @SerializedName("amount") val amount: Long,
    @SerializedName("currency") val currency: String = "INR",
    @SerializedName("keyId") val keyId: String? = null,
    @SerializedName("status") val status: String = "created"
)

data class PaymentVerificationRequest(
    @SerializedName("razorpay_payment_id") val razorpayPaymentId: String,
    @SerializedName("razorpay_order_id") val razorpayOrderId: String,
    @SerializedName("razorpay_signature") val razorpaySignature: String
)

data class PaymentFailureRequest(
    @SerializedName("razorpay_order_id") val razorpayOrderId: String,
    @SerializedName("reason") val reason: String? = null
)

data class PaymentVerificationResponse(
    @SerializedName("status") val status: String = "paid",
    @SerializedName("credited") val credited: Boolean = false,
    @SerializedName(value = "balance", alternate = ["walletBalance"]) val walletBalance: Double? = null,
    @SerializedName("balancePaise") val balancePaise: Long? = null,
    @SerializedName("message") val message: String? = null
)

data class WalletBalanceResponse(
    @SerializedName("balance") val balance: Double = 0.0,
    @SerializedName("balancePaise") val balancePaise: Long = 0L,
    @SerializedName("currency") val currency: String = "INR"
)

data class WalletTransaction(
    @SerializedName("id") val id: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("balanceAfter") val balanceAfter: Double? = null,
    @SerializedName("type") val type: String, // "credit" or "debit"
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("description") val description: String = "",
    @SerializedName("createdAt") val createdAt: String = "",
    @SerializedName("status") val status: String = "SUCCESS"
)

data class WalletHistoryResponse(
    @SerializedName("transactions") val transactions: List<WalletTransaction> = emptyList(),
    @SerializedName("page") val page: Int = 1,
    @SerializedName("limit") val limit: Int = 20,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("hasMore") val hasMore: Boolean = false
)

data class StoryUnlockResponse(
    @SerializedName(value = "unlocked", alternate = ["isUnlocked"]) val isUnlocked: Boolean = false,
    @SerializedName("alreadyUnlocked") val alreadyUnlocked: Boolean = false,
    @SerializedName("balance") val balance: Double? = null,
    @SerializedName("storyId") val storyId: String? = null,
    @SerializedName("message") val message: String? = null
)
