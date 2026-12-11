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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.EditorPreset
import com.example.model.SubtitleCue
import com.example.model.SubtitleStyle
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.StudioTileBorder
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
    showPlayBadge: Boolean = true,
    allowFullscreen: Boolean = true
) {
    var isFullscreen by remember { mutableStateOf(false) }

    VideoStageFrame(
        videoUri = videoUri,
        isPlaying = isPlaying,
        currentPositionMs = currentPositionMs,
        durationMs = durationMs,
        trimStartRatio = trimStartRatio,
        trimEndRatio = trimEndRatio,
        playbackSpeed = playbackSpeed,
        preset = preset,
        cues = cues,
        subtitleStyle = subtitleStyle,
        showDualTranslation = showDualTranslation,
        onPositionUpdate = onPositionUpdate,
        onTogglePlay = onTogglePlay,
        showPlayBadge = showPlayBadge,
        showFullscreenButton = allowFullscreen,
        onToggleFullscreen = { isFullscreen = true },
        modifier = modifier
    )

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                VideoStageFrame(
                    videoUri = videoUri,
                    isPlaying = isPlaying,
                    currentPositionMs = currentPositionMs,
                    durationMs = durationMs,
                    trimStartRatio = trimStartRatio,
                    trimEndRatio = trimEndRatio,
                    playbackSpeed = playbackSpeed,
                    preset = preset,
                    cues = cues,
                    subtitleStyle = subtitleStyle,
                    showDualTranslation = showDualTranslation,
                    onPositionUpdate = onPositionUpdate,
                    onTogglePlay = onTogglePlay,
                    showPlayBadge = true,
                    showFullscreenButton = false,
                    onToggleFullscreen = {},
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { isFullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close Fullscreen", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun VideoStageFrame(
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
    showPlayBadge: Boolean,
    showFullscreenButton: Boolean,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(aspect, matchHeightConstraintsFirst = true)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val boxWidthDp = maxWidth.value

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

                                override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) = Unit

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

            // Live Animated VFX Overlays
            LiveVfxOverlayLayer(preset.vfxMode, preset.vignette)

            // Live Subtitle Overlay scaled proportionally to boxWidthDp (fixes mid-word wrapping!)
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
                            top = if (align == Alignment.TopCenter) 14.dp else 0.dp,
                            bottom = if (align == Alignment.BottomCenter) 14.dp else 0.dp
                        ),
                    contentAlignment = align
                ) {
                    LiveSubtitleOverlay(
                        cue = activeCue,
                        currentPositionMs = currentPositionMs,
                        style = subtitleStyle,
                        previewWidthDp = boxWidthDp,
                        showDualTranslation = showDualTranslation
                    )
                }
            }

            if (showPlayBadge && !isPlaying) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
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

            if (showFullscreenButton) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(onClick = onToggleFullscreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fullscreen,
                        contentDescription = "Fullscreen Preview",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (videoUri == null) {
                Text(
                    text = "DEMO",
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveVfxOverlayLayer(vfxMode: String?, vignette: Float) {
    if (vignette > 0.02f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = vignette.coerceIn(0f, 0.85f)))
                    )
                )
        )
    }

    when (vfxMode) {
        "VHS" -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 10f
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f
                    )
                    y += step
                }
            }
            Text(
                text = "● REC  VHS",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF4D6D),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        "NEON" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.5.dp, Brush.linearGradient(listOf(Color(0xFF06B6D4), Color(0xFFEC4899))), RoundedCornerShape(14.dp))
            )
        }
        "LIGHT_LEAK" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0x55FF6B35), Color.Transparent, Color(0x33FACC15))
                        )
                    )
            )
        }
        "LETTERBOX" -> {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Box(modifier = Modifier.fillMaxWidth().height(22.dp).background(Color.Black))
                Box(modifier = Modifier.fillMaxWidth().height(22.dp).background(Color.Black))
            }
        }
        "GRAIN" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.03f))
            )
        }
    }
}

@Composable
fun CapCutTimelineScrubber(
    currentPositionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    cues: List<SubtitleCue>,
    onTogglePlay: () -> Unit,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeDur = durationMs.coerceAtLeast(1000L)
    val progress = (currentPositionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
    var trackWidthPx by remember { mutableStateOf(1f) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A1C23))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Sleek CapCut-style precision progress bar + draggable playhead
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(safeDur) {
                        detectTapGestures { offset ->
                            val ratio = (offset.x / trackWidthPx).coerceIn(0f, 1f)
                            onSeekTo((ratio * safeDur).toLong())
                        }
                    }
                    .pointerInput(safeDur) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val ratio = (change.position.x / trackWidthPx).coerceIn(0f, 1f)
                            onSeekTo((ratio * safeDur).toLong())
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                // Track background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1C1E26))
                ) {
                    // Subtitle cue blocks inside timeline!
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        cues.forEach { cue ->
                            val startX = (cue.startMs.toFloat() / safeDur) * size.width
                            val endX = (cue.endMs.toFloat() / safeDur) * size.width
                            drawRect(
                                color = StudioElectricBlue.copy(alpha = 0.35f),
                                topLeft = Offset(startX, 2f),
                                size = androidx.compose.ui.geometry.Size((endX - startX).coerceAtLeast(3f), size.height - 4f)
                            )
                        }
                    }

                    // Active crimson progress fill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .background(StudioCrimson.copy(alpha = 0.88f))
                    )
                }

                // Crisp white vertical playhead needle
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceAtLeast(0.005f))
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(3.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White)
                    )
                }
            }

            Text(
                text = "${formatScrubTime(currentPositionMs)} / ${formatScrubTime(safeDur)}",
                fontSize = 11.sp,
                color = StudioTextSecondary
            )
        }
    }
}

private fun formatScrubTime(ms: Long): String {
    val sec = (ms / 1000).toInt()
    val tenths = ((ms % 1000) / 100).toInt()
    return String.format("%02d:%02d.%d", sec / 60, sec % 60, tenths)
}
