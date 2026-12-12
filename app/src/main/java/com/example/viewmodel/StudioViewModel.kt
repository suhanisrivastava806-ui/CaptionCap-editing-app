package com.example.viewmodel

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DraftManager
import com.example.data.SubtitleStyleCatalog
import com.example.data.TextEffectCatalog
import com.example.media.AnalyzedVideoMedia
import com.example.media.GifEncoder
import com.example.media.LinkAndCaptionEngine
import com.example.media.MediaAnalyzer
import com.example.media.StudioProductionPlan
import com.example.model.AiToolMode
import com.example.model.EditorPreset
import com.example.model.FeatureCategory
import com.example.model.LocalDraft
import com.example.model.StudioDestination
import com.example.model.StudioFeature
import com.example.model.StudioMaterialItem
import com.example.model.SubtitleAlignment
import com.example.model.SubtitleAnimation
import com.example.model.SubtitleCue
import com.example.model.SubtitleFontKey
import com.example.model.SubtitleStyle
import com.example.model.SubtitleStyleCategory
import com.example.model.SubtitleWord
import com.example.model.TextEffectFilter
import com.example.model.TextEffectPreset
import com.example.model.TrendingEffectCard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream

private const val TAG = "StudioViewModel"

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data class Loading(val label: String) : AiTaskState
    data class Success(val message: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

enum class CaptionsToolbarTab {
    EDIT_TEXT,
    STYLES,
    FONTS,
    COLORS,
    ALIGN,
    SIZE,
    EFFECTS
}

data class StudioUiState(
    val selectedVideoUri: Uri? = null,
    val analyzedVideo: AnalyzedVideoMedia? = null,
    val videoFilmstrip: List<Bitmap> = emptyList(),
    val videoDurationMs: Long = 9_800L,
    val currentPositionMs: Long = 650L,
    val isPlaying: Boolean = true,
    val trimStartRatio: Float = 0f,
    val trimEndRatio: Float = 1f,
    val playbackSpeed: Float = 1f,
    val videoPreset: EditorPreset = EditorPreset(),
    val activeVideoFeatureName: String? = null,

    // Subtitles, 1,180+ Styles & Flower Text Effects (Screenshot 2)
    val subtitleCues: List<SubtitleCue> = SubtitleStyleCatalog.defaultDemoCues,
    val selectedSubtitleStyle: SubtitleStyle = SubtitleStyleCatalog.featuredStyles[6],
    val styleSearchQuery: String = "",
    val selectedStyleCategory: SubtitleStyleCategory = SubtitleStyleCategory.ALL,
    val captionsToolbarTab: CaptionsToolbarTab = CaptionsToolbarTab.STYLES,
    val showDualTranslation: Boolean = true,
    val selectedTextEffect: TextEffectPreset = TextEffectCatalog.noneEffect,
    val textEffectFilter: TextEffectFilter = TextEffectFilter.HOT,
    val textEffectSearchQuery: String = "",
    val recentTextEffectIds: List<String> = listOf("fx_golden_flash", "fx_fault_glare", "fx_heart_bubbles"),
    val favoriteTextEffectIds: Set<String> = setOf("fx_3d_golden", "fx_pink_butterfly", "fx_blue_flame"),
    val textOffsetX: Float = 0f,
    val textOffsetY: Float = 0f,
    val textScale: Float = 1f,
    val textRotationDeg: Float = 0f,
    val showTextHandles: Boolean = true,
    val stabilizeMode: Boolean = false,

    // Local Drafts & Recycle Bin (Screenshot 1)
    val localDrafts: List<LocalDraft> = emptyList(),

    // Image Editor
    val selectedImageUri: Uri? = null,
    val aiImageBitmap: Bitmap? = null,
    val imagePreset: EditorPreset = EditorPreset(),
    val imageOverlayText: String = "",
    val imageRotationDeg: Float = 0f,
    val imageFlipHorizontal: Boolean = false,

    // Creator & Link Studio
    val activeAiMode: AiToolMode = AiToolMode.YOUTUBE_LINK,
    val aiPlanResult: StudioProductionPlan? = null,
    val aiTaskState: AiTaskState = AiTaskState.Idle,
    val gifTopCaption: String = "WHEN THE EDIT HITS",
    val gifBottomCaption: String = "1180+ SUBTITLE STYLES",
    val gifFps: Int = 18,

    // 2,160+ Features Browser
    val featureSearchQuery: String = "",
    val selectedFeatureCategory: FeatureCategory? = null,
    val favoriteFeatureIds: Set<String> = emptySet(),
    val statusBanner: String? = null
)

class StudioViewModel : ViewModel() {

    private val engine = LinkAndCaptionEngine()

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(45L)
                val s = _uiState.value
                if (s.isPlaying && s.selectedVideoUri == null) {
                    val dur = s.videoDurationMs.coerceAtLeast(1000L)
                    val step = (45f * s.playbackSpeed).toLong().coerceAtLeast(16L)
                    val trimStartMs = (dur * s.trimStartRatio).toLong()
                    val trimEndMs = (dur * s.trimEndRatio).toLong().coerceAtLeast(trimStartMs + 500L)
                    var next = s.currentPositionMs + step
                    if (next > trimEndMs || next < trimStartMs) {
                        next = trimStartMs
                    }
                    _uiState.update { it.copy(currentPositionMs = next) }
                }
            }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun clearAiState() {
        _uiState.update { it.copy(aiTaskState = AiTaskState.Idle) }
    }

    fun togglePlayPause() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun setPlaying(playing: Boolean) {
        _uiState.update { it.copy(isPlaying = playing) }
    }

    fun updatePlaybackPosition(positionMs: Long) {
        _uiState.update { it.copy(currentPositionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun onVideoSelected(context: Context, uri: Uri) {
        _uiState.update {
            it.copy(
                selectedVideoUri = uri,
                currentPositionMs = 0L,
                isPlaying = true,
                statusBanner = "Video loaded — scanning filmstrip & audio..."
            )
        }
        viewModelScope.launch {
            val analyzed = MediaAnalyzer.inspectVideo(context, uri)
            _uiState.update {
                it.copy(
                    analyzedVideo = analyzed,
                    videoFilmstrip = analyzed.filmstrip,
                    videoDurationMs = analyzed.durationMs,
                    currentPositionMs = 0L,
                    statusBanner = "Detected ${analyzed.speechIntervals.size} speech segments!"
                )
            }
        }
    }

    fun setCaptionsToolbarTab(tab: CaptionsToolbarTab) {
        _uiState.update { it.copy(captionsToolbarTab = tab) }
    }

    fun selectSubtitleStyle(style: SubtitleStyle) {
        _uiState.update { it.copy(selectedSubtitleStyle = style) }
    }

    fun updateStyleSearchQuery(query: String) {
        _uiState.update { it.copy(styleSearchQuery = query) }
    }

    fun selectStyleCategory(category: SubtitleStyleCategory) {
        _uiState.update { it.copy(selectedStyleCategory = category) }
    }

    fun updateCustomStyle(transform: (SubtitleStyle) -> SubtitleStyle) {
        _uiState.update { state ->
            state.copy(selectedSubtitleStyle = transform(state.selectedSubtitleStyle))
        }
    }

    fun setStyleFont(fontKey: SubtitleFontKey) {
        updateCustomStyle { it.copy(fontKey = fontKey) }
    }

    fun setStyleColors(
        textColor: Color? = null,
        highlightColor: Color? = null,
        highlightTextColor: Color? = null,
        backgroundColor: Color? = null,
        strokeColor: Color? = null
    ) {
        updateCustomStyle { cur ->
            cur.copy(
                textColor = textColor ?: cur.textColor,
                highlightColor = highlightColor ?: cur.highlightColor,
                highlightTextColor = highlightTextColor ?: cur.highlightTextColor,
                backgroundColor = backgroundColor ?: cur.backgroundColor,
                strokeColor = strokeColor ?: cur.strokeColor
            )
        }
    }

    fun setStyleAlignment(alignment: SubtitleAlignment, verticalBias: Float? = null) {
        updateCustomStyle { cur ->
            cur.copy(
                alignment = alignment,
                verticalBias = verticalBias ?: cur.verticalBias
            )
        }
    }

    fun setStyleAnimation(animation: SubtitleAnimation) {
        updateCustomStyle { it.copy(animation = animation) }
    }

    fun updateCueText(cueId: String, newText: String) {
        val clean = newText.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val updated = state.subtitleCues.map { cue ->
                if (cue.id == cueId) {
                    val split = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
                    val dur = (cue.endMs - cue.startMs).coerceAtLeast(400L)
                    val step = dur / split.size.coerceAtLeast(1)
                    cue.copy(
                        words = split.mapIndexed { idx, w ->
                            SubtitleWord(w, cue.startMs + idx * step, cue.startMs + (idx + 1) * step)
                        }
                    )
                } else cue
            }
            state.copy(subtitleCues = updated)
        }
    }

    fun addSubtitleCueAtPlayhead(text: String = "New synced caption") {
        _uiState.update { state ->
            val start = state.currentPositionMs.coerceAtMost((state.videoDurationMs - 1000L).coerceAtLeast(0L))
            val end = (start + 2200L).coerceAtMost(state.videoDurationMs.coerceAtLeast(start + 1200L))
            val split = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            val step = (end - start).coerceAtLeast(400L) / split.size.coerceAtLeast(1)
            val newCue = SubtitleCue(
                id = "custom_${System.currentTimeMillis()}",
                startMs = start,
                endMs = end,
                words = split.mapIndexed { i, w -> SubtitleWord(w, start + i * step, start + (i + 1) * step) }
            )
            val sorted = (state.subtitleCues + newCue).sortedBy { it.startMs }
            state.copy(subtitleCues = sorted, statusBanner = "Added caption at ${start / 1000.0}s")
        }
    }

    fun deleteSubtitleCue(cueId: String) {
        _uiState.update { state ->
            val remaining = state.subtitleCues.filterNot { it.id == cueId }
            state.copy(subtitleCues = remaining)
        }
    }

    fun appendSpokenLineToSubtitles(spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isEmpty()) return
        val split = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        _uiState.update { state ->
            val start = (state.subtitleCues.lastOrNull()?.endMs ?: 0L)
            val dur = (split.size * 380L).coerceIn(1600L, 5000L)
            val step = dur / split.size.coerceAtLeast(1)
            val newCue = SubtitleCue(
                id = "mic_${System.currentTimeMillis()}",
                startMs = start,
                endMs = start + dur,
                words = split.mapIndexed { idx, w ->
                    SubtitleWord(w, start + idx * step, start + (idx + 1) * step)
                }
            )
            val updatedList = state.subtitleCues + newCue
            state.copy(
                subtitleCues = updatedList,
                videoDurationMs = maxOf(state.videoDurationMs, start + dur),
                currentPositionMs = start + 100L,
                statusBanner = "Voice caption added!"
            )
        }
    }

    fun generateAutoSubtitles(context: Context, hint: String, language: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Analyzing audio waveforms & syncing captions...")) }
            try {
                val uri = _uiState.value.selectedVideoUri
                val media = _uiState.value.analyzedVideo ?: uri?.let { MediaAnalyzer.inspectVideo(context, it) }
                val cues = engine.generateAutoSubtitles(media, hint, language)
                if (cues.isEmpty()) {
                    _uiState.update { it.copy(aiTaskState = AiTaskState.Error("Could not build subtitle cues.")) }
                    return@launch
                }
                val maxEnd = cues.maxOfOrNull { it.endMs } ?: _uiState.value.videoDurationMs
                _uiState.update {
                    it.copy(
                        analyzedVideo = media,
                        videoFilmstrip = media?.filmstrip ?: it.videoFilmstrip,
                        subtitleCues = cues,
                        videoDurationMs = maxOf(it.videoDurationMs, maxEnd),
                        currentPositionMs = cues.first().startMs,
                        aiTaskState = AiTaskState.Success("Synced ${cues.size} word-by-word subtitle cues!")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Auto subtitle generation failed", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "Subtitle sync failed.")) }
            }
        }
    }

    fun translateCurrentSubtitles(targetLanguage: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Translating captions to $targetLanguage...")) }
            try {
                val translated = engine.translateSubtitles(_uiState.value.subtitleCues, targetLanguage)
                _uiState.update {
                    it.copy(
                        subtitleCues = translated,
                        aiTaskState = AiTaskState.Success("Translated ${translated.size} captions to $targetLanguage!")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "Translation failed.")) }
            }
        }
    }

    fun alignScript(script: String) {
        if (script.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Aligning script word timestamps...")) }
            try {
                val dur = _uiState.value.videoDurationMs.coerceAtLeast(8_000L)
                val aligned = engine.alignScriptToSubtitles(script, dur)
                if (aligned.isEmpty()) {
                    _uiState.update { it.copy(aiTaskState = AiTaskState.Error("Enter at least one sentence to align.")) }
                    return@launch
                }
                val endMs = aligned.maxOf { it.endMs }
                _uiState.update {
                    it.copy(
                        subtitleCues = aligned,
                        videoDurationMs = maxOf(it.videoDurationMs, endMs),
                        currentPositionMs = aligned.first().startMs,
                        aiTaskState = AiTaskState.Success("Aligned ${aligned.size} script segments!")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "Script alignment failed.")) }
            }
        }
    }

    // Video Editor Actions
    fun updateVideoPreset(transform: (EditorPreset) -> EditorPreset) {
        _uiState.update { it.copy(videoPreset = transform(it.videoPreset)) }
    }

    fun setTrimRange(startRatio: Float, endRatio: Float) {
        _uiState.update {
            it.copy(
                trimStartRatio = startRatio.coerceIn(0f, 0.9f),
                trimEndRatio = endRatio.coerceIn(startRatio + 0.05f, 1f)
            )
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed.coerceIn(0.25f, 4f)) }
    }

    fun exportTrimmedVideo(context: Context) {
        val uri = _uiState.value.selectedVideoUri
        if (uri == null) {
            _uiState.update { it.copy(statusBanner = "Import a video first to export MP4 (or export .SRT captions in Captions tab).") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(statusBanner = "Exporting trimmed MP4 to Movies/CaptionCut...") }
            try {
                val dur = _uiState.value.videoDurationMs.coerceAtLeast(1000L)
                val startMs = (dur * _uiState.value.trimStartRatio).toLong()
                val endMs = (dur * _uiState.value.trimEndRatio).toLong().coerceAtLeast(startMs + 500L)
                val path = MediaAnalyzer.exportTrimmedVideoToGallery(context, uri, startMs, endMs)
                _uiState.update { it.copy(statusBanner = "Saved MP4 video to $path!") }
            } catch (e: Exception) {
                Log.e(TAG, "Video export failed", e)
                _uiState.update { it.copy(statusBanner = "Export error: ${e.localizedMessage}") }
            }
        }
    }

    // Image Editor actions
    fun onImageSelected(uri: Uri) {
        _uiState.update {
            it.copy(
                selectedImageUri = uri,
                aiImageBitmap = null,
                statusBanner = "Photo loaded into Image Editor"
            )
        }
    }

    fun updateImagePreset(transform: (EditorPreset) -> EditorPreset) {
        _uiState.update { it.copy(imagePreset = transform(it.imagePreset)) }
    }

    fun setImageOverlayText(text: String) {
        _uiState.update { it.copy(imageOverlayText = text) }
    }

    fun rotateImage90() {
        _uiState.update { it.copy(imageRotationDeg = (it.imageRotationDeg + 90f) % 360f) }
    }

    fun toggleImageFlip() {
        _uiState.update { it.copy(imageFlipHorizontal = !it.imageFlipHorizontal) }
    }

    fun generateCoverArtwork(prompt: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Rendering studio cover artwork...")) }
            try {
                val bmp = engine.generateCoverBitmap(prompt)
                _uiState.update {
                    it.copy(
                        aiImageBitmap = bmp,
                        aiTaskState = AiTaskState.Success("Studio artwork ready! Tap Open in Image Editor to customize.")
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "Artwork generation failed.")) }
            }
        }
    }

    fun applySmartImageEnhance(styleName: String) {
        val nextPreset = when (styleName) {
            "Auto HDR" -> EditorPreset(brightness = 0.04f, contrast = 1.24f, saturation = 1.28f, warmth = 0.08f)
            "Neon Night" -> EditorPreset(contrast = 1.28f, saturation = 1.45f, warmth = -0.35f, vignette = 0.35f, vfxMode = "NEON")
            "Golden Glow" -> EditorPreset(brightness = 0.06f, contrast = 1.1f, saturation = 1.2f, warmth = 0.45f, vfxMode = "LIGHT_LEAK")
            else -> EditorPreset(contrast = 1.32f, saturation = 0.1f, vignette = 0.4f, vfxMode = "GRAIN")
        }
        _uiState.update {
            it.copy(
                imagePreset = nextPreset,
                statusBanner = "Applied Smart Style: $styleName"
            )
        }
    }

    fun saveEditedImageToGallery(context: Context) {
        viewModelScope.launch {
            try {
                val base = resolveCurrentImageBitmap(context)
                    ?: throw IllegalStateException("No image to save.")
                val saved = withContext(Dispatchers.IO) {
                    val preset = _uiState.value.imagePreset
                    val outBmp = applyColorAdjustmentsToBitmap(base, preset)
                    val filename = "CaptionCut_${System.currentTimeMillis()}.jpg"
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CaptionCut")
                        }
                    }
                    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Could not create MediaStore record.")
                    context.contentResolver.openOutputStream(uri)?.use { stream: OutputStream ->
                        outBmp.compress(Bitmap.CompressFormat.JPEG, 95, stream)
                    }
                    true
                }
                if (saved) {
                    _uiState.update { it.copy(statusBanner = "Saved edited photo to Pictures/CaptionCut!") }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Save image failed", e)
                _uiState.update { it.copy(statusBanner = "Export error: ${e.localizedMessage}") }
            }
        }
    }

    fun exportGifToGallery(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Encoding animated GIF89a...")) }
            try {
                val base = resolveCurrentImageBitmap(context)
                    ?: throw IllegalStateException("Load an image or demo frame first.")
                val s = _uiState.value
                val path = GifEncoder.exportAnimatedGifToGallery(
                    context = context,
                    baseBitmap = base,
                    topText = s.gifTopCaption,
                    bottomText = s.gifBottomCaption,
                    fps = s.gifFps
                )
                _uiState.update {
                    it.copy(
                        aiTaskState = AiTaskState.Success("Exported animated GIF to $path!"),
                        statusBanner = "GIF saved to $path"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error("GIF export failed: ${e.localizedMessage}")) }
            }
        }
    }

    private suspend fun resolveCurrentImageBitmap(context: Context): Bitmap? = withContext(Dispatchers.IO) {
        _uiState.value.aiImageBitmap?.let { return@withContext it }
        _uiState.value.selectedImageUri?.let { uri ->
            context.contentResolver.openInputStream(uri)?.use { stream ->
                return@withContext BitmapFactory.decodeStream(stream)
            }
        }
        return@withContext BitmapFactory.decodeResource(context.resources, com.example.R.drawable.img_studio_presenter_1796985995471)
    }

    private fun applyColorAdjustmentsToBitmap(src: Bitmap, preset: EditorPreset): Bitmap {
        val result = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val matrix = buildComposeColorMatrixValues(preset)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(matrix))
        }
        canvas.drawBitmap(src, 0f, 0f, paint)
        return result
    }

    // Creator & Link Workflows (Zero Firebase!)
    fun setAiMode(mode: AiToolMode) {
        _uiState.update { it.copy(activeAiMode = mode, aiTaskState = AiTaskState.Idle) }
    }

    fun runCreatorWorkflow(mode: AiToolMode, userInput: String, targetLanguage: String = "English") {
        if (mode == AiToolMode.AI_IMAGE) {
            generateCoverArtwork(userInput)
            return
        }
        if (mode == AiToolMode.CAPTION_TRANSLATION) {
            translateCurrentSubtitles(targetLanguage)
            return
        }
        if (mode == AiToolMode.ALIGN_SCRIPT) {
            alignScript(userInput)
            return
        }

        viewModelScope.launch {
            val loadingMsg = when (mode) {
                AiToolMode.YOUTUBE_LINK -> "Fetching YouTube metadata & timed captions..."
                AiToolMode.TIKTOK_LINK -> "Fetching TikTok hook & metadata..."
                else -> "Building ${mode.title} production blueprint..."
            }
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading(loadingMsg)) }
            try {
                val plan = engine.generateStudioPlan(mode, userInput, targetLanguage)
                _uiState.update {
                    it.copy(
                        aiPlanResult = plan,
                        aiTaskState = AiTaskState.Success("${plan.title} ready (${plan.cues.size} synced cues)!")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Creator workflow failed", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "Workflow failed.")) }
            }
        }
    }

    fun applyPlanCaptionsToStudio() {
        val plan = _uiState.value.aiPlanResult ?: return
        if (plan.cues.isEmpty()) return
        val maxEnd = plan.cues.maxOf { it.endMs }
        _uiState.update {
            it.copy(
                subtitleCues = plan.cues,
                videoDurationMs = maxOf(it.videoDurationMs, maxEnd),
                currentPositionMs = plan.cues.first().startMs,
                statusBanner = "Loaded ${plan.cues.size} captions into Subtitle Studio!"
            )
        }
    }

    fun updateGifSettings(top: String? = null, bottom: String? = null, fps: Int? = null) {
        _uiState.update {
            it.copy(
                gifTopCaption = top ?: it.gifTopCaption,
                gifBottomCaption = bottom ?: it.gifBottomCaption,
                gifFps = fps ?: it.gifFps
            )
        }
    }

    fun updateFeatureSearch(query: String) {
        _uiState.update { it.copy(featureSearchQuery = query) }
    }

    fun selectFeatureCategory(category: FeatureCategory?) {
        _uiState.update { it.copy(selectedFeatureCategory = category) }
    }

    fun toggleFavoriteFeature(featureId: String) {
        _uiState.update { state ->
            val next = if (featureId in state.favoriteFeatureIds) {
                state.favoriteFeatureIds - featureId
            } else {
                state.favoriteFeatureIds + featureId
            }
            state.copy(favoriteFeatureIds = next)
        }
    }

    fun applyFeature(feature: StudioFeature): StudioDestination {
        _uiState.update { state ->
            when (feature.destination) {
                StudioDestination.CAPTIONS -> {
                    val style = feature.preset.subtitleStyleIndex?.let { idx ->
                        SubtitleStyleCatalog.allStyles.getOrNull(idx)
                    } ?: state.selectedSubtitleStyle
                    state.copy(
                        selectedSubtitleStyle = style,
                        statusBanner = "Applied #${feature.number}: ${feature.name}"
                    )
                }
                StudioDestination.VIDEO_EDIT -> state.copy(
                    videoPreset = feature.preset,
                    playbackSpeed = feature.preset.speed,
                    activeVideoFeatureName = feature.name,
                    statusBanner = "Applied #${feature.number}: ${feature.name}"
                )
                StudioDestination.IMAGE_EDIT -> state.copy(
                    imagePreset = feature.preset,
                    statusBanner = "Applied #${feature.number}: ${feature.name}"
                )
                StudioDestination.AI_STUDIO -> state.copy(
                    activeAiMode = feature.aiToolMode ?: AiToolMode.YOUTUBE_LINK,
                    statusBanner = "Opened ${feature.name}"
                )
                else -> state
            }
        }
        return feature.destination
    }

    // KwaiCut Text Effects, Interactive Text Handles & Studio Tools
    fun selectTextEffect(effect: TextEffectPreset) {
        _uiState.update { state ->
            val updatedRecent = if (effect.id != "fx_none") {
                (listOf(effect.id) + state.recentTextEffectIds.filterNot { it == effect.id }).take(12)
            } else state.recentTextEffectIds
            state.copy(
                selectedTextEffect = effect,
                recentTextEffectIds = updatedRecent,
                statusBanner = if (effect.id == "fx_none") "Cleared text effect" else "Applied text effect: ${effect.name}"
            )
        }
    }

    fun toggleFavoriteTextEffect(effectId: String) {
        _uiState.update { state ->
            val next = if (effectId in state.favoriteTextEffectIds) {
                state.favoriteTextEffectIds - effectId
            } else {
                state.favoriteTextEffectIds + effectId
            }
            state.copy(favoriteTextEffectIds = next)
        }
    }

    fun setTextEffectFilter(filter: TextEffectFilter) {
        _uiState.update { it.copy(textEffectFilter = filter) }
    }

    fun updateTextEffectSearch(query: String) {
        _uiState.update { it.copy(textEffectSearchQuery = query) }
    }

    fun dragTextBox(dx: Float, dy: Float) {
        _uiState.update {
            it.copy(
                textOffsetX = (it.textOffsetX + dx).coerceIn(-180f, 180f),
                textOffsetY = (it.textOffsetY + dy).coerceIn(-240f, 240f)
            )
        }
    }

    fun scaleTextBox(delta: Float) {
        _uiState.update { it.copy(textScale = (it.textScale + delta).coerceIn(0.6f, 2.0f)) }
    }

    fun rotateTextBox(deltaDeg: Float) {
        _uiState.update { it.copy(textRotationDeg = ((it.textRotationDeg + deltaDeg) % 360f)) }
    }

    fun resetTextTransform() {
        _uiState.update {
            it.copy(textOffsetX = 0f, textOffsetY = 0f, textScale = 1f, textRotationDeg = 0f)
        }
    }

    fun toggleTextHandles() {
        _uiState.update { it.copy(showTextHandles = !it.showTextHandles) }
    }

    fun applyQuickTextInput(rawText: String) {
        val clean = rawText.trim()
        if (clean.isEmpty()) return
        val s = _uiState.value
        val activeCue = s.subtitleCues.firstOrNull { s.currentPositionMs in it.startMs..it.endMs }
            ?: s.subtitleCues.lastOrNull { s.currentPositionMs >= it.startMs }
        if (activeCue != null) {
            updateCueText(activeCue.id, clean)
            _uiState.update { it.copy(statusBanner = "Updated caption at ${s.currentPositionMs / 1000.0}s") }
        } else {
            addSubtitleCueAtPlayhead(clean)
        }
    }

    fun toggleStabilizeMode() {
        _uiState.update {
            val next = !it.stabilizeMode
            it.copy(
                stabilizeMode = next,
                statusBanner = if (next) "Video Stabilizer & Horizon Crop enabled" else "Video Stabilizer turned off"
            )
        }
    }

    fun applyBeautyRetouch() {
        _uiState.update {
            val beauty = EditorPreset(brightness = 0.06f, contrast = 1.06f, saturation = 1.12f, warmth = 0.14f, vignette = 0.12f)
            it.copy(
                imagePreset = beauty,
                videoPreset = it.videoPreset.copy(brightness = 0.05f, contrast = 1.05f, saturation = 1.1f, warmth = 0.12f),
                activeVideoFeatureName = "Beauty Glow Retouch",
                statusBanner = "Applied Beauty Soft Skin Glow"
            )
        }
    }

    fun applyDenoisePreset() {
        _uiState.update {
            it.copy(
                videoPreset = it.videoPreset.copy(audioPresetName = "AI Voice Denoise Pro"),
                activeVideoFeatureName = "Voice Denoise Clean",
                statusBanner = "Enabled Audio Voice Denoise & Gate"
            )
        }
    }

    fun applyTrendingEffect(card: TrendingEffectCard) {
        _uiState.update { state ->
            val style = SubtitleStyleCatalog.allStyles.getOrNull(card.subtitleStyleIndex) ?: state.selectedSubtitleStyle
            state.copy(
                videoPreset = state.videoPreset.copy(vfxMode = card.vfxMode, transitionName = card.transitionName),
                selectedSubtitleStyle = style,
                activeVideoFeatureName = "${card.tag}: ${card.title}",
                statusBanner = "Applied Trending ${card.title}!"
            )
        }
    }

    fun applyMaterialItem(item: StudioMaterialItem) {
        _uiState.update { it.copy(videoPreset = it.videoPreset.copy(vfxMode = item.vfxMode ?: it.videoPreset.vfxMode)) }
        addSubtitleCueAtPlayhead(item.cueLine)
        _uiState.update { it.copy(statusBanner = "Inserted material: ${item.title}") }
    }

    // Local Drafts & Recycle Bin
    fun loadSavedDrafts(context: Context) {
        val list = DraftManager.loadDrafts(context)
        _uiState.update { it.copy(localDrafts = list) }
    }

    fun saveCurrentDraft(context: Context, customTitle: String? = null) {
        val s = _uiState.value
        val draft = LocalDraft(
            id = "draft_${System.currentTimeMillis()}",
            title = customTitle?.takeIf { it.isNotBlank() }
                ?: s.activeVideoFeatureName
                ?: s.subtitleCues.firstOrNull()?.fullText?.take(24)
                ?: "Studio Edit #${s.localDrafts.size + 1}",
            durationMs = s.videoDurationMs,
            cueCount = s.subtitleCues.size,
            styleId = s.selectedSubtitleStyle.id,
            effectId = s.selectedTextEffect.id,
            videoUriString = s.selectedVideoUri?.toString(),
            vfxMode = s.videoPreset.vfxMode,
            updatedAtMs = System.currentTimeMillis(),
            isTrashed = false
        )
        val next = (listOf(draft) + s.localDrafts).take(40)
        DraftManager.saveDrafts(context, next)
        _uiState.update { it.copy(localDrafts = next, statusBanner = "Saved to Local Drafts!") }
    }

    fun openLocalDraft(context: Context, draft: LocalDraft) {
        val style = SubtitleStyleCatalog.allStyles.firstOrNull { it.id == draft.styleId }
        val fx = TextEffectCatalog.allEffects.firstOrNull { it.id == draft.effectId } ?: TextEffectCatalog.noneEffect
        _uiState.update { state ->
            state.copy(
                selectedSubtitleStyle = style ?: state.selectedSubtitleStyle,
                selectedTextEffect = fx,
                videoPreset = state.videoPreset.copy(vfxMode = draft.vfxMode),
                activeVideoFeatureName = draft.title,
                statusBanner = "Opened draft: ${draft.title}"
            )
        }
        draft.videoUriString?.let { uriStr ->
            try {
                onVideoSelected(context, Uri.parse(uriStr))
            } catch (_: Exception) {
            }
        }
    }

    fun moveDraftToRecycleBin(context: Context, draftId: String) {
        val next = _uiState.value.localDrafts.map { if (it.id == draftId) it.copy(isTrashed = true) else it }
        DraftManager.saveDrafts(context, next)
        _uiState.update { it.copy(localDrafts = next, statusBanner = "Moved draft to Recycle Bin") }
    }

    fun batchMoveDraftsToRecycleBin(context: Context, ids: Set<String>) {
        if (ids.isEmpty()) return
        val next = _uiState.value.localDrafts.map { if (it.id in ids) it.copy(isTrashed = true) else it }
        DraftManager.saveDrafts(context, next)
        _uiState.update { it.copy(localDrafts = next, statusBanner = "Moved ${ids.size} drafts to Recycle Bin") }
    }

    fun restoreDraftFromRecycleBin(context: Context, draftId: String) {
        val next = _uiState.value.localDrafts.map { if (it.id == draftId) it.copy(isTrashed = false) else it }
        DraftManager.saveDrafts(context, next)
        _uiState.update { it.copy(localDrafts = next, statusBanner = "Restored draft") }
    }

    fun deleteDraftPermanently(context: Context, draftId: String) {
        val next = _uiState.value.localDrafts.filterNot { it.id == draftId }
        DraftManager.saveDrafts(context, next)
        _uiState.update { it.copy(localDrafts = next, statusBanner = "Deleted permanently") }
    }

    fun buildSrtContent(): String {
        val sb = StringBuilder()
        _uiState.value.subtitleCues.forEachIndexed { idx, cue ->
            sb.append(idx + 1).append('\n')
            sb.append(formatSrtTime(cue.startMs)).append(" --> ").append(formatSrtTime(cue.endMs)).append('\n')
            sb.append(cue.fullText).append("\n\n")
        }
        return sb.toString()
    }

    private fun formatSrtTime(ms: Long): String {
        val totalSec = ms / 1000
        val millis = ms % 1000
        val sec = totalSec % 60
        val min = (totalSec / 60) % 60
        val hr = totalSec / 3600
        return String.format("%02d:%02d:%02d,%03d", hr, min, sec, millis)
    }

    companion object {
        fun buildComposeColorMatrixValues(preset: EditorPreset): FloatArray {
            val c = preset.contrast
            val t = (1f - c) * 128f + (preset.brightness * 255f)
            val s = preset.saturation
            val invSat = 1f - s
            val rW = 0.213f * invSat
            val gW = 0.715f * invSat
            val bW = 0.072f * invSat

            val warmR = (preset.warmth * 32f)
            val warmB = (-preset.warmth * 32f)

            return floatArrayOf(
                (rW + s) * c, gW * c, bW * c, 0f, t + warmR,
                rW * c, (gW + s) * c, bW * c, 0f, t,
                rW * c, gW * c, (bW + s) * c, 0f, t + warmB,
                0f, 0f, 0f, 1f, 0f
            )
        }
    }
}
