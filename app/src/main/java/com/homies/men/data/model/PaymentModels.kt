package com.homies.men.data.model

import com.google.gson.annotations.SerializedName

data class CreateOrderRequest(
    @SerializedName("amount") val amount: Double,
    @SerializedName("currency") val currency: String = "INR",
    @SerializedName("notes") val notes: Map<String, String>? = null
)

data class RazorpayOrderResponse(
    @SerializedName("id") val id: String,
    @SerializedName("entity") val entity: String = "order",
    @SerializedName("amount") val amount: Long,
    @SerializedName("currency") val currency: String = "INR",
    @SerializedName("status") val status: String
)

data class PaymentVerificationRequest(
    @SerializedName("razorpay_payment_id") val razorpayPaymentId: String,
    @SerializedName("razorpay_order_id") val razorpayOrderId: String,
    @SerializedName("razorpay_signature") val razorpaySignature: String
)

data class PaymentVerificationResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("walletBalance") val walletBalance: Double? = null
)

data class WalletBalanceResponse(
    @SerializedName("userId") val userId: String,
    @SerializedName("balance") val balance: Double,
    @SerializedName("currency") val currency: String = "INR"
)

data class WalletTransaction(
    @SerializedName("id") val id: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("type") val type: String, // "CREDIT" or "DEBIT"
    @SerializedName("description") val description: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("status") val status: String
)

data class WalletHistoryResponse(
    @SerializedName("transactions") val transactions: List<WalletTransaction>,
    @SerializedName("total") val total: Int
)

data class StoryUnlockResponse(
    @SerializedName("storyId") val storyId: String,
    @SerializedName("isUnlocked") val isUnlocked: Boolean,
    @SerializedName("message") val message: String
)
