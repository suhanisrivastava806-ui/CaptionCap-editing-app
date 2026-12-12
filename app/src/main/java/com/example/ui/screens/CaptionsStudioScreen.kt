package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.Save
import com.example.data.SubtitleStyleCatalog
import com.example.data.TextEffectCatalog
import com.example.model.SubtitleAlignment
import com.example.model.SubtitleAnimation
import com.example.model.SubtitleBackgroundMode
import com.example.model.SubtitleFontKey
import com.example.model.SubtitleStyleCategory
import com.example.model.TextEffectFilter
import com.example.ui.components.CapCutTimelineScrubber
import com.example.ui.components.SubtitleStylePreviewCard
import com.example.ui.components.TextEffectPreviewTile
import com.example.ui.components.VideoStagePreview
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.StudioTileBorder
import com.example.ui.theme.StudioTileDark
import com.example.viewmodel.AiTaskState
import com.example.viewmodel.CaptionsToolbarTab
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
fun CaptionsStudioScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAutoGenerateDialog by remember { mutableStateOf(false) }
    var showTranslateDialog by remember { mutableStateOf(false) }
    var hintText by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("English") }
    var micNotice by remember { mutableStateOf<String?>(null) }
    var quickInputText by remember { mutableStateOf("") }
    var showEffectSearch by remember { mutableStateOf(false) }
    var effectsSubTab by remember { mutableStateOf(0) } // 0 = Flower Text FX, 1 = Animation & Container

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onVideoSelected(context, uri)
        }
    }

    val srtExporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.buildSrtContent().toByteArray())
                }
            } catch (_: Exception) {
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val matches = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.appendSpokenLineToSubtitles(spoken)
            }
        }
    }

    val launchSpeechDictation = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to generate live synced captions...")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            micNotice = "Speech recognition service is unavailable on this device. Use Auto Subtitles instead!"
        }
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSpeechDictation()
        } else {
            micNotice = "Microphone permission is needed for live voice dictation."
        }
    }

    val filteredStyles = remember(uiState.styleSearchQuery, uiState.selectedStyleCategory) {
        val q = uiState.styleSearchQuery.trim().lowercase()
        SubtitleStyleCatalog.allStyles.filter { style ->
            val matchesCategory = uiState.selectedStyleCategory == SubtitleStyleCategory.ALL ||
                style.category == uiState.selectedStyleCategory
            val matchesQuery = q.isEmpty() ||
                style.name.lowercase().contains(q) ||
                style.indexNumber.toString() == q
            matchesCategory && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
    ) {
        // Top Action Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    }
                    .testTag("captions_pick_video_btn"),
                color = StudioTileDark,
                border = BorderStroke(1.dp, StudioTileBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VideoLibrary,
                        contentDescription = "Pick Video",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Video", fontSize = 12.sp, color = StudioTextPrimary)
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showAutoGenerateDialog = true }
                    .testTag("captions_auto_generate_btn"),
                color = StudioCrimson
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = "Auto Subtitles",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Auto Subtitles", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) launchSpeechDictation()
                        else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                    .testTag("captions_mic_btn"),
                color = StudioTileDark,
                border = BorderStroke(1.dp, StudioTileBorder)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = "Voice Dictate",
                    tint = Color.White,
                    modifier = Modifier.padding(8.dp).size(18.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showTranslateDialog = true }
                    .testTag("captions_translate_btn"),
                color = StudioTileDark,
                border = BorderStroke(1.dp, StudioTileBorder)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Translate,
                    contentDescription = "Translate Captions",
                    tint = Color.White,
                    modifier = Modifier.padding(8.dp).size(18.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { srtExporter.launch("captions_${System.currentTimeMillis()}.srt") }
                    .testTag("captions_export_srt_btn"),
                color = StudioTileDark,
                border = BorderStroke(1.dp, StudioTileBorder)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = "Export SRT",
                    tint = StudioElectricBlue,
                    modifier = Modifier.padding(8.dp).size(18.dp)
                )
            }
        }

        // Task Feedback Banner
        when (val aiState = uiState.aiTaskState) {
            is AiTaskState.Loading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioElectricBlue.copy(alpha = 0.16f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = StudioElectricBlue)
                    Text(aiState.label, fontSize = 12.sp, color = StudioTextPrimary)
                }
            }
            is AiTaskState.Error -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioCrimson.copy(alpha = 0.2f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(aiState.message, fontSize = 12.sp, color = Color(0xFFFFB4C6), modifier = Modifier.weight(1f))
                    Text("Dismiss", fontSize = 12.sp, color = Color.White, modifier = Modifier.clickable { viewModel.clearAiState() })
                }
            }
            is AiTaskState.Success -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF065F46).copy(alpha = 0.45f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(aiState.message, fontSize = 12.sp, color = Color(0xFFA7F3D0), modifier = Modifier.weight(1f))
                    Text("OK", fontSize = 12.sp, color = Color.White, modifier = Modifier.clickable { viewModel.clearAiState() })
                }
            }
            AiTaskState.Idle -> Unit
        }

        micNotice?.let { msg ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(msg, fontSize = 12.sp, color = StudioTextSecondary, modifier = Modifier.weight(1f))
                Text("OK", fontSize = 12.sp, color = StudioElectricBlue, modifier = Modifier.clickable { micNotice = null })
            }
        }

        // Video Stage + Vertical 10-T Size Slider (Screenshot 2)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.42f)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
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
                    subtitleStyle = uiState.selectedSubtitleStyle,
                    textEffect = uiState.selectedTextEffect,
                    textOffsetX = uiState.textOffsetX,
                    textOffsetY = uiState.textOffsetY,
                    textScale = uiState.textScale,
                    textRotationDeg = uiState.textRotationDeg,
                    showTextHandles = uiState.showTextHandles,
                    stabilizeMode = uiState.stabilizeMode,
                    onDragText = { dx, dy -> viewModel.dragTextBox(dx, dy) },
                    onScaleText = { d -> viewModel.scaleTextBox(d) },
                    onRotateText = { d -> viewModel.rotateTextBox(d) },
                    onResetTextTransform = { viewModel.resetTextTransform() },
                    showDualTranslation = uiState.showDualTranslation,
                    onPositionUpdate = { viewModel.updatePlaybackPosition(it) },
                    onTogglePlay = { viewModel.togglePlayPause() },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Right-Side Vertical Text Size Rail (Screenshot 2: "10" to "T")
            Column(
                modifier = Modifier
                    .width(34.dp)
                    .fillMaxHeight()
                    .padding(start = 6.dp, top = 6.dp, bottom = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF14161D))
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${uiState.selectedSubtitleStyle.fontSizeSp}",
                    fontSize = 10.sp,
                    color = StudioTextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "+",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                viewModel.updateCustomStyle {
                                    it.copy(fontSizeSp = (it.fontSizeSp + 2).coerceAtMost(36))
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2D313D)),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        val frac = ((uiState.selectedSubtitleStyle.fontSizeSp - 10f) / 26f).coerceIn(0.1f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(frac)
                                .background(Color.White)
                        )
                    }
                    Text(
                        text = "-",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                viewModel.updateCustomStyle {
                                    it.copy(fontSizeSp = (it.fontSizeSp - 2).coerceAtLeast(10))
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.OpenWith,
                    contentDescription = "Toggle Drag Handles",
                    tint = if (uiState.showTextHandles) StudioElectricBlue else StudioTextSecondary,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { viewModel.toggleTextHandles() }
                )
            }
        }

        // Precision CapCut Timeline Scrubber with Cue Markers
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

        // Screenshot 2 Inline Text Input Bar ("Please input text" + checkmark + Save Draft)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = quickInputText,
                onValueChange = { quickInputText = it },
                placeholder = {
                    Text(
                        "Please input text",
                        fontSize = 12.sp,
                        color = StudioTextSecondary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF1A1C23),
                    unfocusedContainerColor = Color(0xFF1A1C23),
                    focusedBorderColor = StudioElectricBlue,
                    unfocusedBorderColor = Color(0xFF282B36),
                    focusedTextColor = StudioTextPrimary,
                    unfocusedTextColor = StudioTextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("captions_quick_input")
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1F222C))
                    .clickable {
                        viewModel.applyQuickTextInput(quickInputText)
                        quickInputText = ""
                    }
                    .testTag("captions_quick_apply_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Check, contentDescription = "Apply text", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1F222C))
                    .clickable { viewModel.saveCurrentDraft(context) }
                    .testTag("captions_save_draft_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Save, contentDescription = "Save Draft", tint = StudioElectricBlue, modifier = Modifier.size(18.dp))
            }
        }

        // IMG 2 Bottom Sheet: Drag Handle + 7-Icon Toolbar + 1,183+ Styles Grid
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.55f),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = StudioSurface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF4B4E59))
                    )
                }

                CaptionsToolbarRow(
                    activeTab = uiState.captionsToolbarTab,
                    onSelectTab = { viewModel.setCaptionsToolbarTab(it) }
                )

                when (uiState.captionsToolbarTab) {
                    CaptionsToolbarTab.STYLES -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = uiState.styleSearchQuery,
                                    onValueChange = { viewModel.updateStyleSearchQuery(it) },
                                    placeholder = {
                                        Text(
                                            "Search 1,180+ subtitle styles...",
                                            fontSize = 12.sp,
                                            color = StudioTextSecondary
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Search,
                                            contentDescription = "Search styles",
                                            tint = StudioTextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = StudioTileDark,
                                        unfocusedContainerColor = StudioTileDark,
                                        focusedBorderColor = StudioElectricBlue,
                                        unfocusedBorderColor = StudioTileBorder,
                                        focusedTextColor = StudioTextPrimary,
                                        unfocusedTextColor = StudioTextPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("subtitle_style_search")
                                )
                                Text(
                                    text = "${filteredStyles.size}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioElectricBlue,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StudioTileDark)
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(SubtitleStyleCategory.entries) { cat ->
                                    FilterChip(
                                        selected = uiState.selectedStyleCategory == cat,
                                        onClick = { viewModel.selectStyleCategory(cat) },
                                        label = { Text(cat.label, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color.White,
                                            selectedLabelColor = Color.Black,
                                            containerColor = StudioTileDark,
                                            labelColor = StudioTextSecondary
                                        )
                                    )
                                }
                            }

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize().testTag("subtitle_styles_grid")
                            ) {
                                items(filteredStyles, key = { it.id }) { style ->
                                    SubtitleStylePreviewCard(
                                        style = style,
                                        isSelected = uiState.selectedSubtitleStyle.id == style.id,
                                        onClick = { viewModel.selectSubtitleStyle(style) }
                                    )
                                }
                            }
                        }
                    }

                    CaptionsToolbarTab.EDIT_TEXT -> {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Edit Subtitle Cues (${uiState.subtitleCues.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StudioTextPrimary
                                    )
                                    Button(
                                        onClick = { viewModel.addSubtitleCueAtPlayhead() },
                                        colors = ButtonDefaults.buttonColors(containerColor = StudioCrimson),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text(" Add at Playhead", fontSize = 11.sp)
                                    }
                                }
                            }
                            items(uiState.subtitleCues, key = { it.id }) { cue ->
                                var draft by remember(cue.id, cue.fullText) { mutableStateOf(cue.fullText) }
                                Surface(
                                    color = StudioTileDark,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, StudioTileBorder)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${formatShortTime(cue.startMs)} → ${formatShortTime(cue.endMs)}",
                                                fontSize = 11.sp,
                                                color = StudioElectricBlue,
                                                modifier = Modifier.clickable {
                                                    viewModel.setPlaying(false)
                                                    viewModel.updatePlaybackPosition(cue.startMs + 50L)
                                                }
                                            )
                                            IconButton(
                                                onClick = { viewModel.deleteSubtitleCue(cue.id) },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.DeleteOutline,
                                                    contentDescription = "Delete cue",
                                                    tint = StudioTextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = draft,
                                                onValueChange = { draft = it },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = StudioTextPrimary,
                                                    unfocusedTextColor = StudioTextPrimary,
                                                    focusedBorderColor = StudioElectricBlue,
                                                    unfocusedBorderColor = StudioTileBorder
                                                )
                                            )
                                            Button(
                                                onClick = { viewModel.updateCueText(cue.id, draft) },
                                                colors = ButtonDefaults.buttonColors(containerColor = StudioElectricBlue)
                                            ) {
                                                Text("Apply", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CaptionsToolbarTab.FONTS -> {
                        LazyColumn(
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Italic", color = StudioTextPrimary)
                                    Switch(
                                        checked = uiState.selectedSubtitleStyle.isItalic,
                                        onCheckedChange = { checked ->
                                            viewModel.updateCustomStyle { it.copy(isItalic = checked) }
                                        }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("ALL CAPS", color = StudioTextPrimary)
                                    Switch(
                                        checked = uiState.selectedSubtitleStyle.isUppercase,
                                        onCheckedChange = { checked ->
                                            viewModel.updateCustomStyle { it.copy(isUppercase = checked) }
                                        }
                                    )
                                }
                            }
                            items(SubtitleFontKey.entries) { fontKey ->
                                val selected = uiState.selectedSubtitleStyle.fontKey == fontKey
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { viewModel.setStyleFont(fontKey) },
                                    color = if (selected) StudioElectricBlue.copy(alpha = 0.22f) else StudioTileDark,
                                    border = BorderStroke(1.dp, if (selected) StudioElectricBlue else StudioTileBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Pick a style — ${fontKey.label}",
                                            fontFamily = fontKey.fontFamily(),
                                            fontSize = 18.sp,
                                            color = StudioTextPrimary
                                        )
                                        if (selected) {
                                            Text("Active", fontSize = 11.sp, color = StudioElectricBlue)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CaptionsToolbarTab.COLORS -> {
                        val swatches = listOf(
                            Color.White, Color(0xFFD90B4C), Color(0xFF5B14E8), Color(0xFFF5D033),
                            Color(0xFF06B6D4), Color(0xFF10B981), Color(0xFFF97316), Color(0xFFEC4899),
                            Color(0xFF2563EB), Color(0xFF84CC16), Color(0xCC121318), Color.Black
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text("Text Color", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                ColorSwatchRow(swatches, uiState.selectedSubtitleStyle.textColor) {
                                    viewModel.setStyleColors(textColor = it)
                                }
                            }
                            item {
                                Text("Active Word Highlight Color", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                ColorSwatchRow(swatches, uiState.selectedSubtitleStyle.highlightColor) {
                                    viewModel.setStyleColors(highlightColor = it)
                                }
                            }
                            item {
                                Text("Background Pill / Box Color", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                ColorSwatchRow(swatches, uiState.selectedSubtitleStyle.backgroundColor) {
                                    viewModel.setStyleColors(backgroundColor = it)
                                }
                            }
                        }
                    }

                    CaptionsToolbarTab.ALIGN -> {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Horizontal Alignment", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(
                                    Triple(SubtitleAlignment.START, Icons.AutoMirrored.Filled.FormatAlignLeft, "Left"),
                                    Triple(SubtitleAlignment.CENTER, Icons.Filled.FormatAlignCenter, "Center"),
                                    Triple(SubtitleAlignment.END, Icons.AutoMirrored.Filled.FormatAlignRight, "Right")
                                ).forEach { (align, icon, label) ->
                                    val active = uiState.selectedSubtitleStyle.alignment == align
                                    OutlinedButton(
                                        onClick = { viewModel.setStyleAlignment(align) },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (active) StudioElectricBlue else StudioTileDark,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Text("Vertical Position", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf("Top" to 0.2f, "Middle" to 0.5f, "Bottom" to 0.82f).forEach { (label, bias) ->
                                    val active = kotlin.math.abs(uiState.selectedSubtitleStyle.verticalBias - bias) < 0.15f
                                    OutlinedButton(
                                        onClick = { viewModel.setStyleAlignment(uiState.selectedSubtitleStyle.alignment, bias) },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (active) StudioElectricBlue else StudioTileDark,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(label, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    CaptionsToolbarTab.SIZE -> {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Font Size: ${uiState.selectedSubtitleStyle.fontSizeSp}sp", color = StudioTextPrimary)
                            Slider(
                                value = uiState.selectedSubtitleStyle.fontSizeSp.toFloat(),
                                onValueChange = { v -> viewModel.updateCustomStyle { it.copy(fontSizeSp = v.toInt()) } },
                                valueRange = 14f..32f
                            )
                            Text("Corner Radius: ${uiState.selectedSubtitleStyle.cornerRadiusDp}dp", color = StudioTextPrimary)
                            Slider(
                                value = uiState.selectedSubtitleStyle.cornerRadiusDp.toFloat(),
                                onValueChange = { v -> viewModel.updateCustomStyle { it.copy(cornerRadiusDp = v.toInt()) } },
                                valueRange = 0f..28f
                            )
                            Text("Stroke Outline: ${uiState.selectedSubtitleStyle.strokeWidth.toInt()}px", color = StudioTextPrimary)
                            Slider(
                                value = uiState.selectedSubtitleStyle.strokeWidth,
                                onValueChange = { v -> viewModel.updateCustomStyle { it.copy(strokeWidth = v) } },
                                valueRange = 0f..10f
                            )
                        }
                    }

                    CaptionsToolbarTab.EFFECTS -> {
                        val filteredEffects = remember(
                            uiState.textEffectFilter,
                            uiState.textEffectSearchQuery,
                            uiState.recentTextEffectIds,
                            uiState.favoriteTextEffectIds
                        ) {
                            val q = uiState.textEffectSearchQuery.trim().lowercase()
                            val base = when (uiState.textEffectFilter) {
                                TextEffectFilter.NONE -> listOf(TextEffectCatalog.noneEffect) + TextEffectCatalog.allEffects
                                TextEffectFilter.RECENT -> TextEffectCatalog.allEffects.filter { it.id in uiState.recentTextEffectIds }
                                TextEffectFilter.FAVORITE -> TextEffectCatalog.allEffects.filter { it.id in uiState.favoriteTextEffectIds }
                                TextEffectFilter.HOT -> TextEffectCatalog.allEffects.filter { it.categoryTag == TextEffectFilter.HOT }
                                TextEffectFilter.DYNAMIC -> TextEffectCatalog.allEffects.filter { it.categoryTag == TextEffectFilter.DYNAMIC }
                            }
                            if (q.isEmpty()) base else TextEffectCatalog.allEffects.filter { it.name.lowercase().contains(q) }
                        }

                        Column(modifier = Modifier.fillMaxSize()) {
                            // Sub-tab switch: Text Effects (Screenshot 2) vs Word Animation
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Effects (${TextEffectCatalog.allEffects.size})" to 0, "Animation & Box" to 1).forEach { (label, idx) ->
                                    val active = effectsSubTab == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (active) StudioCrimson else StudioTileDark)
                                            .clickable { effectsSubTab = idx }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                }
                            }

                            if (effectsSubTab == 0) {
                                // Screenshot 2 Filter Row: Search | None | Recent | Favorite | Hot | Dynamic
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    item {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (showEffectSearch) StudioElectricBlue.copy(alpha = 0.25f) else Color(0xFF1D1F27))
                                                .clickable { showEffectSearch = !showEffectSearch }
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Outlined.Search, contentDescription = "Search effects", tint = Color.White, modifier = Modifier.size(14.dp))
                                            Text("Search", fontSize = 11.sp, color = Color.White)
                                        }
                                    }
                                    item {
                                        Icon(
                                            imageVector = Icons.Outlined.Block,
                                            contentDescription = "Clear text effect",
                                            tint = if (uiState.selectedTextEffect.id == "fx_none") StudioCrimson else StudioTextSecondary,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable { viewModel.selectTextEffect(TextEffectCatalog.noneEffect) }
                                        )
                                    }
                                    items(listOf(TextEffectFilter.RECENT, TextEffectFilter.FAVORITE, TextEffectFilter.HOT, TextEffectFilter.DYNAMIC)) { filter ->
                                        val selected = uiState.textEffectFilter == filter
                                        Text(
                                            text = filter.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) StudioCrimson else StudioTextSecondary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { viewModel.setTextEffectFilter(filter) }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                if (showEffectSearch) {
                                    OutlinedTextField(
                                        value = uiState.textEffectSearchQuery,
                                        onValueChange = { viewModel.updateTextEffectSearch(it) },
                                        placeholder = { Text("Search Golden, Flame, Glitch, Matrix...", fontSize = 12.sp, color = StudioTextSecondary) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = StudioTileDark,
                                            unfocusedContainerColor = StudioTileDark,
                                            focusedBorderColor = StudioElectricBlue,
                                            unfocusedBorderColor = StudioTileBorder,
                                            focusedTextColor = StudioTextPrimary,
                                            unfocusedTextColor = StudioTextPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                            .height(46.dp)
                                    )
                                }

                                // 4-Column Flower Text Effects Grid matching Screenshot 2
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize().testTag("text_effects_grid")
                                ) {
                                    items(filteredEffects, key = { it.id }) { effect ->
                                        TextEffectPreviewTile(
                                            effect = effect,
                                            isSelected = uiState.selectedTextEffect.id == effect.id,
                                            isFavorite = effect.id in uiState.favoriteTextEffectIds,
                                            onClick = { viewModel.selectTextEffect(effect) },
                                            onToggleFavorite = { viewModel.toggleFavoriteTextEffect(effect.id) }
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        Text("Word Animation & Highlight Effect", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                                    }
                                    items(SubtitleAnimation.entries) { anim ->
                                        val active = uiState.selectedSubtitleStyle.animation == anim
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { viewModel.setStyleAnimation(anim) },
                                            color = if (active) StudioCrimson.copy(alpha = 0.25f) else StudioTileDark,
                                            border = BorderStroke(1.dp, if (active) StudioCrimson else StudioTileBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(anim.label, color = StudioTextPrimary, fontWeight = FontWeight.Medium)
                                                if (active) Text("Active", color = StudioCrimson, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                    item {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Background Container Mode", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                                    }
                                    items(SubtitleBackgroundMode.entries) { mode ->
                                        val active = uiState.selectedSubtitleStyle.backgroundMode == mode
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { viewModel.updateCustomStyle { it.copy(backgroundMode = mode) } },
                                            color = if (active) StudioPurple.copy(alpha = 0.28f) else StudioTileDark,
                                            border = BorderStroke(1.dp, if (active) StudioPurple else StudioTileBorder)
                                        ) {
                                            Text(
                                                text = mode.name.replace('_', ' '),
                                                color = StudioTextPrimary,
                                                modifier = Modifier.padding(12.dp),
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAutoGenerateDialog) {
        AlertDialog(
            onDismissRequest = { showAutoGenerateDialog = false },
            containerColor = StudioSurfaceElevated,
            title = { Text("Auto Subtitles Generator", color = StudioTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (uiState.selectedVideoUri != null) {
                            "Scans your video's real audio speech pauses and syncs timed captions. Paste optional spoken script below for exact word alignment:"
                        } else {
                            "Paste your voiceover script or topic below to generate timed word-by-word captions:"
                        },
                        fontSize = 13.sp,
                        color = StudioTextSecondary
                    )
                    OutlinedTextField(
                        value = hintText,
                        onValueChange = { hintText = it },
                        placeholder = { Text("Paste script or leave blank for auto speech-beat cues...") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = StudioTextPrimary,
                            unfocusedTextColor = StudioTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = selectedLang,
                        onValueChange = { selectedLang = it },
                        label = { Text("Language") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = StudioTextPrimary,
                            unfocusedTextColor = StudioTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAutoGenerateDialog = false
                        viewModel.generateAutoSubtitles(context, hintText, selectedLang.ifBlank { "English" })
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioCrimson)
                ) {
                    Text("Sync Subtitles")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAutoGenerateDialog = false }) {
                    Text("Cancel", color = StudioTextSecondary)
                }
            }
        )
    }

    if (showTranslateDialog) {
        val languages = listOf("Spanish", "Hindi", "French", "Japanese", "Korean", "Arabic", "Portuguese", "German")
        AlertDialog(
            onDismissRequest = { showTranslateDialog = false },
            containerColor = StudioSurfaceElevated,
            title = { Text("Translate Active Captions", color = StudioTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select a language for dual-track translation:", fontSize = 13.sp, color = StudioTextSecondary)
                    languages.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { lang ->
                                OutlinedButton(
                                    onClick = {
                                        showTranslateDialog = false
                                        viewModel.translateCurrentSubtitles(lang)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(lang, fontSize = 12.sp, color = StudioTextPrimary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTranslateDialog = false }) {
                    Text("Close", color = StudioTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CaptionsToolbarRow(
    activeTab: CaptionsToolbarTab,
    onSelectTab: (CaptionsToolbarTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolbarIconSlot(
            selected = activeTab == CaptionsToolbarTab.EDIT_TEXT,
            onClick = { onSelectTab(CaptionsToolbarTab.EDIT_TEXT) },
            tag = "toolbar_edit_text"
        ) { tint ->
            Icon(Icons.Outlined.Edit, contentDescription = "Edit Text", tint = tint, modifier = Modifier.size(20.dp))
        }

        ToolbarIconSlot(
            selected = activeTab == CaptionsToolbarTab.STYLES,
            onClick = { onSelectTab(CaptionsToolbarTab.STYLES) },
            tag = "toolbar_styles"
        ) { tint ->
            Icon(Icons.Outlined.Layers, contentDescription = "Styles", tint = tint, modifier = Modifier.size(20.dp))
        }

        ToolbarIconSlot(
            selected = activeTab == CaptionsToolbarTab.FONTS,
            onClick = { onSelectTab(CaptionsToolbarTab.FONTS) },
            tag = "toolbar_fonts"
        ) { tint ->
            Text("Aa", color = tint, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        ToolbarIconSlot(
            selected = activeTab == CaptionsToolbarTab.COLORS,
            onClick = { onSelectTab(CaptionsToolbarTab.COLORS) },
            tag = "toolbar_colors"
        ) { _ ->
            Canvas(modifier = Modifier.size(22.dp)) {
                val sweep = Brush.sweepGradient(
                    listOf(
                        Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                    )
                )
                drawCircle(brush = sweep, style = Stroke(width = 7f))
            }
        }

        ToolbarIconSlot(
            selected = activeTab == CaptionsToolbarTab.ALIGN,
            onClick = { onSelectTab(CaptionsToolbarTab.ALIGN) },
            tag = "toolbar_align"
        ) { tint ->
            Text("≡A", color = tint, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        ToolbarIconSlot(
            selected = activeTab == CaptionsToolbarTab.SIZE,
            onClick = { onSelectTab(CaptionsToolbarTab.SIZE) },
            tag = "toolbar_size"
        ) { tint ->
            Text("A+", color = tint, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        ToolbarIconSlot(
            selected = activeTab == CaptionsToolbarTab.EFFECTS,
            onClick = { onSelectTab(CaptionsToolbarTab.EFFECTS) },
            tag = "toolbar_effects"
        ) { tint ->
            Text("Å", color = tint, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ToolbarIconSlot(
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    content: @Composable (Color) -> Unit
) {
    val bg = if (selected) Color(0xFFE9EBF0) else Color.Transparent
    val tint = if (selected) Color(0xFF101218) else Color(0xFFD1D5DB)
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        content(tint)
    }
}

@Composable
private fun ColorSwatchRow(
    colors: List<Color>,
    selected: Color,
    onSelect: (Color) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(colors) { color ->
            val isSelected = color == selected
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) StudioElectricBlue else Color.White.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(color) }
            )
        }
    }
}

private fun formatShortTime(ms: Long): String {
    val sec = (ms / 1000).toInt()
    val tenths = ((ms % 1000) / 100).toInt()
    val m = sec / 60
    val s = sec % 60
    return String.format("%02d:%02d.%d", m, s, tenths)
}
