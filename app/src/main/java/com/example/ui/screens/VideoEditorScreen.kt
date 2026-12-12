package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EditorPreset
import com.example.ui.components.CapCutTimelineScrubber
import com.example.ui.components.VideoStagePreview
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.StudioTileBorder
import com.example.ui.theme.StudioTileDark
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
fun VideoEditorScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    onOpenCaptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCaptionsOverlay by remember { mutableStateOf(true) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onVideoSelected(context, uri)
        }
    }

    val luts = remember {
        listOf(
            "Natural" to EditorPreset(),
            "Teal & Orange" to EditorPreset(contrast = 1.15f, saturation = 1.25f, warmth = 0.25f, vignette = 0.2f),
            "Noir Matte" to EditorPreset(contrast = 1.22f, saturation = 0.1f, vignette = 0.45f),
            "Cyber Neon" to EditorPreset(contrast = 1.2f, saturation = 1.45f, warmth = -0.35f, vignette = 0.25f, vfxMode = "NEON"),
            "Golden Hour" to EditorPreset(brightness = 0.05f, saturation = 1.2f, warmth = 0.45f, vfxMode = "LIGHT_LEAK"),
            "Nordic Cool" to EditorPreset(contrast = 1.08f, saturation = 0.85f, warmth = -0.4f)
        )
    }

    val vfxOptions = remember {
        listOf(
            "None" to null,
            "Night Rays" to "NIGHT_RAYS",
            "Ink Particles" to "INK_PARTICLES",
            "Cyber Glitch" to "GLITCH",
            "VHS Retro" to "VHS",
            "Cyber Neon" to "NEON",
            "Light Leak" to "LIGHT_LEAK",
            "2.39 Cinema" to "LETTERBOX",
            "Film Grain" to "GRAIN"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioTileDark),
                modifier = Modifier.testTag("video_edit_pick_btn")
            ) {
                Icon(Icons.Outlined.VideoLibrary, contentDescription = "Import Video", modifier = Modifier.size(16.dp))
                Text(" Import", fontSize = 12.sp)
            }

            Button(
                onClick = onOpenCaptions,
                colors = ButtonDefaults.buttonColors(containerColor = StudioCrimson),
                modifier = Modifier.weight(1f).testTag("video_edit_captions_btn")
            ) {
                Icon(Icons.Outlined.ClosedCaption, contentDescription = "Add Captions", modifier = Modifier.size(16.dp))
                Text(" Captions", fontSize = 12.sp)
            }

            Button(
                onClick = { viewModel.exportTrimmedVideo(context) },
                colors = ButtonDefaults.buttonColors(containerColor = StudioElectricBlue),
                modifier = Modifier.testTag("video_edit_export_btn")
            ) {
                Icon(Icons.Outlined.Download, contentDescription = "Export MP4", modifier = Modifier.size(16.dp))
                Text(" MP4", fontSize = 12.sp)
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { viewModel.updateVideoPreset { EditorPreset() }; viewModel.setPlaybackSpeed(1f) },
                color = StudioTileDark,
                border = BorderStroke(1.dp, StudioTileBorder)
            ) {
                Icon(
                    Icons.Outlined.Restore,
                    contentDescription = "Reset",
                    tint = Color.White,
                    modifier = Modifier.padding(9.dp).size(18.dp)
                )
            }
        }

        uiState.activeVideoFeatureName?.let { name ->
            Text(
                text = "Active Preset: $name",
                fontSize = 11.sp,
                color = StudioElectricBlue,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
            )
        }

        // Video Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.40f)
                .padding(horizontal = 12.dp)
        ) {
            VideoStagePreview(
                videoUri = uiState.selectedVideoUri,
                isPlaying = uiState.isPlaying,
                currentPositionMs = uiState.currentPositionMs,
                durationMs = uiState.videoDurationMs,
                trimStartRatio = uiState.trimStartRatio,
                trimEndRatio = uiState.trimEndRatio,
                playbackSpeed = uiState.playbackSpeed,
                preset = uiState.videoPreset,
                cues = uiState.subtitleCues,
                subtitleStyle = if (showCaptionsOverlay) uiState.selectedSubtitleStyle else null,
                textEffect = uiState.selectedTextEffect,
                textOffsetX = uiState.textOffsetX,
                textOffsetY = uiState.textOffsetY,
                textScale = uiState.textScale,
                textRotationDeg = uiState.textRotationDeg,
                stabilizeMode = uiState.stabilizeMode,
                showDualTranslation = uiState.showDualTranslation,
                onPositionUpdate = { viewModel.updatePlaybackPosition(it) },
                onTogglePlay = { viewModel.togglePlayPause() },
                modifier = Modifier.fillMaxSize()
            )
        }

        CapCutTimelineScrubber(
            currentPositionMs = uiState.currentPositionMs,
            durationMs = uiState.videoDurationMs,
            isPlaying = uiState.isPlaying,
            cues = uiState.subtitleCues,
            onTogglePlay = { viewModel.togglePlayPause() },
            onSeekTo = { pos ->
                viewModel.setPlaying(false)
                viewModel.updatePlaybackPosition(pos)
            }
        )

        // Editor Controls
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.60f),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = StudioSurface
        ) {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Real Filmstrip Timeline Strip
                if (uiState.videoFilmstrip.isNotEmpty()) {
                    item {
                        Text("Video Filmstrip", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black),
                            horizontalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            uiState.videoFilmstrip.forEach { frame ->
                                Image(
                                    bitmap = frame.asImageBitmap(),
                                    contentDescription = "Timeline frame",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // Live VFX Overlays
                item {
                    Text("Live Video VFX (CapCut / VN)", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(vfxOptions) { (label, mode) ->
                            val selected = uiState.videoPreset.vfxMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.updateVideoPreset { it.copy(vfxMode = mode) } },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioCrimson,
                                    selectedLabelColor = Color.White,
                                    containerColor = StudioTileDark,
                                    labelColor = StudioTextSecondary
                                )
                            )
                        }
                    }
                }

                // Aspect Ratio & Captions Toggle
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Canvas Ratio", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                        FilterChip(
                            selected = showCaptionsOverlay,
                            onClick = { showCaptionsOverlay = !showCaptionsOverlay },
                            label = { Text(if (showCaptionsOverlay) "CC Visible" else "CC Hidden", fontSize = 11.sp) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("9:16", "16:9", "1:1", "4:5").forEach { ratio ->
                            val selected = uiState.videoPreset.aspectRatioLabel == ratio
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.updateVideoPreset { it.copy(aspectRatioLabel = ratio) } },
                                label = { Text(ratio) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioElectricBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = StudioTileDark,
                                    labelColor = StudioTextSecondary
                                )
                            )
                        }
                    }
                }

                // Trim Timeline
                item {
                    val startSec = (uiState.videoDurationMs * uiState.trimStartRatio / 1000f)
                    val endSec = (uiState.videoDurationMs * uiState.trimEndRatio / 1000f)
                    Text(
                        text = "Trim Clip: ${String.format("%.1fs", startSec)} → ${String.format("%.1fs", endSec)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioTextPrimary
                    )
                    RangeSlider(
                        value = uiState.trimStartRatio..uiState.trimEndRatio,
                        onValueChange = { range -> viewModel.setTrimRange(range.start, range.endInclusive) },
                        valueRange = 0f..1f
                    )
                }

                // Speed Ramp
                item {
                    Text(
                        text = "Speed Ramp: ${String.format("%.2fx", uiState.playbackSpeed)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioTextPrimary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)) { spd ->
                            val active = kotlin.math.abs(uiState.playbackSpeed - spd) < 0.05f
                            FilterChip(
                                selected = active,
                                onClick = { viewModel.setPlaybackSpeed(spd) },
                                label = { Text("${spd}x") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioCrimson,
                                    selectedLabelColor = Color.White,
                                    containerColor = StudioTileDark,
                                    labelColor = StudioTextSecondary
                                )
                            )
                        }
                    }
                }

                // Color LUTs
                item {
                    Text("Color Grading LUTs", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(luts) { (name, lut) ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.updateVideoPreset { cur ->
                                            lut.copy(aspectRatioLabel = cur.aspectRatioLabel)
                                        }
                                    },
                                color = StudioTileDark,
                                border = BorderStroke(1.dp, StudioTileBorder)
                            ) {
                                Text(name, color = StudioTextPrimary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                            }
                        }
                    }
                }

                // Fine Color Adjustments
                item {
                    Text("Exposure: ${(uiState.videoPreset.brightness * 100).toInt()}%", color = StudioTextSecondary, fontSize = 12.sp)
                    Slider(
                        value = uiState.videoPreset.brightness,
                        onValueChange = { v -> viewModel.updateVideoPreset { it.copy(brightness = v) } },
                        valueRange = -0.35f..0.35f
                    )
                    Text("Contrast: ${String.format("%.2f", uiState.videoPreset.contrast)}", color = StudioTextSecondary, fontSize = 12.sp)
                    Slider(
                        value = uiState.videoPreset.contrast,
                        onValueChange = { v -> viewModel.updateVideoPreset { it.copy(contrast = v) } },
                        valueRange = 0.5f..1.8f
                    )
                    Text("Saturation: ${String.format("%.2f", uiState.videoPreset.saturation)}", color = StudioTextSecondary, fontSize = 12.sp)
                    Slider(
                        value = uiState.videoPreset.saturation,
                        onValueChange = { v -> viewModel.updateVideoPreset { it.copy(saturation = v) } },
                        valueRange = 0f..2f
                    )
                    Text("Vignette: ${(uiState.videoPreset.vignette * 100).toInt()}%", color = StudioTextSecondary, fontSize = 12.sp)
                    Slider(
                        value = uiState.videoPreset.vignette,
                        onValueChange = { v -> viewModel.updateVideoPreset { it.copy(vignette = v) } },
                        valueRange = 0f..0.8f
                    )
                }
            }
        }
    }
}
