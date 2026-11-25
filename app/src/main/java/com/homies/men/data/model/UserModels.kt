package com.homies.men.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

data class UserData(
    val user: User,
    val token: String
)

data class User(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val dob: String? = null,
    val ageBracket: String? = null,
    val country: String? = null,
    val state: String? = null,
    val city: String? = null,
    val mobileNumber: String? = null,
    val profession: String? = null,
    val workTiming: String? = null,
    val typeOfWork: String? = null,
    val helps: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
    val isImageVerified: Boolean = false,
    val isVoiceVerified: Boolean = false,
    val isProfileVerified: Boolean = false,
    val homieId: String? = null
)

data class GoogleProfileCache(
    val email: String,
    val firstName: String
)

data class LoginRequest(
    val email: String,
    val platform: String = "google"
)

data class RegisterRequest(
    val email: String,
    val platform: String = "google",
    val firstName: String,
    val dob: String = "2008-03-11T06:35:00.000Z",
    val city: String,
    val state: String,
    val country: String,
    val mobileNumber: String,
    val profession: String,
    val workTiming: String,
    val typeOfWork: String
)

data class UpdateProfileRequest(
    val id: String,
    val helps: List<String>? = null,
    val interests: List<String>? = null
)

data class VerificationResult(
    @SerializedName("faces_detected")
    val facesDetected: Int = 0,
    val confidence: Double = 0.0,
    val gender: String? = null,
    val verified: Boolean = false,
    val message: String? = null
)

data class UpdateVerificationRequest(
    val id: String,
    val isImageVerified: Boolean = true,
    val isVoiceVerified: Boolean = false
)

data class HelpItem(
    val id: String = "",
    val help: String = ""
)

data class HelpsResponse(
    val helps: List<HelpItem> = emptyList()
)

data class InterestItem(
    val id: String = "",
    val interest: String = ""
)

data class InterestsResponse(
    val interests: List<InterestItem> = emptyList()
)

data class ExpertUser(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String = "",
    val name: String = "",
    val email: String? = null,
    val homiesId: String? = null,
    val status: String = "offline",
    val profession: String? = null,
    val helps: List<String> = emptyList()
) {
    val isOnline: Boolean get() = status.equals("online", ignoreCase = true)
}
