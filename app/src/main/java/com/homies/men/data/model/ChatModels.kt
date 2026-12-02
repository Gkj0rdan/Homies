package com.homies.men.data.model

import com.google.gson.annotations.SerializedName

data class ChatUserRef(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String = "",
    val name: String? = null,
    val firstName: String? = null,
    val role: String? = null,
    val photo: String? = null,
    val homiesId: String? = null,
    @SerializedName(value = "availability", alternate = ["status"])
    val status: String? = null
)

data class ConversationData(
    @SerializedName(value = "id", alternate = ["_id", "convId"])
    val id: String = "",
    val consultationId: String? = null,
    val status: String? = null,
    val other: ChatUserRef? = null,
    @SerializedName("expert_id")
    val expert: ChatUserRef? = null,
    @SerializedName("user_id")
    val user: ChatUserRef? = null,
    val lastMessage: String? = null,
    val lastMessageAt: String? = null,
    val updatedAt: String? = null
) {
    val participant: ChatUserRef?
        get() = other ?: expert ?: user

    val displayTitle: String
        get() = other?.firstName
            ?: other?.name
            ?: expert?.name
            ?: expert?.firstName
            ?: expert?.homiesId
            ?: user?.firstName
            ?: user?.name
            ?: user?.homiesId
            ?: "Homie Chat"

    val isOnline: Boolean
        get() = other?.status.equals("online", ignoreCase = true) ||
            expert?.status.equals("online", ignoreCase = true) ||
            user?.status.equals("online", ignoreCase = true)

    val isClosed: Boolean
        get() = status.equals("closed", ignoreCase = true) || status.equals("completed", ignoreCase = true)
}

data class ConversationListResponse(
    val conversations: List<ConversationData> = emptyList(),
    val currentPage: Int = 1,
    val totalPages: Int = 1
)

data class PageMeta(
    val page: Int = 1,
    val pages: Int = 1
)

data class ExpertListResponse(
    @SerializedName(value = "experts", alternate = ["list"])
    val list: List<ExpertUser> = emptyList(),
    val page: Int = 1,
    val limit: Int = 10,
    val total: Int = 0,
    val hasMore: Boolean = false,
    val pageMeta: PageMeta? = null
) {
    val resolvedTotalPages: Int
        get() = pageMeta?.pages ?: if (limit > 0 && total > 0) ((total + limit - 1) / limit) else if (hasMore) page + 1 else page
}

data class ChatMessage(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String = "",
    @SerializedName(value = "conversationId", alternate = ["convId"])
    val conversationId: String = "",
    @SerializedName(value = "senderId", alternate = ["sender_id"])
    val senderId: String = "",
    @SerializedName("sender_type")
    val senderType: String = "user",
    @SerializedName("sender_details")
    val senderDetails: ChatUserRef? = null,
    @SerializedName("receiver_id")
    val receiverId: String = "",
    @SerializedName("receiver_detail")
    val receiverDetail: ChatUserRef? = null,
    @SerializedName(value = "text", alternate = ["message"])
    val message: String = "",
    @SerializedName("read_receipt")
    val isRead: Boolean = false,
    val timestamp: String = "",
    val createdAt: String? = null
)

data class MessagesListResponse(
    val messages: List<ChatMessage> = emptyList(),
    val hasMore: Boolean = false
)

data class SendMessageRequest(
    val text: String
)

data class StartConsultationRequest(
    val expertId: String
)

data class ConsultationDto(
    val id: String = "",
    val userId: String = "",
    val expertId: String = "",
    val conversationId: String = "",
    val fee: Double = 0.0,
    val paidBy: String = "wallet",
    val status: String = "active",
    val startedAt: String? = null,
    val completedAt: String? = null
)

data class StartConsultationResponse(
    val consultation: ConsultationDto,
    val alreadyActive: Boolean = false,
    val balance: Double? = null
)

data class VerifyConsultationResponse(
    val consultation: ConsultationDto? = null,
    val processing: Boolean = false,
    val alreadyProcessed: Boolean = false
)
