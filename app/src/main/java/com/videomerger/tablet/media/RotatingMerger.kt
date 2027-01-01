package com.videomerger.tablet.media

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import android.content.Context
import android.media.MediaCodec
import android.os.SystemClock
import androidx.media3.muxer.Muxer
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicInteger
import androidx.media3.common.util.Clock
import android.os.ParcelFileDescriptor
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.transformer.*
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.service.MergeRuntime
import kotlinx.coroutines.*
import java.io.File

@androidx.annotation.OptIn(UnstableApi::class)
internal class RotatingMerger(private val context: Context) {
    data class Update(val status: String, val fraction: Double, val input: Int?, val bytes: Long)

    // Called on the service worker. Transformer itself requires a Looper.
    fun merge(clips: List<VideoClip>, output: ParcelFileDescriptor, status: (Update) -> Unit) {
        val items = clips.mapIndexed { index, clip ->
            val source = MediaItem.Builder().setUri(clip.uri).setMediaId(index.toString())
            if (clip.trim.active) {
                // Clip the source timeline (audio and video) before applying rotation effects.
                val range = MediaItem.ClippingConfiguration.Builder().setStartPositionMs(clip.trim.startMs)
                clip.trim.endMs?.let { range.setEndPositionMs(it) }
                source.setClippingConfiguration(range.build())
            }
            EditedMediaItem.Builder(source.build()).apply {
                if (clip.turn != Turn.NONE) {
                    // Media3 uses counterclockwise angles, Compose uses clockwise.
                    val effect = ScaleAndRotateTransformation.Builder()
                        .setRotationDegrees(-clip.turn.clockwise.toFloat()).build()
                    setEffects(Effects(emptyList(), listOf(effect)))
                }
            }.build()
        }
        val composition = Composition.Builder(EditedMediaItemSequence(items)).build()
        val temp = File.createTempFile("rotation-", ".mp4", context.cacheDir)
        try {
            status(Update(localized(R.string.transcoding), 0.0, 0, 0))
            val duration = clips.sumOf { it.keptDurationUs }.takeIf { clips.all { c -> c.keptDurationUs > 0 } } ?: 0L
            val writtenUs = AtomicLong()
            val current = AtomicInteger(0)
            runBlocking {
                withContext(Dispatchers.Main) {
                    val done = CompletableDeferred<Unit>()
                    // Track the single sequential input, independent of keyframes, cuts or missing durations.
                    val factory = DefaultAssetLoaderFactory(context, DefaultDecoderFactory(context), Clock.DEFAULT)
                    val tracking = AssetLoader.Factory { item, looper, listener, settings ->
                        val loader = factory.createAssetLoader(item, looper, listener, settings)
                        object : AssetLoader by loader {
                            override fun start() {
                                current.set(item.mediaItem.mediaId.toInt())
                                loader.start()
                            }
                        }
                    }
                    val transformer = Transformer.Builder(context)
                        .setAssetLoaderFactory(tracking)
                        .setMuxerFactory(TrackingMuxerFactory(writtenUs))
                        .addListener(object : Transformer.Listener {
                            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                                done.complete(Unit)
                            }

                            override fun onError(composition: Composition, exportResult: ExportResult,
                                                 exportException: ExportException) {
                                done.completeExceptionally(exportException)
                            }
                        }).build()
                    val progress = ProgressHolder()
                    try {
                        transformer.start(composition, temp.absolutePath)
                        while (!done.isCompleted) {
                            checkStop()
                            // Some multi-item compositions do not expose Transformer progress.
                            val percent = when {
                                duration > 0 && writtenUs.get() > 0 ->
                                    (100.0 * writtenUs.get() / duration).toInt().coerceIn(0, 99)
                                transformer.getProgress(progress) == Transformer.PROGRESS_STATE_AVAILABLE -> progress.progress
                                else -> null
                            }
                            val label = if (percent == null) localized(R.string.transcoding)
                                else localized(R.string.transcoding_progress, percent)
                            status(Update(label, .95 * (percent ?: 0) / 100, current.get(), temp.length()))
                            delay(250)
                        }
                        done.await()
                    } finally {
                        if (!done.isCompleted) transformer.cancel()
                    }
                }
            }
            checkStop()
            check(temp.length() > 0 && temp.usableSpace >= temp.length()) {
                localized(R.string.empty_rotation)
            }
            val writing = localized(R.string.writing_rotation)
            val total = temp.length()
            var copied = 0L
            var updated = SystemClock.elapsedRealtime()
            status(Update(writing, .95, null, 0))
            temp.inputStream().use { input ->
                ParcelFileDescriptor.AutoCloseOutputStream(output.dup()).use { stream ->
                    val buffer = ByteArray(1024 * 1024)
                    while (true) {
                        checkStop()
                        val count = input.read(buffer)
                        if (count < 0) break
                        stream.write(buffer, 0, count)
                        copied += count
                        val now = SystemClock.elapsedRealtime()
                        if (now - updated >= 250) {
                            status(Update(writing, .95 + .05 * copied / total, null, copied))
                            updated = now
                        }
                    }
                }
            }
        } finally {
            temp.delete()
        }
    }

    private fun checkStop() {
        if (MergeRuntime.shouldStop()) throw NativeMp4Merger.MergeStoppedException()
    }

    private class TrackingMuxerFactory(
        private val writtenUs: AtomicLong,
        private val factory: Muxer.Factory = DefaultMuxer.Factory()
    ) : Muxer.Factory by factory {
        override fun create(path: String): Muxer {
            val target = factory.create(path)
            return object : Muxer by target {
                override fun writeSampleData(token: Muxer.TrackToken, data: ByteBuffer, info: MediaCodec.BufferInfo) {
                    val time = info.presentationTimeUs
                    target.writeSampleData(token, data, info)
                    if (time > writtenUs.get()) writtenUs.set(time)
                }
            }
        }
    }
}
