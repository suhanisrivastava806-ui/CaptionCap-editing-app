package com.example.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.OutputStream

/**
 * Lightweight pure-Kotlin animated GIF89a exporter for kinetic meme & reaction GIF creation.
 */
object GifEncoder {

    suspend fun exportAnimatedGifToGallery(
        context: Context,
        baseBitmap: Bitmap,
        topText: String,
        bottomText: String,
        fps: Int
    ): String = withContext(Dispatchers.IO) {
        val size = 360
        val delayCs = (100 / fps.coerceIn(6, 30)).coerceAtLeast(3)
        val bos = ByteArrayOutputStream()

        // GIF89a Header + Logical Screen Descriptor (360x360)
        bos.write("GIF89a".toByteArray(Charsets.US_ASCII))
        writeShort(bos, size)
        writeShort(bos, size)
        bos.write(0x70) // No GCT, 8-bit color resolution
        bos.write(0)
        bos.write(0)

        // Netscape 2.0 loop forever extension
        bos.write(0x21)
        bos.write(0xFF)
        bos.write(11)
        bos.write("NETSCAPE2.0".toByteArray(Charsets.US_ASCII))
        bos.write(3)
        bos.write(1)
        writeShort(bos, 0)
        bos.write(0)

        val frameCount = 8
        for (f in 0 until frameCount) {
            val phase = kotlin.math.sin((f / frameCount.toFloat()) * Math.PI * 2.0).toFloat()
            val scale = 1.04f + phase * 0.06f
            val frameBmp = renderGifFrame(baseBitmap, size, scale, topText, bottomText)
            writeFrame(bos, frameBmp, size, delayCs)
            frameBmp.recycle()
        }

        bos.write(0x3B) // GIF Trailer
        val gifBytes = bos.toByteArray()

        val filename = "CaptionCut_GIF_${System.currentTimeMillis()}.gif"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/gif")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CaptionCut")
            }
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Could not create MediaStore GIF entry.")
        context.contentResolver.openOutputStream(uri)?.use { it.write(gifBytes) }
        "Pictures/CaptionCut/$filename"
    }

    private fun renderGifFrame(
        source: Bitmap,
        size: Int,
        scale: Float,
        topText: String,
        bottomText: String
    ): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.BLACK)

        val scaledW = (size * scale).toInt()
        val left = (size - scaledW) / 2
        val dst = Rect(left, left, left + scaledW, left + scaledW)
        canvas.drawBitmap(source, null, dst, Paint(Paint.FILTER_BITMAP_FLAG))

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            textSize = 30f
        }
        val strokePaint = Paint(textPaint).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.BLACK
        }

        if (topText.isNotBlank()) {
            val t = topText.uppercase().take(28)
            canvas.drawText(t, size / 2f, 42f, strokePaint)
            textPaint.color = Color.rgb(250, 204, 21)
            canvas.drawText(t, size / 2f, 42f, textPaint)
        }
        if (bottomText.isNotBlank()) {
            val b = bottomText.uppercase().take(28)
            canvas.drawText(b, size / 2f, size - 22f, strokePaint)
            textPaint.color = Color.WHITE
            canvas.drawText(b, size / 2f, size - 22f, textPaint)
        }
        return out
    }

    // Quantize to 6-6-6 RGB web palette (216 colors + 40 grays = 256) and write uncompressed LZW blocks
    private fun writeFrame(out: OutputStream, bmp: Bitmap, size: Int, delayCs: Int) {
        // Graphic Control Extension
        out.write(0x21)
        out.write(0xF9)
        out.write(4)
        out.write(0x04)
        writeShort(out, delayCs)
        out.write(0)
        out.write(0)

        // Image Descriptor with Local Color Table (256 colors)
        out.write(0x2C)
        writeShort(out, 0)
        writeShort(out, 0)
        writeShort(out, size)
        writeShort(out, size)
        out.write(0x87) // LCT flag = 1, size = 2^(7+1) = 256

        // Write 256-entry 6-6-6 + grayscale Local Color Table
        for (r in 0..5) {
            for (g in 0..5) {
                for (b in 0..5) {
                    out.write(r * 51)
                    out.write(g * 51)
                    out.write(b * 51)
                }
            }
        }
        for (i in 0 until 40) {
            val v = (i * 255) / 39
            out.write(v)
            out.write(v)
            out.write(v)
        }

        val pixels = IntArray(size * size)
        bmp.getPixels(pixels, 0, size, 0, 0, size, size)

        // LZW minimum code size = 8
        out.write(8)
        val clearCode = 256
        val eoiCode = 257

        // Emit uncompressed 9-bit codes with periodic ClearCode so encoder is fast and deterministic
        val bitBuf = BitWriter(out)
        bitBuf.writeBits(clearCode, 9)
        var emitted = 0
        for (px in pixels) {
            val r = ((px shr 16) and 0xFF)
            val g = ((px shr 8) and 0xFF)
            val b = (px and 0xFF)
            val idx = ((r * 5 + 127) / 255) * 36 + ((g * 5 + 127) / 255) * 6 + ((b * 5 + 127) / 255)
            bitBuf.writeBits(idx.coerceIn(0, 215), 9)
            emitted++
            if (emitted >= 200) {
                bitBuf.writeBits(clearCode, 9)
                emitted = 0
            }
        }
        bitBuf.writeBits(eoiCode, 9)
        bitBuf.flush()
        out.write(0) // Block terminator
    }

    private fun writeShort(out: OutputStream, value: Int) {
        out.write(value and 0xFF)
        out.write((value shr 8) and 0xFF)
    }

    private class BitWriter(private val out: OutputStream) {
        private val block = ByteArray(255)
        private var blockLen = 0
        private var curByte = 0
        private var bitPos = 0

        fun writeBits(code: Int, bits: Int) {
            var c = code
            var rem = bits
            while (rem > 0) {
                curByte = curByte or ((c and 1) shl bitPos)
                bitPos++
                c = c shr 1
                rem--
                if (bitPos == 8) {
                    pushByte(curByte)
                    curByte = 0
                    bitPos = 0
                }
            }
        }

        private fun pushByte(b: Int) {
            block[blockLen++] = b.toByte()
            if (blockLen == 255) {
                out.write(255)
                out.write(block, 0, 255)
                blockLen = 0
            }
        }

        fun flush() {
            if (bitPos > 0) {
                pushByte(curByte)
            }
            if (blockLen > 0) {
                out.write(blockLen)
                out.write(block, 0, blockLen)
                blockLen = 0
            }
        }
    }
}
