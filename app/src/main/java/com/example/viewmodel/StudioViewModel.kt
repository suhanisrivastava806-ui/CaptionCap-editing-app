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
import com.example.ai.AiScenePlan
import com.example.ai.CaptionCutAiRepository
import com.example.data.FeatureCatalog
import com.example.data.SubtitleStyleCatalog
import com.example.media.MediaAnalyzer
import com.example.model.AiToolMode
import com.example.model.EditorPreset
import com.example.model.FeatureCategory
import com.example.model.StudioDestination
import com.example.model.StudioFeature
import com.example.model.SubtitleAlignment
import com.example.model.SubtitleAnimation
import com.example.model.SubtitleCue
import com.example.model.SubtitleFontKey
import com.example.model.SubtitleStyle
import com.example.model.SubtitleStyleCategory
import com.example.model.SubtitleWord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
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
    val videoDurationMs: Long = 9_800L,
    val currentPositionMs: Long = 650L, // Starts right on "written" from IMG 3!
    val isPlaying: Boolean = true,
    val trimStartRatio: Float = 0f,
    val trimEndRatio: Float = 1f,
    val playbackSpeed: Float = 1f,
    val videoPreset: EditorPreset = EditorPreset(),
    val activeVideoFeatureName: String? = null,

    // Subtitles & 1000+ Styles
    val subtitleCues: List<SubtitleCue> = SubtitleStyleCatalog.defaultDemoCues,
    val selectedSubtitleStyle: SubtitleStyle = SubtitleStyleCatalog.featuredStyles[6], // Active Word Pill (IMG 3)
    val styleSearchQuery: String = "",
    val selectedStyleCategory: SubtitleStyleCategory = SubtitleStyleCategory.ALL,
    val captionsToolbarTab: CaptionsToolbarTab = CaptionsToolbarTab.STYLES,
    val showDualTranslation: Boolean = true,

    // Image Editor
    val selectedImageUri: Uri? = null,
    val aiImageBitmap: Bitmap? = null,
    val imagePreset: EditorPreset = EditorPreset(),
    val imageOverlayText: String = "",
    val imageRotationDeg: Float = 0f,
    val imageFlipHorizontal: Boolean = false,

    // AI Studio
    val activeAiMode: AiToolMode = AiToolMode.AI_VIDEO_GENERATOR,
    val aiPlanResult: AiScenePlan? = null,
    val aiTaskState: AiTaskState = AiTaskState.Idle,
    val gifTopCaption: String = "WHEN THE EDIT HITS",
    val gifBottomCaption: String = "1000+ SUBTITLE STYLES",
    val gifFps: Int = 18,

    // 2000+ Features Browser
    val featureSearchQuery: String = "",
    val selectedFeatureCategory: FeatureCategory? = null,
    val favoriteFeatureIds: Set<String> = emptySet(),
    val statusBanner: String? = null
)

class StudioViewModel : ViewModel() {

    private val aiRepository = CaptionCutAiRepository()

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        // Drive smooth demo playback timer when no external MediaPlayer overrides it
        viewModelScope.launch {
            while (isActive) {
                delay(50L)
                val s = _uiState.value
                if (s.isPlaying && s.selectedVideoUri == null) {
                    val dur = s.videoDurationMs.coerceAtLeast(1000L)
                    val step = (50f * s.playbackSpeed).toLong().coerceAtLeast(16L)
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
                statusBanner = "Video loaded into studio"
            )
        }
        viewModelScope.launch {
            val analyzed = MediaAnalyzer.inspectVideo(context, uri)
            _uiState.update {
                it.copy(
                    videoDurationMs = analyzed.durationMs,
                    currentPositionMs = 0L
                )
            }
        }
    }

