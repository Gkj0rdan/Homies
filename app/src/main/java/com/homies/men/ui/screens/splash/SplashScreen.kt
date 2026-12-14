package com.homies.men.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.homies.men.R
import com.homies.men.data.local.TokenManager
import com.homies.men.data.remote.SocketManager
import com.homies.men.ui.components.HomiesBrandMark
import com.homies.men.ui.navigation.resolveStartupRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private val StartupBackground = Color(0xFF02060E)

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val socketManager: SocketManager
) : ViewModel() {

    private val _startRoute = MutableStateFlow<String?>(null)
    val startRoute: StateFlow<String?> = _startRoute.asStateFlow()

    suspend fun resolveStartRoute(): String {
        val token = tokenManager.getToken()
        val user = tokenManager.getUser()
        val isOnboardingCompleted = tokenManager.isOnboardingCompleted()
        if (!token.isNullOrBlank() && user != null) {
            socketManager.connect(token)
        }
        val route = resolveStartupRoute(
            token = token,
            user = user,
            isOnboardingCompleted = isOnboardingCompleted
        )
        _startRoute.value = route
        return route
    }
}

@Composable
fun SplashScreen(
    onNavigate: (String) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val bgAlpha = remember { Animatable(0f) }
    val bgScale = remember { Animatable(1.06f) }
    val brandAlpha = remember { Animatable(0f) }
    val brandOffsetY = remember { Animatable(24f) }
    val taglineAlpha = remember { Animatable(0f) }
    val taglineOffsetY = remember { Animatable(18f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        val routeDeferred = async { viewModel.resolveStartRoute() }

        // 0. Subtle cinematic background fade-in + slow settle zoom
        launch {
            bgAlpha.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }
        launch {
            bgScale.animateTo(1f, animationSpec = tween(2600, easing = FastOutSlowInEasing))
        }

        // 1. Animate vector HOMIES brand mark in
        delay(300L)
        launch {
            brandAlpha.animateTo(1f, animationSpec = tween(850, easing = FastOutSlowInEasing))
        }
        brandOffsetY.animateTo(0f, animationSpec = tween(850, easing = FastOutSlowInEasing))

        // 2. Animate bottom editorial tagline & subtitle in
        delay(200L)
        launch {
            taglineAlpha.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }
        taglineOffsetY.animateTo(0f, animationSpec = tween(800, easing = FastOutSlowInEasing))

        // 3. Hold so the user can read the full splash screen comfortably
        delay(1800L)

        // 4. Smooth fade out
        screenAlpha.animateTo(0f, animationSpec = tween(450, easing = FastOutSlowInEasing))
        onNavigate(routeDeferred.await())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StartupBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(screenAlpha.value)
        ) {
            Image(
                painter = painterResource(id = R.drawable.splash_background),
                contentDescription = "Homies splash screen",
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(bgScale.value)
                    .alpha(bgAlpha.value)
            )

            // Top Brand Lockup (Exact Homies icon + HOMIES® + Men Ki Baat — clean & uncluttered)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 56.dp, start = 28.dp, end = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomiesBrandMark(
                    emblemSize = 76.dp,
                    titleFontSize = 44.sp,
                    regFontSize = 15.sp,
                    subtitleFontSize = 16.sp,
                    dividerWidth = 46.dp,
                    modifier = Modifier
                        .offset(y = brandOffsetY.value.dp)
                        .alpha(brandAlpha.value)
                )
            }

            // Bottom Editorial Tagline (Template 3 — compact, left-aligned over obsidian foreground)
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 28.dp, end = 28.dp, bottom = 44.dp)
                    .offset(y = taglineOffsetY.value.dp)
                    .alpha(taglineAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1AA7EC))
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) {
                            append("A safe space\n")
                        }
                        withStyle(SpanStyle(color = Color(0xFF1AA7EC))) {
                            append("for men.")
                        }
                    },
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Talk, share, and find real support.",
                    color = Color(0xFFB8C9DC),
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}
