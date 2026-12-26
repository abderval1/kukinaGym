package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.OutdoorSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

private const val TAG = "TrackVideoExporter"

object OutdoorTrackVideoExporter {

    suspend fun exportAndShare3DTrackVideo(
        context: Context,
        session: OutdoorSession,
        accentColorArgb: Int
    ): Boolean = withContext(Dispatchers.Default) {
        val mp4File = generate3DTrackMp4(context, session, accentColorArgb)
        if (mp4File != null && mp4File.exists() && mp4File.length() > 1024L) {
            val uri = safeFileProviderUri(context, mp4File)
            if (uri != null) {
                val shareText = "O meu percurso de ${session.activityType.labelPt} no Kukina Gym: ${String.format("%.2f", session.distanceKm)} km em ${session.formattedDuration()} (${session.formattedPace()})!"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "video/mp4"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, "Partilhar vídeo 3D do percurso"))
                    }
                }
                return@withContext true
            }
        }

        // Graceful fallback to high-res 3D route snapshot PNG if encoder/provider unsupported
        val pngFile = generate3DTrackSnapshotPng(context, session, accentColorArgb) ?: return@withContext false
        val uri = safeFileProviderUri(context, pngFile) ?: return@withContext false
        val shareText = "Percurso 3D (${session.activityType.labelPt}) no Kukina Gym: ${String.format("%.2f", session.distanceKm)} km • ${session.formattedDuration()} • ${session.formattedPace()}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        withContext(Dispatchers.Main) {
            runCatching {
                context.startActivity(Intent.createChooser(intent, "Partilhar mapa 3D do percurso"))
            }
        }
        true
    }

    fun safeFileProviderUri(context: Context, file: File): Uri? =
        runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.onFailure { err ->
            Log.e(TAG, "FileProvider URI error for ${file.absolutePath}: ${err.message}")
        }.getOrNull()

    fun generate3DTrackSnapshotPng(
        context: Context,
        session: OutdoorSession,
        accentColorArgb: Int
    ): File? = runCatching {
        val w = 720
        val h = 1280
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bmp)
            Track3DProjector.draw3DTrackOnAndroidCanvas(
                canvas = canvas,
                width = w.toFloat(),
                height = h.toFloat(),
                session = session,
                progress = 1f,
                yawRad = 0.45f,
                pitchRad = 0.92f,
                accentColor = accentColorArgb,
                includeHud = true
            )
            val dir = File(context.cacheDir, "share_tracks").apply { mkdirs() }
            val file = File(dir, "track_3d_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 95, out) }
            file
        } finally {
            bmp.recycle()
        }
    }.getOrNull()

    fun generate3DTrackMp4(
        context: Context,
        session: OutdoorSession,
        accentColorArgb: Int
    ): File? {
        // Dimensions divisible by 16 for universal AVC encoder compatibility
        val width = 544
        val height = 960
        val fps = 24
        val totalFrames = 96 // 4 seconds smooth 3D flyover animation
        val frameDurationUs = 1_000_000L / fps
        val frameByteSize = width * height * 3 / 2

        val dir = File(context.cacheDir, "share_tracks").apply { mkdirs() }
        val outFile = File(dir, "kukina_track_3d_${System.currentTimeMillis()}.mp4")

        var codec: MediaCodec? = null
        var codecStopped = false
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var muxerStopped = false
        var trackIndex = -1
        var samplesWritten = 0
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(width * height)
        val yRowBytes = ByteArray(width)

        return try {
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
                setInteger(MediaFormat.KEY_BIT_RATE, 2_200_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            codec.start()

            val canvas = Canvas(bmp)
            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var frameIdx = 0

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        if (frameIdx >= totalFrames) {
                            codec.queueInputBuffer(
                                inIdx,
                                0,
                                0,
                                frameIdx * frameDurationUs,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            inputDone = true
                        } else {
                            val t = frameIdx.toFloat() / (totalFrames - 1).coerceAtLeast(1)
                            val traceProgress = (t / 0.85f).coerceIn(0f, 1f)
                            val yaw = -0.35f + t * 1.15f
                            val pitch = 0.88f + kotlin.math.sin(t * Math.PI.toFloat()) * 0.08f

                            Track3DProjector.draw3DTrackOnAndroidCanvas(
                                canvas = canvas,
                                width = width.toFloat(),
                                height = height.toFloat(),
                                session = session,
                                progress = traceProgress,
                                yawRad = yaw,
                                pitchRad = pitch,
                                accentColor = accentColorArgb,
                                includeHud = true
                            )
                            bmp.getPixels(pixels, 0, width, 0, 0, width, height)

                            val image = runCatching { codec.getInputImage(inIdx) }.getOrNull()
                            if (image != null) {
                                fillYuvImageFromArgb(pixels, width, height, yRowBytes, image)
                            } else {
                                val inBuf = codec.getInputBuffer(inIdx)
                                if (inBuf != null) {
                                    fillYuvI420BufferFromArgb(pixels, width, height, yRowBytes, inBuf)
                                }
                            }

                            codec.queueInputBuffer(
                                inIdx,
                                0,
                                frameByteSize,
                                frameIdx * frameDurationUs,
                                0
                            )
                            frameIdx++
                        }
                    }
                }

                val outStatus = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
                when {
                    outStatus == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                        // Continue looping until EOS is received on output
                    }
                    outStatus == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                    }
                    outStatus >= 0 -> {
                        val encodedData = codec.getOutputBuffer(outStatus)
                        if (encodedData != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            if (bufferInfo.size > 0 && muxerStarted && trackIndex >= 0) {
                                encodedData.position(bufferInfo.offset)
                                encodedData.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                                samplesWritten++
                            }
                        }
                        codec.releaseOutputBuffer(outStatus, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }

            if (!muxerStarted || samplesWritten == 0) {
                throw IllegalStateException("No video samples written (muxerStarted=$muxerStarted, samples=$samplesWritten)")
            }

            codec.stop()
            codecStopped = true
            muxer.stop()
            muxerStopped = true

            if (outFile.exists() && outFile.length() > 1024L) {
                outFile
            } else {
                runCatching { outFile.delete() }
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "MP4 3D track export fallback to PNG: ${e.message}")
            runCatching { outFile.delete() }
            null
        } finally {
            runCatching { bmp.recycle() }
            if (!codecStopped) runCatching { codec?.stop() }
            runCatching { codec?.release() }
            if (muxerStarted && !muxerStopped) runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
        }
    }

    private fun fillYuvImageFromArgb(
        pixels: IntArray,
        width: Int,
        height: Int,
        yRowBytes: ByteArray,
        image: Image
    ) {
        val yPlane = image.planes[0]
        val uPlane = image.planes[1]
        val vPlane = image.planes[2]

        val yBuf = yPlane.buffer
        val uBuf = uPlane.buffer
        val vBuf = vPlane.buffer

        val yRowStride = yPlane.rowStride
        val yPixelStride = yPlane.pixelStride
        val uRowStride = uPlane.rowStride
        val uPixelStride = uPlane.pixelStride
        val vRowStride = vPlane.rowStride
        val vPixelStride = vPlane.pixelStride

        for (row in 0 until height) {
            val rowOffset = row * width
            val yBase = row * yRowStride
            if (yPixelStride == 1) {
                for (col in 0 until width) {
                    val argb = pixels[rowOffset + col]
                    val r = (argb ushr 16) and 0xFF
                    val g = (argb ushr 8) and 0xFF
                    val b = argb and 0xFF
                    val y = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255)
                    yRowBytes[col] = y.toByte()
                }
                yBuf.position(yBase)
                yBuf.put(yRowBytes, 0, width)
            } else {
                for (col in 0 until width) {
                    val argb = pixels[rowOffset + col]
                    val r = (argb ushr 16) and 0xFF
                    val g = (argb ushr 8) and 0xFF
                    val b = argb and 0xFF
                    val y = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255)
                    yBuf.put(yBase + col * yPixelStride, y.toByte())
                }
            }

            if ((row and 1) == 0) {
                val uvRow = row ushr 1
                val uBase = uvRow * uRowStride
                val vBase = uvRow * vRowStride
                var col = 0
                while (col < width) {
                    val argb = pixels[rowOffset + col]
                    val r = (argb ushr 16) and 0xFF
                    val g = (argb ushr 8) and 0xFF
                    val b = argb and 0xFF
                    val u = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255)
                    val v = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255)
                    val uvCol = col ushr 1
                    uBuf.put(uBase + uvCol * uPixelStride, u.toByte())
                    vBuf.put(vBase + uvCol * vPixelStride, v.toByte())
                    col += 2
                }
            }
        }
    }

    private fun fillYuvI420BufferFromArgb(
        pixels: IntArray,
        width: Int,
        height: Int,
        yRowBytes: ByteArray,
        buffer: ByteBuffer
    ) {
        buffer.clear()
        val uOffset = width * height
        val vOffset = uOffset + (width * height) / 4
        val uvWidth = width / 2

        for (row in 0 until height) {
            val rowOffset = row * width
            for (col in 0 until width) {
                val argb = pixels[rowOffset + col]
                val r = (argb ushr 16) and 0xFF
                val g = (argb ushr 8) and 0xFF
                val b = argb and 0xFF
                val y = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255)
                yRowBytes[col] = y.toByte()
            }
            buffer.position(rowOffset)
            buffer.put(yRowBytes, 0, width)

            if ((row and 1) == 0) {
                val uvRow = row ushr 1
                var col = 0
                while (col < width) {
                    val argb = pixels[rowOffset + col]
                    val r = (argb ushr 16) and 0xFF
                    val g = (argb ushr 8) and 0xFF
                    val b = argb and 0xFF
                    val u = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255)
                    val v = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255)
                    val uvIndex = uvRow * uvWidth + (col ushr 1)
                    buffer.put(uOffset + uvIndex, u.toByte())
                    buffer.put(vOffset + uvIndex, v.toByte())
                    col += 2
                }
            }
        }
    }
}
