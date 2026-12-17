package com.example.ui.player

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.CourseEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoTimestampStyle
import com.example.ui.theme.SurfaceWhite
import com.example.util.YouTubeUtils

@Composable
fun YouTubePlayerSection(
    course: CourseEntity,
    controller: MediaPlaybackController,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTimeSec by controller.currentTimeSec.collectAsStateWithLifecycle()
    val isPlaying by controller.isPlaying.collectAsStateWithLifecycle()
    val playerError by controller.playerError.collectAsStateWithLifecycle()
    val activeSegment by controller.activeDemoSegment.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AnimatedVisibility(
                visible = !isCollapsed,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                if (course.isDemo) {
                    DemoAudioPlayerCard(
                        segmentText = activeSegment.text,
                        currentTimeSec = currentTimeSec,
                        isPlaying = isPlaying,
                        onTogglePlay = { controller.togglePlayPause() },
                        onPrev = { controller.stepDemoSegment(-1) },
                        onNext = { controller.stepDemoSegment(1) },
                        onCollapse = onToggleCollapse
                    )
                } else {
                    EmbeddedYouTubePlayer(
                        videoId = course.videoId,
                        controller = controller,
                        currentTimeSec = currentTimeSec,
                        playerError = playerError,
                        onCollapse = onToggleCollapse
                    )
                }
            }

            if (isCollapsed) {
                CollapsedVideoBar(
                    title = if (course.isDemo) activeSegment.text else course.title,
                    currentTimeSec = currentTimeSec,
                    isPlaying = isPlaying,
                    onTogglePlay = { controller.togglePlayPause() },
                    onExpand = onToggleCollapse
                )
            }
        }
    }
}

@Composable
private fun DemoAudioPlayerCard(
    segmentText: String,
    currentTimeSec: Int,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onCollapse: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(16.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_dark_matter_hero_1797515524665),
            contentDescription = "Dark Matter Astrophysics Lesson",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x990F172A),
                            Color(0x660F172A),
                            Color(0xE60F172A)
                        )
                    )
                )
        )

        // Top badges & collapse toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xCC0F172A)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "DEMO AUDIO · ${YouTubeUtils.formatMmSs(currentTimeSec)}",
                        style = MonoTimestampStyle,
                        color = Color.White
                    )
                }
            }

            IconButton(
                onClick = onCollapse,
                modifier = Modifier.testTag("collapse_video_button")
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0x990F172A)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExpandLess,
                        contentDescription = "Minimize video",
                        tint = Color.White,
                        modifier = Modifier.padding(6.dp).size(20.dp)
                    )
                }
            }
        }

        // Bottom transcript snippet + controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = "“$segmentText”",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TextToSpeech Preview",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPrev,
                        modifier = Modifier.testTag("demo_prev_segment")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous snippet",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier.testTag("demo_play_pause")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AzureBlue
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause audio" else "Play audio",
                                tint = Color.White,
                                modifier = Modifier.padding(6.dp).size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.testTag("demo_next_segment")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next snippet",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbeddedYouTubePlayer(
    videoId: String,
    controller: MediaPlaybackController,
    currentTimeSec: Int,
    playerError: String?,
    onCollapse: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color.Black)
        ) {
            key(videoId) {
                var webViewInstance: WebView? = null
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.loadsImagesAutomatically = true
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            webChromeClient = WebChromeClient()
                            webViewClient = WebViewClient()
                            addJavascriptInterface(controller.YouTubeBridge(), "AndroidBridge")
                            loadDataWithBaseURL(
                                "https://www.youtube.com",
                                buildYouTubeIframeHtml(videoId),
                                "text/html",
                                "utf-8",
                                null
                            )
                            controller.attachWebView(this)
                            webViewInstance = this
                        }
                    }
                )

                DisposableEffect(lifecycleOwner, videoId) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> webViewInstance?.onPause()
                            Lifecycle.Event.ON_RESUME -> webViewInstance?.onResume()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        controller.detachWebView()
                        webViewInstance?.stopLoading()
                        webViewInstance?.destroy()
                    }
                }
            }

            if (playerError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xD90F172A))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = playerError,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
        }

        // Compact footer below WebView with live timestamp + collapse toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Playback:",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = YouTubeUtils.formatMmSs(currentTimeSec),
                    style = MonoTimestampStyle,
                    color = AzureBlue
                )
            }
            IconButton(
                onClick = onCollapse,
                modifier = Modifier.testTag("collapse_video_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ExpandLess,
                    contentDescription = "Minimize video",
                    tint = InkSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CollapsedVideoBar(
    title: String,
    currentTimeSec: Int,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onExpand: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onTogglePlay,
            modifier = Modifier.testTag("mini_player_play_pause")
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = AzureBlue,
                modifier = Modifier.size(22.dp)
            )
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xFFE3F2FD)
        ) {
            Text(
                text = YouTubeUtils.formatMmSs(currentTimeSec),
                style = MonoTimestampStyle,
                color = AzureBlue,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onExpand,
            modifier = Modifier.testTag("expand_video_button")
        ) {
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = "Expand video",
                tint = InkSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private fun buildYouTubeIframeHtml(videoId: String): String {
    val safeId = videoId.replace(Regex("[^A-Za-z0-9_-]"), "")
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <style>
            html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000; overflow: hidden; }
            #player { width: 100%; height: 100%; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script>
            var tag = document.createElement('script');
            tag.src = "https://www.youtube.com/iframe_api";
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

            var player;
            var timeTimer = null;

            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                videoId: '$safeId',
                playerVars: {
                  'playsinline': 1,
                  'rel': 0,
                  'modestbranding': 1,
                  'origin': 'https://www.youtube.com'
                },
                events: {
                  'onReady': function() {
                    if (window.AndroidBridge) AndroidBridge.onPlayerReady();
                    if (timeTimer) clearInterval(timeTimer);
                    timeTimer = setInterval(function() {
                      if (player && typeof player.getCurrentTime === 'function' && window.AndroidBridge) {
                        AndroidBridge.onTimeUpdate(player.getCurrentTime());
                      }
                    }, 500);
                  },
                  'onStateChange': function(event) {
                    if (window.AndroidBridge) {
                      AndroidBridge.onStateChange(event.data);
                      if (typeof player.getCurrentTime === 'function') {
                        AndroidBridge.onTimeUpdate(player.getCurrentTime());
                      }
                    }
                  },
                  'onError': function(event) {
                    if (window.AndroidBridge) AndroidBridge.onError(event.data);
                  }
                }
              });
            }
          </script>
        </body>
        </html>
    """.trimIndent()
}
