package com.homies.men.ui.components

import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.homies.men.R
import com.homies.men.ui.theme.HomiesElectricBlue
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun FeedVideoPlayer(
    videoUrl: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    initialAspectRatio: Float? = null,
    durationHintSeconds: Int? = null,
    showFullControls: Boolean = true,
    topOverlayPadding: Dp = 0.dp
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var detectedAspectRatio by remember(videoUrl) {
        mutableFloatStateOf((initialAspectRatio ?: (16f / 9f)).coerceIn(0.8f, 2.2f))
    }
    var isCurrentlyPlaying by remember(videoUrl) { mutableStateOf(false) }
    var isBuffering by remember(videoUrl) { mutableStateOf(false) }
    var isMuted by remember(videoUrl) { mutableStateOf(true) } // Never autoplay with sound
    var captionsEnabled by remember(videoUrl) { mutableStateOf(false) }
    var isFullscreen by remember(videoUrl) { mutableStateOf(false) }
    var userPaused by remember(videoUrl) { mutableStateOf(false) }
    var positionMs by remember(videoUrl) { mutableLongStateOf(0L) }
    var durationMs by remember(videoUrl) { mutableLongStateOf((durationHintSeconds ?: 0) * 1000L) }

    val exoPlayer = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f // Muted by default
            prepare()
        }
    }

    // Listen to playback state & video dimensions
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    val natural = videoSize.width.toFloat() / videoSize.height.toFloat()
                    // Adaptive framing: portrait down to 4:5 (0.8f), square (1:1), landscape up to 2.2:1
                    detectedAspectRatio = natural.coerceIn(0.8f, 2.2f)
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isCurrentlyPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (exoPlayer.duration > 0L) {
                    durationMs = exoPlayer.duration
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Pause when app goes into background
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Pause when scrolled out of view; resume only if user didn't manually pause
    LaunchedEffect(isPlaying, userPaused) {
        if (!isPlaying && !isFullscreen) {
            exoPlayer.pause()
        } else if (isPlaying && !userPaused) {
            exoPlayer.volume = if (isMuted) 0f else 1f
            exoPlayer.play()
        }
    }

    // Poll current playback position while playing
    LaunchedEffect(isCurrentlyPlaying, exoPlayer) {
        while (isCurrentlyPlaying) {
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            if (exoPlayer.duration > 0L) {
                durationMs = exoPlayer.duration
            }
            delay(400L)
        }
    }

    val togglePlayPause = {
        if (exoPlayer.isPlaying) {
            userPaused = true
            exoPlayer.pause()
        } else {
            userPaused = false
            exoPlayer.play()
        }
    }

    val toggleMute = {
        isMuted = !isMuted
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                VideoSurfaceWithOverlay(
                    exoPlayer = exoPlayer,
                    isCurrentlyPlaying = isCurrentlyPlaying,
                    isBuffering = isBuffering,
                    isMuted = isMuted,
                    captionsEnabled = captionsEnabled,
                    isFullscreen = true,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    showFullControls = true,
                    topOverlayPadding = 0.dp,
                    onTogglePlayPause = togglePlayPause,
                    onToggleMute = toggleMute,
                    onToggleCaptions = { captionsEnabled = !captionsEnabled },
                    onSeek = { targetMs ->
                        exoPlayer.seekTo(targetMs)
                        positionMs = targetMs
                    },
                    onToggleFullscreen = { isFullscreen = false },
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                )

                // Clear close/return button
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(40.dp)
                        .clickable { isFullscreen = false }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Return to feed",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    } else {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .clipToBounds()
        ) {
            val targetHeight = (maxWidth / detectedAspectRatio).coerceIn(180.dp, 460.dp)
            VideoSurfaceWithOverlay(
                exoPlayer = exoPlayer,
                isCurrentlyPlaying = isCurrentlyPlaying,
                isBuffering = isBuffering,
                isMuted = isMuted,
                captionsEnabled = captionsEnabled,
                isFullscreen = false,
                positionMs = positionMs,
                durationMs = durationMs,
                showFullControls = showFullControls,
                topOverlayPadding = topOverlayPadding,
                onTogglePlayPause = togglePlayPause,
                onToggleMute = toggleMute,
                onToggleCaptions = { captionsEnabled = !captionsEnabled },
                onSeek = { targetMs ->
                    exoPlayer.seekTo(targetMs)
                    positionMs = targetMs
                },
                onToggleFullscreen = { isFullscreen = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(targetHeight)
                    .clipToBounds()
            )
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VideoSurfaceWithOverlay(
    exoPlayer: ExoPlayer,
    isCurrentlyPlaying: Boolean,
    isBuffering: Boolean,
    isMuted: Boolean,
    captionsEnabled: Boolean,
    isFullscreen: Boolean,
    positionMs: Long,
    durationMs: Long,
    showFullControls: Boolean,
    topOverlayPadding: Dp = 0.dp,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleCaptions: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clipToBounds()
            .background(Color(0xFF040C1A))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTogglePlayPause
            )
    ) {
        val targetResizeMode = if (isFullscreen) {
            AspectRatioFrameLayout.RESIZE_MODE_FIT
        } else {
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        }
        AndroidView(
            factory = { ctx ->
                (LayoutInflater.from(ctx).inflate(R.layout.view_feed_player, null) as PlayerView).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = targetResizeMode
                }
            },
            update = { view ->
                view.player = exoPlayer
                if (view.resizeMode != targetResizeMode) {
                    view.resizeMode = targetResizeMode
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top-right duration badge
        if (showFullControls && durationMs > 0L) {
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp + topOverlayPadding, end = 10.dp)
            ) {
                Text(
                    text = formatDurationMs(durationMs),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Center buffering spinner or play button
        if (isBuffering) {
            CircularProgressIndicator(
                color = HomiesElectricBlue,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
            )
        } else if (!isCurrentlyPlaying) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .clickable(onClick = onTogglePlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play video",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Bottom control bar (play/pause, time, timeline scrubber, volume, CC, fullscreen)
        if (showFullControls) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isCurrentlyPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isCurrentlyPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onTogglePlayPause)
                )

                Text(
                    text = "${formatDurationMs(positionMs)} / ${formatDurationMs(durationMs)}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                val progress = if (durationMs > 0L) {
                    (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Slider(
                    value = progress,
                    onValueChange = { fraction ->
                        if (durationMs > 0L) {
                            onSeek((fraction * durationMs).toLong())
                        }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = HomiesElectricBlue,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "Unmute" else "Mute",
                    tint = Color.White,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onToggleMute)
                )

                Spacer(modifier = Modifier.width(2.dp))

                Icon(
                    imageVector = Icons.Default.ClosedCaption,
                    contentDescription = "Captions",
                    tint = if (captionsEnabled) HomiesElectricBlue else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onToggleCaptions)
                )

                Spacer(modifier = Modifier.width(2.dp))

                Icon(
                    imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = if (isFullscreen) "Exit fullscreen" else "Fullscreen",
                    tint = Color.White,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onToggleFullscreen)
                )
            }
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
