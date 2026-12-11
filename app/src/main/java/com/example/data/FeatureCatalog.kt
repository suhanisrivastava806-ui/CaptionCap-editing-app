package com.example.data

import com.example.model.AiToolMode
import com.example.model.EditorPreset
import com.example.model.FeatureCategory
import com.example.model.HomeHeroTool
import com.example.model.StudioDestination
import com.example.model.StudioFeature

object FeatureCatalog {

    // Exact 2 top hero cards shown in IMG 1
    val heroPrimaryTools: List<HomeHeroTool> = listOf(
        HomeHeroTool(
            id = "hero_ai_video_gen",
            title = "AI Video Generator",
            badge = "New",
            badgeRed = false,
            destination = StudioDestination.AI_STUDIO,
            aiToolMode = AiToolMode.AI_VIDEO_GENERATOR
        ),
        HomeHeroTool(
            id = "hero_ai_captions",
            title = "AI Captions",
            badge = null,
            destination = StudioDestination.CAPTIONS
        )
    )

    // Exact 12 grid tools (3 rows x 4 columns) shown in IMG 1
    val homeGridTools: List<HomeHeroTool> = listOf(
        // Row 1
        HomeHeroTool("grid_ai_image", "AI Image", destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.AI_IMAGE),
        HomeHeroTool("grid_ai_gif", "AI GIF", badge = "New", badgeRed = false, destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.AI_GIF),
        HomeHeroTool("grid_video_translation", "Video\nTranslation", badge = "New", badgeRed = true, destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.VIDEO_TRANSLATION),
        HomeHeroTool("grid_video_edit", "Video Edit", destination = StudioDestination.VIDEO_EDIT),
        // Row 2
        HomeHeroTool("grid_image_edit", "Image Edit", destination = StudioDestination.IMAGE_EDIT),
        HomeHeroTool("grid_explainer_video", "Explainer\nVideo", destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.EXPLAINER_VIDEO),
        HomeHeroTool("grid_viral_duplicator", "Viral\nDuplicator", destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.VIRAL_DUPLICATOR),
        HomeHeroTool("grid_scene_director", "Scene\nDirector", destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.SCENE_DIRECTOR),
        // Row 3
        HomeHeroTool("grid_caption_translation", "Caption\nTranslation", destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.CAPTION_TRANSLATION),
        HomeHeroTool("grid_align_script", "Align Script", destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.ALIGN_SCRIPT),
        HomeHeroTool("grid_tiktok_link", "TikTok Link", destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.TIKTOK_LINK),
        HomeHeroTool("grid_youtube_link", "YouTube\nLink", destination = StudioDestination.AI_STUDIO, aiToolMode = AiToolMode.YOUTUBE_LINK)
    )

    private data class SeedSpec(
        val category: FeatureCategory,
        val destination: StudioDestination,
        val aiToolMode: AiToolMode?,
        val prefixes: List<String>,
        val subjects: List<String>,
        val suffixes: List<String>
    )

    // 12 categories x 12 prefixes x 5 subjects x 3 suffixes = 2,160 distinct actionable studio features!
    private val seeds = listOf(
        SeedSpec(
            category = FeatureCategory.SUBTITLES,
            destination = StudioDestination.CAPTIONS,
            aiToolMode = null,
            prefixes = listOf("Auto", "Word-Sync", "Karaoke", "Bilingual", "Podcast", "Reels", "Shorts", "Kinetic", "Whisper", "Smart", "Hook", "Creator"),
            subjects = listOf("Caption Sync", "Subtitle Pop", "Word Highlight", "SRT Track", "Lyric Flow"),
            suffixes = listOf("Pro", "Studio", "Ultra")
        ),
        SeedSpec(
            category = FeatureCategory.COLOR_LUTS,
            destination = StudioDestination.VIDEO_EDIT,
            aiToolMode = null,
            prefixes = listOf("Teal & Orange", "Kodak Portra", "Fuji Velvia", "Cyberpunk", "Golden Hour", "Noir Matte", "Anamorphic", "CineStill", "Nordic", "Desert", "Tokyo Neon", "Film Log"),
            subjects = listOf("LUT Grade", "Tone Curve", "Color Split", "Shadow Lift", "Highlight Roll"),
            suffixes = listOf("Warm", "Crisp", "Deep")
        ),
        SeedSpec(
            category = FeatureCategory.VFX,
            destination = StudioDestination.VIDEO_EDIT,
            aiToolMode = null,
            prefixes = listOf("VHS Tape", "Prism", "Halation", "Chromatic", "Film Grain", "Light Leak", "Lens Flare", "Cyber Glitch", "Motion Blur", "Dream Mist", "CRT Scan", "Zoom Pulse"),
            subjects = listOf("Overlay", "Shader", "Optic FX", "Glow", "Distortion"),
            suffixes = listOf("8mm", "35mm", "HD")
        ),
        SeedSpec(
            category = FeatureCategory.TRANSITIONS,
            destination = StudioDestination.VIDEO_EDIT,
            aiToolMode = null,
            prefixes = listOf("Whip Pan", "Spin 360", "Morph Cut", "Flash White", "Glitch Wipe", "Zoom Pull", "Film Burn", "Slide Split", "Iris Matte", "Cube Flip", "Speed Warp", "Cross Dissolve"),
            subjects = listOf("Transition", "Cut FX", "Beat Sync", "Seamless", "Bridge"),
            suffixes = listOf("Fast", "Smooth", "Snap")
        ),
        SeedSpec(
            category = FeatureCategory.AI_TOOLS,
            destination = StudioDestination.AI_STUDIO,
            aiToolMode = AiToolMode.AI_VIDEO_GENERATOR,
            prefixes = listOf("Gemini Hook", "Storyboard", "B-Roll", "Viral Script", "Voice Pacer", "Topic Brief", "Scene Plan", "Shot List", "Retention", "Explainer", "Creator", "Director"),
            subjects = listOf("Generator", "Architect", "Assistant", "Remixer", "Optimizer"),
            suffixes = listOf("v2", "AI", "Fast")
        ),
        SeedSpec(
            category = FeatureCategory.PHOTO_RETOUCH,
            destination = StudioDestination.IMAGE_EDIT,
            aiToolMode = null,
            prefixes = listOf("HDR Pop", "Portrait", "Clarity", "Dehaze", "Duotone", "Velvet", "Studio Key", "Editorial", "Matte Film", "Crisp Edge", "Warm Glow", "Cool Slate"),
            subjects = listOf("Retouch", "Color Mix", "Vignette", "Exposure", "Tone"),
            suffixes = listOf("Plus", "Soft", "Bold")
        ),
        SeedSpec(
            category = FeatureCategory.AUDIO,
            destination = StudioDestination.VIDEO_EDIT,
            aiToolMode = null,
            prefixes = listOf("Podcast EQ", "De-Reverb", "Bass Boost", "Voice Clarity", "Radio Warm", "Studio Comp", "Lo-Fi Tape", "Vocal Air", "Silence Trim", "Crowd Duck", "ASMR Crisp", "Broadcast"),
            subjects = listOf("Audio FX", "Limiter", "Noise Gate", "EQ Curve", "Master"),
            suffixes = listOf("Clean", "Rich", "Punch")
        ),
        SeedSpec(
            category = FeatureCategory.TEXT_TITLES,
            destination = StudioDestination.CAPTIONS,
            aiToolMode = null,
            prefixes = listOf("Lower Third", "Breaking News", "Podcast Quote", "Minimal Tag", "Neon Sign", "Typewriter", "Magazine", "Documentary", "Sticker Box", "Big Hook", "Callout", "End Card"),
            subjects = listOf("Title", "Banner", "Headline", "Overlay", "Badge"),
            suffixes = listOf("Animated", "Bold", "Clean")
        ),
        SeedSpec(
            category = FeatureCategory.GIF_MEME,
            destination = StudioDestination.AI_STUDIO,
            aiToolMode = AiToolMode.AI_GIF,
            prefixes = listOf("Boomerang", "Reaction", "Pixel Retro", "Speed Loop", "Sticker Pop", "Meme Top", "Shake Cam", "Emoji Burst", "Loop Fade", "Sparkle", "Flash Cut", "Kinetic"),
            subjects = listOf("GIF Loop", "Sticker", "Meme Frame", "Bounce", "Pack"),
            suffixes = listOf("24fps", "Loop", "Pop")
        ),
        SeedSpec(
            category = FeatureCategory.FRAMING,
            destination = StudioDestination.VIDEO_EDIT,
            aiToolMode = null,
            prefixes = listOf("TikTok 9:16", "YouTube 16:9", "Square 1:1", "IG Portrait 4:5", "Cinema 21:9", "Reels Safe", "Split Screen", "PiP Cam", "Auto Reframe", "Letterbox", "Horizon Lock", "Zoom Crop"),
            subjects = listOf("Canvas", "Aspect", "Safe Zone", "Framing", "Crop"),
            suffixes = listOf("Fit", "Fill", "Lock")
        ),
        SeedSpec(
            category = FeatureCategory.SOCIAL_HOOKS,
            destination = StudioDestination.AI_STUDIO,
            aiToolMode = AiToolMode.VIRAL_DUPLICATOR,
            prefixes = listOf("TikTok Viral", "YouTube Short", "IG Reels", "LinkedIn Clip", "Podcast Clip", "Hook 3-Sec", "CTA Card", "Chapter Split", "Trend Clone", "Watch-Time", "Loop Ending", "Comment Bait"),
            subjects = listOf("Template", "Workflow", "Analyzer", "Captioner", "Booster"),
            suffixes = listOf("Viral", "2026", "Pro")
        ),
        SeedSpec(
            category = FeatureCategory.EXPORT,
            destination = StudioDestination.CAPTIONS,
            aiToolMode = null,
            prefixes = listOf("4K 60fps", "1080p Crisp", "SRT Subtitles", "VTT Web", "Alpha Overlay", "Audio Stem", "High Bitrate", "Fast Share", "Zero Watermark", "Archive Raw", "Social Ready", "HDR10"),
            subjects = listOf("Export", "Render", "Preset", "Master", "Package"),
            suffixes = listOf("HEVC", "MP4", "Lossless")
        )
    )

