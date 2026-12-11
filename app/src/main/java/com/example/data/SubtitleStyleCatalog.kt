package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.SubtitleAnimation
import com.example.model.SubtitleBackgroundMode
import com.example.model.SubtitleCue
import com.example.model.SubtitleFontKey
import com.example.model.SubtitleStyle
import com.example.model.SubtitleStyleCategory
import com.example.model.SubtitleWord

object SubtitleStyleCatalog {

    private data class StylePalette(
        val name: String,
        val text: Color,
        val gradientEnd: Color?,
        val highlight: Color,
        val highlightText: Color,
        val background: Color,
        val stroke: Color
    )

    private data class BaseTemplate(
        val name: String,
        val category: SubtitleStyleCategory,
        val fontKey: SubtitleFontKey,
        val bgMode: SubtitleBackgroundMode,
        val animation: SubtitleAnimation,
        val isItalic: Boolean = false,
        val isUppercase: Boolean = false,
        val strokeWidth: Float = 3f,
        val shadowRadius: Float = 6f,
        val has3dExtrude: Boolean = false,
        val cornerRadiusDp: Int = 12,
        val fontSizeSp: Int = 20,
        val singleWordPreview: Boolean = false,
        val fullBoxPreview: Boolean = false
    )

    // Exact signature styles matching IMG 2 & IMG 3 + OP CapCut/VN/KwaiCut styles
    val featuredStyles: List<SubtitleStyle> = listOf(
        // IMG 2 Row 1 Left: Monospace "Pick a" white + "style" yellow
        SubtitleStyle(
            id = "style_featured_1",
            indexNumber = 1,
            name = "Mono Amber",
            category = SubtitleStyleCategory.FEATURED_IMG,
            fontKey = SubtitleFontKey.MONO,
            textColor = Color(0xFFF3F4F6),
            highlightColor = Color(0xFFE5C243),
            highlightTextColor = Color(0xFFE5C243),
            backgroundColor = Color.Transparent,
            strokeWidth = 0f,
            shadowRadius = 2f,
            fontSizeSp = 19,
            backgroundMode = SubtitleBackgroundMode.NONE,
            animation = SubtitleAnimation.WORD_HIGHLIGHT_COLOR,
            previewPrefix = "Pick a ",
            previewAccent = "style"
        ),
        // IMG 2 Row 1 Right: Rounded vivid purple pill with bold rounded white "Pick a style"
        SubtitleStyle(
            id = "style_featured_2",
            indexNumber = 2,
            name = "Purple Pill",
            category = SubtitleStyleCategory.FEATURED_IMG,
            fontKey = SubtitleFontKey.ROUNDED,
            textColor = Color.White,
            highlightColor = Color(0xFF8B5CF6),
            highlightTextColor = Color(0xFFFEF08A),
            backgroundColor = Color(0xFF5B14E8),
            strokeWidth = 0f,
            shadowRadius = 0f,
            cornerRadiusDp = 24,
            fontSizeSp = 20,
            backgroundMode = SubtitleBackgroundMode.FULL_PILL,
            animation = SubtitleAnimation.POP_SCALE,
            previewPrefix = "Pick a ",
            previewAccent = "style",
            fullBoxPreview = true
        ),
        // IMG 2 Row 2 Left: Bold yellow italic "Pick a style"
        SubtitleStyle(
            id = "style_featured_3",
            indexNumber = 3,
            name = "Gold Italic",
            category = SubtitleStyleCategory.FEATURED_IMG,
            fontKey = SubtitleFontKey.SANS_BOLD,
            isItalic = true,
            textColor = Color(0xFFF5D033),
            highlightColor = Color(0xFFFFEA70),
            highlightTextColor = Color.White,
            backgroundColor = Color.Transparent,
            strokeColor = Color(0xFF1A1400),
            strokeWidth = 3f,
            shadowRadius = 8f,
            fontSizeSp = 21,
            backgroundMode = SubtitleBackgroundMode.NONE,
            animation = SubtitleAnimation.KARAOKE_SWEEP,
            previewPrefix = "Pick a ",
            previewAccent = "style"
        ),
        // IMG 2 Row 2 Right: Tall condensed editorial serif "style"
        SubtitleStyle(
            id = "style_featured_4",
            indexNumber = 4,
            name = "Editorial Serif",
            category = SubtitleStyleCategory.FEATURED_IMG,
            fontKey = SubtitleFontKey.SERIF_EDITORIAL,
            textColor = Color(0xFFF8FAFC),
            highlightColor = Color(0xFFE2E8F0),
            highlightTextColor = Color(0xFFFACC15),
            backgroundColor = Color.Transparent,
            strokeWidth = 1f,
            shadowRadius = 6f,
            fontSizeSp = 24,
            backgroundMode = SubtitleBackgroundMode.NONE,
            animation = SubtitleAnimation.FADE_SLIDE,
            previewPrefix = "",
            previewAccent = "style",
            singleWordPreview = true
        ),
        // IMG 2 Row 3 Left: Playful handwritten script "style" with dark outline
        SubtitleStyle(
            id = "style_featured_5",
            indexNumber = 5,
            name = "Script Outline",
            category = SubtitleStyleCategory.FEATURED_IMG,
            fontKey = SubtitleFontKey.SCRIPT,
            textColor = Color.White,
            highlightColor = Color(0xFF38BDF8),
            highlightTextColor = Color(0xFF7DD3FC),
            backgroundColor = Color.Transparent,
            strokeColor = Color.Black,
            strokeWidth = 6f,
            shadowRadius = 10f,
            fontSizeSp = 24,
            backgroundMode = SubtitleBackgroundMode.NONE,
            animation = SubtitleAnimation.BOUNCE,
            previewPrefix = "",
            previewAccent = "style",
            singleWordPreview = true
        ),
        // IMG 2 Row 3 Right: Bold white serif "Pick a" + crimson rounded pill "style"
        SubtitleStyle(
            id = "style_featured_6",
            indexNumber = 6,
            name = "Crimson Badge",
            category = SubtitleStyleCategory.FEATURED_IMG,
            fontKey = SubtitleFontKey.SERIF_EDITORIAL,
            textColor = Color.White,
            highlightColor = Color(0xFFB80D48),
            highlightTextColor = Color.White,
            backgroundColor = Color(0x66000000),
            strokeColor = Color.Black,
            strokeWidth = 2f,
            shadowRadius = 6f,
            cornerRadiusDp = 8,
            fontSizeSp = 20,
            backgroundMode = SubtitleBackgroundMode.WORD_PILL_ONLY,
            animation = SubtitleAnimation.WORD_HIGHLIGHT_PILL,
            previewPrefix = "Pick a ",
            previewAccent = "style"
        ),
        // IMG 3 Signature Style: Translucent dark bar + vivid crimson rounded badge around active spoken word
        SubtitleStyle(
            id = "style_featured_7",
            indexNumber = 7,
            name = "Active Word Pill",
            category = SubtitleStyleCategory.FEATURED_IMG,
            fontKey = SubtitleFontKey.SANS_BOLD,
            textColor = Color.White,
            highlightColor = Color(0xFFD90B4C),
            highlightTextColor = Color.White,
            backgroundColor = Color(0xBF121318),
            strokeColor = Color.Black,
            strokeWidth = 0f,
            shadowRadius = 4f,
            cornerRadiusDp = 10,
            fontSizeSp = 20,
            backgroundMode = SubtitleBackgroundMode.BAR_PLUS_WORD_PILL,
            animation = SubtitleAnimation.WORD_HIGHLIGHT_PILL,
            previewPrefix = "It's ",
            previewAccent = "written"
        ),
        // OP CapCut/VN/KwaiCut Unique Styles
        SubtitleStyle(
            id = "style_op_1",
            indexNumber = 8,
            name = "OP 3D Sunset",
            category = SubtitleStyleCategory.OP_TRENDING,
            fontKey = SubtitleFontKey.DISPLAY,
            isUppercase = true,
            textColor = Color(0xFFFDE047),
            gradientEndColor = Color(0xFFFB7185),
            highlightColor = Color(0xFF22D3EE),
            highlightTextColor = Color(0xFF041014),
            backgroundColor = Color.Transparent,
            strokeColor = Color(0xFF1F0824),
            strokeWidth = 4f,
            has3dExtrude = true,
            shadowRadius = 10f,
            fontSizeSp = 21,
            backgroundMode = SubtitleBackgroundMode.NONE,
            animation = SubtitleAnimation.POP_SCALE,
            previewPrefix = "OP ",
            previewAccent = "3D GLOW"
        ),
        SubtitleStyle(
            id = "style_op_2",
            indexNumber = 9,
            name = "Kwai Underline",
            category = SubtitleStyleCategory.OP_TRENDING,
            fontKey = SubtitleFontKey.SANS_BOLD,
            textColor = Color.White,
            highlightColor = Color(0xFFFACC15),
            highlightTextColor = Color(0xFFFACC15),
            backgroundColor = Color(0xA6090B10),
            strokeWidth = 0f,
            shadowRadius = 4f,
            cornerRadiusDp = 10,
            fontSizeSp = 20,
            backgroundMode = SubtitleBackgroundMode.TRANSLUCENT_BAR,
            animation = SubtitleAnimation.UNDERLINE_SWEEP,
            previewPrefix = "Kwai ",
            previewAccent = "Cut"
        ),
        SubtitleStyle(
            id = "style_op_3",
            indexNumber = 10,
            name = "VN Emerald Pop",
            category = SubtitleStyleCategory.OP_TRENDING,
            fontKey = SubtitleFontKey.ROUNDED,
            isUppercase = true,
            textColor = Color.White,
            highlightColor = Color(0xFF10B981),
            highlightTextColor = Color(0xFF022C22),
            backgroundColor = Color(0xB8071612),
            strokeWidth = 2f,
            shadowRadius = 8f,
            cornerRadiusDp = 12,
            fontSizeSp = 20,
            backgroundMode = SubtitleBackgroundMode.BAR_PLUS_WORD_PILL,
            animation = SubtitleAnimation.BOUNCE,
            previewPrefix = "VN ",
            previewAccent = "STYLE"
        ),
        SubtitleStyle(
            id = "style_op_4",
            indexNumber = 11,
            name = "Cyber Neon Box",
            category = SubtitleStyleCategory.OP_TRENDING,
            fontKey = SubtitleFontKey.DISPLAY,
            isUppercase = true,
            textColor = Color(0xFF67E8F9),
            gradientEndColor = Color(0xFF818CF8),
            highlightColor = Color(0xFF06B6D4),
            highlightTextColor = Color(0xFF031014),
            backgroundColor = Color(0xBF050C18),
            strokeColor = Color(0xFF06B6D4),
            strokeWidth = 2f,
            shadowRadius = 14f,
            cornerRadiusDp = 12,
            fontSizeSp = 19,
            backgroundMode = SubtitleBackgroundMode.OUTLINE_BOX,
            animation = SubtitleAnimation.KARAOKE_SWEEP,
            previewPrefix = "CYBER ",
            previewAccent = "NEON"
        ),
        SubtitleStyle(
            id = "style_op_5",
            indexNumber = 12,
            name = "Manga Comic 3D",
            category = SubtitleStyleCategory.OP_TRENDING,
            fontKey = SubtitleFontKey.COMIC,
            isUppercase = true,
            textColor = Color.White,
            highlightColor = Color(0xFFEF4444),
            highlightTextColor = Color.White,
            backgroundColor = Color.Transparent,
            strokeColor = Color.Black,
            strokeWidth = 6f,
            has3dExtrude = true,
            shadowRadius = 8f,
            fontSizeSp = 22,
            backgroundMode = SubtitleBackgroundMode.WORD_PILL_ONLY,
            animation = SubtitleAnimation.POP_SCALE,
            previewPrefix = "MANGA ",
            previewAccent = "POP"
        ),
        SubtitleStyle(
            id = "style_op_6",
            indexNumber = 13,
            name = "Luxury Gradient",
            category = SubtitleStyleCategory.OP_TRENDING,
            fontKey = SubtitleFontKey.SERIF_EDITORIAL,
            isItalic = true,
            textColor = Color(0xFFFEF08A),
            gradientEndColor = Color(0xFFF59E0B),
            highlightColor = Color(0xFFFFFFFF),
            highlightTextColor = Color(0xFF111827),
            backgroundColor = Color(0x99120D00),
            strokeColor = Color.Black,
            strokeWidth = 2f,
            shadowRadius = 8f,
            cornerRadiusDp = 10,
            fontSizeSp = 21,
            backgroundMode = SubtitleBackgroundMode.TRANSLUCENT_BAR,
            animation = SubtitleAnimation.UNDERLINE_SWEEP,
            previewPrefix = "Gold ",
            previewAccent = "Cinema"
        )
    )

