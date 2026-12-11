package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.BangersFamily
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OswaldFamily
import com.example.ui.theme.PacificoFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.SpaceGroteskFamily

enum class SubtitleFontKey(val label: String) {
    MONO("Mono"),
    ROUNDED("Rounded"),
    SANS_BOLD("Jakarta Sans"),
    SERIF_EDITORIAL("Playfair Serif"),
    SCRIPT("Pacifico Script"),
    CONDENSED("Oswald Tall"),
    COMIC("Bangers Pop"),
    DISPLAY("Space Grotesk");

    fun fontFamily(): FontFamily = when (this) {
        MONO -> JetBrainsMonoFamily
        ROUNDED -> FredokaFamily
        SANS_BOLD -> PlusJakartaFamily
        SERIF_EDITORIAL -> PlayfairDisplayFamily
        SCRIPT -> PacificoFamily
        CONDENSED -> OswaldFamily
        COMIC -> BangersFamily
        DISPLAY -> SpaceGroteskFamily
    }
}

enum class SubtitleBackgroundMode {
    NONE,
    FULL_PILL,
    TRANSLUCENT_BAR,
    WORD_PILL_ONLY,
    BAR_PLUS_WORD_PILL,
    OUTLINE_BOX
}

enum class SubtitleAnimation(val label: String) {
    WORD_HIGHLIGHT_PILL("Word Badge"),
    WORD_HIGHLIGHT_COLOR("Word Color"),
    UNDERLINE_SWEEP("Active Underline"),
    POP_SCALE("Word Pop"),
    KARAOKE_SWEEP("Karaoke"),
    TYPEWRITER("Typewriter"),
    BOUNCE("Bounce"),
    FADE_SLIDE("Fade Slide"),
    STATIC("Static")
}

enum class SubtitleAlignment {
    START, CENTER, END
}

enum class SubtitleStyleCategory(val label: String) {
    ALL("All 1,180+"),
    FEATURED_IMG("Featured"),
    OP_TRENDING("OP Trending"),
    WORD_BADGE("Word Badge"),
    PILL_BOX("Pill Box"),
    SERIF("Editorial Serif"),
    SCRIPT("Handwritten"),
    NEON_GLOW("Neon & Glow"),
    MONO("Typewriter Mono"),
    BOLD_POP("Bold Viral")
}

data class SubtitleStyle(
    val id: String,
    val indexNumber: Int,
    val name: String,
    val category: SubtitleStyleCategory,
    val fontKey: SubtitleFontKey,
    val isItalic: Boolean = false,
    val isUppercase: Boolean = false,
    val textColor: Color,
    val gradientEndColor: Color? = null,
    val highlightColor: Color,
    val highlightTextColor: Color,
    val backgroundColor: Color,
    val strokeColor: Color = Color.Black,
    val strokeWidth: Float = 0f,
    val shadowRadius: Float = 4f,
    val has3dExtrude: Boolean = false,
    val cornerRadiusDp: Int = 12,
    val fontSizeSp: Int = 20,
    val backgroundMode: SubtitleBackgroundMode,
    val animation: SubtitleAnimation,
    val alignment: SubtitleAlignment = SubtitleAlignment.CENTER,
    val verticalBias: Float = 0.80f,
    val previewPrefix: String = "Pick a ",
    val previewAccent: String = "style",
    val singleWordPreview: Boolean = false,
    val fullBoxPreview: Boolean = false
)

data class SubtitleWord(
    val text: String,
    val startMs: Long,
    val endMs: Long
)

data class SubtitleCue(
    val id: String,
    val startMs: Long,
    val endMs: Long,
    val words: List<SubtitleWord>,
    val translatedText: String? = null
) {
    val fullText: String
        get() = words.joinToString(" ") { it.text }
}