    fun clearSelectedVideo() {
        _uiState.update {
            it.copy(
                selectedVideoUri = null,
                videoDurationMs = 9_800L,
                currentPositionMs = 650L,
                subtitleCues = SubtitleStyleCatalog.defaultDemoCues
            )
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
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Analyzing media & syncing word timings...")) }
            try {
                val uri = _uiState.value.selectedVideoUri
                val media = uri?.let { MediaAnalyzer.inspectVideo(context, it) }
                val cues = aiRepository.generateAutoSubtitles(media, hint, language)
                if (cues.isEmpty()) {
                    _uiState.update { it.copy(aiTaskState = AiTaskState.Error("No subtitle segments returned. Try adding a topic hint.")) }
                    return@launch
                }
                val maxEnd = cues.maxOfOrNull { it.endMs } ?: _uiState.value.videoDurationMs
                _uiState.update {
                    it.copy(
                        subtitleCues = cues,
                        videoDurationMs = maxOf(it.videoDurationMs, maxEnd),
                        currentPositionMs = cues.first().startMs,
                        aiTaskState = AiTaskState.Success("Generated ${cues.size} word-synced subtitle cues!")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Auto subtitle generation timed out", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error("Auto subtitle generation timed out. Please try again.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Auto subtitle generation failed", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "Auto subtitle generation failed.")) }
            }
        }
    }

    fun translateCurrentSubtitles(targetLanguage: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Translating captions to $targetLanguage...")) }
            try {
                val translated = aiRepository.translateSubtitles(_uiState.value.subtitleCues, targetLanguage)
                _uiState.update {
                    it.copy(
                        subtitleCues = translated,
                        aiTaskState = AiTaskState.Success("Translated ${translated.size} captions to $targetLanguage!")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error("Translation timed out. Please try again.")) }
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
                val aligned = aiRepository.alignScriptToSubtitles(script, dur)
                if (aligned.isEmpty()) {
                    _uiState.update { it.copy(aiTaskState = AiTaskState.Error("Could not align script segments.")) }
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
            } catch (e: TimeoutCancellationException) {
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error("Script alignment timed out.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Script alignment failed", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "Script alignment failed.")) }
            }
        }
    }

    // Video Editor actions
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
        _uiState.update { it.copy(playbackSpeed = speed.coerceIn(0.25f, 3f)) }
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

    fun generateAiImage(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Generating 1K studio image (30-60s)...")) }
            try {
                val bmp = aiRepository.generateImage(prompt)
                _uiState.update {
                    it.copy(
                        aiImageBitmap = bmp,
                        aiTaskState = AiTaskState.Success("AI Image generated!")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error("Image generation timed out after 60 seconds.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI image generation failed", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "Image generation failed.")) }
            }
        }
    }

    fun editCurrentImageWithAi(context: Context, instruction: String) {
        if (instruction.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Remixing image with Gemini (30-60s)...")) }
            try {
                val sourceBmp = resolveCurrentImageBitmap(context)
                    ?: throw IllegalStateException("Select or generate an image first.")
                val edited = aiRepository.editImage(MediaAnalyzer.scaleBitmapForAi(sourceBmp, 1024), instruction)
                _uiState.update {
                    it.copy(
                        aiImageBitmap = edited,
                        aiTaskState = AiTaskState.Success("AI Image remix complete!")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error("AI image edit timed out after 60 seconds.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI image edit failed", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "AI image edit failed.")) }
            }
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

    // AI Studio workflows (Video Gen, Explainer, Viral Duplicator, Scene Director, Links, Translation)
    fun setAiMode(mode: AiToolMode) {
        _uiState.update { it.copy(activeAiMode = mode, aiTaskState = AiTaskState.Idle) }
    }

    fun runAiStudioWorkflow(mode: AiToolMode, userInput: String, targetLanguage: String = "English") {
        if (mode == AiToolMode.AI_IMAGE) {
            generateAiImage(userInput)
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
            _uiState.update { it.copy(aiTaskState = AiTaskState.Loading("Building ${mode.title} blueprint with Gemini...")) }
            try {
                val plan = aiRepository.generateStudioPlan(mode, userInput, targetLanguage)
                _uiState.update {
                    it.copy(
                        aiPlanResult = plan,
                        aiTaskState = AiTaskState.Success("${plan.title} ready with ${plan.scenes.size} scenes!")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error("Request timed out. Please try again.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI studio workflow failed", e)
                _uiState.update { it.copy(aiTaskState = AiTaskState.Error(e.localizedMessage ?: "AI workflow failed.")) }
            }
        }
    }

    fun applyAiPlanCaptionsToStudio() {
        val plan = _uiState.value.aiPlanResult ?: return
        if (plan.cues.isEmpty()) return
        val maxEnd = plan.cues.maxOf { it.endMs }
        _uiState.update {
            it.copy(
                subtitleCues = plan.cues,
                videoDurationMs = maxOf(it.videoDurationMs, maxEnd),
                currentPositionMs = 0L,
                statusBanner = "Loaded ${plan.cues.size} AI captions into Subtitle Studio!"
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

    // 2000+ Feature Catalog search & application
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
                    activeAiMode = feature.aiToolMode ?: AiToolMode.AI_VIDEO_GENERATOR,
                    statusBanner = "Opened ${feature.name}"
                )
                else -> state
            }
        }
        return feature.destination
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
