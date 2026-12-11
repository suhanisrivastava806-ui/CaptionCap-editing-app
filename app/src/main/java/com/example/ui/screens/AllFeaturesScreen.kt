package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FeatureCatalog
import com.example.model.FeatureCategory
import com.example.model.StudioFeature
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.StudioTileBorder
import com.example.ui.theme.StudioTileDark
import com.example.viewmodel.StudioUiState

@Composable
fun AllFeaturesScreen(
    uiState: StudioUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (FeatureCategory?) -> Unit,
    onFeatureClick: (StudioFeature) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var favoritesOnly by remember { mutableStateOf(false) }

    val matching = remember(
        uiState.featureSearchQuery,
        uiState.selectedFeatureCategory,
        favoritesOnly,
        uiState.favoriteFeatureIds
    ) {
        val q = uiState.featureSearchQuery.trim().lowercase()
        FeatureCatalog.allFeatures.filter { feat ->
            val matchesCat = uiState.selectedFeatureCategory == null || feat.category == uiState.selectedFeatureCategory
            val matchesFav = !favoritesOnly || feat.id in uiState.favoriteFeatureIds
            val matchesQ = q.isEmpty() ||
                feat.name.lowercase().contains(q) ||
                feat.category.title.lowercase().contains(q) ||
                feat.number.toString() == q
            matchesCat && matchesFav && matchesQ
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "All Studio Tools",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StudioTextPrimary
                    )
                    Text(
                        text = "Showing ${matching.size} of ${FeatureCatalog.allFeatures.size} features",
                        fontSize = 12.sp,
                        color = StudioElectricBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    label = { Text("★ Favorites (${uiState.favoriteFeatureIds.size})", fontSize = 11.sp) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.featureSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search 2,160+ tools by name, #id, or category...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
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
                modifier = Modifier.fillMaxWidth().testTag("all_features_search")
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
                items(FeatureCategory.entries) { category ->
                    FilterChip(
                        selected = uiState.selectedFeatureCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text("${category.title} (180)") },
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

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize().testTag("all_features_list")
        ) {
            items(matching, key = { it.id }) { feature ->
                FeatureQuickCard(
                    feature = feature,
                    isFavorite = feature.id in uiState.favoriteFeatureIds,
                    onToggleFavorite = { onToggleFavorite(feature.id) },
                    onClick = { onFeatureClick(feature) }
                )
            }
        }
    }
}
