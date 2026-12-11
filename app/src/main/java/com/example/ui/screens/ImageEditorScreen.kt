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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.EditorPreset
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.StudioTileBorder
import com.example.ui.theme.StudioTileDark
import com.example.viewmodel.AiTaskState
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
fun ImageEditorScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAiRemixDialog by remember { mutableStateOf(false) }
    var aiEditInstruction by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onImageSelected(uri)
        }
    }

    val colorMatrix = remember(uiState.imagePreset) {
        ColorMatrix(StudioViewModel.buildComposeColorMatrixValues(uiState.imagePreset))
    }

    val photoFilters = remember {
        listOf(
            "Original" to EditorPreset(),
            "Studio Vivid" to EditorPreset(contrast = 1.18f, saturation = 1.32f),
            "Editorial B&W" to EditorPreset(contrast = 1.3f, saturation = 0f, vignette = 0.3f),
            "Warm Film" to EditorPreset(brightness = 0.04f, warmth = 0.38f, saturation = 1.15f),
            "Cyber Dusk" to EditorPreset(contrast = 1.2f, saturation = 1.35f, warmth = -0.35f),
            "Soft Pastel" to EditorPreset(brightness = 0.08f, contrast = 0.9f, saturation = 0.8f)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
    ) {
        // Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioTileDark),
                modifier = Modifier.testTag("image_edit_pick_btn")
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = "Pick Photo", modifier = Modifier.size(16.dp))
                Text(" Photo", fontSize = 12.sp)
            }

            Button(
                onClick = { showAiRemixDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = StudioElectricBlue),
                modifier = Modifier.weight(1f).testTag("image_edit_ai_remix_btn")
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = "AI Image Edit", modifier = Modifier.size(16.dp))
                Text(" AI Remix", fontSize = 12.sp)
            }

            Button(
                onClick = { viewModel.saveEditedImageToGallery(context) },
                colors = ButtonDefaults.buttonColors(containerColor = StudioCrimson),
                modifier = Modifier.testTag("image_edit_save_btn")
            ) {
                Icon(Icons.Outlined.Download, contentDescription = "Save Photo", modifier = Modifier.size(16.dp))
                Text(" Save", fontSize = 12.sp)
            }
        }

        if (uiState.aiTaskState is AiTaskState.Loading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioElectricBlue.copy(alpha = 0.2f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Text(uiState.aiTaskState.label, fontSize = 12.sp, color = StudioTextPrimary)
            }
        } else if (uiState.aiTaskState is AiTaskState.Error) {
            Text(
                text = uiState.aiTaskState.message,
                fontSize = 12.sp,
                color = Color(0xFFFFB4C6),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioCrimson.copy(alpha = 0.2f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        // Photo Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.46f)
                .padding(12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val imgModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = uiState.imageRotationDeg
                    scaleX = if (uiState.imageFlipHorizontal) -1f else 1f
                }

            when {
                uiState.aiImageBitmap != null -> {
                    Image(
                        bitmap = uiState.aiImageBitmap.asImageBitmap(),
                        contentDescription = "Edited Image",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.colorMatrix(colorMatrix),
                        modifier = imgModifier
                    )
                }
                uiState.selectedImageUri != null -> {
                    AsyncImage(
                        model = uiState.selectedImageUri,
                        contentDescription = "Selected Photo",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.colorMatrix(colorMatrix),
                        modifier = imgModifier
                    )
                }
                else -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_presenter_1796985995471),
                        contentDescription = "Sample Photo",
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.colorMatrix(colorMatrix),
                        modifier = imgModifier
                    )
                }
            }

            if (uiState.imagePreset.vignette > 0.02f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = uiState.imagePreset.vignette.coerceIn(0f, 0.85f)))
                            )
                        )
                )
            }

            if (uiState.imageOverlayText.isNotBlank()) {
                Text(
                    text = uiState.imageOverlayText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(18.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioCrimson.copy(alpha = 0.88f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Photo Edit Panel
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.54f),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = StudioSurface
        ) {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { viewModel.rotateImage90() },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioTileDark),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.RotateRight, contentDescription = "Rotate", modifier = Modifier.size(16.dp))
                            Text(" Rotate 90°", fontSize = 12.sp)
                        }
                        Button(
                            onClick = { viewModel.toggleImageFlip() },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioTileDark),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Flip, contentDescription = "Flip", modifier = Modifier.size(16.dp))
                            Text(" Flip H", fontSize = 12.sp)
                        }
                    }
                }

                item {
                    Text("Photo Filters", style = MaterialTheme.typography.titleMedium, color = StudioTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(photoFilters) { (label, preset) ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.updateImagePreset { preset } },
                                color = StudioTileDark,
                                border = BorderStroke(1.dp, StudioTileBorder)
                            ) {
                                Text(label, color = StudioTextPrimary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = uiState.imageOverlayText,
                        onValueChange = { viewModel.setImageOverlayText(it) },
                        label = { Text("Photo Caption Sticker") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = StudioTextPrimary,
                            unfocusedTextColor = StudioTextPrimary,
                            focusedBorderColor = StudioElectricBlue,
                            unfocusedBorderColor = StudioTileBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Brightness", color = StudioTextSecondary, fontSize = 12.sp)
                    Slider(
                        value = uiState.imagePreset.brightness,
                        onValueChange = { v -> viewModel.updateImagePreset { it.copy(brightness = v) } },
                        valueRange = -0.35f..0.35f
                    )
                    Text("Contrast", color = StudioTextSecondary, fontSize = 12.sp)
                    Slider(
                        value = uiState.imagePreset.contrast,
                        onValueChange = { v -> viewModel.updateImagePreset { it.copy(contrast = v) } },
                        valueRange = 0.5f..1.8f
                    )
                    Text("Saturation", color = StudioTextSecondary, fontSize = 12.sp)
                    Slider(
                        value = uiState.imagePreset.saturation,
                        onValueChange = { v -> viewModel.updateImagePreset { it.copy(saturation = v) } },
                        valueRange = 0f..2f
                    )
                    Text("Warmth", color = StudioTextSecondary, fontSize = 12.sp)
                    Slider(
                        value = uiState.imagePreset.warmth,
                        onValueChange = { v -> viewModel.updateImagePreset { it.copy(warmth = v) } },
                        valueRange = -0.5f..0.5f
                    )
                }
            }
        }
    }

    if (showAiRemixDialog) {
        AlertDialog(
            onDismissRequest = { showAiRemixDialog = false },
            containerColor = StudioSurfaceElevated,
            title = { Text("AI Image Remix (Nano Banana)", color = StudioTextPrimary) },
            text = {
                OutlinedTextField(
                    value = aiEditInstruction,
                    onValueChange = { aiEditInstruction = it },
                    placeholder = { Text("e.g., Turn lighting into cyberpunk neon purple & rain...") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = StudioTextPrimary,
                        unfocusedTextColor = StudioTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAiRemixDialog = false
                        viewModel.editCurrentImageWithAi(context, aiEditInstruction)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioElectricBlue)
                ) {
                    Text("Apply AI Edit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiRemixDialog = false }) {
                    Text("Cancel", color = StudioTextSecondary)
                }
            }
        )
    }
}
