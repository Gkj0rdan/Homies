package com.homies.men.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val code: String? = null,
    val data: T? = null
)

data class UserData(
    val user: User,
    val token: String
)

data class User(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String = "",
    @SerializedName(value = "firstName", alternate = ["name"])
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
    val profileImage: String? = null,
    val role: String = "user",
    val helps: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
    val isImageVerified: Boolean = false,
    val isVoiceVerified: Boolean = false,
    val isProfileVerified: Boolean = false,
    val homieId: String? = null
)

data class GoogleProfileCache(
    val email: String,
    val firstName: String,
    val idToken: String? = null
)

data class LoginRequest(
    val idToken: String
) {
    companion object {
        fun forDevEmail(email: String) = LoginRequest(idToken = "dev:${email.trim().lowercase()}")
    }
}

data class RegisterRequest(
    val idToken: String,
    val firstName: String,
    val dob: String? = null,
    val city: String,
    val state: String,
    val country: String,
    val mobileNumber: String,
    val profession: String,
    val workTiming: String? = null,
    val typeOfWork: String
)

data class UpdateProfileRequest(
    val firstName: String? = null,
    val dob: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
    val mobileNumber: String? = null,
    val profession: String? = null,
    val workTiming: String? = null,
    val typeOfWork: String? = null,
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
    @SerializedName(value = "firstName", alternate = ["name"])
    val name: String = "",
    val email: String? = null,
    val photo: String? = null,
    val qualifications: List<String> = emptyList(),
    val experience: String? = null,
    val bio: String? = null,
    val fee: Double = 0.0,
    val feePaise: Long = 0L,
    val includedInMembership: Boolean = false,
    val homiesId: String? = null,
    @SerializedName(value = "availability", alternate = ["status"])
    val status: String = "offline",
    val profession: String? = null,
    val helps: List<String> = emptyList()
) {
    val isOnline: Boolean get() = status.equals("online", ignoreCase = true)
}
