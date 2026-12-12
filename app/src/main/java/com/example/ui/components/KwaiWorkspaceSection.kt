package com.example.ui.components

import android.content.Context
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.FilterTiltShift
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.TextEffectCatalog
import com.example.model.LocalDraft
import com.example.model.StudioDestination
import com.example.model.StudioMaterialItem
import com.example.model.TrendingEffectCard
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.StudioTileBorder
import com.example.ui.theme.StudioTileDark
import com.example.viewmodel.CaptionsToolbarTab
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel
import java.io.File

@Composable
fun KwaiWorkspaceSection(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    onNavigate: (StudioDestination) -> Unit
) {
    val context = LocalContext.current
    var showMaterialDialog by remember { mutableStateOf(false) }
    var showRecycleBin by remember { mutableStateOf(false) }
    var batchMode by remember { mutableStateOf(false) }
    var selectedBatchIds by remember { mutableStateOf(setOf<String>()) }
    var quickPage by remember { mutableIntStateOf(0) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadSavedDrafts(context)
    }

    val newEditPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onVideoSelected(context, uri)
            viewModel.saveCurrentDraft(context, "New Edit Clip")
            onNavigate(StudioDestination.VIDEO_EDIT)
        }
    }

    val cameraVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            viewModel.onVideoSelected(context, uri)
            viewModel.saveCurrentDraft(context, "Camera Recording")
            onNavigate(StudioDestination.VIDEO_EDIT)
        }
    }

    val launchCameraCapture = {
        try {
            val outFile = File(context.cacheDir, "cam_${System.currentTimeMillis()}.mp4")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            pendingCameraUri = uri
            cameraVideoLauncher.launch(uri)
        } catch (_: Exception) {
            onNavigate(StudioDestination.VIDEO_EDIT)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Screenshot 1 Hero Card: "+ New editing" with "All Tools Free" badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF3E1928),
                            Color(0xFF491E2D),
                            Color(0xFF1E222E)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp))
                .clickable {
                    newEditPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                }
                .testTag("kwai_new_editing_hero")
                .padding(12.dp)
        ) {
            // Top-right "All Tools Free" badge matching Screenshot 1
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.42f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "All Tools Free",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "New editing",
                        tint = Color(0xFF1F161A),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "New editing",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        // Screenshot 1: 5x2 Quick Tools Grid (with 2-page indicator)
        val page1 = listOf(
            Triple("Camera", Icons.Outlined.CameraAlt) { launchCameraCapture() },
            Triple("Material", Icons.Outlined.Inventory2) { showMaterialDialog = true },
            Triple("Beauty", Icons.Outlined.FaceRetouchingNatural) {
                viewModel.applyBeautyRetouch()
                onNavigate(StudioDestination.IMAGE_EDIT)
            },
            Triple("Animation", Icons.Outlined.Animation) {
                viewModel.setCaptionsToolbarTab(CaptionsToolbarTab.EFFECTS)
                onNavigate(StudioDestination.CAPTIONS)
            },
            Triple("Filter", Icons.Outlined.FilterTiltShift) {
                onNavigate(StudioDestination.VIDEO_EDIT)
            },
            Triple("Denoise", Icons.Outlined.GraphicEq) {
                viewModel.applyDenoisePreset()
                onNavigate(StudioDestination.VIDEO_EDIT)
            },
            Triple("Transition", Icons.Outlined.SwapHoriz) {
                viewModel.applyTrendingEffect(TextEffectCatalog.trendingCards.first())
                onNavigate(StudioDestination.VIDEO_EDIT)
            },
            Triple("Stabilize", Icons.Outlined.AutoFixHigh) {
                viewModel.toggleStabilizeMode()
                onNavigate(StudioDestination.VIDEO_EDIT)
            },
            Triple("Speed", Icons.Outlined.Speed) {
                onNavigate(StudioDestination.VIDEO_EDIT)
            },
            Triple("Photo Edit", Icons.Outlined.PhotoLibrary) {
                onNavigate(StudioDestination.IMAGE_EDIT)
            }
        )

        val page2 = listOf(
            Triple("Text FX", Icons.Outlined.AutoAwesome) {
                viewModel.setCaptionsToolbarTab(CaptionsToolbarTab.EFFECTS)
                onNavigate(StudioDestination.CAPTIONS)
            },
            Triple("Captions", Icons.Outlined.MovieFilter) {
                viewModel.setCaptionsToolbarTab(CaptionsToolbarTab.STYLES)
                onNavigate(StudioDestination.CAPTIONS)
            },
            Triple("Trim MP4", Icons.Outlined.Videocam) {
                onNavigate(StudioDestination.VIDEO_EDIT)
            },
            Triple("Save Draft", Icons.Outlined.Edit) {
                viewModel.saveCurrentDraft(context)
            },
            Triple("All Tools", Icons.Outlined.AutoFixHigh) {
                onNavigate(StudioDestination.ALL_FEATURES)
            }
        )

        val activeTools = if (quickPage == 0) page1 else page2
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            activeTools.chunked(5).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row.forEach { (label, icon, action) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = action)
                                .padding(vertical = 4.dp)
                                .testTag("quick_tool_${label.lowercase().replace(" ", "_")}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                color = StudioTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2-dot pager pill matching Screenshot 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { quickPage = if (quickPage == 0) 1 else 0 },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(if (quickPage == 0) 16.dp else 6.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (quickPage == 0) Color.White else Color(0xFF4B5563))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .width(if (quickPage == 1) 16.dp else 6.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (quickPage == 1) Color.White else Color(0xFF4B5563))
                )
            }
        }

        // Screenshot 1: Trending Visual Effect Cards Carousel
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.applyTrendingEffect(TextEffectCatalog.trendingCards.first())
                        onNavigate(StudioDestination.VIDEO_EDIT)
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trending",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = StudioTextPrimary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = "See Trending",
                    tint = StudioTextSecondary
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(TextEffectCatalog.trendingCards, key = { it.id }) { card ->
                    TrendingEffectCardTile(
                        card = card,
                        onClick = {
                            viewModel.applyTrendingEffect(card)
                            onNavigate(StudioDestination.VIDEO_EDIT)
                        }
                    )
                }
            }
        }

        // Screenshot 1: Local Draft + Recycle Bin + Batch Management
        val activeDrafts = remember(uiState.localDrafts, showRecycleBin) {
            uiState.localDrafts.filter { it.isTrashed == showRecycleBin }
        }
        val trashedCount = remember(uiState.localDrafts) {
            uiState.localDrafts.count { it.isTrashed }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (showRecycleBin) "Recycle Bin" else "Local Draft",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StudioTextPrimary
                    )
                    Text(
                        text = "+ Save",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StudioElectricBlue,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(StudioTileDark)
                            .clickable { viewModel.saveCurrentDraft(context) }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                showRecycleBin = !showRecycleBin
                                batchMode = false
                                selectedBatchIds = emptySet()
                            }
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (showRecycleBin) Icons.Outlined.RestoreFromTrash else Icons.Outlined.DeleteOutline,
                            contentDescription = "Recycle Bin",
                            tint = if (showRecycleBin) StudioCrimson else StudioTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (trashedCount > 0) "Recycle Bin ($trashedCount)" else "Recycle Bin",
                            fontSize = 12.sp,
                            color = if (showRecycleBin) StudioCrimson else StudioTextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (batchMode && selectedBatchIds.isNotEmpty()) {
                                    viewModel.batchMoveDraftsToRecycleBin(context, selectedBatchIds)
                                    selectedBatchIds = emptySet()
                                    batchMode = false
                                } else {
                                    batchMode = !batchMode
                                    selectedBatchIds = emptySet()
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Batch",
                            tint = if (batchMode) StudioElectricBlue else StudioTextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (batchMode && selectedBatchIds.isNotEmpty()) "Trash (${selectedBatchIds.size})" else "Batch",
                            fontSize = 12.sp,
                            color = if (batchMode) StudioElectricBlue else StudioTextSecondary
                        )
                    }
                }
            }

            if (activeDrafts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF101116))
                        .clickable { viewModel.saveCurrentDraft(context) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Videocam,
                            contentDescription = null,
                            tint = Color(0xFF2D3039),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = if (showRecycleBin) "Recycle Bin is empty" else "Tap + Save or + New editing to keep local drafts",
                            fontSize = 11.sp,
                            color = Color(0xFF6B7280),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeDrafts.take(6).forEach { draft ->
                        LocalDraftRow(
                            draft = draft,
                            inRecycleBin = showRecycleBin,
                            batchMode = batchMode,
                            selected = draft.id in selectedBatchIds,
                            onToggleBatch = {
                                selectedBatchIds = if (draft.id in selectedBatchIds) {
                                    selectedBatchIds - draft.id
                                } else {
                                    selectedBatchIds + draft.id
                                }
                            },
                            onOpen = {
                                viewModel.openLocalDraft(context, draft)
                                onNavigate(StudioDestination.CAPTIONS)
                            },
                            onRestoreOrTrash = {
                                if (showRecycleBin) viewModel.restoreDraftFromRecycleBin(context, draft.id)
                                else viewModel.moveDraftToRecycleBin(context, draft.id)
                            },
                            onDeleteForever = {
                                viewModel.deleteDraftPermanently(context, draft.id)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showMaterialDialog) {
        AlertDialog(
            onDismissRequest = { showMaterialDialog = false },
            containerColor = StudioSurfaceElevated,
            title = { Text("Studio Material & Overlays", color = StudioTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tap any intro, particle layer, or overlay to insert into your timeline:",
                        fontSize = 12.sp,
                        color = StudioTextSecondary
                    )
                    TextEffectCatalog.materialPackItems.forEach { item: StudioMaterialItem ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    showMaterialDialog = false
                                    viewModel.applyMaterialItem(item)
                                    onNavigate(StudioDestination.VIDEO_EDIT)
                                },
                            color = StudioTileDark,
                            border = BorderStroke(1.dp, StudioTileBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = StudioTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("${item.category} • ${item.durationSec}s • \"${item.cueLine}\"", color = StudioTextSecondary, fontSize = 11.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(item.colorAccent.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Use", fontSize = 11.sp, color = item.colorAccent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMaterialDialog = false }) {
                    Text("Close", color = StudioTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TrendingEffectCardTile(
    card: TrendingEffectCard,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(152.dp)
            .height(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(listOf(card.primaryColor, Color(0xFF0A0C12), card.secondaryColor.copy(alpha = 0.7f)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("trending_card_${card.id}")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = card.secondaryColor.copy(alpha = 0.35f),
                radius = size.height * 0.65f,
                center = Offset(size.width * 0.75f, size.height * 0.3f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(0f, size.height * 0.85f),
                end = Offset(size.width * 0.7f, 0f),
                strokeWidth = 3f
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)))
                )
        )
        Text(
            text = "${card.tag}  |  ${card.title}",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun LocalDraftRow(
    draft: LocalDraft,
    inRecycleBin: Boolean,
    batchMode: Boolean,
    selected: Boolean,
    onToggleBatch: () -> Unit,
    onOpen: () -> Unit,
    onRestoreOrTrash: () -> Unit,
    onDeleteForever: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { if (batchMode) onToggleBatch() else if (!inRecycleBin) onOpen() },
        color = StudioTileDark,
        border = BorderStroke(1.dp, if (selected) StudioElectricBlue else StudioTileBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (batchMode) {
                Icon(
                    imageVector = if (selected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                    contentDescription = "Select draft",
                    tint = if (selected) StudioElectricBlue else StudioTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1F2430)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(draft.title, color = StudioTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${draft.durationMs / 1000}s • ${draft.cueCount} captions",
                    color = StudioTextSecondary,
                    fontSize = 11.sp
                )
            }

            if (inRecycleBin) {
                Button(
                    onClick = onRestoreOrTrash,
                    colors = ButtonDefaults.buttonColors(containerColor = StudioElectricBlue),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Restore", fontSize = 11.sp)
                }
                Text(
                    text = "Delete",
                    fontSize = 11.sp,
                    color = StudioCrimson,
                    modifier = Modifier
                        .clickable(onClick = onDeleteForever)
                        .padding(6.dp)
                )
            } else if (!batchMode) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Move to Recycle Bin",
                    tint = StudioTextSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onRestoreOrTrash)
                )
            }
        }
    }
}
