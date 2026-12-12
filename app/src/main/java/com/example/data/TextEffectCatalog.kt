package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.StudioMaterialItem
import com.example.model.SubtitleFontKey
import com.example.model.TextEffectFilter
import com.example.model.TextEffectPreset
import com.example.model.TrendingEffectCard

object TextEffectCatalog {

    val noneEffect = TextEffectPreset(
        id = "fx_none",
        name = "Clean",
        sampleText = "Aa",
        categoryTag = TextEffectFilter.NONE,
        primaryColor = Color.White,
        strokeWidth = 0f,
        bgTint = Color(0xFF17181E)
    )

    // 48+ KwaiCut / CapCut Signature Flower Text & Shader Effects matching Screenshot 2
    val allEffects: List<TextEffectPreset> = listOf(
        TextEffectPreset(
            id = "fx_dangerous",
            name = "Dangerous",
            sampleText = "DARK",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFEF4444),
            secondaryColor = Color(0xFF7F1D1D),
            glowColor = Color(0xFFDC2626),
            strokeColor = Color.Black,
            strokeWidth = 4f,
            bgTint = Color(0xFF140B0C),
            fontKey = SubtitleFontKey.DISPLAY
        ),
        TextEffectPreset(
            id = "fx_golden_flash",
            name = "Golden Flash",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFFF59E0B),
            glowColor = Color(0xFFFBBF24),
            strokeColor = Color(0xFF451A03),
            strokeWidth = 3f,
            particleSymbol = "✦",
            bgTint = Color(0xFF1C1507)
        ),
        TextEffectPreset(
            id = "fx_lightning",
            name = "Lightning",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFE0F2FE),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFF0EA5E9),
            strokeColor = Color(0xFF082F49),
            strokeWidth = 3f,
            particleSymbol = "⚡",
            bgTint = Color(0xFF081A2B)
        ),
        TextEffectPreset(
            id = "fx_golden_stripes",
            name = "Golden Stripes",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFDE047),
            secondaryColor = Color(0xFFEA580C),
            strokeColor = Color(0xFF431407),
            strokeWidth = 5f,
            has3dExtrude = true,
            bgTint = Color(0xFF1E1405),
            fontKey = SubtitleFontKey.COMIC
        ),
        TextEffectPreset(
            id = "fx_cross_neon",
            name = "Cross",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFFFEDD5),
            secondaryColor = Color(0xFFFB923C),
            glowColor = Color(0xFFF97316),
            strokeColor = Color(0xFF431407),
            strokeWidth = 3f,
            hasRgbGlitch = true,
            bgTint = Color(0xFF1F1108)
        ),
        TextEffectPreset(
            id = "fx_explosive",
            name = "Explosive",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color.White,
            secondaryColor = Color(0xFFFCA5A5),
            glowColor = Color(0xFFEF4444),
            strokeColor = Color(0xFF991B1B),
            strokeWidth = 4f,
            particleSymbol = "💥",
            bgTint = Color(0xFF200C0E)
        ),
        TextEffectPreset(
            id = "fx_fault_glare",
            name = "Fault Glare",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFECFEFF),
            secondaryColor = Color(0xFF22D3EE),
            glowColor = Color(0xFFEC4899),
            hasRgbGlitch = true,
            strokeColor = Color.Black,
            strokeWidth = 3f,
            bgTint = Color(0xFF090D16)
        ),
        TextEffectPreset(
            id = "fx_flame_burning",
            name = "Flame Burning",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFDE047),
            secondaryColor = Color(0xFFEF4444),
            glowColor = Color(0xFFF97316),
            strokeColor = Color(0xFF450A0A),
            strokeWidth = 4f,
            particleSymbol = "🔥",
            bgTint = Color(0xFF220D06)
        ),
        TextEffectPreset(
            id = "fx_phoenix_gold",
            name = "Phoenix Gold",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFFEAB308),
            glowColor = Color(0xFFFACC15),
            has3dExtrude = true,
            strokeColor = Color(0xFF2B1C00),
            strokeWidth = 3f,
            particleSymbol = "✨",
            bgTint = Color(0xFF181408)
        ),
        TextEffectPreset(
            id = "fx_dream_stars",
            name = "Dream Stars",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFF93C5FD),
            secondaryColor = Color(0xFF3B82F6),
            glowColor = Color(0xFF60A5FA),
            strokeColor = Color(0xFF1E3A8A),
            strokeWidth = 3f,
            particleSymbol = "★",
            bgTint = Color(0xFF0A1429)
        ),
        TextEffectPreset(
            id = "fx_light_glow",
            name = "Light Glow",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFE0F2FE),
            secondaryColor = Color(0xFF7DD3FC),
            glowColor = Color(0xFF38BDF8),
            strokeWidth = 0f,
            bgTint = Color(0xFF0A1B26)
        ),
        TextEffectPreset(
            id = "fx_heart_bubbles",
            name = "Heart Bubbles",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFBCFE8),
            secondaryColor = Color(0xFFF472B6),
            glowColor = Color(0xFFEC4899),
            strokeColor = Color(0xFF831843),
            strokeWidth = 4f,
            particleSymbol = "💗",
            bgTint = Color(0xFF230A18),
            fontKey = SubtitleFontKey.ROUNDED
        ),
        TextEffectPreset(
            id = "fx_dragon_gold",
            name = "Dragon Gold",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFEF9C3),
            secondaryColor = Color(0xFFD97706),
            glowColor = Color(0xFFF59E0B),
            has3dExtrude = true,
            strokeWidth = 3f,
            bgTint = Color(0xFF1C1606)
        ),
        TextEffectPreset(
            id = "fx_double_outline",
            name = "Double",
            categoryTag = TextEffectFilter.NONE,
            primaryColor = Color.White,
            strokeColor = Color.Black,
            strokeWidth = 6f,
            has3dExtrude = true,
            bgTint = Color(0xFF14151A)
        ),
        TextEffectPreset(
            id = "fx_red_lingge",
            name = "Red Shadow",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFDC2626),
            secondaryColor = Color(0xFF991B1B),
            glowColor = Color(0xFFEF4444),
            strokeColor = Color(0xFF450A0A),
            strokeWidth = 3f,
            bgTint = Color(0xFF1A0808)
        ),
        TextEffectPreset(
            id = "fx_particle_spark",
            name = "Particle Spark",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFFFF7ED),
            secondaryColor = Color(0xFFFED7AA),
            glowColor = Color(0xFFF59E0B),
            particleSymbol = "✧",
            bgTint = Color(0xFF171310)
        ),
        TextEffectPreset(
            id = "fx_show_off_gold",
            name = "Show Off Gold",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFACC15),
            secondaryColor = Color(0xFFCA8A04),
            glowColor = Color(0xFFFDE047),
            has3dExtrude = true,
            bgTint = Color(0xFF1A1608)
        ),
        TextEffectPreset(
            id = "fx_flame_pattern",
            name = "Flame Pattern",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFFEE2E2),
            secondaryColor = Color(0xFFEF4444),
            glowColor = Color(0xFFEA580C),
            strokeColor = Color(0xFF7C2D12),
            strokeWidth = 4f,
            particleSymbol = "🔥",
            bgTint = Color(0xFF210B07)
        ),
        TextEffectPreset(
            id = "fx_gradually_white",
            name = "Gradually White",
            categoryTag = TextEffectFilter.NONE,
            primaryColor = Color.White,
            secondaryColor = Color(0xFF94A3B8),
            strokeWidth = 1f,
            bgTint = Color(0xFF14171C)
        ),
        TextEffectPreset(
            id = "fx_pink_butterfly",
            name = "Pink Butterfly",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFFDF2F8),
            secondaryColor = Color(0xFFF472B6),
            glowColor = Color(0xFFE879F9),
            strokeColor = Color(0xFF701A75),
            strokeWidth = 3f,
            particleSymbol = "🦋",
            bgTint = Color(0xFF210B22)
        ),
        TextEffectPreset(
            id = "fx_falling_flowers",
            name = "Falling Flowers",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color.White,
            secondaryColor = Color(0xFFFBCFE8),
            glowColor = Color(0xFFF472B6),
            particleSymbol = "🌸",
            bgTint = Color(0xFF1A0F18)
        ),
        TextEffectPreset(
            id = "fx_sprint_cyan",
            name = "Sprint",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFECFEFF),
            secondaryColor = Color(0xFF22D3EE),
            glowColor = Color(0xFF06B6D4),
            hasRgbGlitch = true,
            bgTint = Color(0xFF081B22)
        ),
        TextEffectPreset(
            id = "fx_strongest_blue",
            name = "Strongest",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFDBEAFE),
            secondaryColor = Color(0xFF60A5FA),
            glowColor = Color(0xFF3B82F6),
            has3dExtrude = true,
            strokeColor = Color(0xFF1E3A8A),
            strokeWidth = 3f,
            bgTint = Color(0xFF091326)
        ),
        TextEffectPreset(
            id = "fx_moved_light",
            name = "Moved Light",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFE0F2FE),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFF0EA5E9),
            particleSymbol = "✦",
            bgTint = Color(0xFF081724)
        ),
        TextEffectPreset(
            id = "fx_lock_crimson",
            name = "Lock Glow",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFEE2E2),
            secondaryColor = Color(0xFFF87171),
            glowColor = Color(0xFFEF4444),
            bgTint = Color(0xFF1D0B0C)
        ),
        TextEffectPreset(
            id = "fx_rainbow_pop",
            name = "Rainbow Pop",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFF4ADE80),
            secondaryColor = Color(0xFF38BDF8),
            tertiaryColor = Color(0xFFF472B6),
            glowColor = Color(0xFFA855F7),
            strokeColor = Color.Black,
            strokeWidth = 5f,
            has3dExtrude = true,
            bgTint = Color(0xFF14111D),
            fontKey = SubtitleFontKey.ROUNDED
        ),
        TextEffectPreset(
            id = "fx_flash_rgb",
            name = "Flash Light",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFF93C5FD),
            secondaryColor = Color(0xFFEC4899),
            glowColor = Color(0xFF3B82F6),
            hasRgbGlitch = true,
            bgTint = Color(0xFF0B0E1D)
        ),
        TextEffectPreset(
            id = "fx_explosion_spark",
            name = "Explosion",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFFFE4E6),
            secondaryColor = Color(0xFFFB7185),
            glowColor = Color(0xFFE11D48),
            particleSymbol = "✴",
            bgTint = Color(0xFF1F090E)
        ),
        TextEffectPreset(
            id = "fx_red_shock",
            name = "Red Shock",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFEF4444),
            strokeColor = Color.Black,
            strokeWidth = 5f,
            hasRgbGlitch = true,
            bgTint = Color(0xFF1A0708),
            fontKey = SubtitleFontKey.COMIC
        ),
        TextEffectPreset(
            id = "fx_bang_jump",
            name = "Bang & Jump",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFFF97316),
            glowColor = Color(0xFFEA580C),
            strokeColor = Color(0xFF7C2D12),
            strokeWidth = 4f,
            particleSymbol = "⚡",
            bgTint = Color(0xFF210E06)
        ),
        TextEffectPreset(
            id = "fx_magic_smoke",
            name = "Magic Smoke",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFE0F2FE),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFF2563EB),
            bgTint = Color(0xFF091B33)
        ),
        TextEffectPreset(
            id = "fx_heart_launch",
            name = "Heart Launch",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFF9A8D4),
            secondaryColor = Color(0xFFEC4899),
            strokeColor = Color.Black,
            strokeWidth = 4f,
            particleSymbol = "💕",
            bgTint = Color(0xFF1D0D17)
        ),
        TextEffectPreset(
            id = "fx_flames",
            name = "Flames",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFFDC2626),
            glowColor = Color(0xFFEF4444),
            strokeColor = Color(0xFF7F1D1D),
            strokeWidth = 4f,
            particleSymbol = "🔥",
            bgTint = Color(0xFF240907)
        ),
        TextEffectPreset(
            id = "fx_yellow_light",
            name = "Yellow Light",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFFEAB308),
            glowColor = Color(0xFFFACC15),
            strokeColor = Color(0xFF854D0E),
            strokeWidth = 4f,
            bgTint = Color(0xFF1F1805)
        ),
        TextEffectPreset(
            id = "fx_electric_pump",
            name = "Electric Pump",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFF5D0FE),
            secondaryColor = Color(0xFFA855F7),
            glowColor = Color(0xFFC026D3),
            hasRgbGlitch = true,
            particleSymbol = "⚡",
            bgTint = Color(0xFF1A092B)
        ),
        TextEffectPreset(
            id = "fx_cherry_blossom",
            name = "Cherry Blossom",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFFDF2F8),
            secondaryColor = Color(0xFFF9A8D4),
            glowColor = Color(0xFFEC4899),
            particleSymbol = "✿",
            bgTint = Color(0xFF1B0D17)
        ),
        TextEffectPreset(
            id = "fx_3d_golden",
            name = "3D Golden",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFFD97706),
            glowColor = Color(0xFFF59E0B),
            has3dExtrude = true,
            strokeColor = Color(0xFF451A03),
            strokeWidth = 4f,
            bgTint = Color(0xFF1D1506)
        ),
        TextEffectPreset(
            id = "fx_metallic_color",
            name = "Metallic Color",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFF8FAFC),
            secondaryColor = Color(0xFF64748B),
            has3dExtrude = true,
            strokeColor = Color(0xFF0F172A),
            strokeWidth = 4f,
            bgTint = Color(0xFF111318)
        ),
        TextEffectPreset(
            id = "fx_lightning_green",
            name = "Lightning Green",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFECFDF5),
            secondaryColor = Color(0xFF34D399),
            glowColor = Color(0xFF10B981),
            particleSymbol = "⚡",
            bgTint = Color(0xFF061E15)
        ),
        TextEffectPreset(
            id = "fx_color_light",
            name = "Color Light",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFF22D3EE),
            secondaryColor = Color(0xFFF472B6),
            tertiaryColor = Color(0xFFFACC15),
            glowColor = Color(0xFFEC4899),
            strokeColor = Color.Black,
            strokeWidth = 4f,
            bgTint = Color(0xFF150A21)
        ),
        TextEffectPreset(
            id = "fx_heartbeat_flash",
            name = "Heartbeat Flash",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFFBCFE8),
            secondaryColor = Color(0xFFEC4899),
            glowColor = Color(0xFFDB2777),
            bgTint = Color(0xFF200A16)
        ),
        TextEffectPreset(
            id = "fx_yellow_blue",
            name = "Yellow & Blue",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFFDE047),
            secondaryColor = Color(0xFF818CF8),
            glowColor = Color(0xFF6366F1),
            strokeColor = Color(0xFF1E1B4B),
            strokeWidth = 5f,
            has3dExtrude = true,
            bgTint = Color(0xFF121024)
        ),
        TextEffectPreset(
            id = "fx_dazzling_light",
            name = "Dazzling Light",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFE0F2FE),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFF0284C7),
            particleSymbol = "✺",
            bgTint = Color(0xFF071A2B)
        ),
        TextEffectPreset(
            id = "fx_blue_flame",
            name = "Blue Flame",
            categoryTag = TextEffectFilter.HOT,
            primaryColor = Color(0xFFBAE6FD),
            secondaryColor = Color(0xFF0EA5E9),
            glowColor = Color(0xFF0284C7),
            strokeColor = Color(0xFF082F49),
            strokeWidth = 4f,
            particleSymbol = "🔥",
            bgTint = Color(0xFF081826)
        ),
        TextEffectPreset(
            id = "fx_cyber_matrix",
            name = "Cyber Matrix",
            categoryTag = TextEffectFilter.DYNAMIC,
            primaryColor = Color(0xFFBBF7D0),
            secondaryColor = Color(0xFF22C55E),
            glowColor = Color(0xFF16A34A),
            hasRgbGlitch = true,
            strokeColor = Color(0xFF052E16),
            strokeWidth = 3f,
            bgTint = Color(0xFF04170B),
            fontKey = SubtitleFontKey.MONO
        )
    )

    val trendingCards: List<TrendingEffectCard> = listOf(
        TrendingEffectCard(
            id = "trend_night_rays",
            tag = "Transition",
            title = "Night Rays",
            vfxMode = "NIGHT_RAYS",
            transitionName = "Night Rays Whip",
            primaryColor = Color(0xFF1E3A8A),
            secondaryColor = Color(0xFFA855F7),
            subtitleStyleIndex = 7
        ),
        TrendingEffectCard(
            id = "trend_ink_particles",
            tag = "Effects",
            title = "Ink Particles",
            vfxMode = "INK_PARTICLES",
            transitionName = "Ink Scatter",
            primaryColor = Color(0xFF0F172A),
            secondaryColor = Color(0xFF38BDF8),
            subtitleStyleIndex = 8
        ),
        TrendingEffectCard(
            id = "trend_golden_flare",
            tag = "Transition",
            title = "Golden Flare",
            vfxMode = "LIGHT_LEAK",
            transitionName = "Golden Burn",
            primaryColor = Color(0xFF451A03),
            secondaryColor = Color(0xFFF59E0B),
            subtitleStyleIndex = 2
        ),
        TrendingEffectCard(
            id = "trend_cyber_glitch",
            tag = "Effects",
            title = "Cyber Glitch",
            vfxMode = "GLITCH",
            transitionName = "RGB Fault",
            primaryColor = Color(0xFF170B2B),
            secondaryColor = Color(0xFFEC4899),
            subtitleStyleIndex = 10
        )
    )

    val materialPackItems: List<StudioMaterialItem> = listOf(
        StudioMaterialItem("mat_countdown", "Intro", "3-2-1 Neon Countdown", 3, "3... 2... 1... GO!", "NEON", Color(0xFF38BDF8)),
        StudioMaterialItem("mat_subscribe", "Overlay", "Subscribe & Bell Callout", 4, "Tap Subscribe & Like Now!", "LIGHT_LEAK", Color(0xFFEF4444)),
        StudioMaterialItem("mat_night_rays", "VFX", "Night Rays Light Sweep", 5, "Watch this epic glow up!", "NIGHT_RAYS", Color(0xFFA855F7)),
        StudioMaterialItem("mat_ink_dust", "Particles", "Floating Ink Dust", 5, "Cinematic ink atmosphere", "INK_PARTICLES", Color(0xFF22D3EE)),
        StudioMaterialItem("mat_vhs_rec", "Retro", "VHS REC 1998 Camcorder", 6, "REC ● 00:01:24 HQ", "VHS", Color(0xFFF59E0B)),
        StudioMaterialItem("mat_cinema_bars", "Frame", "2.39:1 Anamorphic Bars", 6, "Storytelling Cinema Mode", "LETTERBOX", Color(0xFF10B981))
    )
}
