package com.example.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import kotlin.math.abs

private const val TAG = "MediaAnalyzer"

data class AnalyzedVideoMedia(
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val hasAudio: Boolean,
    val filmstrip: List<Bitmap>,
    val speechIntervals: List<Pair<Long, Long>>
)

object MediaAnalyzer {

    suspend fun inspectVideo(context: Context, uri: Uri): AnalyzedVideoMedia =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            var durationMs = 10_000L
            var width = 1080
            var height = 1920
            var hasAudio = true
            val filmstrip = mutableListOf<Bitmap>()

            try {
                retriever.setDataSource(context, uri)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.coerceAtLeast(1000L) ?: 10_000L
                width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull() ?: 1080
                height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull() ?: 1920
                hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) != null

                val count = 8
                for (i in 0 until count) {
                    val tsUs = ((durationMs * (i + 0.5f) / count) * 1000L).toLong().coerceAtLeast(0L)
                    retriever.getFrameAtTime(tsUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { raw ->
                        filmstrip.add(scaleBitmap(raw, 160))
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Metadata extraction error: ${e.message}")
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }

            val speechIntervals = if (hasAudio) {
                detectSpeechIntervals(context, uri, durationMs)
            } else {
                buildEvenIntervals(durationMs)
            }

            AnalyzedVideoMedia(
                durationMs = durationMs,
                width = width,
                height = height,
                hasAudio = hasAudio,
                filmstrip = filmstrip,
                speechIntervals = speechIntervals
            )
        }

    private fun detectSpeechIntervals(
        context: Context,
        uri: Uri,
        durationMs: Long
    ): List<Pair<Long, Long>> {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, uri, null)
            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    audioFormat = fmt
                    break
                }
            }
            if (audioTrackIndex == -1 || audioFormat == null) {
                return buildEvenIntervals(durationMs)
            }

            extractor.selectTrack(audioTrackIndex)
            val mime = audioFormat.getString(MediaFormat.KEY_MIME) ?: return buildEvenIntervals(durationMs)
            codec = MediaCodec.createDecoderByType(mime).apply {
                configure(audioFormat, null, null, 0)
                start()
            }

            val bucketMs = 300L
            val numBuckets = ((durationMs / bucketMs).toInt() + 1).coerceIn(4, 600)
            val energyBuckets = DoubleArray(numBuckets)
            val sampleCounts = IntArray(numBuckets)

            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            val maxWallTime = System.currentTimeMillis() + 3_500L

            while (!outputDone && System.currentTimeMillis() < maxWallTime) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val buf = codec.getInputBuffer(inIdx)
                        if (buf != null) {
                            val sampleSize = extractor.readSampleData(buf, 0)
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(bufferInfo, 5_000L)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && bufferInfo.size > 0) {
                        val ptsMs = (bufferInfo.presentationTimeUs / 1000L).coerceIn(0L, durationMs)
                        val bIdx = (ptsMs / bucketMs).toInt().coerceIn(0, numBuckets - 1)
                        val shortBuf = outBuf.order(java.nio.ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        var sum = 0.0
                        val total = shortBuf.remaining().coerceAtMost(2048)
                        for (k in 0 until total) {
                            sum += abs(shortBuf.get(k).toInt())
                        }
                        if (total > 0) {
                            energyBuckets[bIdx] += sum / total
                            sampleCounts[bIdx]++
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                }
            }

            val avgEnergies = DoubleArray(numBuckets) { i ->
                if (sampleCounts[i] > 0) energyBuckets[i] / sampleCounts[i] else 0.0
            }
            val nonZero = avgEnergies.filter { it > 1.0 }
            if (nonZero.isEmpty()) return buildEvenIntervals(durationMs)
            val threshold = (nonZero.average() * 0.48).coerceAtLeast(120.0)

            val intervals = mutableListOf<Pair<Long, Long>>()
            var segStart: Long? = null
            for (i in 0 until numBuckets) {
                val active = avgEnergies[i] >= threshold
                val t = i * bucketMs
                if (active && segStart == null) {
                    segStart = t
                } else if (!active && segStart != null) {
                    val end = (t + 250L).coerceAtMost(durationMs)
                    if (end - segStart >= 700L) {
                        // Split very long continuous blocks into crisp 3.2s caption segments
                        splitLongInterval(segStart, end, 3200L, intervals)
                    }
                    segStart = null
                }
            }
            if (segStart != null) {
                splitLongInterval(segStart, durationMs, 3200L, intervals)
            }
            return if (intervals.isNotEmpty()) intervals else buildEvenIntervals(durationMs)
        } catch (e: Exception) {
            Log.w(TAG, "Audio VAD fallback to timed intervals: ${e.message}")
            return buildEvenIntervals(durationMs)
        } finally {
            try {
                codec?.stop()
                codec?.release()
            } catch (_: Exception) {
            }
            try {
                extractor.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun splitLongInterval(
        startMs: Long,
        endMs: Long,
        maxChunkMs: Long,
        out: MutableList<Pair<Long, Long>>
    ) {
        var cur = startMs
        while (cur < endMs) {
            val next = (cur + maxChunkMs).coerceAtMost(endMs)
            if (next - cur >= 600L) {
                out.add(cur to next)
            }
            cur = next
        }
    }

    private fun buildEvenIntervals(durationMs: Long): List<Pair<Long, Long>> {
        val list = mutableListOf<Pair<Long, Long>>()
        var cur = 0L
        val step = 2800L
        while (cur < durationMs) {
            val next = (cur + step).coerceAtMost(durationMs)
            if (next - cur >= 500L) {
                list.add(cur to next)
            }
            cur = next
        }
        return list
    }

    suspend fun exportTrimmedVideoToGallery(
        context: Context,
        sourceUri: Uri,
        startMs: Long,
        endMs: Long
    ): String = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "export_${System.currentTimeMillis()}.mp4")
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        try {
            extractor.setDataSource(context, sourceUri, null)
            val trackCount = extractor.trackCount
            muxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val trackIndexMap = HashMap<Int, Int>()
            for (i in 0 until trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                    extractor.selectTrack(i)
                    trackIndexMap[i] = muxer.addTrack(format)
                }
            }

            if (trackIndexMap.isEmpty()) {
                throw IllegalStateException("No compatible video/audio tracks found.")
            }

            muxer.start()
            val startUs = startMs * 1000L
            val endUs = endMs * 1000L
            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

            val buffer = ByteBuffer.allocate(1024 * 1024)
            val bufferInfo = MediaCodec.BufferInfo()
            while (true) {
                val sampleSize = extractor.readSampleData(buffer, 0)
                if (sampleSize < 0) break
                val sampleTime = extractor.sampleTime
                if (sampleTime > endUs) break
                val trackIndex = extractor.sampleTrackIndex
                val muxTrack = trackIndexMap[trackIndex]
                if (muxTrack != null && sampleTime >= startUs - 500_000L) {
                    bufferInfo.offset = 0
                    bufferInfo.size = sampleSize
                    bufferInfo.presentationTimeUs = (sampleTime - startUs).coerceAtLeast(0L)
                    bufferInfo.flags = extractor.sampleFlags
                    muxer.writeSampleData(muxTrack, buffer, bufferInfo)
                }
                extractor.advance()
            }

            muxer.stop()
            muxer.release()
            muxer = null

            val filename = "CaptionCut_${System.currentTimeMillis()}.mp4"
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, filename)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/CaptionCut")
                }
            }
            val destUri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Failed to create MediaStore video entry.")
            context.contentResolver.openOutputStream(destUri)?.use { out ->
                tempFile.inputStream().use { input -> input.copyTo(out) }
            }
            "Movies/CaptionCut/$filename"
        } finally {
            try {
                muxer?.release()
            } catch (_: Exception) {
            }
            try {
                extractor.release()
            } catch (_: Exception) {
            }
            tempFile.delete()
        }
    }

    fun scaleBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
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
