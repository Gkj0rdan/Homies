package com.homies.men.ui.navigation

import android.net.Uri
import com.homies.men.data.model.User

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object BasicDetails : Screen("basic_details")
    data object FaceVerification : Screen("face_verification")

    data object HelpSelection : Screen("help_selection?from={from}") {
        fun createRoute(from: String = "Auth") = "help_selection?from=$from"
    }

    data object InterestSelection : Screen("interest_selection?from={from}") {
        fun createRoute(from: String = "Auth") = "interest_selection?from=$from"
    }

    data object UserIdGenerated : Screen("user_id_generated")

    // Main Tabs
    data object MainTab : Screen("main_tab")
    data object Social : Screen("social")
    data object TrueEvents : Screen("true_events")
    data object HelpList : Screen("help_list")
    data object Profile : Screen("profile")
    data object Chat : Screen("chat")

    // Details
    data object ChatWindow : Screen("chat_window/{conversationId}/{title}?expertId={expertId}&fromTab={fromTab}") {
        fun createRoute(
            conversationId: String,
            title: String,
            expertId: String? = null,
            fromTab: String = "Conversations"
        ) = "chat_window/${Uri.encode(conversationId)}/${Uri.encode(title)}?expertId=${Uri.encode(expertId.orEmpty())}&fromTab=${Uri.encode(fromTab)}"
    }

    data object CreatePost : Screen("create_post?from={from}") {
        fun createRoute(from: String = "HelpList") = "create_post?from=$from"
    }

    data object PostDetails : Screen("post_details/{postId}?parentCommentId={parentCommentId}") {
        fun createRoute(postId: String, parentCommentId: String? = null) =
            "post_details/${Uri.encode(postId)}?parentCommentId=${Uri.encode(parentCommentId.orEmpty())}"
    }

    data object UserProfile : Screen("user_profile/{userId}") {
        fun createRoute(userId: String) = "user_profile/${Uri.encode(userId)}"
    }

    data object CrisisHelp : Screen("crisis_help")
    data object Wallet : Screen("wallet")
    data object Subscription : Screen("subscription")
}

fun evaluateAuthRoute(user: User): String {
    return when {
        !user.isImageVerified -> Screen.FaceVerification.route
        user.helps.isEmpty() -> Screen.HelpSelection.createRoute("Auth")
        user.interests.isEmpty() -> Screen.InterestSelection.createRoute("Auth")
        else -> Screen.MainTab.route
    }
}

/**
 * Pure startup route resolver that decouples onboarding completion from authentication status:
 * - Authenticated user (including upgrading users): routes directly to their profile setup or Dashboard.
 * - Unauthenticated user who completed onboarding (including after logout): routes to Login.
 * - Unauthenticated user on first launch (onboarding incomplete): routes to Onboarding.
 */
fun resolveStartupRoute(
    token: String?,
    user: User?,
    isOnboardingCompleted: Boolean
): String {
    return when {
        !token.isNullOrBlank() && user != null -> evaluateAuthRoute(user)
        isOnboardingCompleted -> Screen.Login.route
        else -> Screen.Onboarding.route
    }
}
