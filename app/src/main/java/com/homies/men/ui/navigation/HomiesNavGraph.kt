package com.homies.men.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.razorpay.Checkout
import com.homies.men.ui.screens.auth.BasicDetailsScreen
import com.homies.men.ui.screens.auth.FaceVerificationScreen
import com.homies.men.ui.screens.auth.HelpSelectionScreen
import com.homies.men.ui.screens.auth.InterestSelectionScreen
import com.homies.men.ui.screens.auth.LoginScreen
import com.homies.men.ui.screens.auth.RegisterScreen
import com.homies.men.ui.screens.auth.UserIdGeneratedScreen
import com.homies.men.ui.screens.detail.ChatWindowScreen
import com.homies.men.ui.screens.detail.CreatePostScreen
import com.homies.men.ui.screens.detail.CrisisHelpScreen
import com.homies.men.ui.screens.detail.PostDetailsScreen
import com.homies.men.ui.screens.detail.UserProfileScreen
import com.homies.men.ui.screens.main.MainTabScreen
import com.homies.men.ui.screens.onboarding.OnboardingScreen
import com.homies.men.ui.screens.splash.SplashScreen

@Composable
fun HomiesNavGraph(
    startDestination: String = Screen.Splash.route
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(240)) + fadeIn(tween(240))
        },
        exitTransition = {
            fadeOut(tween(180))
        },
        popEnterTransition = {
            fadeIn(tween(200))
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(220)) + fadeOut(tween(200))
        }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigate = { target ->
                    navController.navigate(target) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateRoute = { target ->
                    navController.navigate(target) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateBasicDetails = { navController.navigate(Screen.BasicDetails.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.BasicDetails.route) {
            BasicDetailsScreen(
                onNavigateRoute = { target ->
                    navController.navigate(target) {
                        popUpTo(Screen.BasicDetails.route) { inclusive = true }
                    }
                },
                onFailureLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.FaceVerification.route) {
            FaceVerificationScreen(
                onVerified = {
                    navController.navigate(Screen.HelpSelection.createRoute("Auth")) {
                        popUpTo(Screen.FaceVerification.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.HelpSelection.route,
            arguments = listOf(navArgument("from") { defaultValue = "Auth" })
        ) { backStackEntry ->
            val from = backStackEntry.arguments?.getString("from") ?: "Auth"
            HelpSelectionScreen(
                onContinue = {
                    if (from == "Profile") {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Screen.InterestSelection.createRoute("Auth"))
                    }
                }
            )
        }

        composable(
            route = Screen.InterestSelection.route,
            arguments = listOf(navArgument("from") { defaultValue = "Auth" })
        ) { backStackEntry ->
            val from = backStackEntry.arguments?.getString("from") ?: "Auth"
            InterestSelectionScreen(
                onContinue = {
                    if (from == "Profile") {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Screen.UserIdGenerated.route)
                    }
                },
                onBack = if (navController.previousBackStackEntry != null) {
                    { navController.popBackStack() }
                } else null
            )
        }

        composable(Screen.UserIdGenerated.route) {
            UserIdGeneratedScreen(
                onGetStarted = {
                    navController.navigate(Screen.MainTab.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.MainTab.route) {
            MainTabScreen(
                onCreatePost = { from -> navController.navigate(Screen.CreatePost.createRoute(from)) },
                onPostDetails = { postId -> navController.navigate(Screen.PostDetails.createRoute(postId)) },
                onUserProfile = { userId -> navController.navigate(Screen.UserProfile.createRoute(userId)) },
                onOpenChatWindow = { convId, title, expertId, fromTab ->
                    navController.navigate(Screen.ChatWindow.createRoute(convId, title, expertId, fromTab))
                },
                onOpenCrisisHelp = { navController.navigate(Screen.CrisisHelp.route) },
                onEditHelps = { navController.navigate(Screen.HelpSelection.createRoute("Profile")) },
                onEditInterests = { navController.navigate(Screen.InterestSelection.createRoute("Profile")) },
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenWallet = { navController.navigate(Screen.Wallet.route) },
                onOpenSubscription = { navController.navigate(Screen.Subscription.route) }
            )
        }

        composable(
            route = Screen.ChatWindow.route,
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType },
                navArgument("title") { type = NavType.StringType },
                navArgument("expertId") { defaultValue = "" },
                navArgument("fromTab") { defaultValue = "Conversations" }
            )
        ) { entry ->
            val args = entry.arguments!!
            ChatWindowScreen(
                conversationId = args.getString("conversationId").orEmpty(),
                title = args.getString("title").orEmpty(),
                expertId = args.getString("expertId")?.takeIf { it.isNotBlank() },
                fromTab = args.getString("fromTab") ?: "Conversations",
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CreatePost.route,
            arguments = listOf(navArgument("from") { defaultValue = "HelpList" })
        ) { entry ->
            CreatePostScreen(
                from = entry.arguments?.getString("from") ?: "HelpList",
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.PostDetails.route,
            arguments = listOf(
                navArgument("postId") { type = NavType.StringType },
                navArgument("parentCommentId") { defaultValue = "" }
            )
        ) { entry ->
            val postId = entry.arguments?.getString("postId").orEmpty()
            PostDetailsScreen(
                postId = postId,
                parentCommentId = entry.arguments?.getString("parentCommentId")?.takeIf { it.isNotBlank() },
                onBack = { navController.popBackStack() },
                onOpenReplies = { commentId ->
                    navController.navigate(Screen.PostDetails.createRoute(postId, commentId))
                },
                onUserProfile = { userId ->
                    navController.navigate(Screen.UserProfile.createRoute(userId))
                }
            )
        }

        composable(
            route = Screen.UserProfile.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { entry ->
            UserProfileScreen(
                userId = entry.arguments?.getString("userId").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CrisisHelp.route) {
            CrisisHelpScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Wallet.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val activity = context as? com.homies.men.MainActivity
            val viewModel: com.homies.men.ui.screens.wallet.WalletViewModel = androidx.hilt.navigation.compose.hiltViewModel()

            com.homies.men.ui.screens.wallet.WalletScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onLaunchRazorpay = { order ->
                    activity?.let { act ->
                        act.onPaymentSuccessCallback = { payId, ordId, sig ->
                            viewModel.onPaymentVerified(payId, ordId, sig)
                        }
                        try {
                            val razorpay = Checkout()
                            razorpay.setKeyID(order.keyId?.takeIf { it.isNotBlank() } ?: "rzp_test_HomiesDemoKey")
                            val options = org.json.JSONObject().apply {
                                put("name", "Homies")
                                put("description", "Wallet Top-Up")
                                put("order_id", order.id)
                                put("currency", order.currency)
                                put("amount", order.amount)
                            }
                            razorpay.open(act, options)
                        } catch (_: Exception) {
                            act.toastManager.show("Error launching Razorpay", com.homies.men.ui.components.ToastType.Error)
                        }
                    }
                }
            )
        }

        composable(Screen.Subscription.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val activity = context as? com.homies.men.MainActivity
            val viewModel: com.homies.men.ui.screens.wallet.WalletViewModel = androidx.hilt.navigation.compose.hiltViewModel()

            com.homies.men.ui.screens.subscription.SubscriptionScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onLaunchRazorpay = { order ->
                    activity?.let { act ->
                        act.onPaymentSuccessCallback = { payId, ordId, sig ->
                            viewModel.onPaymentVerified(payId, ordId, sig)
                        }
                        try {
                            val razorpay = Checkout()
                            razorpay.setKeyID(order.keyId?.takeIf { it.isNotBlank() } ?: "rzp_test_HomiesDemoKey")
                            val options = org.json.JSONObject().apply {
                                put("name", "Homies Membership")
                                put("description", "₹249 Monthly Subscription")
                                put("order_id", order.id)
                                put("currency", order.currency)
                                put("amount", order.amount)
                            }
                            razorpay.open(act, options)
                        } catch (_: Exception) {
                            act.toastManager.show("Error launching Razorpay", com.homies.men.ui.components.ToastType.Error)
                        }
                    }
                }
            )
        }
    }
}
