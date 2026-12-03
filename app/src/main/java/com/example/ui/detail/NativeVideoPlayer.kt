package com.example.ui.detail

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.ui.PlayerView
import com.example.data.network.NetworkClient
import com.example.ui.components.NetworkPosterImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun NativeVideoPlayer(
  streamUrl: String?,
  isHls: Boolean,
  posterUrl: String?,
  isExtracting: Boolean,
  errorText: String?,
  onRequestFreshExtract: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()

  var isFullscreen by remember { mutableStateOf(false) }
  var isBuffering by remember { mutableStateOf(false) }
  var hasEnded by remember { mutableStateOf(false) }
  var playerError by remember { mutableStateOf<String?>(null) }
  var autoRetryCount by remember { mutableIntStateOf(0) }
  var lastLoadedUrl by remember { mutableStateOf<String?>(null) }
  var resumePositionMs by remember { mutableLongStateOf(0L) }

  val exoPlayer = remember(context) {
    val okHttpFactory = OkHttpDataSource.Factory(NetworkClient.mediaOkHttpClient)
    val mediaSourceFactory =
      DefaultMediaSourceFactory(okHttpFactory)
        .setLoadErrorHandlingPolicy(DefaultLoadErrorHandlingPolicy(6))
    val loadControl =
      DefaultLoadControl.Builder()
        .setBufferDurationsMs(
          /* minBufferMs = */ 15_000,
          /* maxBufferMs = */ 45_000,
          /* bufferForPlaybackMs = */ 2_000,
          /* bufferForPlaybackAfterRebufferMs = */ 4_000,
        )
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

    ExoPlayer.Builder(context)
      .setMediaSourceFactory(mediaSourceFactory)
      .setLoadControl(loadControl)
      .build()
      .apply { playWhenReady = true }
  }

  LaunchedEffect(streamUrl, isHls) {
    playerError = null
    hasEnded = false
    if (streamUrl.isNullOrBlank()) {
      lastLoadedUrl = null
      exoPlayer.stop()
      exoPlayer.clearMediaItems()
    } else if (lastLoadedUrl != streamUrl) {
      lastLoadedUrl = streamUrl
      autoRetryCount = 0
      resumePositionMs = 0L
      val mimeType =
        when {
          isHls ||
            streamUrl.contains(".m3u8", ignoreCase = true) ||
            streamUrl.contains("/stream/hls", ignoreCase = true) -> MimeTypes.APPLICATION_M3U8
          else -> MimeTypes.VIDEO_MP4
        }
      val mediaItem = MediaItem.Builder().setUri(streamUrl).setMimeType(mimeType).build()
      exoPlayer.setMediaItem(mediaItem)
      exoPlayer.prepare()
      exoPlayer.playWhenReady = true
    }
  }

  DisposableEffect(exoPlayer) {
    val listener =
      object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
          when (playbackState) {
            Player.STATE_BUFFERING -> {
              if (!hasEnded) isBuffering = true
            }
            Player.STATE_READY -> {
              isBuffering = false
              playerError = null
              autoRetryCount = 0
            }
            Player.STATE_ENDED -> {
              isBuffering = false
              hasEnded = true
            }
            Player.STATE_IDLE -> {
              isBuffering = false
            }
          }
        }

        override fun onPositionDiscontinuity(
          oldPosition: Player.PositionInfo,
          newPosition: Player.PositionInfo,
          reason: Int,
        ) {
          if (newPosition.positionMs > 0L) {
            resumePositionMs = newPosition.positionMs
          }
        }

        override fun onPlayerError(error: PlaybackException) {
          val pos = exoPlayer.currentPosition.coerceAtLeast(resumePositionMs)
          val duration = exoPlayer.duration
          // If playback actually reached the very end, don't show an error or re-buffer
          if (hasEnded || (duration > 0L && pos >= duration - 1500L)) {
            isBuffering = false
            hasEnded = true
            playerError = null
            return
          }

          if (autoRetryCount < 3 && !lastLoadedUrl.isNullOrBlank()) {
            autoRetryCount += 1
            resumePositionMs = pos
            isBuffering = true
            playerError = null
            scope.launch {
              delay(800L * autoRetryCount)
              if (resumePositionMs > 0L) {
                exoPlayer.seekTo(resumePositionMs)
              }
              exoPlayer.prepare()
              exoPlayer.playWhenReady = true
            }
          } else {
            isBuffering = false
            playerError = "Koneksi stream terputus. Coba muat ulang atau ganti server."
          }
        }
      }
    exoPlayer.addListener(listener)
    onDispose {
      exoPlayer.removeListener(listener)
      exoPlayer.release()
    }
  }

  DisposableEffect(lifecycleOwner, exoPlayer) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP -> exoPlayer.pause()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  if (isFullscreen) {
    FullscreenPlayerDialog(
      exoPlayer = exoPlayer,
      isBuffering = isBuffering,
      onExitFullscreen = { isFullscreen = false },
    )
  }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .background(Color.Black)
        .testTag("native_video_player")
  ) {
    if (!streamUrl.isNullOrBlank() && !isFullscreen) {
      AndroidView(
        factory = { ctx ->
          PlayerView(ctx).apply {
            layoutParams =
              FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              )
            keepScreenOn = true
            useController = true
            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
            player = exoPlayer
          }
        },
        update = { view ->
          if (view.player != exoPlayer) {
            view.player = exoPlayer
          }
        },
        modifier = Modifier.fillMaxSize(),
      )

      Surface(
        onClick = { isFullscreen = true },
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.55f),
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(10.dp)
            .size(36.dp)
            .testTag("player_fullscreen_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Fullscreen,
            contentDescription = "Layar Penuh",
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    } else if (!posterUrl.isNullOrBlank()) {
      NetworkPosterImage(
        imageUrl = posterUrl,
        contentDescription = "Poster Episode",
        modifier = Modifier.fillMaxSize(),
      )
      Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
    }

    // Subtle non-blocking spinner for buffering/extracting
    if (isExtracting || (isBuffering && playerError == null)) {
      CircularProgressIndicator(
        color = MaterialTheme.colorScheme.primary,
        strokeWidth = 2.5.dp,
        modifier = Modifier.align(Alignment.Center).size(32.dp),
      )
    }

    val shownError = playerError ?: errorText
    if (shownError != null && !isExtracting) {
      Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.80f)).padding(16.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = shownError,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            textAlign = TextAlign.Center,
          )
          Button(
            onClick = {
              playerError = null
              autoRetryCount = 0
              onRequestFreshExtract()
            },
            shape = MaterialTheme.shapes.medium,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "  Muat Ulang Stream",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }
    }
  }
}