    private val palettes = listOf(
        StylePalette("Crimson", Color.White, null, Color(0xFFD90B4C), Color.White, Color(0xBA111216), Color.Black),
        StylePalette("Electric Violet", Color.White, Color(0xFFC4B5FD), Color(0xFF6D28D9), Color.White, Color(0xFF4C1D95), Color(0xFF1E1B4B)),
        StylePalette("Solar Amber", Color(0xFFFEF9C3), Color(0xFFF59E0B), Color(0xFFF59E0B), Color(0xFF111827), Color(0xC01C1400), Color.Black),
        StylePalette("Neon Cyan", Color(0xFFECFEFF), Color(0xFF22D3EE), Color(0xFF06B6D4), Color(0xFF042F2E), Color(0xB8081C24), Color(0xFF083344)),
        StylePalette("Emerald Mint", Color.White, Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF022C22), Color(0xB8062019), Color.Black),
        StylePalette("Hot Magenta", Color.White, Color(0xFFF472B6), Color(0xFFEC4899), Color.White, Color(0xC02A091B), Color.Black),
        StylePalette("Cobalt Blue", Color.White, Color(0xFF93C5FD), Color(0xFF2563EB), Color.White, Color(0xBF0B1938), Color.Black),
        StylePalette("Acid Lime", Color(0xFFF7FEE7), null, Color(0xFF84CC16), Color(0xFF0F172A), Color(0xC0121F04), Color.Black),
        StylePalette("Sunset Coral", Color.White, Color(0xFFFDBA74), Color(0xFFF97316), Color.White, Color(0xC0241103), Color.Black),
        StylePalette("Pure Onyx", Color.White, null, Color(0xFFFACC15), Color.Black, Color(0xD90A0A0C), Color.Black),
        StylePalette("Ivory Paper", Color(0xFF111827), null, Color(0xFFE11D48), Color.White, Color(0xEBFAFAFC), Color(0xFFCBD5E1)),
        StylePalette("Royal Gold", Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFCA8A04), Color.White, Color(0xBA1F1700), Color(0xFF422006)),
        StylePalette("Lavender Mist", Color(0xFFF5F3FF), Color(0xFFD8B4FE), Color(0xFFA855F7), Color.White, Color(0xBF22113B), Color.Black),
        StylePalette("Ruby Cinema", Color(0xFFFFE4E6), null, Color(0xFFBE123C), Color.White, Color(0xCC1E060C), Color.Black),
        StylePalette("Arctic Ice", Color(0xFFF0F9FF), Color(0xFF7DD3FC), Color(0xFF38BDF8), Color(0xFF082F49), Color(0xB80A1929), Color(0xFF0C4A6E))
    )

    private val templates = listOf(
        BaseTemplate("Word Badge", SubtitleStyleCategory.WORD_BADGE, SubtitleFontKey.SANS_BOLD, SubtitleBackgroundMode.BAR_PLUS_WORD_PILL, SubtitleAnimation.WORD_HIGHLIGHT_PILL, strokeWidth = 0f, cornerRadiusDp = 10),
        BaseTemplate("Word Pill", SubtitleStyleCategory.WORD_BADGE, SubtitleFontKey.DISPLAY, SubtitleBackgroundMode.WORD_PILL_ONLY, SubtitleAnimation.WORD_HIGHLIGHT_PILL, strokeWidth = 3f, cornerRadiusDp = 12),
        BaseTemplate("3D Extrude", SubtitleStyleCategory.OP_TRENDING, SubtitleFontKey.DISPLAY, SubtitleBackgroundMode.NONE, SubtitleAnimation.POP_SCALE, strokeWidth = 4f, has3dExtrude = true, shadowRadius = 10f),
        BaseTemplate("Viral Capsule", SubtitleStyleCategory.PILL_BOX, SubtitleFontKey.ROUNDED, SubtitleBackgroundMode.FULL_PILL, SubtitleAnimation.POP_SCALE, strokeWidth = 0f, cornerRadiusDp = 24, fullBoxPreview = true),
        BaseTemplate("Kwai Underline", SubtitleStyleCategory.OP_TRENDING, SubtitleFontKey.SANS_BOLD, SubtitleBackgroundMode.TRANSLUCENT_BAR, SubtitleAnimation.UNDERLINE_SWEEP, strokeWidth = 0f, cornerRadiusDp = 10),
        BaseTemplate("Editorial Serif", SubtitleStyleCategory.SERIF, SubtitleFontKey.SERIF_EDITORIAL, SubtitleBackgroundMode.NONE, SubtitleAnimation.FADE_SLIDE, strokeWidth = 2f, shadowRadius = 8f, fontSizeSp = 22),
        BaseTemplate("Editorial Badge", SubtitleStyleCategory.SERIF, SubtitleFontKey.SERIF_EDITORIAL, SubtitleBackgroundMode.WORD_PILL_ONLY, SubtitleAnimation.WORD_HIGHLIGHT_PILL, strokeWidth = 2f, cornerRadiusDp = 8),
        BaseTemplate("Brush Script", SubtitleStyleCategory.SCRIPT, SubtitleFontKey.SCRIPT, SubtitleBackgroundMode.NONE, SubtitleAnimation.BOUNCE, strokeWidth = 6f, shadowRadius = 10f, fontSizeSp = 23, singleWordPreview = true),
        BaseTemplate("Typewriter Mono", SubtitleStyleCategory.MONO, SubtitleFontKey.MONO, SubtitleBackgroundMode.NONE, SubtitleAnimation.TYPEWRITER, strokeWidth = 1f, shadowRadius = 4f, fontSizeSp = 18),
        BaseTemplate("Terminal Box", SubtitleStyleCategory.MONO, SubtitleFontKey.MONO, SubtitleBackgroundMode.TRANSLUCENT_BAR, SubtitleAnimation.TYPEWRITER, strokeWidth = 0f, cornerRadiusDp = 8, fontSizeSp = 18),
        BaseTemplate("Neon Glow", SubtitleStyleCategory.NEON_GLOW, SubtitleFontKey.DISPLAY, SubtitleBackgroundMode.OUTLINE_BOX, SubtitleAnimation.KARAOKE_SWEEP, strokeWidth = 4f, shadowRadius = 16f, cornerRadiusDp = 14),
        BaseTemplate("Tall Reels", SubtitleStyleCategory.BOLD_POP, SubtitleFontKey.CONDENSED, SubtitleBackgroundMode.NONE, SubtitleAnimation.POP_SCALE, isUppercase = true, strokeWidth = 5f, shadowRadius = 8f, fontSizeSp = 22),
        BaseTemplate("Comic Punch", SubtitleStyleCategory.BOLD_POP, SubtitleFontKey.COMIC, SubtitleBackgroundMode.NONE, SubtitleAnimation.BOUNCE, isUppercase = true, strokeWidth = 6f, has3dExtrude = true, shadowRadius = 10f, fontSizeSp = 22)
    )

    private val variantModes = listOf(
        Triple("Classic", false, false),
        Triple("Italic", true, false),
        Triple("Caps", false, true),
        Triple("Punch", true, true),
        Triple("Soft", false, false),
        Triple("Sharp", false, true)
    )

    val allStyles: List<SubtitleStyle> by lazy {
        val list = ArrayList<SubtitleStyle>(1185)
        list.addAll(featuredStyles)
        var idx = featuredStyles.size + 1
        for (template in templates) {
            for (palette in palettes) {
                for ((vIndex, variant) in variantModes.withIndex()) {
                    val (vName, vItalic, vUpper) = variant
                    val animOverride = when (vIndex) {
                        0 -> template.animation
                        1 -> SubtitleAnimation.WORD_HIGHLIGHT_COLOR
                        2 -> SubtitleAnimation.POP_SCALE
                        3 -> SubtitleAnimation.UNDERLINE_SWEEP
                        4 -> SubtitleAnimation.KARAOKE_SWEEP
                        else -> SubtitleAnimation.BOUNCE
                    }
                    val sizeBump = if (vIndex == 3) 1 else if (vIndex == 4) -1 else 0
                    val corner = if (vIndex == 5) 4 else template.cornerRadiusDp
                    val prefix = if (template.singleWordPreview) "" else if (vUpper || template.isUppercase) "PICK A " else "Pick a "
                    val accent = if (vUpper || template.isUppercase) "STYLE" else "style"

                    list.add(
                        SubtitleStyle(
                            id = "style_${idx.toString().padStart(4, '0')}",
                            indexNumber = idx,
                            name = "${palette.name} ${template.name} $vName",
                            category = template.category,
                            fontKey = template.fontKey,
                            isItalic = vItalic || template.isItalic,
                            isUppercase = vUpper || template.isUppercase,
                            textColor = palette.text,
                            gradientEndColor = if (vIndex % 2 == 0) palette.gradientEnd else null,
                            highlightColor = palette.highlight,
                            highlightTextColor = palette.highlightText,
                            backgroundColor = palette.background,
                            strokeColor = palette.stroke,
                            strokeWidth = if (vIndex == 4) 0f else template.strokeWidth,
                            shadowRadius = if (vIndex == 3) template.shadowRadius + 6f else template.shadowRadius,
                            has3dExtrude = template.has3dExtrude || vIndex == 3,
                            cornerRadiusDp = corner,
                            fontSizeSp = (template.fontSizeSp + sizeBump).coerceIn(15, 28),
                            backgroundMode = template.bgMode,
                            animation = animOverride,
                            previewPrefix = prefix,
                            previewAccent = accent,
                            singleWordPreview = template.singleWordPreview,
                            fullBoxPreview = template.fullBoxPreview
                        )
                    )
                    idx++
                }
            }
        }
        list
    }

    val defaultDemoCues: List<SubtitleCue> = listOf(
        SubtitleCue(
            id = "cue_1",
            startMs = 0L,
            endMs = 3200L,
            words = listOf(
                SubtitleWord("It's", 0L, 450L),
                SubtitleWord("written", 450L, 1100L),
                SubtitleWord("here,", 1100L, 1650L),
                SubtitleWord("whatever", 1650L, 2350L),
                SubtitleWord("I'm", 2350L, 2650L),
                SubtitleWord("saying.", 2650L, 3200L)
            )
        ),
        SubtitleCue(
            id = "cue_2",
            startMs = 3200L,
            endMs = 6600L,
            words = listOf(
                SubtitleWord("Pick", 3200L, 3600L),
                SubtitleWord("from", 3600L, 4050L),
                SubtitleWord("over", 4050L, 4500L),
                SubtitleWord("one", 4500L, 4850L),
                SubtitleWord("thousand", 4850L, 5500L),
                SubtitleWord("viral", 5500L, 6000L),
                SubtitleWord("styles.", 6000L, 6600L)
            )
        ),
        SubtitleCue(
            id = "cue_3",
            startMs = 6600L,
            endMs = 9800L,
            words = listOf(
                SubtitleWord("Auto", 6600L, 7100L),
                SubtitleWord("sync", 7100L, 7600L),
                SubtitleWord("every", 7600L, 8150L),
                SubtitleWord("spoken", 8150L, 8850L),
                SubtitleWord("word", 8850L, 9250L),
                SubtitleWord("instantly.", 9250L, 9800L)
            )
        )
    )
}
