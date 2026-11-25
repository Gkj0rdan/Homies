package com.homies.men.data.model

import com.google.gson.annotations.SerializedName

data class ChatUserRef(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String = "",
    val name: String? = null,
    val firstName: String? = null,
    val homiesId: String? = null,
    val status: String? = null
)

data class LastMessageRef(
    val message: String = "",
    val createdAt: String = ""
)

data class ConversationData(
    @SerializedName(value = "id", alternate = ["_id", "convId"])
    val id: String = "",
    val status: String? = null,
    @SerializedName("expert_id")
    val expert: ChatUserRef? = null,
    @SerializedName("user_id")
    val user: ChatUserRef? = null,
    val lastMessage: LastMessageRef? = null,
    val updatedAt: String? = null
) {
    val displayTitle: String
        get() = expert?.name ?: expert?.homiesId ?: user?.firstName ?: user?.homiesId ?: "Homie Chat"

    val isOnline: Boolean
        get() = expert?.status == "online" || user?.status == "online"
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
    val list: List<ExpertUser> = emptyList(),
    val pageMeta: PageMeta? = null
)

data class ChatMessage(
    @SerializedName(value = "_id", alternate = ["id"])
    val id: String = "",
    @SerializedName(value = "convId", alternate = ["conversationId"])
    val conversationId: String = "",
    @SerializedName("sender_id")
    val senderId: String = "",
    @SerializedName("sender_type")
    val senderType: String = "user",
    @SerializedName("sender_details")
    val senderDetails: ChatUserRef? = null,
    @SerializedName("receiver_id")
    val receiverId: String = "",
    @SerializedName("receiver_detail")
    val receiverDetail: ChatUserRef? = null,
    val message: String = "",
    @SerializedName("read_receipt")
    val isRead: Boolean = false,
    val timestamp: String = "",
    val createdAt: String? = null
)
