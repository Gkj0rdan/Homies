package com.homies.men.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.homies.men.R
import com.homies.men.data.model.PostType
import com.homies.men.ui.theme.HomiesBlackInner
import com.homies.men.ui.theme.HomiesBlackSurface
import com.homies.men.ui.theme.HomiesBorderRing
import com.homies.men.ui.theme.HomiesGray2
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesSurfaceGray
import com.homies.men.ui.theme.HomiesWhite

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
            DashboardTab.Social -> FeedTabScreen(
                title = "Social",
                postType = PostType.SOCIAL,
                showCreatePost = true,
                onCreatePost = { onCreatePost("Social") },
                onPostClick = onPostDetails,
                onUserProfileClick = onUserProfile,
                onChargeWallet = onOpenWallet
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
                color = HomiesBlackSurface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(65.dp + navBottomPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = navBottomPadding)
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TabIcon(
                        activeDrawableRes = R.drawable.ic_tab_group,
                        inactiveDrawableRes = R.drawable.ic_tab_group_inactive,
                        selected = activeTab == DashboardTab.Social,
                        onClick = { activeTab = DashboardTab.Social }
                    )
                    TabIcon(
                        activeDrawableRes = R.drawable.ic_tab_book,
                        inactiveDrawableRes = R.drawable.ic_tab_book_inactive,
                        selected = activeTab == DashboardTab.Stories,
                        onClick = { activeTab = DashboardTab.Stories }
                    )

                    // Spacer placeholder for elevated center floating button
                    Spacer(modifier = Modifier.size(56.dp))

                    TabIcon(
                        activeDrawableRes = R.drawable.ic_tab_user,
                        inactiveDrawableRes = R.drawable.ic_tab_user_inactive,
                        selected = activeTab == DashboardTab.Profile,
                        onClick = { activeTab = DashboardTab.Profile }
                    )
                    TabIcon(
                        activeDrawableRes = R.drawable.ic_tab_chat,
                        inactiveDrawableRes = R.drawable.ic_tab_chat_inactive,
                        selected = activeTab == DashboardTab.ExpertPanel,
                        onClick = { activeTab = DashboardTab.ExpertPanel }
                    )
                }
            }

            // 2. Elevated Center Floating Button (Always on Top)
            Surface(
                shape = CircleShape,
                color = HomiesBlackInner,
                shadowElevation = 16.dp,
                border = androidx.compose.foundation.BorderStroke(3.dp, HomiesBorderRing),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-20).dp)
                    .size(66.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activeTab = DashboardTab.HelpList
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val isHelpSelected = activeTab == DashboardTab.HelpList
                    Icon(
                        painter = painterResource(
                            id = if (isHelpSelected) R.drawable.ic_tab_hands else R.drawable.ic_tab_hands_inactive
                        ),
                        contentDescription = "Seek Help",
                        tint = if (isHelpSelected) HomiesPrimary else Color.Unspecified,
                        modifier = Modifier.size(if (isHelpSelected) 32.dp else 24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabIcon(
    activeDrawableRes: Int,
    inactiveDrawableRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Icon(
        painter = painterResource(id = if (selected) activeDrawableRes else inactiveDrawableRes),
        contentDescription = null,
        tint = if (selected) HomiesPrimary else Color.Unspecified,
        modifier = Modifier
            .size(if (selected) 30.dp else 24.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    )
}
