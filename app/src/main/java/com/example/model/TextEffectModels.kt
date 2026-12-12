package com.example.model

import androidx.compose.ui.graphics.Color

enum class TextEffectFilter(val label: String) {
    NONE("None"),
    RECENT("Recent"),
    FAVORITE("Favorite"),
    HOT("Hot"),
    DYNAMIC("Dynamic")
}

data class TextEffectPreset(
    val id: String,
    val name: String,
    val sampleText: String = "花字",
    val categoryTag: TextEffectFilter = TextEffectFilter.HOT,
    val primaryColor: Color,
    val secondaryColor: Color? = null,
    val tertiaryColor: Color? = null,
    val glowColor: Color? = null,
    val strokeColor: Color = Color.Black,
    val strokeWidth: Float = 2f,
    val has3dExtrude: Boolean = false,
    val hasRgbGlitch: Boolean = false,
    val particleSymbol: String? = null,
    val bgTint: Color = Color(0xFF15161B),
    val fontKey: SubtitleFontKey = SubtitleFontKey.SANS_BOLD
)

data class LocalDraft(
    val id: String,
    val title: String,
    val durationMs: Long,
    val cueCount: Int,
    val styleId: String,
    val effectId: String,
    val videoUriString: String?,
    val vfxMode: String?,
    val updatedAtMs: Long,
    val isTrashed: Boolean = false
)

data class TrendingEffectCard(
    val id: String,
    val tag: String,
    val title: String,
    val vfxMode: String,
    val transitionName: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val subtitleStyleIndex: Int
)

data class StudioMaterialItem(
    val id: String,
    val category: String,
    val title: String,
    val durationSec: Int,
    val cueLine: String,
    val vfxMode: String?,
    val colorAccent: Color
)