@OptIn(UnstableApi::class)
@Composable
private fun FullscreenPlayerDialog(
  exoPlayer: ExoPlayer,
  isBuffering: Boolean,
  onExitFullscreen: () -> Unit,
) {
  val context = LocalContext.current
  val activity = remember(context) { context.findActivity() }

  DisposableEffect(activity) {
    val window = activity?.window
    val controller =
      if (window != null) WindowCompat.getInsetsController(window, window.decorView) else null
    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    controller?.systemBarsBehavior =
      WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller?.hide(WindowInsetsCompat.Type.systemBars())

    onDispose {
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
      controller?.show(WindowInsetsCompat.Type.systemBars())
    }
  }

  Dialog(
    onDismissRequest = onExitFullscreen,
    properties =
      DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
      ),
  ) {
    BackHandler(onBack = onExitFullscreen)
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
      AndroidView(
        factory = { ctx ->
          PlayerView(ctx).apply {
            layoutParams =
              FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              )
            keepScreenOn = true
            useController = true
            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
            player = exoPlayer
          }
        },
        update = { view -> view.player = exoPlayer },
        modifier = Modifier.fillMaxSize(),
      )
      if (isBuffering) {
        CircularProgressIndicator(
          color = MaterialTheme.colorScheme.primary,
          strokeWidth = 2.5.dp,
          modifier = Modifier.align(Alignment.Center).size(34.dp),
        )
      }
      Surface(
        onClick = onExitFullscreen,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.6f),
        modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.FullscreenExit,
            contentDescription = "Keluar Layar Penuh",
            tint = Color.White,
          )
        }
      }
    }
  }
}

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }
