package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "MediaAnalyzer"
private const val MAX_INLINE_BYTES = 14 * 1024 * 1024

data class AnalyzedVideoMedia(
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val hasAudio: Boolean,
    val videoInlineBytes: ByteArray?,
    val videoMimeType: String?,
    val sampleFrames: List<Bitmap>
)

object MediaAnalyzer {
    suspend fun inspectVideo(context: Context, uri: Uri): AnalyzedVideoMedia =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            var durationMs = 10_000L
            var width = 1080
            var height = 1920
            var hasAudio = true
            val frames = mutableListOf<Bitmap>()

            try {
                retriever.setDataSource(context, uri)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.coerceAtLeast(1000L) ?: 10_000L
                width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull() ?: 1080
                height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull() ?: 1920
                hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) != null

                val timestampsUs = listOf(
                    (durationMs * 150L).coerceAtLeast(0L),
                    (durationMs * 500L).coerceAtLeast(0L),
                    (durationMs * 820L).coerceAtLeast(0L)
                )
                for (tsUs in timestampsUs) {
                    retriever.getFrameAtTime(tsUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { raw ->
                        val scaled = scaleBitmapForAi(raw, 512)
                        frames.add(scaled)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Metadata extraction partial failure: ${e.message}")
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }

            var inlineBytes: ByteArray? = null
            var mimeType: String? = null
            try {
                val resolver = context.contentResolver
                val detectedMime = resolver.getType(uri) ?: "video/mp4"
                resolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    val len = afd.length
                    if (len in 1..MAX_INLINE_BYTES) {
                        resolver.openInputStream(uri)?.use { stream ->
                            val bytes = stream.readBytes()
                            if (bytes.size <= MAX_INLINE_BYTES) {
                                inlineBytes = bytes
                                mimeType = detectedMime
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Could not read inline video bytes, falling back to frames: ${e.message}")
            }

            AnalyzedVideoMedia(
                durationMs = durationMs,
                width = width,
                height = height,
                hasAudio = hasAudio,
                videoInlineBytes = inlineBytes,
                videoMimeType = mimeType,
                sampleFrames = frames
            )
        }

    fun scaleBitmapForAi(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDimension && h <= maxDimension) return bitmap
        val ratio = w.toFloat() / h.toFloat()
        val targetW: Int
        val targetH: Int
        if (w >= h) {
            targetW = maxDimension
            targetH = (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            targetH = maxDimension
            targetW = (maxDimension * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
