package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PhotoFilter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AiToolMode
import com.example.ui.theme.BangersFamily
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.StudioTileBorder
import com.example.ui.theme.StudioTileDark
import com.example.viewmodel.AiTaskState
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
fun AiCreatorStudioScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    onOpenCaptions: () -> Unit,
    onOpenImageEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeMode = uiState.activeAiMode
    var promptInput by remember(activeMode) { mutableStateOf("") }
    var targetLanguage by remember { mutableStateOf("Spanish") }

    val languages = remember {
        listOf("English", "Spanish", "Hindi", "French", "Japanese", "Korean", "Arabic", "Portuguese", "German")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Creator & Link Studio",
                style = MaterialTheme.typography.headlineMedium,
                color = StudioTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiToolMode.entries) { mode ->
                    val selected = activeMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setAiMode(mode) },
                        label = { Text(mode.title, fontSize = 12.sp) },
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

        item {
            Surface(
                color = StudioSurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StudioTileBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = activeMode.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = StudioTextPrimary
                    )
                    Text(
                        text = activeMode.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioTextSecondary
                    )

                    if (activeMode == AiToolMode.VIDEO_TRANSLATION || activeMode == AiToolMode.CAPTION_TRANSLATION) {
                        Text("Target Language", fontSize = 12.sp, color = StudioTextPrimary, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(languages) { lang ->
                                FilterChip(
                                    selected = targetLanguage == lang,
                                    onClick = { targetLanguage = lang },
                                    label = { Text(lang, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    if (activeMode == AiToolMode.AI_GIF) {
                        GifPreviewWidget(uiState, viewModel)
                        Button(
                            onClick = { viewModel.exportGifToGallery(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioElectricBlue),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" Export Animated .GIF to Gallery")
                        }
                    }

                    if (activeMode != AiToolMode.CAPTION_TRANSLATION) {
                        OutlinedTextField(
                            value = promptInput,
                            onValueChange = { promptInput = it },
                            placeholder = { Text(activeMode.placeholder, color = StudioTextSecondary, fontSize = 13.sp) },
                            minLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = StudioTextPrimary,
                                unfocusedTextColor = StudioTextPrimary,
                                focusedBorderColor = StudioElectricBlue,
                                unfocusedBorderColor = StudioTileBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_studio_prompt_input")
                        )
                    }

                    Button(
                        onClick = {
                            val effectiveInput = promptInput.ifBlank {
                                when (activeMode) {
                                    AiToolMode.TIKTOK_LINK -> "Viral 15-second editing tutorial hook about auto subtitles"
                                    AiToolMode.YOUTUBE_LINK -> "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
                                    AiToolMode.ALIGN_SCRIPT -> "It's written here, whatever I'm saying. Pick from over one thousand viral styles."
                                    else -> "Modern vertical creator reel with punchy pacing and auto captions"
                                }
                            }
                            viewModel.runCreatorWorkflow(activeMode, effectiveInput, targetLanguage)
                        },
                        enabled = uiState.aiTaskState !is AiTaskState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_studio_generate_btn")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = when (activeMode) {
                                AiToolMode.YOUTUBE_LINK -> " Fetch YouTube Info & Captions"
                                AiToolMode.TIKTOK_LINK -> " Fetch TikTok Hook & Captions"
                                AiToolMode.CAPTION_TRANSLATION -> " Translate Active Subtitles"
                                AiToolMode.ALIGN_SCRIPT -> " Align Script Timestamps"
                                else -> " Generate Studio Output"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Status Feedback
        item {
            when (val task = uiState.aiTaskState) {
                is AiTaskState.Loading -> {
                    Surface(color = StudioTileDark, shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = StudioElectricBlue)
                            Text(task.label, color = StudioTextPrimary, fontSize = 13.sp)
                        }
                    }
                }
                is AiTaskState.Error -> {
                    Surface(
                        color = StudioCrimson.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioCrimson)
                    ) {
                        Text(
                            text = task.message,
                            color = Color(0xFFFFB4C6),
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth().padding(14.dp)
                        )
                    }
                }
                is AiTaskState.Success -> {
                    Surface(
                        color = Color(0xFF065F46).copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(task.message, color = Color(0xFFA7F3D0), fontSize = 13.sp, modifier = Modifier.weight(1f))
                            if (activeMode == AiToolMode.CAPTION_TRANSLATION || activeMode == AiToolMode.ALIGN_SCRIPT) {
                                Button(
                                    onClick = onOpenCaptions,
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioElectricBlue)
                                ) {
                                    Text("View Captions", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                AiTaskState.Idle -> Unit
            }
        }

        // Studio Cover Artwork Preview
        if (activeMode == AiToolMode.AI_IMAGE && uiState.aiImageBitmap != null) {
            item {
                Surface(
                    color = StudioTileDark,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StudioTileBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            bitmap = uiState.aiImageBitmap.asImageBitmap(),
                            contentDescription = "Generated Studio Artwork",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Button(
                            onClick = onOpenImageEdit,
                            colors = ButtonDefaults.buttonColors(containerColor = StudioElectricBlue),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.PhotoFilter, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" Open in Image Editor")
                        }
                    }
                }
            }
        }

        // Fetched YouTube / TikTok / Scene Plan Output
        uiState.aiPlanResult?.let { plan ->
            item {
                Surface(
                    color = StudioSurfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StudioElectricBlue.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!plan.sourceThumbnailUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = plan.sourceThumbnailUrl,
                                contentDescription = "Video Thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        Text(plan.title, style = MaterialTheme.typography.titleLarge, color = StudioTextPrimary)
                        if (!plan.sourceAuthor.isNullOrBlank()) {
                            Text("Creator: ${plan.sourceAuthor}", fontSize = 12.sp, color = StudioElectricBlue)
                        }
                        if (plan.hookSummary.isNotBlank()) {
                            Text(plan.hookSummary, style = MaterialTheme.typography.bodyMedium, color = StudioTextSecondary)
                        }
                        if (plan.cues.isNotEmpty()) {
                            Button(
                                onClick = {
                                    viewModel.applyPlanCaptionsToStudio()
                                    onOpenCaptions()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StudioPurple),
                                modifier = Modifier.fillMaxWidth().testTag("ai_push_captions_btn")
                            ) {
                                Icon(Icons.Outlined.ClosedCaption, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(" Load ${plan.cues.size} Captions into Subtitle Studio")
                            }
                        }
                    }
                }
            }

            items(plan.scenes) { scene ->
                Surface(
                    color = StudioTileDark,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioTileBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Scene ${scene.sceneNumber}", fontWeight = FontWeight.Bold, color = StudioElectricBlue, fontSize = 13.sp)
                            Text(scene.timestampRange, color = StudioTextSecondary, fontSize = 12.sp)
                        }
                        Text("Camera: ${scene.cameraDirection}", color = Color(0xFFFACC15), fontSize = 12.sp)
                        Text("Visual: ${scene.visualPrompt}", color = StudioTextSecondary, fontSize = 12.sp)
                        if (scene.spokenLine.isNotBlank()) {
                            Text(
                                text = "“${scene.spokenLine}”",
                                color = StudioTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GifPreviewWidget(
    uiState: StudioUiState,
    viewModel: StudioViewModel
) {
    val infinite = rememberInfiniteTransition(label = "gifLoop")
    val duration = (1200 / uiState.gifFps.coerceIn(6, 30) * 10).coerceIn(350, 2200)
    val bounce by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gifScale"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_studio_presenter_1796985995471),
                contentDescription = "GIF Loop Preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = bounce
                        scaleY = bounce
                    }
            )
            Text(
                text = uiState.gifTopCaption.uppercase(),
                fontFamily = BangersFamily,
                fontSize = 24.sp,
                color = Color(0xFFFACC15),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            )
            Text(
                text = uiState.gifBottomCaption.uppercase(),
                fontFamily = BangersFamily,
                fontSize = 22.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .background(StudioCrimson.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            )
        }

        OutlinedTextField(
            value = uiState.gifTopCaption,
            onValueChange = { viewModel.updateGifSettings(top = it) },
            label = { Text("GIF Top Text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.gifBottomCaption,
            onValueChange = { viewModel.updateGifSettings(bottom = it) },
            label = { Text("GIF Bottom Text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Loop Speed: ${uiState.gifFps} FPS", fontSize = 12.sp, color = StudioTextSecondary)
        Slider(
            value = uiState.gifFps.toFloat(),
            onValueChange = { viewModel.updateGifSettings(fps = it.toInt()) },
            valueRange = 8f..30f
        )
    }
}
