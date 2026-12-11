package com.example.ui.components

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.EditorPreset
import com.example.model.SubtitleCue
import com.example.model.SubtitleStyle
import com.example.viewmodel.StudioViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun VideoStagePreview(
    videoUri: Uri?,
    isPlaying: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    trimStartRatio: Float,
    trimEndRatio: Float,
    playbackSpeed: Float,
    preset: EditorPreset,
    cues: List<SubtitleCue>,
    subtitleStyle: SubtitleStyle?,
    showDualTranslation: Boolean,
    onPositionUpdate: (Long) -> Unit,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier,
    showPlayBadge: Boolean = true
) {
    val context = LocalContext.current
    val aspect = when (preset.aspectRatioLabel) {
        "16:9" -> 16f / 9f
        "1:1" -> 1f
        "4:5" -> 4f / 5f
        else -> 9f / 16f
    }

    val colorMatrix = remember(preset) {
        ColorMatrix(StudioViewModel.buildComposeColorMatrixValues(preset))
    }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(videoUri) {
        onDispose {
            try {
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        try {
            if (isPlaying && !mp.isPlaying) {
                mp.start()
            } else if (!isPlaying && mp.isPlaying) {
                mp.pause()
            }
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(playbackSpeed, mediaPlayer) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val wasPlaying = mp.isPlaying
                mp.playbackParams = PlaybackParams().setSpeed(playbackSpeed)
                if (!wasPlaying && mp.isPlaying) {
                    mp.pause()
                }
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(videoUri, mediaPlayer, isPlaying, trimStartRatio, trimEndRatio) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        while (isActive) {
            delay(45L)
            try {
                val dur = mp.duration.takeIf { it > 0 }?.toLong() ?: durationMs
                val startBound = (dur * trimStartRatio).toLong()
                val endBound = (dur * trimEndRatio).toLong().coerceAtLeast(startBound + 400L)
                val pos = mp.currentPosition.toLong()
                if (pos >= endBound) {
                    mp.seekTo(startBound.toInt())
                }
                onPositionUpdate(pos)
            } catch (_: Exception) {
            }
        }
    }

    val activeCue = remember(cues, currentPositionMs) {
        cues.firstOrNull { currentPositionMs in it.startMs..it.endMs }
            ?: cues.lastOrNull { currentPositionMs >= it.startMs }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF090A0E))
            .clickable(onClick = onTogglePlay),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(aspect, matchHeightConstraintsFirst = true)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (videoUri != null) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(
                                    st: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                    try {
                                        val player = MediaPlayer().apply {
                                            setDataSource(context, videoUri)
                                            setSurface(Surface(st))
                                            isLooping = true
                                            setOnPreparedListener { p ->
                                                if (isPlaying) p.start()
                                            }
                                            prepareAsync()
                                        }
                                        mediaPlayer = player
                                    } catch (_: Exception) {
                                    }
                                }

                                override fun onSurfaceTextureSizeChanged(
                                    st: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) = Unit

                                override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                    try {
                                        mediaPlayer?.release()
                                    } catch (_: Exception) {
                                    }
                                    mediaPlayer = null
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val infinite = rememberInfiniteTransition(label = "studioReel")
                val zoom by infinite.animateFloat(
                    initialValue = 1.02f,
                    targetValue = 1.09f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(6000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "reelZoom"
                )
                Image(
                    painter = painterResource(id = R.drawable.img_studio_presenter_1796985995471),
                    contentDescription = "Studio Demo Presenter",
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.colorMatrix(colorMatrix),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scaleVal = if (isPlaying) zoom else 1.03f
                            scaleX = scaleVal
                            scaleY = scaleVal
                        }
                )
            }

            // Optional vignette overlay from video preset
            if (preset.vignette > 0.02f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = preset.vignette.coerceIn(0f, 0.85f))
                                )
                            )
                        )
                )
            }

            // Live Subtitle Overlay positioned by style.verticalBias (default lower-third like IMG 3)
            if (subtitleStyle != null) {
                val align = when {
                    subtitleStyle.verticalBias < 0.35f -> Alignment.TopCenter
                    subtitleStyle.verticalBias < 0.65f -> Alignment.Center
                    else -> Alignment.BottomCenter
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = if (align == Alignment.TopCenter) 20.dp else 0.dp,
                            bottom = if (align == Alignment.BottomCenter) 18.dp else 0.dp
                        ),
                    contentAlignment = align
                ) {
                    LiveSubtitleOverlay(
                        cue = activeCue,
                        currentPositionMs = currentPositionMs,
                        style = subtitleStyle,
                        showDualTranslation = showDualTranslation
                    )
                }
            }

            if (showPlayBadge && !isPlaying) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (videoUri == null) {
                Text(
                    text = "DEMO REEL",
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
