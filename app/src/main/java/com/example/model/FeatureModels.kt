package com.example.model

enum class StudioDestination {
    HOME,
    CAPTIONS,
    VIDEO_EDIT,
    IMAGE_EDIT,
    AI_STUDIO,
    ALL_FEATURES
}

enum class AiToolMode(val title: String, val subtitle: String, val placeholder: String) {
    AI_VIDEO_GENERATOR(
        title = "AI Video Generator",
        subtitle = "Generate a complete shot-by-shot video script, visual prompts, and timed captions",
        placeholder = "e.g., 30-second product launch reel for sleek noise-canceling earbuds..."
    ),
    AI_IMAGE(
        title = "AI Image",
        subtitle = "Create custom 1K artwork, thumbnails, and backgrounds with Gemini",
        placeholder = "e.g., Neon cyberpunk studio desk with floating holographic film frames..."
    ),
    AI_GIF(
        title = "AI GIF",
        subtitle = "Design looping kinetic reaction GIF frames and punchy meme captions",
        placeholder = "e.g., Mind blown creator reaction with glowing electric spark bursts..."
    ),
    VIDEO_TRANSLATION(
        title = "Video Translation",
        subtitle = "Translate spoken video dialogue & lip-sync timing cues into 50+ languages",
        placeholder = "Paste video dialogue or pick a target language to translate..."
    ),
    EXPLAINER_VIDEO(
        title = "Explainer Video",
        subtitle = "Turn complex ideas into clear step-by-step narrated scenes & captions",
        placeholder = "e.g., How compound interest doubles savings over 10 years..."
    ),
    VIRAL_DUPLICATOR(
        title = "Viral Duplicator",
        subtitle = "Clone high-retention hook structure, pacing beats, and B-roll rhythm",
        placeholder = "Describe a viral clip or niche to clone its retention blueprint..."
    ),
    SCENE_DIRECTOR(
        title = "Scene Director",
        subtitle = "Generate camera angles, lighting setups, transitions, and framing notes",
        placeholder = "e.g., Moody documentary interview in a rainy rooftop cafe..."
    ),
    CAPTION_TRANSLATION(
        title = "Caption Translation",
        subtitle = "Translate your active subtitle timeline into bilingual or localized captions",
        placeholder = "Select target language to translate all current subtitle cues..."
    ),
    ALIGN_SCRIPT(
        title = "Align Script",
        subtitle = "Sync any pasted voiceover script into word-level timed subtitle cues",
        placeholder = "Paste your full script here to align word-by-word timestamps..."
    ),
    TIKTOK_LINK(
        title = "TikTok Link",
        subtitle = "Paste a TikTok URL or video hook to extract viral captions & pacing",
        placeholder = "https://www.tiktok.com/@creator/video/... or describe the clip..."
    ),
    YOUTUBE_LINK(
        title = "YouTube Link",
        subtitle = "Paste a YouTube URL or topic to generate Shorts clips, chapters & captions",
        placeholder = "https://youtube.com/watch?v=... or describe the video..."
    )
}

enum class FeatureCategory(val title: String) {
    SUBTITLES("Auto Subtitles"),
    COLOR_LUTS("Color & LUTs"),
    VFX("Video VFX"),
    TRANSITIONS("Transitions"),
    AI_TOOLS("AI Studio"),
    PHOTO_RETOUCH("Photo Edit"),
    AUDIO("Audio & Voice"),
    TEXT_TITLES("Kinetic Text"),
    GIF_MEME("GIF & Stickers"),
    FRAMING("Aspect & Crop"),
    SOCIAL_HOOKS("Social Links"),
    EXPORT("Export & Pro")
}

data class HomeHeroTool(
    val id: String,
    val title: String,
    val badge: String? = null,
    val badgeRed: Boolean = false,
    val destination: StudioDestination,
    val aiToolMode: AiToolMode? = null
)

data class EditorPreset(
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val warmth: Float = 0f,
    val vignette: Float = 0f,
    val speed: Float = 1f,
    val aspectRatioLabel: String = "9:16",
    val subtitleStyleIndex: Int? = null,
    val transitionName: String? = null,
    val audioPresetName: String? = null,
    val vfxMode: String? = null
)

data class StudioFeature(
    val id: String,
    val number: Int,
    val name: String,
    val category: FeatureCategory,
    val description: String,
    val destination: StudioDestination,
    val aiToolMode: AiToolMode? = null,
    val preset: EditorPreset = EditorPreset(),
    val isProBadge: Boolean = false
)
