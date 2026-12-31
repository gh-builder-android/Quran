package com.quran.arabic.bangla.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.media.MediaPlayer
import android.net.Uri
import android.os.Message
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.quran.arabic.bangla.notifications.InboxNotification
import com.quran.arabic.bangla.notifications.NotificationHelper
import com.quran.arabic.bangla.notifications.VideoLinkParser
import com.quran.arabic.bangla.ui.components.CollapsibleMarkdownText
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun VideoPlayerScreen(
    notification: InboxNotification,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onPauseQuranAudio: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostingActivity() }
    val extraColors = LocalQuranColors.current
    val config = LocalConfiguration.current
    val isDeviceLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE

    val videoUrl = notification.videoUrl.orEmpty().trim()
    val ytInfo = remember(videoUrl) { VideoLinkParser.parseYouTube(videoUrl) }

    var isFullscreen by remember { mutableStateOf(false) }
    var detectedPortraitDirect by remember { mutableStateOf(notification.videoIsPortrait) }
    val isPortraitVideo = ytInfo?.isPortrait ?: detectedPortraitDirect
    val activeImmersive = isFullscreen || isDeviceLandscape

    // Shared YouTube player bridge state so clean controls sit outside the video frame in portrait
    // and an opaque thumbnail cover hides YouTube's forced "More videos" pause/end shelf instantly.
    var ytIsReady by remember(videoUrl) { mutableStateOf(false) }
    var ytIsPlaying by remember(videoUrl) { mutableStateOf(false) }
    var ytHasStartedPlaying by remember(videoUrl) { mutableStateOf(false) }
    var ytUserPaused by remember(videoUrl) { mutableStateOf(false) }
    var ytEnded by remember(videoUrl) { mutableStateOf(false) }
    var ytStateCode by remember(videoUrl) { mutableIntStateOf(-1) }
    var ytIsMuted by remember(videoUrl) { mutableStateOf(false) }
    var ytCurrentSec by remember(videoUrl) { mutableFloatStateOf(0f) }
    var ytDurationSec by remember(videoUrl) { mutableFloatStateOf(0f) }
    var ytSliderDragging by remember { mutableStateOf(false) }
    var ytSliderFraction by remember { mutableFloatStateOf(0f) }
    var ytShowFullscreenControls by remember { mutableStateOf(true) }
    var ytThumbnail by remember(videoUrl, notification.imageUrl) { mutableStateOf<Bitmap?>(null) }
    val ytWebViewHolder = remember(videoUrl) { mutableStateOf<WebView?>(null) }

    LaunchedEffect(ytInfo?.videoId, notification.imageUrl) {
        if (ytInfo != null) {
            val candidates = listOfNotNull(
                notification.imageUrl?.takeIf { it.isNotBlank() },
                "https://i.ytimg.com/vi/${ytInfo.videoId}/hqdefault.jpg"
            )
            val bmp = withContext(Dispatchers.IO) {
                var loaded: Bitmap? = null
                for (url in candidates) {
                    loaded = NotificationHelper.downloadBitmap(url)
                    if (loaded != null) break
                }
                loaded
            }
            ytThumbnail = bmp
        }
    }

    LaunchedEffect(ytShowFullscreenControls, ytIsPlaying, ytSliderDragging, activeImmersive) {
        if (activeImmersive && ytShowFullscreenControls && ytIsPlaying && !ytSliderDragging) {
            delay(3500L)
            ytShowFullscreenControls = false
        }
    }

    fun ytEval(js: String) {
        ytWebViewHolder.value?.post {
            ytWebViewHolder.value?.evaluateJavascript(js, null)
        }
    }

    fun playYouTube() {
        ytEnded = false
        ytUserPaused = false
        ytShowFullscreenControls = true
        ytEval("if(ytPlayer) ytPlayer.playVideo();")
    }

    fun pauseYouTube() {
        // Flip cover ON before calling pauseVideo() so YouTube's "More videos" shelf never flashes
        ytUserPaused = true
        ytIsPlaying = false
        ytShowFullscreenControls = true
        ytEval("if(ytPlayer) ytPlayer.pauseVideo();")
    }

    fun toggleYouTubePlayPause() {
        if (ytIsPlaying && !ytUserPaused) pauseYouTube() else playYouTube()
    }

    fun seekYouTubeTo(targetSec: Float) {
        val clamped = targetSec.coerceIn(0f, ytDurationSec.coerceAtLeast(1f))
        ytCurrentSec = clamped
        ytEnded = false
        if (ytDurationSec > 0f) {
            ytSliderFraction = (clamped / ytDurationSec).coerceIn(0f, 1f)
        }
        if (ytUserPaused) {
            ytEval("if(ytPlayer){ ytPlayer.seekTo($clamped, true); ytPlayer.pauseVideo(); }")
        } else {
            ytEval("if(ytPlayer) ytPlayer.seekTo($clamped, true);")
        }
    }

    // Pause Quran audio when opening a video so audio never overlaps
    LaunchedEffect(Unit) {
        onPauseQuranAudio()
    }

    // Keep screen awake while watching video & restore orientation/bars when leaving
    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.setImmersiveSystemBars(false)
        }
    }

    LaunchedEffect(activeImmersive, activity) {
        activity?.setImmersiveSystemBars(activeImmersive)
    }

    fun toggleFullscreen() {
        val next = !isFullscreen
        isFullscreen = next
        if (!isPortraitVideo) {
            activity?.requestedOrientation = if (next) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
    }

    BackHandler {
        if (isFullscreen || isDeviceLandscape) {
            isFullscreen = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            onBack()
        }
    }

    if (videoUrl.isBlank()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ভিডিও লিংক পাওয়া যায়নি।", fontFamily = banglaFont, fontSize = 16.sp)
                Button(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("ফিরে যান", fontFamily = banglaFont)
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (activeImmersive) Color.Black else MaterialTheme.colorScheme.background)
    ) {
        if (!activeImmersive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extraColors.headerBg)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "ফিরুন",
                            tint = extraColors.headerFg
                        )
                        Text("ফিরুন", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 14.sp)
                    }
                    Text(
                        text = notification.title,
                        color = extraColors.headerFg,
                        fontFamily = banglaFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                }
            }
        }

        // Player Container — adapts seamlessly for Portrait (Shorts/vertical) & Landscape (16:9 HD)
        val playerModifier = when {
            activeImmersive -> Modifier
                .fillMaxSize()
                .background(Color.Black)
            isPortraitVideo -> Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .aspectRatio(9f / 14f)
            else -> Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .aspectRatio(16f / 9f)
        }

        Box(modifier = playerModifier, contentAlignment = Alignment.Center) {
            if (ytInfo != null) {
                YouTubeInAppPlayer(
                    videoId = ytInfo.videoId,
                    webViewHolder = ytWebViewHolder,
                    onReady = { duration ->
                        ytIsReady = true
                        if (duration > 0f) ytDurationSec = duration
                    },
                    onStateChange = { stateCode ->
                        // -1 = UNSTARTED, 0 = ENDED, 1 = PLAYING, 2 = PAUSED, 3 = BUFFERING
                        ytStateCode = stateCode
                        when (stateCode) {
                            1 -> {
                                if (ytUserPaused) {
                                    // Keep clean pause cover if user tapped pause right as play fired
                                    ytEval("if(ytPlayer) ytPlayer.pauseVideo();")
                                    ytIsPlaying = false
                                } else {
                                    ytHasStartedPlaying = true
                                    ytEnded = false
                                    ytIsPlaying = true
                                }
                            }
                            2 -> {
                                ytIsPlaying = false
                            }
                            0 -> {
                                ytEnded = true
                                ytUserPaused = true
                                ytCurrentSec = 0f
                                ytSliderFraction = 0f
                                ytIsPlaying = false
                                ytShowFullscreenControls = true
                            }
                        }
                    },
                    onTimeUpdate = { cur, dur ->
                        if (dur > 0f) ytDurationSec = dur
                        if (!ytSliderDragging) {
                            ytCurrentSec = cur
                            if (ytDurationSec > 0f) {
                                ytSliderFraction = (cur / ytDurationSec).coerceIn(0f, 1f)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Full-frame transparent touch shield:
                // Blocks taps and vertical/horizontal swipes from reaching YouTube's iframe so
                // the "More videos" carousel can never be dragged up or tapped, and never jumps out to YouTube.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(activeImmersive) {
                            detectTapGestures(
                                onTap = {
                                    if (activeImmersive) {
                                        ytShowFullscreenControls = !ytShowFullscreenControls
                                    } else {
                                        toggleYouTubePlayPause()
                                    }
                                },
                                onDoubleTap = { toggleYouTubePlayPause() }
                            )
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ -> change.consume() }
                        }
                )

                // Opaque clean cover shown before playback starts, while paused, or when ended.
                // Completely conceals YouTube's forced "More videos" suggested-video thumbnail shelf.
                val showCleanCover = ytUserPaused || ytEnded || !ytHasStartedPlaying || ytStateCode == 2
                androidx.compose.animation.AnimatedVisibility(
                    visible = showCleanCover,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (ytIsReady) playYouTube()
                            }
                            .testTag("yt_clean_cover")
                    ) {
                        if (ytThumbnail != null) {
                            Image(
                                bitmap = ytThumbnail!!.asImageBitmap(),
                                contentDescription = notification.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f))
                        )
                        if (!ytIsReady) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(42.dp))
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(66.dp)
                                    .background(Color.White.copy(alpha = 0.94f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (ytEnded) Icons.Filled.Replay else Icons.Filled.PlayArrow,
                                    contentDescription = if (ytEnded) "আবার চালান" else "চালান",
                                    tint = Color.Black,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }
                }

                // Mid-playback buffering spinner
                if (ytStateCode == 3 && ytHasStartedPlaying && !ytUserPaused) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(40.dp))
                }
            } else {
                DirectHdVideoPlayer(
                    videoUrl = videoUrl,
                    isFullscreen = activeImmersive,
                    onAspectDetected = { width, height ->
                        if (height > width && height > 0) {
                            detectedPortraitDirect = true
                        }
                    },
                    onToggleFullscreen = { toggleFullscreen() },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Sleek exit-fullscreen button in top-right when immersive YouTube playback controls are visible
            if (ytInfo != null && activeImmersive) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = ytShowFullscreenControls || ytUserPaused || ytEnded,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            .clickable(onClick = { toggleFullscreen() })
                            .testTag("youtube_fullscreen_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FullscreenExit,
                            contentDescription = "ছোট করুন",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Sleek bottom control strip in fullscreen landscape for YouTube
            if (ytInfo != null && activeImmersive && ytIsReady) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = ytShowFullscreenControls || ytUserPaused || ytEnded,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    YouTubeControlBar(
                        isPlaying = ytIsPlaying && !ytUserPaused,
                        isMuted = ytIsMuted,
                        isFullscreen = true,
                        currentSec = ytCurrentSec,
                        durationSec = ytDurationSec,
                        sliderFraction = ytSliderFraction,
                        onPlayPause = { toggleYouTubePlayPause() },
                        onSeekDelta = { delta -> seekYouTubeTo(ytCurrentSec + delta) },
                        onSliderChange = {
                            ytSliderDragging = true
                            ytSliderFraction = it
                        },
                        onSliderFinish = {
                            ytSliderDragging = false
                            seekYouTubeTo(ytSliderFraction * ytDurationSec)
                        },
                        onToggleMute = {
                            val next = !ytIsMuted
                            ytIsMuted = next
                            ytEval(if (next) "if(ytPlayer) ytPlayer.mute();" else "if(ytPlayer) ytPlayer.unMute();")
                        },
                        onToggleFullscreen = { toggleFullscreen() },
                        backgroundColor = Color.Black.copy(alpha = 0.78f),
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            }
        }

        // In portrait mode, place the clean YouTube control bar directly BELOW the video frame
        // so it never triggers YouTube's paused suggested-videos overlay and keeps the HD frame unobstructed.
        if (ytInfo != null && !activeImmersive) {
            YouTubeControlBar(
                isPlaying = ytIsPlaying && !ytUserPaused,
                isMuted = ytIsMuted,
                isFullscreen = false,
                currentSec = ytCurrentSec,
                durationSec = ytDurationSec,
                sliderFraction = ytSliderFraction,
                onPlayPause = { toggleYouTubePlayPause() },
                onSeekDelta = { delta -> seekYouTubeTo(ytCurrentSec + delta) },
                onSliderChange = {
                    ytSliderDragging = true
                    ytSliderFraction = it
                },
                onSliderFinish = {
                    ytSliderDragging = false
                    seekYouTubeTo(ytSliderFraction * ytDurationSec)
                },
                onToggleMute = {
                    val next = !ytIsMuted
                    ytIsMuted = next
                    ytEval(if (next) "if(ytPlayer) ytPlayer.mute();" else "if(ytPlayer) ytPlayer.unMute();")
                },
                onToggleFullscreen = { toggleFullscreen() },
                backgroundColor = Color(0xFF101312),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (!activeImmersive) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = extraColors.badgeBg, shape = RoundedCornerShape(50)) {
                        Text(
                            text = if (isPortraitVideo) "পোট্রেট ভিডিও · HD" else "HD ভিডিও",
                            color = extraColors.badgeText,
                            fontFamily = banglaFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = { toggleFullscreen() },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("video_fullscreen_text_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = null,
                            tint = extraColors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPortraitVideo) "ফুলস্ক্রিন" else "ল্যান্ডস্কেপ ফুলস্ক্রিন",
                            color = extraColors.accent,
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = notification.title,
                    fontFamily = banglaFont,
                    fontSize = 19.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (notification.bodyMarkdown.isNotBlank()) {
                    val cardColor = MaterialTheme.colorScheme.surface
                    Surface(
                        color = cardColor,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CollapsibleMarkdownText(
                            markdown = notification.bodyMarkdown,
                            fontFamily = banglaFont,
                            fadeColor = cardColor,
                            textColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                            linkColor = extraColors.accent,
                            accentColor = extraColors.accent,
                            collapseCharThreshold = 150,
                            collapseNewlineThreshold = 3,
                            maxCollapsedHeight = 96.dp,
                            toggleTestTag = "video_description_read_more",
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YouTubeControlBar(
    isPlaying: Boolean,
    isMuted: Boolean,
    isFullscreen: Boolean,
    currentSec: Float,
    durationSec: Float,
    sliderFraction: Float,
    onPlayPause: () -> Unit,
    onSeekDelta: (Float) -> Unit,
    onSliderChange: (Float) -> Unit,
    onSliderFinish: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleFullscreen: () -> Unit,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        VideoProgressSeekBar(
            fraction = sliderFraction,
            onValueChange = onSliderChange,
            onValueChangeFinished = onSliderFinish,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.testTag("yt_play_pause_button")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "বিরতি" else "চালান",
                    tint = Color.White
                )
            }
            IconButton(onClick = { onSeekDelta(-10f) }) {
                Icon(
                    imageVector = Icons.Filled.Replay10,
                    contentDescription = "১০ সেকেন্ড পেছনে",
                    tint = Color.White
                )
            }
            IconButton(onClick = { onSeekDelta(10f) }) {
                Icon(
                    imageVector = Icons.Filled.Forward10,
                    contentDescription = "১০ সেকেন্ড সামনে",
                    tint = Color.White
                )
            }
            Text(
                text = "${formatVideoTime((currentSec * 1000).toInt())} / ${formatVideoTime((durationSec * 1000).toInt())}",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.5.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onToggleMute) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "সাউন্ড চালু" else "মিউট",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier.testTag("yt_control_fullscreen_button")
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                    contentDescription = if (isFullscreen) "ছোট করুন" else "ফুলস্ক্রিন",
                    tint = Color.White
                )
            }
        }
    }
}

/**
 * Sleek video-player progress bar with a thin track and crisp circular thumb
 * (replaces Material 3's chunky vertical pill slider thumb).
 */
@Composable
private fun VideoProgressSeekBar(
    fraction: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var widthPx by remember { mutableIntStateOf(1) }
    val latestOnChange by rememberUpdatedState(onValueChange)
    val latestOnFinish by rememberUpdatedState(onValueChangeFinished)
    val clamped = fraction.coerceIn(0f, 1f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(32.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val f = (offset.x / widthPx.toFloat()).coerceIn(0f, 1f)
                    latestOnChange(f)
                    latestOnFinish()
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        latestOnChange((offset.x / widthPx.toFloat()).coerceIn(0f, 1f))
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        latestOnChange((change.position.x / widthPx.toFloat()).coerceIn(0f, 1f))
                    },
                    onDragEnd = { latestOnFinish() },
                    onDragCancel = { latestOnFinish() }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
            val trackHeight = 3.5.dp.toPx()
            val thumbRadius = 6.dp.toPx()
            val centerY = size.height / 2f
            val trackTop = centerY - trackHeight / 2f
            val usableWidth = (size.width - thumbRadius * 2f).coerceAtLeast(1f)
            val thumbX = thumbRadius + usableWidth * clamped

            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(thumbRadius, trackTop),
                size = Size(usableWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(thumbRadius, trackTop),
                size = Size((thumbX - thumbRadius).coerceAtLeast(0f), trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )
            drawCircle(
                color = Color.White,
                radius = thumbRadius,
                center = Offset(thumbX, centerY)
            )
        }
    }
}

/**
 * Policy-compliant official YouTube IFrame embed player (`youtube-nocookie.com`).
 * - Uses `controls: 0` + `rel: 0` + auto-reset on ENDED to prevent suggested-video cards/shelves.
 * - Syncs play/pause, duration, and currentTime to clean native Compose controls via JS bridge.
 * - Requests highest HD playback quality (1080p/highres) automatically via official IFrame API.
 * - Strictly blocks external jumps to YouTube / browser apps and popups inside WebView.
 * - Preserves official YouTube branding per YouTube Terms of Service & Google Play policy.
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
private fun YouTubeInAppPlayer(
    videoId: String,
    webViewHolder: androidx.compose.runtime.MutableState<WebView?>,
    onReady: (durationSec: Float) -> Unit,
    onStateChange: (stateCode: Int) -> Unit,
    onTimeUpdate: (currentSec: Float, durationSec: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val embedHtml = remember(videoId) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <style>
            * { margin: 0; padding: 0; box-sizing: border-box; }
            html, body { width: 100%; height: 100%; background: #000; overflow: hidden; user-select: none; -webkit-user-select: none; }
            #player, iframe { width: 100%; height: 100%; border: 0; pointer-events: none !important; }
            #shield { position: fixed; inset: 0; z-index: 9999; background: transparent; pointer-events: auto; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <div id="shield"></div>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var ytPlayer = null;
            var pollTimer = null;
            function requestHighestQuality(p) {
              try {
                if (p && p.setPlaybackQuality) {
                  p.setPlaybackQuality('hd1080');
                  p.setPlaybackQuality('highres');
                }
              } catch (e) {}
            }
            function startTimePoll() {
              if (pollTimer) clearInterval(pollTimer);
              pollTimer = setInterval(function() {
                try {
                  if (ytPlayer && ytPlayer.getCurrentTime && ytPlayer.getDuration) {
                    var c = ytPlayer.getCurrentTime() || 0;
                    var d = ytPlayer.getDuration() || 0;
                    if (window.AndroidBridge && window.AndroidBridge.onTime) {
                      window.AndroidBridge.onTime(c, d);
                    }
                  }
                } catch (e) {}
              }, 400);
            }
            function onYouTubeIframeAPIReady() {
              ytPlayer = new YT.Player('player', {
                host: 'https://www.youtube-nocookie.com',
                videoId: '$videoId',
                width: '100%',
                height: '100%',
                playerVars: {
                  autoplay: 1,
                  controls: 0,
                  rel: 0,
                  playsinline: 1,
                  modestbranding: 1,
                  iv_load_policy: 3,
                  fs: 0,
                  disablekb: 1,
                  cc_load_policy: 0,
                  origin: 'https://banglaquran.made-in.app'
                },
                events: {
                  onReady: function(ev) {
                    requestHighestQuality(ev.target);
                    var dur = 0;
                    try { dur = ev.target.getDuration() || 0; } catch (e) {}
                    if (window.AndroidBridge && window.AndroidBridge.onReady) {
                      window.AndroidBridge.onReady(dur);
                    }
                    startTimePoll();
                    try { ev.target.playVideo(); } catch (e) {}
                  },
                  onStateChange: function(ev) {
                    if (ev.data === YT.PlayerState.PLAYING || ev.data === YT.PlayerState.BUFFERING) {
                      requestHighestQuality(ev.target);
                    }
                    if (ev.data === YT.PlayerState.ENDED) {
                      // Reset to start immediately so end-screen suggested video grid never appears
                      try {
                        ev.target.seekTo(0, true);
                        ev.target.pauseVideo();
                      } catch (e) {}
                    }
                    if (window.AndroidBridge && window.AndroidBridge.onState) {
                      window.AndroidBridge.onState(ev.data);
                    }
                  }
                }
              });
            }
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewHolder.value?.let { wv ->
                wv.onPause()
                wv.loadUrl("about:blank")
                wv.destroy()
            }
            webViewHolder.value = null
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            factory = {
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(AndroidColor.BLACK)
                    isClickable = false
                    isFocusable = false
                    isFocusableInTouchMode = false
                    isLongClickable = false
                    setOnLongClickListener { true }
                    // Swallow all raw touch events before Chromium/YouTube iframe can react
                    // (prevents tap-triggered title bar, copy-link, and suggested-video thumbnail popups).
                    setOnTouchListener { _, _ -> true }

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        setSupportMultipleWindows(true)
                        javaScriptCanOpenWindowsAutomatically = false
                        cacheMode = WebSettings.LOAD_DEFAULT
                    }

                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun onReady(duration: Float) {
                                post { onReady(duration) }
                            }

                            @JavascriptInterface
                            fun onState(stateCode: Int) {
                                post { onStateChange(stateCode) }
                            }

                            @JavascriptInterface
                            fun onTime(current: Float, duration: Float) {
                                post { onTimeUpdate(current, duration) }
                            }
                        },
                        "AndroidBridge"
                    )

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val uri = request?.url ?: return true
                            val host = uri.host?.lowercase().orEmpty()
                            val path = uri.path?.lowercase().orEmpty()
                            val allowedEmbed = (host == "www.youtube-nocookie.com" || host == "youtube-nocookie.com") &&
                                path.startsWith("/embed/")
                            // Block every navigation attempt that tries to leave into YouTube or a browser
                            return !(uri.toString() == "about:blank" || allowedEmbed)
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onCreateWindow(
                            view: WebView?,
                            isDialog: Boolean,
                            isUserGesture: Boolean,
                            resultMsg: Message?
                        ): Boolean {
                            // Never allow opening external YouTube/browser windows or tabs
                            return false
                        }
                    }

                    loadDataWithBaseURL(
                        "https://banglaquran.made-in.app",
                        embedHtml,
                        "text/html",
                        "UTF-8",
                        null
                    )
                    webViewHolder.value = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * 100% native logo-free HD video player for direct MP4 / WebM / HLS (.m3u8) streams.
 */
@Composable
private fun DirectHdVideoPlayer(
    videoUrl: String,
    isFullscreen: Boolean,
    onAspectDetected: (width: Int, height: Int) -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    var isPrepared by remember(videoUrl) { mutableStateOf(false) }
    var isPlaying by remember(videoUrl) { mutableStateOf(false) }
    var isBuffering by remember(videoUrl) { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var hasError by remember(videoUrl) { mutableStateOf(false) }
    var retryToken by remember { mutableIntStateOf(0) }
    var showControls by remember { mutableStateOf(true) }

    var positionMs by remember(videoUrl) { mutableIntStateOf(0) }
    var durationMs by remember(videoUrl) { mutableIntStateOf(0) }
    var sliderDragging by remember { mutableStateOf(false) }
    var sliderFraction by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, isPrepared, sliderDragging) {
        while (isPrepared && isPlaying) {
            val vv = videoViewRef
            if (vv != null && !sliderDragging) {
                positionMs = vv.currentPosition.coerceAtLeast(0)
                if (durationMs > 0) {
                    sliderFraction = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                }
            }
            delay(350L)
        }
    }

    LaunchedEffect(showControls, isPlaying, sliderDragging) {
        if (showControls && isPlaying && !sliderDragging) {
            delay(3500L)
            showControls = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (_: Exception) {
            }
            videoViewRef = null
            mediaPlayerRef = null
        }
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showControls = !showControls },
        contentAlignment = Alignment.Center
    ) {
        if (!hasError) {
            key("$videoUrl#$retryToken") {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setVideoURI(Uri.parse(videoUrl))
                            setOnPreparedListener { mp ->
                                mediaPlayerRef = mp
                                mp.setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
                                onAspectDetected(mp.videoWidth, mp.videoHeight)
                                durationMs = mp.duration.coerceAtLeast(0)
                                isPrepared = true
                                isBuffering = false
                                mp.setOnVideoSizeChangedListener { _, w, h ->
                                    onAspectDetected(w, h)
                                }
                                mp.setOnInfoListener { _, what, _ ->
                                    when (what) {
                                        MediaPlayer.MEDIA_INFO_BUFFERING_START -> isBuffering = true
                                        MediaPlayer.MEDIA_INFO_BUFFERING_END -> isBuffering = false
                                    }
                                    false
                                }
                                start()
                                isPlaying = true
                            }
                            setOnCompletionListener {
                                isPlaying = false
                                showControls = true
                            }
                            setOnErrorListener { _, _, _ ->
                                hasError = true
                                isBuffering = false
                                isPlaying = false
                                true
                            }
                            videoViewRef = this
                        }
                    },
                    modifier = if (isFullscreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth().fillMaxHeight()
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "ভিডিও লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                    color = Color.White,
                    fontSize = 13.sp
                )
                Button(
                    onClick = {
                        hasError = false
                        isBuffering = true
                        isPrepared = false
                        retryToken += 1
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("আবার চেষ্টা করুন")
                }
            }
        }

        if (isBuffering && !hasError) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(40.dp))
        }

        AnimatedVisibility(
            visible = (showControls || !isPlaying) && !hasError && isPrepared,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            ) {
                // Center transport controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    IconButton(
                        onClick = {
                            val target = (positionMs - 10_000).coerceAtLeast(0)
                            videoViewRef?.seekTo(target)
                            positionMs = target
                        },
                        modifier = Modifier.size(52.dp).background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(Icons.Filled.Replay10, contentDescription = "১০ সেকেন্ড পেছনে", tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            val vv = videoViewRef ?: return@IconButton
                            if (vv.isPlaying) {
                                vv.pause()
                                isPlaying = false
                            } else {
                                vv.start()
                                isPlaying = true
                            }
                        },
                        modifier = Modifier.size(64.dp).background(Color.White.copy(alpha = 0.92f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "বিরতি" else "চালান",
                            tint = Color.Black,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val target = (positionMs + 10_000).coerceAtMost(durationMs)
                            videoViewRef?.seekTo(target)
                            positionMs = target
                        },
                        modifier = Modifier.size(52.dp).background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(Icons.Filled.Forward10, contentDescription = "১০ সেকেন্ড সামনে", tint = Color.White)
                    }
                }

                // Bottom seekbar + audio + fullscreen bar
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    VideoProgressSeekBar(
                        fraction = sliderFraction,
                        onValueChange = {
                            sliderDragging = true
                            sliderFraction = it
                        },
                        onValueChangeFinished = {
                            val target = (sliderFraction * durationMs).toInt().coerceIn(0, durationMs)
                            videoViewRef?.seekTo(target)
                            positionMs = target
                            sliderDragging = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${formatVideoTime(positionMs)} / ${formatVideoTime(durationMs)}",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                val next = !isMuted
                                isMuted = next
                                val vol = if (next) 0f else 1f
                                mediaPlayerRef?.setVolume(vol, vol)
                            }
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isMuted) "সাউন্ড চালু" else "মিউট",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = onToggleFullscreen,
                            modifier = Modifier.testTag("direct_video_fullscreen_button")
                        ) {
                            Icon(
                                imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = if (isFullscreen) "ছোট করুন" else "ফুলস্ক্রিন",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatVideoTime(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s) else String.format(Locale.US, "%02d:%02d", m, s)
}

private fun Context.findHostingActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun Activity.setImmersiveSystemBars(immersive: Boolean) {
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    if (immersive) {
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    } else {
        controller.show(WindowInsetsCompat.Type.systemBars())
    }
}
