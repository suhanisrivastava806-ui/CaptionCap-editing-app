package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.media.AnalyzedVideoMedia
import com.example.model.AiToolMode
import com.example.model.SubtitleCue
import com.example.model.SubtitleWord
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CaptionCutAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiScenePlan(
    val title: String,
    val hookSummary: String,
    val scenes: List<AiSceneItem>,
    val cues: List<SubtitleCue>
)

data class AiSceneItem(
    val sceneNumber: Int,
    val timestampRange: String,
    val cameraDirection: String,
    val visualPrompt: String,
    val spokenLine: String
)

class CaptionCutAiRepository {

    private val subtitleSchema = Schema.obj(
        properties = mapOf(
            "segments" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "startMs" to Schema.integer(description = "Segment start time in milliseconds"),
                        "endMs" to Schema.integer(description = "Segment end time in milliseconds"),
                        "text" to Schema.string(description = "Complete spoken caption line"),
                        "words" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "word" to Schema.string(description = "Single word"),
                                    "startMs" to Schema.integer(description = "Word start ms"),
                                    "endMs" to Schema.integer(description = "Word end ms")
                                )
                            )
                        )
                    )
                ),
                description = "Timed subtitle segments with word-level timing"
            )
        )
    )

    private val studioPlanSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Creative title for the project"),
            "hookSummary" to Schema.string(description = "Retention hook & pacing strategy summary"),
            "scenes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sceneNumber" to Schema.integer(),
                        "timestampRange" to Schema.string(description = "e.g. 0:00 - 0:04"),
                        "cameraDirection" to Schema.string(description = "Shot framing, lighting, movement"),
                        "visualPrompt" to Schema.string(description = "Visual description of the shot"),
                        "spokenLine" to Schema.string(description = "Spoken voiceover or caption line")
                    )
                )
            )
        )
    )

    private fun jsonConfig(schema: Schema, level: ThinkingLevel): GenerationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primarySubtitleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = jsonConfig(subtitleSchema, ThinkingLevel.LOW)
        )
    }

    private val fallbackSubtitleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = jsonConfig(subtitleSchema, ThinkingLevel.MINIMAL)
        )
    }

    private val primaryPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = jsonConfig(studioPlanSchema, ThinkingLevel.LOW)
        )
    }

    private val fallbackPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = jsonConfig(studioPlanSchema, ThinkingLevel.MINIMAL)
        )
    }

    private val imageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateAutoSubtitles(
        videoMedia: AnalyzedVideoMedia?,
        topicOrScriptHint: String,
        targetLanguage: String = "English"
    ): List<SubtitleCue> {
        val durationMs = videoMedia?.durationMs ?: 10_000L
        val promptContent = content {
            if (videoMedia?.videoInlineBytes != null && videoMedia.videoMimeType != null) {
                inlineData(videoMedia.videoInlineBytes, videoMedia.videoMimeType)
                text(
                    "Transcribe and generate accurate, punchy creator subtitles in $targetLanguage for this video. " +
                        "Total duration is ${durationMs}ms. Break into short readable segments (3-6 words each) " +
                        "with exact word-level startMs and endMs timestamps within 0..$durationMs. " +
                        if (topicOrScriptHint.isNotBlank()) "Context hint: $topicOrScriptHint" else ""
                )
            } else {
                videoMedia?.sampleFrames?.forEach { frame ->
                    image(frame)
                }
                text(
                    "Generate realistic, engaging creator subtitles in $targetLanguage spanning 0 to ${durationMs}ms " +
                        "broken into concise 4-6 word segments with accurate word-level startMs and endMs timestamps. " +
                        if (topicOrScriptHint.isNotBlank()) {
                            "Use this script/topic: $topicOrScriptHint"
                        } else {
                            "Describe the visual action shown in the frames naturally as a creator narration."
                        }
                )
            }
        }

        val jsonStr = runWithFallback(primarySubtitleModel, fallbackSubtitleModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        return parseSubtitleJson(jsonStr, durationMs)
    }

    suspend fun alignScriptToSubtitles(
        script: String,
        durationMs: Long
    ): List<SubtitleCue> {
        val prompt = """
            Align the following voiceover script evenly and naturally into short, punchy subtitle segments
            spanning 0ms to ${durationMs}ms. Every word from the script must appear in order with realistic
            speaking word-level startMs and endMs timestamps.
            Script:
            $script
        """.trimIndent()

        val jsonStr = runWithFallback(primarySubtitleModel, fallbackSubtitleModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        return parseSubtitleJson(jsonStr, durationMs)
    }

    suspend fun translateSubtitles(
        cues: List<SubtitleCue>,
        targetLanguage: String
    ): List<SubtitleCue> {
        val serialized = cues.joinToString("\n") { cue ->
            "[${cue.startMs}-${cue.endMs}] ${cue.fullText}"
        }
        val prompt = """
            Translate every subtitle segment below into $targetLanguage while preserving the exact startMs and endMs
            ranges and distributing word-level startMs/endMs across the translated words naturally.
            Original segments:
            $serialized
        """.trimIndent()

        val jsonStr = runWithFallback(primarySubtitleModel, fallbackSubtitleModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val translated = parseSubtitleJson(jsonStr, cues.lastOrNull()?.endMs ?: 10_000L)
        return cues.mapIndexed { idx, original ->
            val match = translated.getOrNull(idx)
            if (match != null) {
                original.copy(
                    words = match.words,
                    translatedText = original.fullText
                )
            } else {
                original
            }
        }
    }

    suspend fun generateStudioPlan(
        mode: AiToolMode,
        userInput: String,
        targetLanguage: String = "English"
    ): AiScenePlan {
        val prompt = """
            You are a world-class video director & social editor.
            Tool Mode: ${mode.title} (${mode.subtitle})
            Target Language: $targetLanguage
            User Input: $userInput

            Produce a crisp 4-to-6 scene creative production blueprint with a strong title, retention hookSummary,
            and scene-by-scene cameraDirection, visualPrompt, timestampRange, and spokenLine.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }

        val json = JSONObject(jsonStr)
        val title = json.optString("title", mode.title)
        val hook = json.optString("hookSummary", "")
        val scenesArr = json.optJSONArray("scenes")
        val scenes = mutableListOf<AiSceneItem>()
        val cues = mutableListOf<SubtitleCue>()
        var cursorMs = 0L

        if (scenesArr != null) {
            for (i in 0 until scenesArr.length()) {
                val obj = scenesArr.getJSONObject(i)
                val spoken = obj.optString("spokenLine", "")
                scenes.add(
                    AiSceneItem(
                        sceneNumber = obj.optInt("sceneNumber", i + 1),
                        timestampRange = obj.optString("timestampRange", "${i * 3}s - ${(i + 1) * 3}s"),
                        cameraDirection = obj.optString("cameraDirection", "Medium close-up"),
                        visualPrompt = obj.optString("visualPrompt", ""),
                        spokenLine = spoken
                    )
                )
                if (spoken.isNotBlank()) {
                    val splitWords = spoken.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                    val segDur = (splitWords.size * 380L).coerceIn(1800L, 4500L)
                    val wordStep = segDur / splitWords.size.coerceAtLeast(1)
                    val words = splitWords.mapIndexed { wIdx, w ->
                        SubtitleWord(
                            text = w,
                            startMs = cursorMs + wIdx * wordStep,
                            endMs = cursorMs + (wIdx + 1) * wordStep
                        )
                    }
                    cues.add(
                        SubtitleCue(
                            id = "ai_cue_${i + 1}",
                            startMs = cursorMs,
                            endMs = cursorMs + segDur,
                            words = words
                        )
                    )
                    cursorMs += segDur
                }
            }
        }

        return AiScenePlan(title = title, hookSummary = hook, scenes = scenes, cues = cues)
    }

    suspend fun generateImage(promptText: String): Bitmap {
        val response = withTimeout(IMAGE_TIMEOUT_MS) {
            imageModel.generateContent(promptText)
        }
        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()
        return imagePart?.image ?: throw IllegalStateException("No image was returned by the model.")
    }

    suspend fun editImage(inputBitmap: Bitmap, instruction: String): Bitmap {
        val response = withTimeout(IMAGE_TIMEOUT_MS) {
            imageModel.generateContent(
                content {
                    image(inputBitmap)
                    text(instruction)
                }
            )
        }
        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()
        return imagePart?.image ?: throw IllegalStateException("No edited image was returned by the model.")
    }

    private fun parseSubtitleJson(jsonStr: String, fallbackDurationMs: Long): List<SubtitleCue> {
        val json = JSONObject(jsonStr)
        val arr = json.optJSONArray("segments") ?: return emptyList()
        val result = mutableListOf<SubtitleCue>()
        for (i in 0 until arr.length()) {
            val seg = arr.getJSONObject(i)
            val startMs = seg.optLong("startMs", i * 2500L)
            val endMs = seg.optLong("endMs", (startMs + 2400L).coerceAtMost(fallbackDurationMs.coerceAtLeast(3000L)))
            val text = seg.optString("text", "")
            val wordsArr = seg.optJSONArray("words")
            val words = mutableListOf<SubtitleWord>()
            if (wordsArr != null && wordsArr.length() > 0) {
                for (w in 0 until wordsArr.length()) {
                    val wObj = wordsArr.getJSONObject(w)
                    val wText = wObj.optString("word", "").trim()
                    if (wText.isNotEmpty()) {
                        words.add(
                            SubtitleWord(
                                text = wText,
                                startMs = wObj.optLong("startMs", startMs),
                                endMs = wObj.optLong("endMs", endMs)
                            )
                        )
                    }
                }
            }
            if (words.isEmpty() && text.isNotBlank()) {
                val rawWords = text.trim().split(Regex("\\s+"))
                val step = ((endMs - startMs).coerceAtLeast(400L)) / rawWords.size.coerceAtLeast(1)
                rawWords.forEachIndexed { idx, w ->
                    words.add(SubtitleWord(w, startMs + idx * step, startMs + (idx + 1) * step))
                }
            }
            if (words.isNotEmpty()) {
                result.add(
                    SubtitleCue(
                        id = "cue_${System.currentTimeMillis()}_$i",
                        startMs = startMs,
                        endMs = endMs.coerceAtLeast(startMs + 300L),
                        words = words
                    )
                )
            }
        }
        return result
    }
}
