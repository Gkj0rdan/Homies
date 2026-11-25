package com.homies.men.ui.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.homies.men.R
import com.homies.men.data.local.TokenManager
import com.homies.men.data.remote.SocketManager
import com.homies.men.ui.navigation.Screen
import com.homies.men.ui.navigation.evaluateAuthRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val socketManager: SocketManager
) : ViewModel() {

    suspend fun resolveStartRoute(): String {
        val token = tokenManager.getToken()
        val user = tokenManager.getUser()
        return if (!token.isNullOrBlank() && user != null) {
            socketManager.connect(token)
            evaluateAuthRoute(user)
        } else {
            Screen.Login.route
        }
    }
}

@Composable
fun SplashScreen(
    onNavigate: (String) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.homies))
    val lottieAnimatable = rememberLottieAnimatable()

    // Play single Lottie animation from start to 100% completion, then navigate
    LaunchedEffect(composition) {
        val comp = composition ?: return@LaunchedEffect
        lottieAnimatable.animate(
            composition = comp,
            iterations = 1,
            speed = 1.2f
        )
        val route = viewModel.resolveStartRoute()
        onNavigate(route)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)),
        contentAlignment = Alignment.Center
    ) {
        if (composition != null) {
            LottieAnimation(
                composition = composition,
                progress = { lottieAnimatable.progress },
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
