package com.homies.men.data.model

import com.google.gson.annotations.SerializedName
import com.homies.men.BuildConfig

enum class PostType {
    HELP,
    SOCIAL,
    @SerializedName(value = "STORIES", alternate = ["TRUE_EVENTS"])
    TRUE_EVENTS
}

data class MediaAttachment(
    val type: String = "image",
    @SerializedName(value = "uri", alternate = ["url"])
    val uri: String = "",
    @SerializedName("_id")
    val id: String? = null,
    val aspectRatio: Float? = null,
    val durationSeconds: Int? = null,
    val thumbnailUrl: String? = null
) {
    /**
     * Resolves relative /uploads/... paths or stale *.trycloudflare.com tunnel URLs
     * to the active backend base URL so images & videos always load cleanly.
     */
    val resolvedUri: String
        get() {
            val raw = uri.trim()
            if (raw.isBlank()) return raw
            val base = BuildConfig.SOCKET_BASE_URL.trimEnd('/')
            return when {
                raw.startsWith("/uploads/") -> "$base$raw"
                raw.contains(".trycloudflare.com/uploads/") -> {
                    val pathIdx = raw.indexOf("/uploads/")
                    if (pathIdx >= 0) "$base${raw.substring(pathIdx)}" else raw
                }
                else -> raw
            }
        }
}

data class Post(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String = "",
    val userId: String = "",
    @SerializedName(value = "authorName", alternate = ["name"])
    val authorName: String = "Homie",
    val authorAvatar: String? = null,
    val isAuthorVerified: Boolean = false,
    val isMine: Boolean = false,
    val type: PostType = PostType.HELP,
    val title: String? = null,
    val content: String = "",
    val media: List<MediaAttachment> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val pats: Int = 0,
    val isPatted: Boolean = false,
    val totalComments: Int = 0,
    val isAnonymous: Boolean = false,
    val isPaid: Boolean = false,
    val price: Double = 0.0,
    val locked: Boolean = false,
    @SerializedName(value = "createdAt", alternate = ["postedTime"])
    val createdAt: String = ""
)

data class PostListResponse(
    val posts: List<Post> = emptyList(),
    val page: Int = 1,
    @SerializedName(value = "totalPages", alternate = ["pages"])
    val totalPages: Int = 1
)

data class HashtagsResponse(
    val hashtags: List<String> = emptyList()
)

data class CreatePostRequest(
    val type: String,
    val title: String? = null,
    val content: String,
    val media: List<MediaAttachment> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val isAnonymous: Boolean = false
)

data class UploadedFileDto(
    val url: String? = null,
    val path: String? = null,
    val mimetype: String? = null,
    val mime: String? = null,
    val filename: String? = null
)

data class UploadMultipleResponse(
    val files: List<UploadedFileDto> = emptyList()
)

data class Comment(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val name: String = "Homie",
    val isMine: Boolean = false,
    val content: String = "",
    val parentCommentId: String? = null,
    val pats: Int = 0,
    val isPatted: Boolean = false,
    val repliesCount: Int = 0,
    val postedTime: String = ""
)

data class CommentListResponse(
    val comments: List<Comment> = emptyList(),
    val page: Int = 1,
    val totalPages: Int = 1
)

data class CreateCommentRequest(
    val postId: String,
    val content: String,
    val parentCommentId: String? = null
)

data class ToggleLikeResponse(
    val liked: Boolean = false,
    val pats: Int = 0
)