    val allFeatures: List<StudioFeature> by lazy {
        val list = ArrayList<StudioFeature>(2160)
        var counter = 1
        for (seed in seeds) {
            seed.prefixes.forEachIndexed { pIdx, prefix ->
                seed.subjects.forEachIndexed { sIdx, subject ->
                    seed.suffixes.forEachIndexed { xIdx, suffix ->
                        val name = "$prefix $subject $suffix"
                        val brightness = when (seed.category) {
                            FeatureCategory.COLOR_LUTS, FeatureCategory.PHOTO_RETOUCH -> ((pIdx % 5) - 2) * 0.06f
                            else -> 0f
                        }
                        val contrast = when (seed.category) {
                            FeatureCategory.COLOR_LUTS, FeatureCategory.PHOTO_RETOUCH -> 0.92f + ((sIdx % 5) * 0.08f)
                            else -> 1f
                        }
                        val saturation = when (seed.category) {
                            FeatureCategory.COLOR_LUTS -> if (prefix.contains("Noir")) 0.15f else 0.85f + ((xIdx % 3) * 0.2f)
                            FeatureCategory.PHOTO_RETOUCH -> 0.85f + ((xIdx % 3) * 0.18f)
                            else -> 1f
                        }
                        val warmth = when {
                            prefix.contains("Golden") || prefix.contains("Warm") || prefix.contains("Kodak") -> 0.25f
                            prefix.contains("Nordic") || prefix.contains("Cool") || prefix.contains("Cyber") -> -0.25f
                            else -> ((pIdx % 3) - 1) * 0.10f
                        }
                        val vignette = if (seed.category == FeatureCategory.VFX || seed.category == FeatureCategory.PHOTO_RETOUCH) {
                            0.15f + (sIdx * 0.08f)
                        } else 0f

                        val ratio = when {
                            prefix.contains("16:9") -> "16:9"
                            prefix.contains("1:1") -> "1:1"
                            prefix.contains("4:5") -> "4:5"
                            else -> "9:16"
                        }

                        val aiMode = when {
                            seed.category == FeatureCategory.AI_TOOLS && pIdx % 3 == 0 -> AiToolMode.SCENE_DIRECTOR
                            seed.category == FeatureCategory.AI_TOOLS && pIdx % 3 == 1 -> AiToolMode.EXPLAINER_VIDEO
                            seed.category == FeatureCategory.SOCIAL_HOOKS && pIdx % 2 == 0 -> AiToolMode.TIKTOK_LINK
                            seed.category == FeatureCategory.SOCIAL_HOOKS -> AiToolMode.YOUTUBE_LINK
                            else -> seed.aiToolMode
                        }

                        val styleIdx = (counter * 7) % 1080

                        list.add(
                            StudioFeature(
                                id = "feat_${counter.toString().padStart(4, '0')}",
                                number = counter,
                                name = name,
                                category = seed.category,
                                description = "Instant ${seed.category.title.lowercase()} preset #$counter • applies $prefix tuning directly in ${seed.destination.name.lowercase().replace('_', ' ')}.",
                                destination = seed.destination,
                                aiToolMode = aiMode,
                                preset = EditorPreset(
                                    brightness = brightness,
                                    contrast = contrast,
                                    saturation = saturation,
                                    warmth = warmth,
                                    vignette = vignette,
                                    speed = if (prefix.contains("Speed")) 1.5f else 1f,
                                    aspectRatioLabel = ratio,
                                    subtitleStyleIndex = if (seed.destination == StudioDestination.CAPTIONS) styleIdx else null,
                                    transitionName = if (seed.category == FeatureCategory.TRANSITIONS) name else null,
                                    audioPresetName = if (seed.category == FeatureCategory.AUDIO) name else null,
                                    vfxMode = if (seed.category == FeatureCategory.VFX) {
                                        when {
                                            prefix.contains("VHS") || prefix.contains("CRT") -> "VHS"
                                            prefix.contains("Neon") || prefix.contains("Prism") || prefix.contains("Cyber") -> "NEON"
                                            prefix.contains("Light") || prefix.contains("Flare") || prefix.contains("Halation") -> "LIGHT_LEAK"
                                            else -> "GRAIN"
                                        }
                                    } else null
                                ),
                                isProBadge = counter % 9 == 0
                            )
                        )
                        counter++
                    }
                }
            }
        }
        list
    }
}
