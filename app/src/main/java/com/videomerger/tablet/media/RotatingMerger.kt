package com.videomerger.tablet.media

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import android.content.Context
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
    // Called on the service worker. Transformer itself requires a Looper.
    fun merge(clips: List<VideoClip>, output: ParcelFileDescriptor, status: (String) -> Unit) {
        val items = clips.map { clip ->
            EditedMediaItem.Builder(MediaItem.fromUri(clip.uri)).apply {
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
            status(localized(R.string.transcoding))
            runBlocking {
                withContext(Dispatchers.Main) {
                    val done = CompletableDeferred<Unit>()
                    val transformer = Transformer.Builder(context)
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
                            if (transformer.getProgress(progress) == Transformer.PROGRESS_STATE_AVAILABLE) {
                                status(localized(R.string.transcoding_progress, progress.progress))
                            }
                            delay(400)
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
            status(localized(R.string.writing_rotation))
            temp.inputStream().use { input ->
                ParcelFileDescriptor.AutoCloseOutputStream(output.dup()).use { stream ->
                    val buffer = ByteArray(1024 * 1024)
                    while (true) {
                        checkStop()
                        val count = input.read(buffer)
                        if (count < 0) break
                        stream.write(buffer, 0, count)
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
}
