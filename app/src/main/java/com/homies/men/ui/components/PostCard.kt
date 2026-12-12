package com.homies.men.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.homies.men.data.model.Post
import com.homies.men.ui.theme.HomiesCardBackground
import com.homies.men.ui.theme.HomiesGray1
import com.homies.men.ui.theme.HomiesGray2
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesPrimaryDark
import com.homies.men.ui.theme.HomiesTagBorder
import com.homies.men.ui.theme.HomiesTagText
import com.homies.men.ui.theme.HomiesWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostCard(
    post: Post,
    isActive: Boolean,
    onProfileClick: () -> Unit,
    onCommentClick: () -> Unit,
    onPatClick: () -> Unit,
    onUnlockClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val initials = post.authorName.trim().take(2).uppercase().ifBlank { "HO" }

    Surface(
        color = HomiesCardBackground,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, HomiesTagBorder),
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (post.locked && onUnlockClick != null) {
                    onUnlockClick()
                } else {
                    onCommentClick()
                }
            }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onProfileClick)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(HomiesPrimaryDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = HomiesPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = post.authorName,
                        color = HomiesWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    if (post.createdAt.isNotBlank()) {
                        Text(
                            text = post.createdAt.take(10),
                            color = HomiesGray2,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Content
            if (!post.title.isNullOrBlank()) {
                Text(
                    text = post.title,
                    color = HomiesWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (post.content.isNotBlank()) {
                Column {
                    Text(
                        text = post.content,
                        color = HomiesWhite,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!post.locked && post.content.length > 100) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isExpanded) "Show Less" else "Show More",
                            color = HomiesPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { isExpanded = !isExpanded }
                        )
                    }
                }
            }

            if (post.locked && onUnlockClick != null) {
                Surface(
                    color = HomiesPrimaryDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HomiesPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onUnlockClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = HomiesPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Unlock Full Story • ₹${post.price.toInt()}",
                            color = HomiesWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Hashtags
            if (post.hashtags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    post.hashtags.forEach { tag ->
                        val formatted = if (tag.startsWith("#")) tag else "#$tag"
                        Text(
                            text = formatted,
                            color = HomiesTagText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Media Carousel
            if (post.media.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { post.media.size })
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) { index ->
                        val item = post.media[index]
                        if (item.type.startsWith("video", ignoreCase = true)) {
                            FeedVideoPlayer(
                                videoUrl = item.resolvedUri,
                                isPlaying = isActive && pagerState.currentPage == index,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AsyncImage(
                                model = item.resolvedUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    if (post.media.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(post.media.size) { index ->
                                val selected = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(width = if (selected) 16.dp else 6.dp, height = 6.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) HomiesPrimary else HomiesGray1)
                                )
                            }
                        }
                    }
                }
            }

            // Interaction Footer
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPatClick()
                    }
                ) {
                    Icon(
                        imageVector = if (post.isPatted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Pat",
                        tint = if (post.isPatted) HomiesPrimary else HomiesGray2,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${post.pats} Pats",
                        color = if (post.isPatted) HomiesPrimary else HomiesGray2,
                        fontSize = 13.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.clickable(onClick = onCommentClick)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = HomiesGray2,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${post.totalComments} Comments",
                        color = HomiesGray2,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
