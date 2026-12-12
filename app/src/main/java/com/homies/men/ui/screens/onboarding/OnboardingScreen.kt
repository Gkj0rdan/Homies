package com.homies.men.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homies.men.R
import com.homies.men.data.local.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private val OnboardingBg = Color(0xFF040C1A)
private val OnboardingDotActive = Color(0xFF1AA7EC)
private val OnboardingDotInactive = Color(0xFF334E68)
private val OnboardingCtaStart = Color(0xFF28B5F4)
private val OnboardingCtaEnd = Color(0xFF0B84E8)

data class OnboardingPageData(
    @DrawableRes val imageRes: Int,
    val contentDescription: String
)

private val onboardingPages = listOf(
    OnboardingPageData(
        imageRes = R.drawable.onboarding_welcome,
        contentDescription = "A safe space for men. Talk, share, get support and be part of a community that understands."
    ),
    OnboardingPageData(
        imageRes = R.drawable.onboarding_share,
        contentDescription = "Share what's on your mind. Talk about life, relationships, work, stress or anything without judgment."
    ),
    OnboardingPageData(
        imageRes = R.drawable.onboarding_support,
        contentDescription = "Get the right support. Connect with verified experts like psychologists, lawyers, financial advisors and more."
    )
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val tokenManager: TokenManager
) : ViewModel() {

    var isCompleting by mutableStateOf(false)
        private set

    fun completeOnboarding(onComplete: () -> Unit) {
        if (isCompleting) return
        isCompleting = true
        viewModelScope.launch {
            tokenManager.setOnboardingCompleted(true)
            onComplete()
        }
    }
}

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnboardingBg)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val pageData = onboardingPages[page]
            Image(
                painter = painterResource(id = pageData.imageRes),
                contentDescription = pageData.contentDescription,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top-right Skip action
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 8.dp, end = 12.dp)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    enabled = !viewModel.isCompleting,
                    role = Role.Button,
                    onClickLabel = "Skip onboarding"
                ) {
                    viewModel.completeOnboarding(onFinished)
                }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Skip",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Bottom controls overlaid directly inside the image's reserved bottom space
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pagination indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics {
                    contentDescription = "Page ${pagerState.currentPage + 1} of ${onboardingPages.size}"
                }
            ) {
                repeat(onboardingPages.size) { index ->
                    val isActive = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(if (isActive) 9.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (isActive) OnboardingDotActive else OnboardingDotInactive)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val isLastPage = pagerState.currentPage == onboardingPages.lastIndex
            val ctaLabel = if (isLastPage) "Get Started" else "Next"

            HomiesGradientCtaButton(
                text = ctaLabel,
                enabled = !viewModel.isCompleting,
                onClick = {
                    if (isLastPage) {
                        viewModel.completeOnboarding(onFinished)
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun HomiesGradientCtaButton(
    text: String,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = if (enabled) {
        Brush.horizontalGradient(listOf(OnboardingCtaStart, OnboardingCtaEnd))
    } else {
        Brush.horizontalGradient(
            listOf(
                OnboardingCtaStart.copy(alpha = 0.45f),
                OnboardingCtaEnd.copy(alpha = 0.45f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .background(gradient)
            .clickable(
                enabled = enabled && !isLoading,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
