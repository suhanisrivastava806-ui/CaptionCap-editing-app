package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.GifBox
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.PhotoFilter
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VideoCameraFront
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FeatureCatalog
import com.example.data.SubtitleStyleCatalog
import com.example.model.AiToolMode
import com.example.model.FeatureCategory
import com.example.model.HomeHeroTool
import com.example.model.StudioDestination
import com.example.model.StudioFeature
import com.example.ui.components.KwaiWorkspaceSection
import com.example.ui.components.SubtitleStylePreviewCard
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioHeroBlueBottom
import com.example.ui.theme.StudioHeroBlueMid
import com.example.ui.theme.StudioHeroBlueTop
import com.example.ui.theme.StudioHeroCaptionBottom
import com.example.ui.theme.StudioHeroCaptionTop
import com.example.ui.theme.StudioPillNewDark
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.StudioTileBorder
import com.example.ui.theme.StudioTileDark
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
fun HomeScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    onNavigate: (StudioDestination) -> Unit,
    onOpenHeroTool: (HomeHeroTool) -> Unit,
    onOpenAllFeatures: () -> Unit,
    onFeatureClick: (StudioFeature) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (FeatureCategory?) -> Unit,
    onOpenCaptionsWithStyleIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredFeatures = remember(uiState.featureSearchQuery, uiState.selectedFeatureCategory) {
        val q = uiState.featureSearchQuery.trim().lowercase()
        FeatureCatalog.allFeatures.asSequence()
            .filter { uiState.selectedFeatureCategory == null || it.category == uiState.selectedFeatureCategory }
            .filter {
                q.isEmpty() ||
                    it.name.lowercase().contains(q) ||
                    it.category.title.lowercase().contains(q) ||
                    it.number.toString() == q
            }
            .take(60)
            .toList()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF152236),
                        StudioBackground,
                        StudioBackground
                    )
                )
            ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "CaptionCut",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StudioTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${FeatureCatalog.allFeatures.size}+ tools • ${SubtitleStyleCatalog.allStyles.size}+ subtitle styles",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextSecondary
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenAllFeatures)
                        .testTag("home_all_features_pill"),
                    shape = RoundedCornerShape(20.dp),
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, StudioElectricBlue.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "All 2160+ features",
                            tint = StudioElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "2,160+ Tools",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // KwaiCut / CapCut Pro Workspace (Screenshot 1: New editing, 10 quick tools, Trending, Local Drafts)
        item {
            KwaiWorkspaceSection(
                uiState = uiState,
                viewModel = viewModel,
                onNavigate = onNavigate
            )
        }

        // IMG 1 Top Row: 2 Large Hero Cards ("AI Video Generator" + "AI Captions")
        item {
            val heroLeft = FeatureCatalog.heroPrimaryTools[0]
            val heroRight = FeatureCatalog.heroPrimaryTools[1]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroPrimaryCard(
                    tool = heroLeft,
                    icon = Icons.Outlined.Videocam,
                    gradient = Brush.verticalGradient(
                        listOf(StudioHeroBlueTop, StudioHeroBlueMid, StudioHeroBlueBottom)
                    ),
                    onClick = { onOpenHeroTool(heroLeft) },
                    modifier = Modifier
                        .weight(1.62f)
                        .height(126.dp)
                )
                HeroPrimaryCard(
                    tool = heroRight,
                    icon = Icons.Outlined.ClosedCaption,
                    gradient = Brush.verticalGradient(
                        listOf(StudioHeroCaptionTop, StudioHeroCaptionBottom)
                    ),
                    onClick = { onOpenHeroTool(heroRight) },
                    modifier = Modifier
                        .weight(1f)
                        .height(126.dp)
                )
            }
        }

        // IMG 1 Grid: 3 rows x 4 columns = all 12 tools matching IMG 1 verbatim
        val rows = FeatureCatalog.homeGridTools.chunked(4)
        items(rows) { rowTools ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowTools.forEach { tool ->
                    HomeGridToolTile(
                        tool = tool,
                        icon = iconForHomeTool(tool.id),
                        onClick = { onOpenHeroTool(tool) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Strip: Signature Subtitle Styles from IMG 2 & IMG 3
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trending Subtitle Styles (${SubtitleStyleCatalog.allStyles.size}+)",
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioTextPrimary
                )
                Text(
                    text = "See all →",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioElectricBlue,
                    modifier = Modifier
                        .clickable { onOpenCaptionsWithStyleIndex(6) }
                        .padding(4.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(SubtitleStyleCatalog.featuredStyles.take(7)) { style ->
                    Box(modifier = Modifier.width(156.dp)) {
                        SubtitleStylePreviewCard(
                            style = style,
                            isSelected = uiState.selectedSubtitleStyle.id == style.id,
                            onClick = { onOpenCaptionsWithStyleIndex(style.indexNumber - 1) }
                        )
                    }
                }
            }
        }

        // 2,160+ Features Explorer right on Home Page
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "All Studio Features (${FeatureCatalog.allFeatures.size}+)",
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioTextPrimary
                )
                Text(
                    text = "Browse All",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioElectricBlue,
                    modifier = Modifier
                        .clickable(onClick = onOpenAllFeatures)
                        .padding(4.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = uiState.featureSearchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        "Search 2,160+ effects, LUTs, captions, AI tools...",
                        color = StudioTextSecondary,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search features",
                        tint = StudioTextSecondary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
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
                    .testTag("home_feature_search")
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.selectedFeatureCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All (${FeatureCatalog.allFeatures.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioElectricBlue,
                            selectedLabelColor = Color.White,
                            containerColor = StudioTileDark,
                            labelColor = StudioTextSecondary
                        )
                    )
                }
                items(FeatureCategory.entries) { cat ->
                    FilterChip(
                        selected = uiState.selectedFeatureCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.title) },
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

        items(filteredFeatures, key = { it.id }) { feature ->
            FeatureQuickCard(
                feature = feature,
                onClick = { onFeatureClick(feature) }
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenAllFeatures),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioTileBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Explore Full 2,160+ Feature Catalog",
                            style = MaterialTheme.typography.titleMedium,
                            color = StudioTextPrimary
                        )
                        Text(
                            text = "Filter across all 12 studio categories & presets",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioTextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open full catalog",
                        tint = StudioElectricBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroPrimaryCard(
    tool: HomeHeroTool,
    icon: ImageVector,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(gradient)
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("home_tool_${tool.id}")
            .padding(14.dp)
    ) {
        if (tool.badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(50))
                    .background(if (tool.badgeRed) StudioCrimson else StudioPillNewDark.copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = tool.badge,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tool.title,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = tool.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeGridToolTile(
    tool: HomeHeroTool,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(98.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(StudioTileDark)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_tool_${tool.id}")
    ) {
        if (tool.badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (tool.badgeRed) StudioCrimson else Color(0xFF424753))
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            ) {
                Text(
                    text = tool.badge,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tool.title,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tool.title,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                color = StudioTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FeatureQuickCard(
    feature: StudioFeature,
    onClick: () -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("feature_card_${feature.id}"),
        color = StudioTileDark,
        border = BorderStroke(1.dp, StudioTileBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioHeroBlueBottom),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${feature.number}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioElectricBlue
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = feature.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (feature.isProBadge) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(StudioCrimson.copy(alpha = 0.22f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text("PRO", fontSize = 9.sp, color = StudioCrimson, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = feature.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onToggleFavorite != null) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFavorite) "★" else "☆",
                        fontSize = 16.sp,
                        color = if (isFavorite) Color(0xFFFACC15) else StudioTextSecondary
                    )
                }
            }
        }
    }
}

private fun iconForHomeTool(id: String): ImageVector = when (id) {
    "grid_ai_image" -> Icons.Outlined.Image
    "grid_ai_gif" -> Icons.Outlined.GifBox
    "grid_video_translation" -> Icons.Outlined.Translate
    "grid_video_edit" -> Icons.Outlined.MovieFilter
    "grid_image_edit" -> Icons.Outlined.PhotoFilter
    "grid_explainer_video" -> Icons.Outlined.OndemandVideo
    "grid_viral_duplicator" -> Icons.Outlined.ContentCopy
    "grid_scene_director" -> Icons.Outlined.VideoCameraFront
    "grid_caption_translation" -> Icons.Outlined.Translate
    "grid_align_script" -> Icons.Outlined.FormatListBulleted
    "grid_tiktok_link" -> Icons.Outlined.PlayCircle
    "grid_youtube_link" -> Icons.Outlined.SmartDisplay
    else -> Icons.Outlined.EditNote
}
