package com.homies.men.ui.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homies.men.R
import com.homies.men.data.model.PostType
import com.homies.men.ui.screens.social.SocialScreen
import com.homies.men.ui.theme.HomiesBlackSurface
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesSurfaceGray
import com.homies.men.ui.theme.HomiesWhite

private val BottomNavSurface = Color(0xFF0A1426)
private val BottomNavBorder = Color(0xFF1A2E4C)
private val BottomNavInactive = Color(0xFFD0DCEB)
private val CenterFabGradientStart = Color(0xFF28B5F4)
private val CenterFabGradientEnd = Color(0xFF0B84E8)

private enum class DashboardTab {
    Social,
    Stories,
    HelpList,
    Profile,
    ExpertPanel
}

@Composable
fun MainTabScreen(
    onCreatePost: (String) -> Unit,
    onPostDetails: (String) -> Unit,
    onUserProfile: (String) -> Unit,
    onOpenChatWindow: (conversationId: String, title: String, expertId: String?, fromTab: String) -> Unit,
    onOpenCrisisHelp: () -> Unit,
    onEditHelps: () -> Unit,
    onEditInterests: () -> Unit,
    onLoggedOut: () -> Unit,
    onOpenWallet: () -> Unit = {},
    onOpenSubscription: () -> Unit = {}
) {
    var activeTab by rememberSaveable { mutableStateOf(DashboardTab.HelpList) }
    var expertPanelSubTab by rememberSaveable { mutableStateOf(0) } // 0 = Experts, 1 = Groups
    val haptic = LocalHapticFeedback.current
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize()) {
        when (activeTab) {
            DashboardTab.Social -> SocialScreen(
                onCreatePost = { onCreatePost("Social") },
                onPostClick = onPostDetails,
                onUserProfileClick = onUserProfile,
                onOpenMyProfile = { activeTab = DashboardTab.Profile },
                onLogoClick = { activeTab = DashboardTab.HelpList }
            )
            DashboardTab.Stories -> FeedTabScreen(
                title = "Stories",
                postType = PostType.TRUE_EVENTS,
                showCreatePost = false,
                onCreatePost = { onCreatePost("Stories") },
                onPostClick = onPostDetails,
                onUserProfileClick = onUserProfile,
                onChargeWallet = onOpenWallet
            )
            DashboardTab.HelpList -> FeedTabScreen(
                title = "Let us know what you feel",
                postType = PostType.HELP,
                showCreatePost = true,
                onCreatePost = { onCreatePost("HelpList") },
                onPostClick = onPostDetails,
                onUserProfileClick = onUserProfile,
                onChargeWallet = onOpenWallet
            )
            DashboardTab.Profile -> ProfileScreen(
                onOpenCrisisHelp = onOpenCrisisHelp,
                onEditHelps = onEditHelps,
                onEditInterests = onEditInterests,
                onLoggedOut = onLoggedOut,
                onOpenWallet = onOpenWallet,
                onOpenSubscription = onOpenSubscription
            )
            DashboardTab.ExpertPanel -> {
                androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxSize()) {
                    // Expert Panel Sub-Tab Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HomiesBlackSurface)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = if (expertPanelSubTab == 0) HomiesPrimary else HomiesSurfaceGray,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { expertPanelSubTab = 0 }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                androidx.compose.material3.Text(
                                    text = "Experts",
                                    color = HomiesWhite,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            color = if (expertPanelSubTab == 1) HomiesPrimary else HomiesSurfaceGray,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { expertPanelSubTab = 1 }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                androidx.compose.material3.Text(
                                    text = "Live Groups",
                                    color = HomiesWhite,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (expertPanelSubTab == 0) {
                        ChatListScreen(onOpenConversation = onOpenChatWindow)
                    } else {
                        com.homies.men.ui.screens.groups.GroupsScreen(
                            onJoinGroup = { room ->
                                onOpenChatWindow(room.id, room.title, null, "Groups")
                            }
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            // 1. Bottom Surface Panel
            Surface(
                color = BottomNavSurface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                border = BorderStroke(1.dp, BottomNavBorder),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp + navBottomPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = navBottomPadding)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomTabItem(
                        label = "Social",
                        activeDrawableRes = R.drawable.ic_tab_group,
                        inactiveDrawableRes = R.drawable.ic_tab_group_inactive,
                        selected = activeTab == DashboardTab.Social,
                        onClick = { activeTab = DashboardTab.Social },
                        modifier = Modifier.weight(1f)
                    )
                    BottomTabItem(
                        label = "Stories",
                        activeDrawableRes = R.drawable.ic_tab_book,
                        inactiveDrawableRes = R.drawable.ic_tab_book_inactive,
                        selected = activeTab == DashboardTab.Stories,
                        onClick = { activeTab = DashboardTab.Stories },
                        modifier = Modifier.weight(1f)
                    )

                    // Center label slot below the raised Seek Help circle
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeTab = DashboardTab.HelpList
                            }
                            .padding(bottom = 10.dp)
                    ) {
                        Text(
                            text = "Seek Help",
                            color = if (activeTab == DashboardTab.HelpList) HomiesPrimary else BottomNavInactive,
                            fontSize = 11.sp,
                            fontWeight = if (activeTab == DashboardTab.HelpList) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    BottomTabItem(
                        label = "Experts",
                        activeDrawableRes = R.drawable.ic_tab_user,
                        inactiveDrawableRes = R.drawable.ic_tab_user_inactive,
                        selected = activeTab == DashboardTab.ExpertPanel,
                        onClick = { activeTab = DashboardTab.ExpertPanel },
                        modifier = Modifier.weight(1f)
                    )
                    BottomTabItem(
                        label = "Profile",
                        activeDrawableRes = R.drawable.ic_tab_chat,
                        inactiveDrawableRes = R.drawable.ic_tab_chat_inactive,
                        selected = activeTab == DashboardTab.Profile,
                        onClick = { activeTab = DashboardTab.Profile },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2. Elevated Center Glowing Blue Button (Seek Help)
            val isHelpSelected = activeTab == DashboardTab.HelpList
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-22).dp)
                    .size(62.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = CenterFabGradientStart,
                        spotColor = CenterFabGradientStart
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CenterFabGradientStart, CenterFabGradientEnd)
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activeTab = DashboardTab.HelpList
                    }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_tab_hands),
                    contentDescription = "Seek Help",
                    tint = HomiesWhite,
                    modifier = Modifier.size(if (isHelpSelected) 30.dp else 28.dp)
                )
            }
        }
    }
}

@Composable
private fun BottomTabItem(
    label: String,
    activeDrawableRes: Int,
    inactiveDrawableRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) HomiesPrimary else BottomNavInactive
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(top = 8.dp, bottom = 10.dp)
    ) {
        Icon(
            painter = painterResource(id = if (selected) activeDrawableRes else inactiveDrawableRes),
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
